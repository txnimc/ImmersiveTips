package toni.immersivetips;

import toni.immersivetips.legacy.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import toni.immersivemessages.api.ImmersiveMessage;
import toni.immersivetips.foundation.config.AllConfigs;

/** Draws one tip at a time on the screens that have tips, with Immersive Messages. */
public class TipRenderer {
    private static final float NANOSECONDS_PER_TICK = 1000000000.0f / 20;
    private static long lastTime = System.nanoTime();
    private static long framesDrawn;

    private static ImmersiveMessage currentTooltip;

    public static boolean isEnabledOn(Screen screen) {
        var config = AllConfigs.client();
        if (config == null) return false;
        String name = screen.getClass().getName();
        if (config.blacklistedScreens.get().contains(name)) return false;
        return ImmersiveTipsClient.EnabledScreens.contains(screen.getClass()) || config.whitelistedScreens.get().contains(name);
    }

    public static void drawOnScreen(GuiGraphicsExtractor graphics, Screen screen, float delta) {
        if (!isEnabledOn(screen))
            return;

        long currentTime = System.nanoTime();
        // real time, not game ticks (the game may be paused); after a while without a tip screen, start from now
        float ticks = Math.min((currentTime - lastTime) / NANOSECONDS_PER_TICK, 2f);
        lastTime = currentTime;

        if (currentTooltip == null) {
            var tip = ImmersiveTips.getNextTip();
            if (tip == null)
                return;

            currentTooltip = tip.getMessage();
            currentTooltip.animation.resetPlayhead(0f);
            if (currentTooltip.subtext != null)
                currentTooltip.subtext.animation.resetPlayhead(0f);
        }

        // ticks the message, moves its timeline on and draws it with its subtext
        currentTooltip.render(graphics, ticks);
        framesDrawn++;

        if (currentTooltip.animation.getCurrent() >= currentTooltip.animation.duration)
            currentTooltip = null;
    }

    public static boolean hasTooltip() {
        return currentTooltip != null;
    }

    public static ImmersiveMessage current() {
        return currentTooltip;
    }

    /** Frames a tip was drawn in (for the playtests). */
    public static long framesDrawn() {
        return framesDrawn;
    }
}
