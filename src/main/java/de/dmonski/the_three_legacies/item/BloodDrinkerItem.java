package de.dmonski.the_three_legacies.item;

import java.util.function.Consumer;
import de.dmonski.the_three_legacies.entity.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class BloodDrinkerItem extends Item {
    private static final Identifier DAMAGE = Identifier.fromNamespaceAndPath("the_three_legacies", "blooddrinker_damage");
    private static final int MAX_DRAIN_RITES = 4;
    private static final int SHARPNESS = 5;
    private static final int DRAIN = 10;
    private static final int CRIPPLE = 20;
    private static final int LUNGE = 30;
    private static final int CRIT = 40;
    private static final int FURY = 50;
    private static final int BREAK = 75;
    private static final int CONSECRATION = 100;

    public BloodDrinkerItem(Properties properties) {
        // Match the Netherite spear's charge timings, movement thresholds and reach.
        super(properties.fireResistant()
                .spear(ToolMaterial.NETHERITE, 1.15f, 1.2f, 0.4f, 2.5f, 9f, 5.5f, 5.1f, 8.75f, 4.6f)
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
    }

    private static int kills(ItemStack stack) {
        return stack.getOrDefault(ModItems.KILLS_COMPONENT, 0);
    }

    private static int rites(ItemStack stack) {
        return stack.getOrDefault(ModItems.ASCENSIONS_COMPONENT, 0);
    }

    private static int power(ItemStack stack) {
        return kills(stack) + CONSECRATION * rites(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, EquipmentSlot slot) {
        if (!de.dmonski.the_three_legacies.entity.Campaign.allowed(entity,stack)) return;
        super.inventoryTick(stack, world, entity, slot);
        if (!(entity instanceof ServerPlayer player)) return;
        ensureEnchantments(stack, player);
        if (slot == EquipmentSlot.MAINHAND) WeaponDamage.update(stack,DAMAGE,WeaponDamage.bonus(power(stack)));
        if (slot == EquipmentSlot.MAINHAND && power(stack) >= FURY) {
            player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 10, 1, true, false));
        }
        if (rites(stack) >= MAX_DRAIN_RITES) {
            WeaponAdvancements.award(player, WeaponAdvancements.BLOOD);
        }
    }

    public static boolean breaksShield(ItemStack stack) {
        return stack.is(ModItems.BLOODDRINKER) && power(stack) >= BREAK;
    }

    public static boolean alwaysCrit(ItemStack stack) {
        return stack.is(ModItems.BLOODDRINKER) && power(stack) >= CRIT;
    }

    private static void ensureEnchantments(ItemStack stack, ServerPlayer player) {
        if (power(stack) < SHARPNESS) return;
        var enchantments = player.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var sharpness = enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        if (stack.getEnchantments().getLevel(sharpness) < 10) stack.enchant(sharpness, 10);
        if (power(stack) >= LUNGE) {
            var lunge = enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.LUNGE);
            if (stack.getEnchantments().getLevel(lunge) < 5) stack.enchant(lunge, 5);
        }
    }

    public static boolean ready(ItemStack stack) {
        return kills(stack) >= CONSECRATION;
    }

    public static void consecrate(ItemStack stack) {
        stack.set(ModItems.ASCENSIONS_COMPONENT, rites(stack) + 1);
        stack.set(ModItems.KILLS_COMPONENT, kills(stack) - CONSECRATION);
        WeaponDamage.update(stack, DAMAGE, WeaponDamage.bonus(power(stack)));
    }

    public static void onKill(ItemStack stack, ServerPlayer player) {
        stack.set(ModItems.KILLS_COMPONENT, kills(stack) + 1);
        WeaponDamage.update(stack, DAMAGE, WeaponDamage.bonus(power(stack)));
        ensureEnchantments(stack, player);
        player.playSound(SoundEvents.WARDEN_HEARTBEAT, 0.7f, 1.2f);
    }

    public static void onHit(ItemStack stack, ServerPlayer player, LivingEntity target, float damage) {
        boolean spear=stack.is(ModItems.BLOODDRINKER);
        boolean set=Legacy.BLOOD.full(player);
        float healing=spear && power(stack)>=DRAIN ? 2 + Math.min(rites(stack),MAX_DRAIN_RITES) : 0;
        if (set) healing+=Math.min(damage*.25f,Legacy.BLOOD.ready(player) ? 6 : 3);
        if (healing<=0) return;
        float drain=Math.min(damage,healing);
        if (target instanceof ServerPlayer) drain=Math.min(2,drain);
        if (set && Powers.sunlit(player)) drain*=.5f;
        float overflow=drain-(player.getMaxHealth()-player.getHealth());
        player.heal(drain);
        if (overflow>0 && set && Legacy.BLOOD.essence(player)>=25) {
            float cap=Math.min(10,player.getMaxAbsorption());
            if (player.getAbsorptionAmount()<cap)
                player.setAbsorptionAmount(Math.min(cap,player.getAbsorptionAmount()+overflow));
        }
        player.level().sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.6),
                target.getZ(), 6, 0.2, 0.2, 0.2, 0.08);
        if (spear && power(stack) >= CRIPPLE && target.isAlive()) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        String key = "item.the_three_legacies.blooddrinker.";
        tooltip.accept(Component.translatable(key + "oath").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        tooltip.accept(Component.translatable(key + "stats", kills(stack), WeaponDamage.bonus(power(stack)), rites(stack))
                .withStyle(ChatFormatting.RED));
        for (int threshold : new int[]{SHARPNESS, DRAIN, CRIPPLE, LUNGE, CRIT, FURY, BREAK}) {
            tooltip.accept(Component.translatable(key + threshold, 2 + Math.min(rites(stack), MAX_DRAIN_RITES))
                    .withStyle(power(stack) >= threshold ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable(key + "rite")
                .withStyle(ready(stack) ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }
}
