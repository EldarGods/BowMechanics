package net.eldargods.bowmechanics.mixin;

import net.eldargods.bowmechanics.client.BowMechanicsClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected abstract int getItemUseTimeLeft();

    @Inject(method = "getItemUseTime", at = @At("HEAD"), cancellable = true)
    private void overrideBowUseTime(CallbackInfoReturnable<Integer> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;

        // Override the use time calculation for bow charging
        if (entity.isUsingItem() &&
                entity.getActiveItem().getItem() instanceof BowItem &&
                BowMechanicsClient.isLeftClickCharging) {

            // Return the actual charge ticks we're tracking
            int useTimeLeft = getItemUseTimeLeft();
            int maxUseTime = entity.getActiveItem().getMaxUseTime();
            cir.setReturnValue(maxUseTime - useTimeLeft);
        }
    }
}
