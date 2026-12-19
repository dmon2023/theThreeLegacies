package de.dmonski.the_three_legacies.entity;

import de.dmonski.the_three_legacies.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;

public enum Legacy {
    SOUL("soul",50), BLOOD("blood",30), BONE("bone",64), FREE("free",0), UNDECIDED("dream",0);

    public static final Legacy[] HOUSES = {SOUL,BLOOD,BONE};
    public static final EquipmentSlot[] SLOTS = {EquipmentSlot.CHEST, EquipmentSlot.HEAD, EquipmentSlot.FEET, EquipmentSlot.LEGS};
    public final String id;
    public final int required;

    Legacy(String id,int required) {
        this.id=id;
        this.required=required;
    }

    public Component title() { return Component.translatable("path."+id); }

    public Item weapon() {
        return switch (this) {
            case SOUL -> ModItems.SOULDRINKER;
            case BLOOD -> ModItems.BLOODDRINKER;
            case BONE -> ModItems.BONECRUSHER;
            default -> Items.AIR;
        };
    }

    public boolean armed(ServerPlayer p) {
        return required>0 && p.getInventory().contains(s -> s.is(weapon()));
    }

    public Item piece(int index) {
        return switch (this) {
            case SOUL -> switch (index) {
                case 0 -> ModItems.PLATE;
                case 1 -> ModItems.CROWN;
                case 2 -> ModItems.BOOTS;
                default -> ModItems.GREAVES;
            };
            case BLOOD -> ModItems.BLOOD_SET[index];
            case BONE -> ModItems.BONE_SET[index];
            default -> Items.AIR;
        };
    }

    public int worn(ServerPlayer p) {
        int count=0;
        if (required>0) for (int i=0;i<4;i++) {
            var stack=p.getItemBySlot(SLOTS[i]);
            if (stack.is(piece(i)) && Campaign.current(p,stack)) count++;
        }
        return count;
    }

    public boolean full(ServerPlayer p) { return Campaign.path(p)==this && worn(p)==4; }

    public int essence(ServerPlayer p) {
        return required>0 && p.getItemBySlot(EquipmentSlot.CHEST).is(piece(0))
                ? p.getItemBySlot(EquipmentSlot.CHEST).getOrDefault(ModItems.KILLS_COMPONENT,0) : 0;
    }

    public boolean ready(ServerPlayer p) { return full(p) && armed(p) && essence(p)>=1000; }

    public static Legacy of(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (var path:HOUSES) {
            if (stack.is(path.weapon())) return path;
            for (int i=0;i<4;i++) if (stack.is(path.piece(i))) return path;
        }
        return null;
    }
}
