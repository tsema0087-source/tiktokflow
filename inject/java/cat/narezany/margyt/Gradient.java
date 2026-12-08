package cat.narezany.margyt;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;

/** A nickname gradient configured and stored on this device. */
public final class Gradient {
    public static final int FEWEST = 2;
    public static final int MOST = 6;

    private static final String COLOURS = "nickname_gradient_colours";
    private static final String DIRECTION = "nickname_gradient_direction";
    private static final String ENABLED = "nickname_gradient_enabled";
    private static final int[] DEFAULT = {0xFFFF477E, 0xFF8A4DFF};

    private Gradient() {}

    private static SharedPreferences preferences() {
        Context context = Margy.context();
        if (context == null) return null;
        try { return context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE); }
        catch (Throwable ignored) { return null; }
    }

    public static boolean isEnabled() {
        SharedPreferences p = preferences();
        return p != null && p.getBoolean(ENABLED, false);
    }

    public static void setEnabled(boolean enabled) {
        SharedPreferences p = preferences();
        if (p != null) p.edit().putBoolean(ENABLED, enabled).apply();
    }

    public static int direction() {
        SharedPreferences p = preferences();
        return p == null ? 0 : Math.max(0, Math.min(3, p.getInt(DIRECTION, 0)));
    }

    /** Colours to edit, including the default pair before the first save. */
    public static List<Integer> starting() {
        List<Integer> out = new ArrayList<Integer>();
        SharedPreferences p = preferences();
        String stored = p == null ? null : p.getString(COLOURS, null);
        if (stored != null) {
            String[] parts = stored.split(",");
            if (parts.length >= FEWEST && parts.length <= MOST) {
                try {
                    for (String part : parts) out.add(0xFF000000 | Integer.parseInt(part, 16));
                    return out;
                } catch (Throwable ignored) { out.clear(); }
            }
        }
        for (int colour : DEFAULT) out.add(colour);
        return out;
    }

    /** This installation only paints the signed-in person's own nickname. */
    static int[] forAccount(String uid) {
        if (!isEnabled() || uid == null || !uid.equals(Account.id())) return null;
        List<Integer> saved = starting();
        int[] colours = new int[saved.size()];
        for (int i = 0; i < colours.length; i++) colours[i] = saved.get(i);
        return colours.length >= FEWEST ? colours : null;
    }

    public static void save(List<Integer> colours, int direction) {
        if (colours == null || colours.size() < FEWEST || colours.size() > MOST) return;
        StringBuilder encoded = new StringBuilder();
        for (Integer colour : colours) {
            if (colour == null) return;
            if (encoded.length() > 0) encoded.append(',');
            encoded.append(String.format(java.util.Locale.ROOT, "%06X", colour.intValue() & 0xFFFFFF));
        }
        SharedPreferences p = preferences();
        if (p != null) p.edit().putString(COLOURS, encoded.toString())
                .putInt(DIRECTION, Math.max(0, Math.min(3, direction)))
                .putBoolean(ENABLED, true).apply();
    }

    public static void reset() {
        SharedPreferences p = preferences();
        if (p != null) p.edit().remove(COLOURS).remove(DIRECTION).putBoolean(ENABLED, false).apply();
    }

    /** One colour from hue, saturation and value. */
    public static int from(int hue, int saturation, int value) {
        return Color.HSVToColor(new float[]{hue % 360, saturation / 100f, value / 100f});
    }

    public static int[] hsv(int colour) {
        float[] out = new float[3];
        Color.colorToHSV(colour, out);
        return new int[]{(int) out[0], Math.round(out[1] * 100), Math.round(out[2] * 100)};
    }
}
