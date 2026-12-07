package toni.immersivetips.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivetips.ImmersiveTips;

/** The game is closing: save the play time. */
@Mixin(Minecraft.class)
public class MinecraftStopMixin {
    @Inject(method = "stop", at = @At("HEAD"))
    private void immersivetips$save(CallbackInfo ci) {
        if (ImmersiveTips.persistentData != null) ImmersiveTips.persistentData.save();
    }
}
