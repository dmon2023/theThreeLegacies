package de.dmonski.the_three_legacies.event;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import de.dmonski.the_three_legacies.item.ModItems;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;

public class DmonskiSummonHandler {
    private static final String SUMMON_PHRASE = "dmonski dmonski dmonski";

    public static void register() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (!message.decoratedContent().getString().trim().equalsIgnoreCase(SUMMON_PHRASE)) {
                return true;
            }

            ItemStack dmonski = new ItemStack(ModItems.DMONSKI);
            if (!sender.getInventory().add(dmonski)) {
                sender.drop(dmonski, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }

            sender.sendSystemMessage(Component.translatable("message.the_three_legacies.dmonski_summoned"), false);
            sender.playSound(SoundEvents.ALLAY_ITEM_GIVEN, 1.0F, 1.2F);
            return false;
        });
    }
}
