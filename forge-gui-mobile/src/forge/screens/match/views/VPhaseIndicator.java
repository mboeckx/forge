package forge.screens.match.views;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

import forge.Forge;
import forge.Graphics;
import forge.assets.FSkinColor;
import forge.assets.FSkinColor.Colors;
import forge.assets.FSkinFont;
import forge.game.phase.PhaseType;
import forge.screens.match.arena.ArenaUI;
import forge.toolbox.FContainer;
import forge.toolbox.FDisplayObject;
import forge.util.TextBounds;
import forge.util.Utils;

public class VPhaseIndicator extends FContainer {
    public static final FSkinFont BASE_FONT = FSkinFont.get(11);
    public static final float PADDING_X = Utils.scale(1);
    public static final float PADDING_Y = Utils.scale(2);

    private static final Color YIELD_MARKER_COLOR = new Color(0xFFA528FF);

    private final Map<PhaseType, PhaseLabel> phaseLabels = new HashMap<>();
    private FSkinFont font;

    public VPhaseIndicator() {
        addPhaseLabel("UP", "Upkeep", PhaseType.UPKEEP);
        addPhaseLabel("DR", "Draw", PhaseType.DRAW);
        addPhaseLabel("M1", "Main 1", PhaseType.MAIN1);
        addPhaseLabel("BC", "Begin Combat", PhaseType.COMBAT_BEGIN);
        addPhaseLabel("DA", "Attackers", PhaseType.COMBAT_DECLARE_ATTACKERS);
        addPhaseLabel("DB", "Blockers", PhaseType.COMBAT_DECLARE_BLOCKERS);
        addPhaseLabel("FS", "First Strike", PhaseType.COMBAT_FIRST_STRIKE_DAMAGE);
        addPhaseLabel("CD", "Combat Damage", PhaseType.COMBAT_DAMAGE);
        addPhaseLabel("EC", "End Combat", PhaseType.COMBAT_END);
        addPhaseLabel("M2", "Main 2", PhaseType.MAIN2);
        addPhaseLabel("ET", "End Turn", PhaseType.END_OF_TURN);
        addPhaseLabel("CL", "Cleanup", PhaseType.CLEANUP);
    }

    private void addPhaseLabel(String caption, String fullName, PhaseType phaseType) {
        phaseLabels.put(phaseType, add(new PhaseLabel(caption, fullName, phaseType)));
    }

    public PhaseLabel getLabel(PhaseType phaseType) {
        return phaseLabels.get(phaseType);
    }

    public Iterable<PhaseLabel> allLabels() {
        return phaseLabels.values();
    }

    public void resetPhaseButtons() {
        for (PhaseLabel lbl : phaseLabels.values()) {
            lbl.setActive(false);
        }
    }

    public void resetFont() {
        font = BASE_FONT;
    }

    public float getPreferredHeight(float width) {
        //build string to use to determine ideal font
        float w = width / phaseLabels.size();
        w -= 2 * PADDING_X;
        resetFont();
        return _getPreferredHeight(w);
    }
    private float _getPreferredHeight(float w) {
        TextBounds bounds = null;
        for (PhaseLabel lbl : phaseLabels.values()) {
            bounds = font.getBounds(lbl.caption);
            if (bounds.width > w) {
                if (font.canShrink()) {
                    font = font.shrink();
                    return _getPreferredHeight(w);
                }
                break;
            }
        }
        return bounds.height + 2 * PADDING_Y;
    }

    private boolean isHorizontal() {
        return getWidth() > getHeight();
    }

    @Override
    protected void doLayout(float width, float height) {
        if (width > height) {
            float x = 0;
            float w = width / phaseLabels.size();
            float h = height;

            for (FDisplayObject lbl : getChildren()) {
                lbl.setBounds(x, 0, w, h);
                x += w;
            }
        }
        else {
            float padding = Utils.scale(1);
            float y = 0;
            float w = width - 2 * padding;
            float h = height / phaseLabels.size();

            for (FDisplayObject lbl : getChildren()) {
                lbl.setBounds(padding, y + padding, w, h - 2 * padding);
                y += h;
            }
        }
    }

    @Override
    protected void drawBackground(Graphics g) {
        if (!ArenaUI.enabled()) {
            return;
        }
        //rail the phase dots ride on
        float w = getWidth();
        float h = getHeight();
        if (isHorizontal()) {
            float railH = Math.max(Utils.scale(2), h * 0.12f);
            float y = (h - railH) / 2;
            g.fillRoundRect(ArenaUI.alpha(ArenaUI.HAIRLINE, 0.35f), Utils.scale(2), y, w - Utils.scale(4), railH, railH / 2);
        } else {
            float railW = Math.max(Utils.scale(2), w * 0.12f);
            float x = (w - railW) / 2;
            g.fillRoundRect(ArenaUI.alpha(ArenaUI.HAIRLINE, 0.35f), x, Utils.scale(2), railW, h - Utils.scale(4), railW / 2);
        }
    }

    @Override
    protected void drawOverlay(Graphics g) {
        if (!ArenaUI.enabled()) {
            return;
        }
        //name tag of the phase being pointed at (hovered beats active), so the tracker
        //is readable at a glance instead of relying on two-letter codes
        PhaseLabel show = null;
        for (PhaseLabel lbl : phaseLabels.values()) {
            if (lbl.isHovered()) {
                show = lbl;
                break;
            }
            if (lbl.getActive()) {
                show = lbl;
            }
        }
        if (show == null) {
            return;
        }
        FSkinFont nameFont = font == null ? BASE_FONT : font;
        TextBounds bounds = nameFont.getBounds(show.fullName);
        float padX = Utils.scale(5);
        float tagW = bounds.width + 2 * padX;
        float tagH = bounds.height + 2 * PADDING_Y;
        float x, y;
        if (isHorizontal()) {
            //place the tag beside the phase's cell, clamped to the tracker bounds
            x = show.getLeft() + show.getWidth() / 2 - tagW / 2;
            x = Math.max(0, Math.min(x, getWidth() - tagW));
            y = (getHeight() - tagH) / 2;
        } else {
            //vertical tracker: float the tag to the right of the dot column
            x = getWidth() + Utils.scale(3);
            y = show.getTop() + (show.getHeight() - tagH) / 2;
        }
        Color tagColor = show.getActive() ? ArenaUI.GOLD : ArenaUI.ACCENT;
        g.fillRoundRect(ArenaUI.PANEL_RAISED, x, y, tagW, tagH, tagH / 2);
        g.drawRoundRect(Utils.scale(1), ArenaUI.alpha(tagColor, 0.8f), x, y, tagW, tagH, tagH / 2);
        g.drawText(show.fullName, nameFont, show.getActive() ? ArenaUI.hot(tagColor, 0.3f) : ArenaUI.TEXT,
                x + padX, y, tagW - 2 * padX, tagH, false, Align.center, true);
    }

    public class PhaseLabel extends FDisplayObject {
        private final String caption;
        private final String fullName;
        private final PhaseType phaseType;
        private boolean stopAtPhase = false;
        private boolean active = false;
        private boolean yieldMarked = false;
        private Runnable onToggled;
        private Runnable onLongPress;

        public PhaseLabel(String caption0, String fullName0, PhaseType phaseType0) {
            caption = caption0;
            fullName = fullName0;
            phaseType = phaseType0;
        }

        public boolean getActive() {
            return active;
        }
        public void setActive(boolean active0) {
            active = active0;
        }

        public PhaseType getPhaseType() {
            return phaseType;
        }

        public boolean getStopAtPhase() {
            return stopAtPhase;
        }
        public void setStopAtPhase(boolean stopAtPhase0) {
            stopAtPhase = stopAtPhase0;
        }

        public boolean isYieldMarked() {
            return yieldMarked;
        }
        public void setYieldMarked(boolean v) {
            this.yieldMarked = v;
        }

        /** Fires after the user toggles this label by tapping. */
        public void setOnToggled(Runnable r) {
            onToggled = r;
        }

        /** Fires when the user long-presses this label. */
        public void setOnLongPress(Runnable r) {
            onLongPress = r;
        }

        @Override
        public boolean tap(float x, float y, int count) {
            stopAtPhase = !stopAtPhase;
            if (onToggled != null) onToggled.run();
            return true;
        }

        @Override
        public boolean longPress(float x, float y) {
            if (onLongPress == null) {
                return false;
            }
            onLongPress.run();
            return true;
        }

        @Override
        public void draw(final Graphics g) {
            if (ArenaUI.enabled()) {
                drawArenaDot(g);
                return;
            }

            float x = PADDING_X;
            float w = getWidth() - 2 * PADDING_X;
            float h = getHeight();

            //determine back color according to skip or active state of label
            if (yieldMarked) {
                g.fillRect(YIELD_MARKER_COLOR, x, 0, w, h);
                drawChevron(g, x, w, h);
                // Skip the caption when marked — chevron replaces the phase abbreviation.
            } else {
                FSkinColor backColor = getStateColor();
                g.fillRect(isHovered() ? backColor.brighter() : backColor, x, 0, w, h);
                g.drawText(caption, isHovered() && font.canIncrease() ? font.increase() : font, Color.BLACK, x, 0, w, h, false, Align.center, true);
            }
        }

        /** Four-state phase color for the classic draw path. */
        private FSkinColor getStateColor() {
            if (active && stopAtPhase) {
                return Forge.isMobileAdventureMode ? FSkinColor.get(Colors.ADV_CLR_PHASE_ACTIVE_ENABLED) : FSkinColor.get(Colors.CLR_PHASE_ACTIVE_ENABLED);
            }
            else if (!active && stopAtPhase) {
                return Forge.isMobileAdventureMode ? FSkinColor.get(Colors.ADV_CLR_PHASE_INACTIVE_ENABLED) : FSkinColor.get(Colors.CLR_PHASE_INACTIVE_ENABLED);
            }
            else if (active && !stopAtPhase) {
                return Forge.isMobileAdventureMode ? FSkinColor.get(Colors.ADV_CLR_PHASE_ACTIVE_DISABLED) : FSkinColor.get(Colors.CLR_PHASE_ACTIVE_DISABLED);
            }
            else {
                return Forge.isMobileAdventureMode ? FSkinColor.get(Colors.ADV_CLR_PHASE_INACTIVE_DISABLED) : FSkinColor.get(Colors.CLR_PHASE_INACTIVE_DISABLED);
            }
        }

        /**
         * Arena look: each phase is a dot on the rail. The current phase glows gold, phases
         * with a stop set get a cyan ring, yield-marked phases show amber. The full phase
         * name is drawn by the container so no cryptic codes are needed.
         */
        private void drawArenaDot(final Graphics g) {
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2;
            float cy = h / 2;
            float base = Math.min(w, h) * 0.24f;
            float r = Math.max(Utils.scale(2.2f), base);

            if (yieldMarked) {
                ArenaUI.drawGlowDot(g, YIELD_MARKER_COLOR, cx, cy, r * 1.15f, 0.9f);
                return;
            }
            if (active) {
                //the phase we're in: big gold glowing dot, breathing
                ArenaUI.drawGlowDot(g, ArenaUI.GOLD, cx, cy, r * 1.45f, 0.75f + 0.25f * ArenaUI.pulse());
            } else if (isHovered()) {
                ArenaUI.drawGlowDot(g, ArenaUI.ACCENT, cx, cy, r * 1.15f, 0.8f);
            } else {
                g.fillCircle(ArenaUI.alpha(ArenaUI.TEXT_DIM, 0.8f), cx, cy, r * 0.8f);
            }
            if (stopAtPhase) {
                //ring marks "stop here" — visible for both active and inactive phases
                g.drawCircle(Utils.scale(1.5f), ArenaUI.hot(ArenaUI.ACCENT, 0.2f), cx, cy, r * 2f);
            }
        }

        private void drawChevron(final Graphics g, float x, float w, float h) {
            // Two back-to-back triangles centered in the cell
            float size = Math.max(Utils.scale(6f), h * 0.55f);
            float cx = x + (w - size) / 2f;
            float cy = (h - size) / 2f;
            g.fillTriangle(Color.BLACK, cx,            cy,            cx + size / 2f, cy + size / 2f, cx,            cy + size);
            g.fillTriangle(Color.BLACK, cx + size / 2f, cy,            cx + size,      cy + size / 2f, cx + size / 2f, cy + size);
        }
    }
}
