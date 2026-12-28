package toni.immersivetips.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivetips.TipRenderer;
import toni.lib.legacy.GuiGraphics;

/** After a screen (and its tooltip) is drawn: the tip, on the screens that have tips. These versions have no Screen.renderWithTooltip. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Shadow @Final private Minecraft minecraft;

    //? fabric {
    @Inject(method = "render(FJZ)V", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lnet/minecraft/client/gui/screens/Screen;render(Lcom/mojang/blaze3d/vertex/PoseStack;IIF)V"))
    //?} else {
    /*// without a descriptor: the method is Forge's own, so the build has no names for it
    @Inject(method = "render(FJZ)V", at = @At(value = "INVOKE", shift = At.Shift.AFTER, remap = false,
        target = "Lnet/minecraftforge/client/ForgeHooksClient;drawScreen"))
    *///?}
    private void immersivetips$drawTip(float partialTicks, long nanoTime, boolean renderLevel, CallbackInfo ci) {
        if (minecraft.screen != null)
            TipRenderer.drawOnScreen(new GuiGraphics(new PoseStack()), minecraft.screen, partialTicks);
    }
}
