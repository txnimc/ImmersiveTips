package toni.immersivetips.mixin.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.immersivetips.ImmersiveTips;

import java.util.List;

/** Extra tooltip lines for items (from the remote list). */
@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void immersivetips$itemTips(CallbackInfoReturnable<List<Component>> cir) {
        if (ImmersiveTips.ItemTooltips.isEmpty()) return;
        var tips = ImmersiveTips.ItemTooltips.get(BuiltInRegistries.ITEM.getKey(((ItemStack) (Object) this).getItem()).toString());
        if (tips == null) return;
        try {
            cir.getReturnValue().addAll(tips);
        } catch (UnsupportedOperationException ignored) {
            // another mod returned a list that cannot be added to
        }
    }
}
