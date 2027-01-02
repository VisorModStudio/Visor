package org.vmstudio.visor.api.compatibility.multiversion.world.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.McCompoundTag;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
//?}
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


    public static CompoundTag metadata(ItemStack self, RegistryAccess registries){
        //? if >=1.20.5 {
        CompoundTag metadata = (CompoundTag) DataComponentPatch.CODEC
                .encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), self.getComponentsPatch())
                .resultOrPartial()
                .orElseGet(CompoundTag::new);
        CompoundTag customData = McCompoundTag.getCompoundOrEmpty(metadata, "minecraft:custom_data");
        metadata.remove("minecraft:custom_data");
        return metadata.merge(customData);
        //?} else {
        /*CompoundTag tag = self.getTag();
        return tag == null ? new CompoundTag() : tag.copy();
        *///?}
    }


    public static ItemStack create(Item item, CompoundTag metadata, RegistryAccess registries){
        ItemStack itemStack = new ItemStack(item);
        //? if >=1.20.5 {
        CompoundTag components = new CompoundTag();
        CompoundTag customData = new CompoundTag();
        for (String key : McCompoundTag.getKeys(metadata)) {
            (isComponent(key) ? components : customData).put(key, metadata.get(key));
        }
        if (!customData.isEmpty()) {
            components.put("minecraft:custom_data", customData);
        }
        DataComponentPatch.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), components)
                .result()
                .ifPresent(itemStack::applyComponents);
        //?} else {
        /*itemStack.setTag(metadata.copy());
        *///?}
        return itemStack;
    }


    public static boolean hasMetadata(ItemStack self, CompoundTag metadata, RegistryAccess registries){
        //? if >=1.20.5 {
        if (self.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).matchedBy(metadata)) {
            return true;
        }
        for (String key : McCompoundTag.getKeys(metadata)) {
            if (!NbtUtils.compareNbt(metadata.get(key), encodeComponent(self, key, registries), true)) {
                return false;
            }
        }
        return true;
        //?} else {
        /*return NbtUtils.compareNbt(metadata, self.getTag(), true);
        *///?}
    }

    //? if >=1.20.5 {
    private static boolean isComponent(String key){
        Identifier id = key.contains(":") ? McIdentifier.tryCreate(key) : null;
        return id != null && BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(id);
    }

    private static @Nullable Tag encodeComponent(ItemStack self, String key, RegistryAccess registries){
        Identifier id = McIdentifier.tryCreate(key);
        DataComponentType<?> type = id == null ? null : BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(id).orElse(null);
        TypedDataComponent<?> component = type == null ? null : self.getComponents().getTyped(type);
        if (component == null) {
            return null;
        }
        return component.encodeValue(registries.createSerializationContext(NbtOps.INSTANCE)).result().orElse(null);
    }
    //?}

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
