package dev.minephone.core;

public record Theme(int background, int card, int text, int subtle, int accent) {
    public static final Theme DARK = new Theme(0xFF101014, 0xFF222229, 0xFFF4F4F6, 0xFF9A9AA5, 0xFF4C8DFF);
    public static final Theme LIGHT = new Theme(0xFFF2F2F7, 0xFFFFFFFF, 0xFF15151A, 0xFF6C6C75, 0xFF1A6DFF);

    /** Top and bottom colour of each wallpaper gradient. */
    public static final int[][] WALLPAPERS = {
        {0xFF3A1C71, 0xFFD76D77}, {0xFF0F2027, 0xFF2C7A7B}, {0xFF141E30, 0xFF4B6CB7},
        {0xFF1D4350, 0xFFA43931}, {0xFF134E5E, 0xFF71B280}, {0xFF000000, 0xFF2B2B33}, {0xFF0B1A3A, 0xFF35669A}};
    public static final String[] WALLPAPER_NAMES = {"Sunset", "Lagoon", "Night", "Ember", "Forest", "Ink", "Winter"};
    public static final int WINTER = 6;

    public static final int[] CASES = {0xFF1C1C1F, 0xFFD9D9DE, 0xFF2E4A7D, 0xFF8E2F3C, 0xFF2F6B4F, 0xFFB8925A};
    public static final String[] CASE_NAMES = {"Black", "Silver", "Blue", "Red", "Green", "Gold"};
}
