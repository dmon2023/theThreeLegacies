package de.dmonski.the_three_legacies.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class WeaponDamage {
    public static int bonus(int kills) {
        if (kills < 100) return Math.max(0,kills) / 5;
        if (kills < 300) return 20 + (kills - 100) / 20;
        if (kills < 800) return 30 + (kills - 300) / 50;
        return 40 + Math.min(10,(kills - 800) / 100);
    }

    static int step(int kills) {
        return kills < 100 ? 5 : kills < 300 ? 20 : kills < 800 ? 50 : 100;
    }

    static void update(ItemStack stack, Identifier modifierId, int extraDamage) {
        ItemAttributeModifiers currentModifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        // Also refresh modifiers saved by earlier versions without rewriting unchanged stacks.
        double previous=0;
        for (var entry : currentModifiers.modifiers()) {
            if (entry.modifier().id().equals(modifierId)) previous=entry.modifier().amount();
        }
        if (previous==extraDamage) return;
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();

        // Keep base weapon modifiers and replace only our scaling damage modifier.
        for (ItemAttributeModifiers.Entry entry : currentModifiers.modifiers()) {
            if (!entry.modifier().id().equals(modifierId)) {
                builder.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }

        if (extraDamage > 0) {
            builder.add(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(modifierId, extraDamage, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
        }

        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
    }
}
