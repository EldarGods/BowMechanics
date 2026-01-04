package net.eldargods.bowmechanics.mixin;

import net.eldargods.bowmechanics.client.BowMechanicsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void preventBowPunching(CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player != null && isHoldingBow(client.player)) {
            // Always cancel attack when holding bow to prevent punch animation
            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    private boolean isHoldingBow(LivingEntity player) {
        return player.getMainHandStack().getItem() instanceof BowItem || player.getOffHandStack().getItem() instanceof BowItem;
    }
}
