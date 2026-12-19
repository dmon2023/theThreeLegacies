package de.dmonski.the_three_legacies.item;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.util.Unit;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.*;

final class Regalia extends Item {
    private final ArmorType type;
    private final String set;

    Regalia(Properties props, ArmorType type, String set) {
        super(props.humanoidArmor(ArmorMaterials.NETHERITE,type).fireResistant()
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                .component(DataComponents.EQUIPPABLE,Equippable.builder(type.getSlot())
                        .setEquipSound(ArmorMaterials.NETHERITE.equipSound())
                        .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID,Identifier.fromNamespaceAndPath("the_three_legacies",set))).build()));
        this.type=type;
        this.set=set;
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d,
                                          Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("path.set."+set));
        if (type==ArmorType.CHESTPLATE) lines.accept(Component.translatable("path.essence",
                s.getOrDefault(ModItems.KILLS_COMPONENT,0)));
    }
}
