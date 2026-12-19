package de.dmonski.the_three_legacies.item;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Unit;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public final class Bonecrusher extends MaceItem {
    private static final Identifier DAMAGE = Identifier.fromNamespaceAndPath("the_three_legacies", "bonecrusher_damage");

    Bonecrusher(Properties properties) {
        super(properties.durability(500).fireResistant().attributes(createAttributes())
                .component(DataComponents.TOOL, createToolProperties())
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
    }

    public static int kills(ItemStack s) { return s.getOrDefault(ModItems.KILLS_COMPONENT, 0); }
    private static int rank(ItemStack s) { return s.getOrDefault(ModItems.ASCENSIONS_COMPONENT, 0); }
    public static int power(ItemStack s) { return rank(s) * 100 + kills(s); }

    public static void addKill(ItemStack s) {
        s.set(ModItems.KILLS_COMPONENT, kills(s) + 1);
        WeaponDamage.update(s, DAMAGE, WeaponDamage.bonus(power(s)));
    }

    public static void ascend(ItemStack s) {
        s.set(ModItems.ASCENSIONS_COMPONENT, rank(s) + 1);
        s.set(ModItems.KILLS_COMPONENT, kills(s) - 100);
        WeaponDamage.update(s, DAMAGE, WeaponDamage.bonus(power(s)));
    }

    @Override
    public Component getName(ItemStack s) {
        return rank(s) > 0 ? Component.translatable("the_three_legacies.worldbreaker") : super.getName(s);
    }

    @Override
    public void inventoryTick(ItemStack s, ServerLevel level, Entity owner, EquipmentSlot slot) {
        if (!de.dmonski.the_three_legacies.entity.Campaign.allowed(owner,s)) return;
        int n = power(s);
        if (slot==EquipmentSlot.MAINHAND) WeaponDamage.update(s,DAMAGE,WeaponDamage.bonus(n));
        if (n < 5) return;
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var density = registry.getOrThrow(Enchantments.DENSITY);
        var wind = registry.getOrThrow(Enchantments.WIND_BURST);
        var breach = registry.getOrThrow(Enchantments.BREACH);
        if (s.getEnchantments().getLevel(density) < 10) s.enchant(density, 10);
        if (n >= 30 && s.getEnchantments().getLevel(wind) < 5) s.enchant(wind, 5);
        if (n >= 75 && s.getEnchantments().getLevel(breach) < 10) s.enchant(breach, 10);
    }

    @Override
    public void hurtEnemy(ItemStack s, LivingEntity target, LivingEntity attacker) {
        boolean smash = canSmashAttack(attacker);
        super.hurtEnemy(s, target, attacker);
        if (!(attacker.level() instanceof ServerLevel level) || !(attacker instanceof Player player)) return;
        if (power(s) >= 10) target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
        if (smash && power(s) >= 20) quake(level, player, target, 5, 6);
    }

    private static void quake(ServerLevel level, Player player, LivingEntity center, int radius, int damage) {
        level.playSound(null, center.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2, .65f);
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI / 24;
            level.sendParticles(ParticleTypes.CLOUD, center.getX() + radius * Math.cos(a), center.getY() + .2,
                    center.getZ() + radius * Math.sin(a), 2, .15, .12, .15, .04);
        }
        for (var mob : level.getEntitiesOfClass(Mob.class, center.getBoundingBox().inflate(radius))) {
            if (mob == center || player.isAlliedTo(mob) || mob.distanceToSqr(center) > radius * radius) continue;
            mob.hurtServer(level, player.damageSources().playerAttack(player), damage);
            mob.push(0, .65, 0);
        }
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (power(stack) < 50) return InteractionResult.PASS;
        if (world instanceof ServerLevel level) {
            quake(level, player, player, 8, 12 + Math.min(rank(stack), 6) * 2);
            player.getCooldowns().addCooldown(stack, 80);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("the_three_legacies.bones", kills(s), rank(s)));
        tooltip.accept(Component.translatable("item.the_three_legacies.souldrinker.damage_bonus",WeaponDamage.bonus(power(s))));
        if (kills(s) >= 100) tooltip.accept(Component.translatable("the_three_legacies.ascend"));
    }
}
