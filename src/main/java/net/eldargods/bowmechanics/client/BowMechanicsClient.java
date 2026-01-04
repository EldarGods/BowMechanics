package net.eldargods.bowmechanics.client;

import net.eldargods.bowmechanics.BowMechanics;
import net.eldargods.bowmechanics.config.ConfigLoader;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public class BowMechanicsClient implements ClientModInitializer {
    public static final Identifier BOW_RELEASE_PACKET = new Identifier(BowMechanics.MOD_ID, "bow_release");

    private static boolean wasLeftClickPressed = false;
    private static boolean wasRightClickPressed = false;
    public static boolean isLeftClickCharging = false;
    private static int chargeTicks = 0;
    public static boolean isZooming = false;
    private static Hand activeHand = null;

    @Override
    public void onInitializeClient() {
        ConfigLoader.initClient();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            ItemStack mainHand = client.player.getMainHandStack();
            ItemStack offHand = client.player.getOffHandStack();
            Hand bowHand = mainHand.getItem() instanceof BowItem ? Hand.MAIN_HAND :
                    (offHand.getItem() instanceof BowItem ? Hand.OFF_HAND : null);
            boolean holdingBow = bowHand != null;

            boolean leftClickPressed = client.options.attackKey.isPressed();
            boolean rightClickPressed = client.options.useKey.isPressed();

            if (holdingBow) {
                // LEFT CLICK: Zoom + Charge → Shoot on RELEASE
                if (leftClickPressed) {
                    if (!wasLeftClickPressed) {
                        // Start charging
                        isLeftClickCharging = true;
                        chargeTicks = 0;
                        activeHand = bowHand;
                        client.player.setCurrentHand(bowHand);
                    } else if (isLeftClickCharging) {
                        // Continue charging - keep active hand set
                        chargeTicks++;
                        // Ensure the active item remains set every tick
                        if (client.player.getActiveHand() != activeHand) {
                            client.player.setCurrentHand(activeHand);
                        }
                    }
                    isZooming = true;
                } else if (wasLeftClickPressed && isLeftClickCharging) {
                    // RELEASE - SHOOT!
                    releaseBow(client, activeHand, chargeTicks);
                    isLeftClickCharging = false;
                    chargeTicks = 0;
                    isZooming = false;
                    activeHand = null;
                }

                // RIGHT CLICK: Zoom ONLY (no charging)
                if (rightClickPressed && !isLeftClickCharging) {
                    isZooming = true;
                } else if (!rightClickPressed && !leftClickPressed) {
                    isZooming = false;
                }
            } else {
                resetState();
            }

            wasLeftClickPressed = leftClickPressed;
            wasRightClickPressed = rightClickPressed;
        });
    }

    private static void resetState() {
        isLeftClickCharging = false;
        isZooming = false;
        chargeTicks = 0;
        activeHand = null;
    }

    private static void releaseBow(MinecraftClient client, Hand hand, int chargeTicks) {
        if (hand == null || client.player == null) return;

        // Send packet to server to handle bow release
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeEnumConstant(hand);
        buf.writeInt(chargeTicks);
        ClientPlayNetworking.send(BOW_RELEASE_PACKET, buf);

        // Clear active item on client
        client.player.clearActiveItem();
    }
}

