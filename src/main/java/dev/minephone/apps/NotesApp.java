package dev.minephone.apps;

import dev.minephone.core.*;
import java.util.ArrayList;
import java.util.List;

/** Text is added and removed at the end of a note. Changes are saved immediately. */
public final class NotesApp implements App {
    private static final int LIMIT = 1000, ROWS = 6, LINES = 16;
    private int editing = -1;
    private int first = 0;

    public String name() { return "Notes"; }
    public int iconColor() { return 0xFFE5B72E; }

    public void icon(Canvas c, int x, int y) {
        for (int i = 0; i < 3; i++) c.fill(x + 6, y + 7 + i * 5, x + 20 - (i == 2 ? 5 : 0), y + 9 + i * 5, 0xFFFFFFFF);
    }

    public void open() { editing = -1; first = 0; }
    public boolean wantsText() { return editing >= 0; }

    public boolean back(PhoneUi ui) {
        if (editing < 0) return false;
        editing = -1;
        return true;
    }

    public void render(PhoneUi ui, Canvas c) {
        Theme t = ui.theme();
        List<String> notes = ui.data.notes;
        if (editing >= 0 && editing < notes.size()) {
            List<String> lines = wrap(c, notes.get(editing) + "_", 108);
            c.round(10, 40, 120, 180, 9, t.card());
            int from = Math.max(0, lines.size() - LINES);
            for (int i = from; i < lines.size(); i++) c.text(lines.get(i), 16, 47 + (i - from) * 10, t.text());
            ui.button(c, 40, 226, 60, 20, "Delete", 0xFFC0453F, () -> {
                notes.remove(editing);
                editing = -1;
                ui.save();
                ui.notify("Note deleted");
            });
            return;
        }
        editing = -1;
        first = Math.max(0, Math.min(first, notes.size() - ROWS));
        for (int i = first; i < Math.min(notes.size(), first + ROWS); i++) {
            int y = 42 + (i - first) * 29, index = i;
            c.round(10, y, 120, 25, 7, t.card());
            String head = notes.get(i).strip().split("\n", 2)[0];
            c.text(head.isEmpty() ? "Empty note" : c.trim(head, 106), 17, y + 9, t.text());
            ui.hit(10, y, 120, 25, () -> editing = index);
        }
        ui.button(c, 40, 226, 60, 20, "New note", t.accent(), () -> {
            notes.add(0, "");
            editing = 0;
            ui.save();
        });
    }

    private static List<String> wrap(Canvas c, String text, int width) {
        List<String> out = new ArrayList<>();
        for (String para : text.split("\n", -1)) {
            while (c.textWidth(para) > width) {
                int cut = c.trim(para, width).length();
                if (cut < 1) break;
                int space = para.lastIndexOf(' ', cut);
                if (space > 0) cut = space + 1;
                out.add(para.substring(0, cut));
                para = para.substring(cut);
            }
            out.add(para);
        }
        return out;
    }

    public void type(PhoneUi ui, String s) {
        String next = ui.data.notes.get(editing) + s.replace("\r", "");
        if (next.length() > LIMIT) next = next.substring(0, LIMIT);
        ui.data.notes.set(editing, next);
        ui.save();
    }

    public void backspace(PhoneUi ui) {
        String note = ui.data.notes.get(editing);
        if (note.isEmpty()) return;
        ui.data.notes.set(editing, note.substring(0, note.offsetByCodePoints(note.length(), -1)));
        ui.save();
    }

    public void enter(PhoneUi ui) { if (editing >= 0) type(ui, "\n"); }

    public void scroll(PhoneUi ui, int direction) { first += direction; }
}
