package org.vmstudio.visor.api.compatibility.multiversion.world.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.component.CustomModelData;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
//? if <1.21.2 {
/*import net.minecraft.world.item.Equipable;
*///?}
//? if >=26.1 {
import net.minecraft.world.item.ItemStackTemplate;
//?}

/**
 * Cross-version facade over the [ItemStack]
 */
@Facade
public final class McItemStack {
    private McItemStack(){
    }

    public static int useDuration(ItemStack self, LivingEntity user) {
        //? if >=1.21 {
        return self.getUseDuration(user);
        //?} else {
        /*return self.getUseDuration();
         *///?}
    }


    public static boolean hasCustomHoverName(ItemStack self){
        //? if >=1.20.5 {
        return self.has(DataComponents.CUSTOM_NAME);
        //?} else {
        /*return self.hasCustomHoverName();
         *///?}
    }

    public static boolean isEquippable(ItemStack self){
        //? if >=1.21.2 {
        return self.has(DataComponents.EQUIPPABLE);
        //?} else {
        /*return Equipable.get(self) != null;
         *///?}
    }


    public static ItemParticleOption itemParticle(ItemStack self){
        //? if >=26.1 {
        return new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(self));
        //?} else {
        /*return new ItemParticleOption(ParticleTypes.ITEM, self);
         *///?}
    }

    public static int customModelData(ItemStack self){
        //? if >=1.21.4 {
        CustomModelData data = self.get(DataComponents.CUSTOM_MODEL_DATA);
        Float value = data == null ? null : data.getFloat(0);
        return value == null ? 0 : value.intValue();
        //?} elif >=1.20.5 {
        /*CustomModelData data = self.get(DataComponents.CUSTOM_MODEL_DATA);
        return data == null ? 0 : data.value();
        *///?} else {
        /*CompoundTag tag = self.getTag();
        return tag == null ? 0 : tag.getInt("CustomModelData");
        *///?}
    }

    public static ChatFormatting rarityColor(Rarity rarity){
        //? if >=1.20.5 {
        return rarity.color();
        //?} else {
        /*return rarity.color;
         *///?}
    }


    public static void addItemAttributeModifiers(ItemStack self,
                                                 LivingEntity entity,
                                                 EquipmentSlot slot){
        //? if >=1.20.5 {
        self.forEachModifier(slot, (attribute, modifier) -> {
            AttributeInstance instance = entity.getAttributes().getInstance(attribute);
            if (instance != null) {
                instance.removeModifier(modifier);
                instance.addTransientModifier(modifier);
            }
        });
        //?} else {
        /*entity.getAttributes().addTransientAttributeModifiers(
                self.getAttributeModifiers(slot));
        *///?}
    }

    public static void removeItemAttributeModifiers(ItemStack self,
                                                    LivingEntity entity,
                                                    EquipmentSlot slot){
        //? if >=1.20.5 {
        self.forEachModifier(slot, (attribute, modifier) -> {
            AttributeInstance instance = entity.getAttributes().getInstance(attribute);
            if (instance != null) {
                instance.removeModifier(modifier);
            }
        });
        //?} else {
        /*entity.getAttributes().removeAttributeModifiers(
                self.getAttributeModifiers(slot));
        *///?}
    }
}
