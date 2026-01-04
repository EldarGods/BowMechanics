package net.eldargods.bowmechanics.mixin;

import net.eldargods.bowmechanics.BowMechanics;
import net.eldargods.bowmechanics.client.BowMechanicsClient;
import net.eldargods.bowmechanics.config.ClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.item.BowItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class CameraZoomMixin {

    @Shadow @Final
    MinecraftClient client;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zoomWhenAiming(CallbackInfoReturnable<Double> cir) {
        if (client.player == null) {
            return;
        }

        boolean holdingBow = client.player.getMainHandStack().getItem() instanceof BowItem ||
                             client.player.getOffHandStack().getItem() instanceof BowItem;


        if (holdingBow && BowMechanicsClient.isZooming) {
            double originalFov = cir.getReturnValue();
            cir.setReturnValue(originalFov * ClientConfig.INSTANCE.fovMultiplier);
        }
    }
}
