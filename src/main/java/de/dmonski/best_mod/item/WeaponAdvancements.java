package de.dmonski.best_mod.item;

import de.dmonski.best_mod.Best_mod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

final class WeaponAdvancements {
    static final Identifier SOUL = Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "master_souldrinker");
    static final Identifier BLOOD = Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "master_blooddrinker");

    static void award(ServerPlayer player, Identifier id) {
        var advancement = player.level().getServer().getAdvancements().get(id);
        if (advancement == null) return;

        var progress = player.getAdvancements();
        if (!progress.getOrStartProgress(advancement).isDone()) {
            progress.award(advancement, "mastery");
        }
    }
}
