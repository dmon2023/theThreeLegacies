package de.dmonski.best_mod.event;

import de.dmonski.best_mod.item.ModItems;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public class DmonskiSummonHandler {
    private static final String SUMMON_PHRASE = "dmonski dmonski dmonski";

    public static void register() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (!message.getContent().getString().trim().equalsIgnoreCase(SUMMON_PHRASE)) {
                return true;
            }

            ItemStack dmonski = new ItemStack(ModItems.DMONSKI);
            if (!sender.getInventory().insertStack(dmonski)) {
                sender.dropItem(dmonski, false);
            }

            sender.sendMessage(Text.translatable("message.best_mod.dmonski_summoned"), false);
            sender.playSoundToPlayer(SoundEvents.ENTITY_ALLAY_ITEM_GIVEN, sender.getSoundCategory(), 1.0F, 1.2F);
            return false;
        });
    }
}
