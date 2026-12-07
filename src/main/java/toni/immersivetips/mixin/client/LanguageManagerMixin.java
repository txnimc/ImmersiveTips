package toni.immersivetips.mixin.client;

import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivetips.foundation.TipsResourceReloadListener;

/** The resource packs were (re)loaded and the languages are in: load the tips. */
@Mixin(LanguageManager.class)
public class LanguageManagerMixin {
    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void immersivetips$loadTips(ResourceManager manager, CallbackInfo ci) {
        TipsResourceReloadListener.onResourceManagerReload(manager);
    }
}
