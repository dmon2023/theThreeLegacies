package de.dmonski.the_three_legacies.event;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import de.dmonski.the_three_legacies.item.ModItems;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;

public class DmonskiSummonHandler {
    private static final String SUMMON_PHRASE = "dmonski dmonski dmonski";

    private static final long COOLDOWN = 60L * 60 * 20;
    private static final AttachmentType<Long> NEXT_SUMMON = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("the_three_legacies", "next_dmonski"),
            builder -> builder.persistent(Codec.LONG).copyOnDeath());

    public static void register() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (!message.decoratedContent().getString().trim().equalsIgnoreCase(SUMMON_PHRASE)) {
                return true;
            }

            summon(sender);
            return false;
        });
    }

    public static void summon(ServerPlayer sender) {
        long now = sender.level().getLevelData().getGameTime();
        long remaining = sender.getAttachedOrElse(NEXT_SUMMON, 0L) - now;
        if (remaining > 0) {
            sender.sendSystemMessage(Component.translatable("message.the_three_legacies.dmonski_wait",
                    (remaining + 1199) / 1200), true);
            return;
        }
        sender.setAttached(NEXT_SUMMON, now + COOLDOWN);
        ItemStack dmonski = new ItemStack(ModItems.DMONSKI);
        if (!sender.getInventory().add(dmonski)) {
            sender.drop(dmonski, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }

        sender.sendSystemMessage(Component.translatable("message.the_three_legacies.dmonski_summoned"), false);
        sender.playSound(SoundEvents.ALLAY_ITEM_GIVEN, 1.0F, 1.2F);
    }
}
