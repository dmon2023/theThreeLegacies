package de.dmonski.the_three_legacies.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

final class WeaponDamage {
    static void update(ItemStack stack, Identifier modifierId, int extraDamage) {
        ItemAttributeModifiers currentModifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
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
