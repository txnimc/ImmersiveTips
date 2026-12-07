package toni.immersivetips.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivetips.TipRenderer;

/** After a screen (and its tooltip) is drawn: the tip, on the screens that have tips. */
@Mixin(Screen.class)
public class ScreenMixin {
    //? if >=26.1 {
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"))
    //?} else {
    /*@Inject(method = "renderWithTooltip", at = @At("RETURN"))
    *///?}
    private void immersivetips$drawTip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TipRenderer.drawOnScreen(graphics, (Screen) (Object) this, delta);
    }
}
