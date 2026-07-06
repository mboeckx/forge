package forge.screens.match.arena;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.TimeUtils;

import forge.Graphics;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;
import forge.util.Utils;

/**
 * The complete look-and-feel layer for the Arena-style battle screen.
 *
 * <p>When {@link #enabled()} is true, every match-screen component renders through the
 * primitives in this class instead of its classic drawing code, replacing the old battle
 * screen's visuals wholesale: dark navy surfaces, rounded pill controls, neon glows and
 * curved combat arcs, inspired by MTG Arena's duel scene. When the option is off, every
 * component falls back to its untouched classic code path.</p>
 *
 * <p>Unlike the skin-derived colors of the classic screen, this theme owns a fixed palette
 * so the battle screen has a consistent identity regardless of skin.</p>
 */
public final class ArenaUI {
    private ArenaUI() { }

    /** Whether the Arena battle screen is active. Read live each frame; no restart needed. */
    public static boolean enabled() {
        return FModel.getPreferences().getPrefBoolean(FPref.UI_ARENA_BATTLE_MODE);
    }

    // --- Palette ---

    /** Deep navy at the top of the battlefield backdrop. */
    public static final Color BACKDROP_TOP = new Color(0.043f, 0.071f, 0.125f, 1f);
    /** Slightly lighter navy at the center of the battlefield backdrop. */
    public static final Color BACKDROP_MID = new Color(0.086f, 0.125f, 0.216f, 1f);
    /** Surface color for panels (prompt bar, stack items, zone trays). */
    public static final Color PANEL = new Color(0.055f, 0.086f, 0.153f, 0.93f);
    /** Slightly raised surface (chips, badges, headers). */
    public static final Color PANEL_RAISED = new Color(0.106f, 0.153f, 0.255f, 0.96f);
    /** Hairline border used on panels. */
    public static final Color HAIRLINE = new Color(0.30f, 0.42f, 0.62f, 0.55f);
    /** Primary neon accent (cyan) — interactive elements, friendly arcs. */
    public static final Color ACCENT = new Color(0.16f, 0.85f, 1f, 1f);
    /** Gold — the active turn/phase and "resolves next" highlights. */
    public static final Color GOLD = new Color(1f, 0.71f, 0.17f, 1f);
    /** Danger neon (magenta-red) — blocker arcs, cancel/negative accents. */
    public static final Color DANGER = new Color(1f, 0.24f, 0.43f, 1f);
    /** Attacker neon (orange). */
    public static final Color ATTACK = new Color(1f, 0.45f, 0.13f, 1f);
    /** Main text color. */
    public static final Color TEXT = new Color(0.91f, 0.95f, 1f, 1f);
    /** Dimmed text color. */
    public static final Color TEXT_DIM = new Color(0.62f, 0.70f, 0.82f, 1f);
    /** Dark ink used for text on bright (accent/gold) fills. */
    public static final Color INK = new Color(0.03f, 0.06f, 0.11f, 1f);

    private static final Color SHADOW = new Color(0f, 0f, 0f, 0.4f);

    public static Color alpha(Color c, float a) {
        return new Color(c.r, c.g, c.b, a);
    }

    /** Blend a color toward white for neon "hot core" highlights. */
    public static Color hot(Color c, float amount) {
        return new Color(c.r + (1f - c.r) * amount, c.g + (1f - c.g) * amount, c.b + (1f - c.b) * amount, c.a);
    }

    /** Slow sine pulse in [0,1], shared so all pulsing UI breathes in sync. */
    public static float pulse() {
        return 0.5f + 0.5f * (float) Math.sin(TimeUtils.millis() / 320.0);
    }

    public static float cornerRadius(float h) {
        return Math.min(h * 0.3f, Utils.scale(9));
    }

    // --- Primitives ---

    /** Flat dark panel with drop shadow and hairline border. */
    public static void drawPanel(Graphics g, float x, float y, float w, float h) {
        float r = cornerRadius(h);
        g.fillRoundRect(SHADOW, x, y + Utils.scale(2), w, h, r);
        g.fillRoundRect(PANEL, x, y, w, h, r);
        g.drawRoundRect(Utils.scale(1), HAIRLINE, x, y, w, h, r);
    }

    /** Raised chip surface (badges, headers). */
    public static void drawChip(Graphics g, Color color, float x, float y, float w, float h) {
        float r = cornerRadius(h);
        g.fillRoundRect(color, x, y, w, h, r);
    }

    /**
     * Layered neon glow border around a rounded rect. Intensity in [0,1] scales alpha,
     * letting callers pulse the glow.
     */
    public static void drawGlowBorder(Graphics g, Color color, float x, float y, float w, float h, float r, float intensity) {
        float t = Utils.scale(1.5f);
        g.drawRoundRect(t * 3f, alpha(color, 0.14f * intensity), x - t * 2, y - t * 2, w + t * 4, h + t * 4, r + t * 2);
        g.drawRoundRect(t * 2f, alpha(color, 0.30f * intensity), x - t, y - t, w + t * 2, h + t * 2, r + t);
        g.drawRoundRect(t, alpha(hot(color, 0.35f), 0.9f * intensity), x, y, w, h, r);
    }

    /** Filled neon dot with a soft halo, used by the phase tracker and arc endpoints. */
    public static void drawGlowDot(Graphics g, Color color, float cx, float cy, float radius, float intensity) {
        g.fillCircle(alpha(color, 0.12f * intensity), cx, cy, radius * 2.1f);
        g.fillCircle(alpha(color, 0.30f * intensity), cx, cy, radius * 1.45f);
        g.fillCircle(alpha(color, 0.95f * intensity), cx, cy, radius);
        g.fillCircle(alpha(hot(color, 0.65f), 0.9f * intensity), cx, cy, radius * 0.45f);
    }

    public enum ButtonKind {
        /** Filled accent pill — the primary/OK action. */
        PRIMARY,
        /** Outlined pill on dark surface — the secondary/Cancel action. */
        SECONDARY
    }

    /** Arena pill button with hover glow, press and disabled states. Returns the text color to use. */
    public static Color drawPillButton(Graphics g, ButtonKind kind, float x, float y, float w, float h,
                                       boolean pressed, boolean hovered, boolean enabled) {
        float r = Math.min(h / 2, Utils.scale(14));
        if (!enabled) {
            g.fillRoundRect(alpha(PANEL_RAISED, 0.55f), x, y, w, h, r);
            g.drawRoundRect(Utils.scale(1), alpha(HAIRLINE, 0.35f), x, y, w, h, r);
            return alpha(TEXT_DIM, 0.55f);
        }

        Color accent = kind == ButtonKind.PRIMARY ? ACCENT : DANGER;
        if (hovered && !pressed) {
            //hover: neon halo + slight inflate for a tactile pop
            float grow = Utils.scale(1.5f);
            x -= grow; y -= grow; w += 2 * grow; h += 2 * grow;
            drawGlowBorder(g, accent, x, y, w, h, r, 0.65f + 0.35f * pulse());
        }

        if (kind == ButtonKind.PRIMARY) {
            Color top = pressed ? accent.cpy().mul(0.55f, 0.55f, 0.55f, 1f) : hot(accent, hovered ? 0.25f : 0.08f);
            Color bottom = pressed ? accent.cpy().mul(0.4f, 0.4f, 0.4f, 1f) : accent.cpy().mul(0.55f, 0.62f, 0.72f, 1f);
            top.a = 1f; bottom.a = 1f;
            g.fillRoundRect(bottom, x, y, w, h, r);
            g.fillRoundRect(top, x + Utils.scale(1), y + Utils.scale(1), w - Utils.scale(2), h / 2, r);
            g.drawRoundRect(Utils.scale(1), hot(accent, 0.4f), x, y, w, h, r);
            return INK;
        }

        g.fillRoundRect(pressed ? alpha(PANEL_RAISED, 1f) : PANEL_RAISED, x, y, w, h, r);
        g.drawRoundRect(Utils.scale(1.5f), hovered ? hot(accent, 0.3f) : alpha(accent, 0.75f), x, y, w, h, r);
        return hovered ? hot(accent, 0.5f) : hot(accent, 0.2f);
    }

    /**
     * Neon curved connection between two battlefield points — used for declared blockers,
     * attacker assignments and stack targeting. Curvature bows the line perpendicular to
     * the segment, like Arena's combat arcs.
     */
    public static void drawNeonArc(Graphics g, Color color, float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist < 1f) {
            return;
        }
        //bow perpendicular to the connection; cap so long arcs stay graceful
        float bow = Math.min(dist * 0.22f, Utils.scale(46));
        float mx = (x1 + x2) / 2f - (dy / dist) * bow;
        float my = (y1 + y2) / 2f + (dx / dist) * bow;
        float thickness = Utils.scale(2.4f);
        g.drawNeonCurve(color, x1, y1, mx, my, x2, y2, thickness);
    }
}
