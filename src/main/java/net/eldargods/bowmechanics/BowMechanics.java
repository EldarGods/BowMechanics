package net.eldargods.bowmechanics;

import net.eldargods.bowmechanics.client.BowMechanicsClient;
import net.eldargods.bowmechanics.config.ConfigLoader;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BowMechanics implements ModInitializer {
    public static final String MOD_ID = "bow-mechanics";
    public static final String MOD_NAME = "Bow Mechanics";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[{}] Initializing Bow Mechanics Overhaul", MOD_NAME);
        ConfigLoader.init(); ConfigLoader.initDatapack(true);

        ServerPlayNetworking.registerGlobalReceiver(BowMechanicsClient.BOW_RELEASE_PACKET, (server, player, handler, buf, responseSender) -> {
            Hand hand = buf.readEnumConstant(Hand.class);
            int chargeTicks = buf.readInt();

            server.execute(() -> {
                ItemStack bowStack = player.getStackInHand(hand);
                if (bowStack.getItem() instanceof BowItem) {
                    BowItem bow = (BowItem) bowStack.getItem();
                    int maxUseTime = bow.getMaxUseTime(bowStack);
                    int remainingTicks = maxUseTime - chargeTicks;

                    // Fire the bow on server side
                    bow.onStoppedUsing(bowStack, player.getWorld(), player, remainingTicks);
                    player.clearActiveItem();
                }
            });
        });
    }
}
