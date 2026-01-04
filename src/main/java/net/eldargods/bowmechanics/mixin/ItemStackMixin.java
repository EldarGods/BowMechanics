package net.eldargods.bowmechanics.mixin;

import net.eldargods.bowmechanics.client.BowMechanicsClient;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "getMaxUseTime", at = @At("HEAD"), cancellable = true)
    private void ensureBowHasUseTime(CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = (ItemStack) (Object) this;

        // Make sure bow always returns a valid use time when charging
        if (stack.getItem() instanceof BowItem && BowMechanicsClient.isLeftClickCharging) {
            cir.setReturnValue(72000); // Standard bow max use time
        }
    }
}
