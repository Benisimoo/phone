package dev.minephone.core;

import java.util.ArrayList;
import java.util.List;

/** Everything saved to config/minephone.json. */
public final class PhoneData {
    public boolean darkMode = true;
    public boolean lockScreen = true;
    public int wallpaper = Theme.WINTER;
    public int caseColor = 0;
    public String tiktokName = "";
    public List<String> notes = new ArrayList<>();
    public List<String> contacts = new ArrayList<>();

    /** Repairs values from a hand-edited file. */
    public PhoneData sanitized() {
        if (tiktokName == null) tiktokName = "";
        tiktokName = tiktokName.replaceAll("[^A-Za-z0-9_.]", "");
        if (notes == null) notes = new ArrayList<>();
        if (contacts == null) contacts = new ArrayList<>();
        notes.removeIf(java.util.Objects::isNull);
        contacts.removeIf(java.util.Objects::isNull);
        wallpaper = Math.floorMod(wallpaper, Theme.WALLPAPERS.length);
        caseColor = Math.floorMod(caseColor, Theme.CASES.length);
        return this;
    }
}
