package cat.narezany.margyt;

import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.widget.TextView;

/** Applies the local custom gradient to the signed-in user's name. */
public final class Looks {
    static final int MOST = 64;
    private static final String[] slots = new String[MOST];
    private static int taken;
    private static final int PAINTED = 0x4D61726C;

    private Looks() {}

    /** Kept as the badge feed still has this field; shared server gradients are ignored. */
    static void learn(org.json.JSONObject ignored) {}

    public static int[] of(String uid) { return Gradient.forAccount(uid); }

    private static char first() { return Badges.looksFirst(); }

    public static synchronized String mark(String uid) {
        if (of(uid) == null) return "";
        for (int i = 0; i < taken; i++)
            if (uid.equals(slots[i])) return String.valueOf((char) (first() + i));
        if (taken == MOST) return "";
        slots[taken] = uid;
        return String.valueOf((char) (first() + taken++));
    }

    public static boolean isMark(char c) { return c >= first() && c < first() + MOST; }

    public static int[] colours(char c) {
        int at = c - first();
        if (at < 0 || at >= taken) return null;
        int[] found = of(slots[at]);
        return found != null && found.length >= Gradient.FEWEST ? found : null;
    }

    public static void paint(TextView view, int[] colours) {
        paint(view, colours, view == null ? null : view.getText());
    }

    public static void paint(TextView view, int[] colours, CharSequence text) {
        paint(view, colours, text, Gradient.direction());
    }

    static void paint(TextView view, int[] colours, CharSequence text, int direction) {
        if (view == null || colours == null || colours.length < Gradient.FEWEST) return;
        try {
            float width = view.getPaint().measureText(String.valueOf(text == null ? view.getText() : text));
            if (width <= 0) width = view.getWidth();
            if (width <= 0) return;
            float height = view.getHeight();
            if (height <= 0) height = view.getTextSize();
            float x0 = 0, y0 = 0, x1 = width, y1 = 0;
            switch (direction) {
                case 1: x1 = 0; y1 = height; break;
                case 2: y1 = height; break;
                case 3: y0 = height; break;
                default: break;
            }
            view.getPaint().setShader(new LinearGradient(x0, y0, x1, y1,
                    colours, null, Shader.TileMode.CLAMP));
            view.setTag(PAINTED, Boolean.TRUE);
            view.invalidate();
        } catch (Throwable ignored) {
        }
    }

    public static void clear(TextView view) {
        if (view == null) return;
        try {
            if (view.getTag(PAINTED) == null) return;
            view.getPaint().setShader(null);
            view.setTag(PAINTED, null);
        } catch (Throwable ignored) {
        }
    }
}
