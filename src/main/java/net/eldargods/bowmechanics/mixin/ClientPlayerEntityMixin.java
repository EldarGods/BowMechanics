package net.eldargods.bowmechanics.mixin;

import net.eldargods.bowmechanics.client.BowMechanicsClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {

    @Inject(method = "swingHand", at = @At("HEAD"), cancellable = true)
    private void preventBowSwing(Hand hand, CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;

        // Prevent hand swing animation when holding a bow
        if (player.getStackInHand(hand).getItem() instanceof BowItem ||
                player.getMainHandStack().getItem() instanceof BowItem ||
                player.getOffHandStack().getItem() instanceof BowItem) {
            ci.cancel();
        }
    }

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void maintainBowCharge(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;

        // ONLY keep the active item set while ACTIVELY CHARGING with left-click
        if (BowMechanicsClient.isLeftClickCharging &&
                (player.getMainHandStack().getItem() instanceof BowItem ||
                        player.getOffHandStack().getItem() instanceof BowItem)) {

            Hand bowHand = player.getMainHandStack().getItem() instanceof BowItem ?
                    Hand.MAIN_HAND : Hand.OFF_HAND;

            // Ensure active hand is always set while left-click charging
            if (!player.isUsingItem()) {
                player.setCurrentHand(bowHand);
            }
        }
    }

//    @Inject(method = "tick", at = @At("HEAD"))
//    private void maintainBowCharge(CallbackInfo ci) {
//        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
//
//        // Keep the active item set while charging with left-click
//        if (BowMechanicsClient.isLeftClickCharging &&
//                (player.getMainHandStack().getItem() instanceof BowItem ||
//                        player.getOffHandStack().getItem() instanceof BowItem)) {
//
//            Hand bowHand = player.getMainHandStack().getItem() instanceof BowItem ?
//                    Hand.MAIN_HAND : Hand.OFF_HAND;
//
//            // Ensure active hand is always set while zooming/charging
//            if (!player.isUsingItem()) {
//                player.setCurrentHand(bowHand);
//            }
//        }
//    }
}
