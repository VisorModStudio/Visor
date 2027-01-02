package org.vmstudio.visor.core.client.settings.itemposes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.McCompoundTag;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.world.item.McItemStack;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;


public record ItemIdentity(@NotNull Identifier item,
                           @NotNull CompoundTag metadata,
                           @NotNull CompoundTag example) {

    private static final Set<String> CUSTOM_MODEL_KEYS = Set.of(
            "CustomModelData", "minecraft:custom_model_data", "minecraft:item_model"
    );
    private static final Pattern ID_KEY = Pattern.compile(".*I[dD]|(.*[_:.])?id");
    private static final Comparator<String> MOST_LIKELY_ID_FIRST = Comparator
            .comparing((String key) -> !ID_KEY.matcher(key).matches())
            .thenComparingInt(String::length)
            .thenComparing(Comparator.naturalOrder());


    public static @NotNull List<ItemIdentity> findAll(@NotNull ItemStack itemStack) {
        Identifier item = BuiltInRegistries.ITEM.getKey(itemStack.getItem());
        CompoundTag metadata = McItemStack.metadata(itemStack, MC.level.registryAccess());

        CompoundTag id = findDirectId(item, metadata);
        if (id != null) {
            return List.of(new ItemIdentity(item, id, id), new ItemIdentity(item, new CompoundTag(), id));
        }
        id = findInnerId(item, metadata);
        if (id != null) {
            return List.of(new ItemIdentity(item, new CompoundTag(), id), new ItemIdentity(item, id, id));
        }
        return List.of(new ItemIdentity(item, new CompoundTag(), new CompoundTag()));
    }


    public boolean isShared() {
        return metadata.isEmpty();
    }

    public boolean hasVariants() {
        return !example.isEmpty();
    }

    public boolean matches(@NotNull ItemStack itemStack) {
        return item.equals(BuiltInRegistries.ITEM.getKey(itemStack.getItem()))
                && (isShared() || McItemStack.hasMetadata(itemStack, metadata, MC.level.registryAccess()));
    }



    public @NotNull String getShortName() {
        CompoundTag holder = metadata;
        while (!holder.isEmpty()) {
            String key = getSortedKeys(holder).get(0);
            String id = McCompoundTag.getStringOrDefault(holder, key, "");
            if (!id.isEmpty()) {
                return id.substring(Math.max(id.lastIndexOf(':'), id.lastIndexOf('/')) + 1);
            }
            holder = McCompoundTag.getCompoundOrEmpty(holder, key);
        }
        return "";
    }


    public @NotNull ItemStack createItemStack() {
        return BuiltInRegistries.ITEM.getOptional(item)
                .map(it -> McItemStack.create(it, example, MC.level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ItemIdentity identity
                && item.equals(identity.item)
                && metadata.equals(identity.metadata);
    }

    @Override
    public int hashCode() {
        return Objects.hash(item, metadata);
    }


    private static @Nullable CompoundTag findDirectId(Identifier item, CompoundTag metadata) {
        for (String key : getSortedKeys(metadata)) {
            if (CUSTOM_MODEL_KEYS.contains(key) || isFromMod(item, key) && isId(metadata, key)) {
                return compoundOf(key, metadata.get(key));
            }
        }
        return null;
    }

    private static @Nullable CompoundTag findInnerId(Identifier item, CompoundTag metadata) {
        for (String key : getSortedKeys(metadata)) {
            if (!isFromMod(item, key)) {
                continue;
            }
            CompoundTag inner = McCompoundTag.getCompoundOrEmpty(metadata, key);
            for (String innerKey : getSortedKeys(inner)) {
                if (isId(inner, innerKey)) {
                    return compoundOf(key, compoundOf(innerKey, inner.get(innerKey)));
                }
            }
        }
        return null;
    }

    private static boolean isFromMod(Identifier item, String key) {
        return !item.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)
                && !key.startsWith(Identifier.DEFAULT_NAMESPACE + ":");
    }

    private static boolean isId(CompoundTag compound, String key) {
        String text = McCompoundTag.getStringOrDefault(compound, key, "");
        return text.contains(":") && McIdentifier.tryCreate(text) != null;
    }

    private static List<String> getSortedKeys(CompoundTag compound) {
        return McCompoundTag.getKeys(compound).stream().sorted(MOST_LIKELY_ID_FIRST).toList();
    }

    private static CompoundTag compoundOf(String key, Tag value) {
        CompoundTag compound = new CompoundTag();
        compound.put(key, value);
        return compound;
    }
}
