package org.vmstudio.visor.core.client.settings.itemposes;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.phoenixra.atumconfig.api.ConfigManager;
import me.phoenixra.atumconfig.api.config.Config;
import me.phoenixra.atumconfig.api.config.ConfigFile;
import me.phoenixra.atumconfig.api.config.ConfigType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.vmstudio.visor.api.common.VRException;
import org.vmstudio.visor.api.common.utils.LoggerUtils;
import org.vmstudio.visor.api.compatibility.multiversion.McCompoundTag;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorClientImpl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ItemPoseSettings {
    private static final String ITEMS = "items";

    private final Table<Identifier, ItemIdentity, ItemPoseOffset> itemPoses = HashBasedTable.create();
    private final ConfigFile config;

    public ItemPoseSettings() {
        try {
            config = ClientContext.visor.getConfigManager().createConfigFile(
                    ConfigType.YAML,
                    "item_poses",
                    Path.of("item_poses.yml"),
                    false
            );
        } catch (IOException e) {
            throw new VRException(e);
        }
        loadFrom(config);
    }

    public @NotNull ItemPoseOffset get(@NotNull ItemStack itemStack) {
        ItemIdentity identity = findSaved(itemStack);
        return identity == null ? ItemPoseOffset.NONE : get(identity);
    }

    public @NotNull ItemPoseOffset get(@NotNull ItemIdentity identity) {
        ItemPoseOffset offset = itemPoses.get(identity.item(), identity);
        return offset == null ? ItemPoseOffset.NONE : offset;
    }


    public @Nullable ItemIdentity findSaved(@NotNull ItemStack itemStack) {
        ItemIdentity found = null;
        for (ItemIdentity identity : itemPoses.row(BuiltInRegistries.ITEM.getKey(itemStack.getItem())).keySet()) {
            if ((found == null || identity.metadata().size() > found.metadata().size())
                    && identity.matches(itemStack)) {
                found = identity;
            }
        }
        return found;
    }

    public void set(@NotNull ItemIdentity identity, @NotNull ItemPoseOffset offset) {
        itemPoses.remove(identity.item(), identity);
        if (!offset.equals(ItemPoseOffset.NONE)) {
            itemPoses.put(identity.item(), identity, offset);
        }
    }

    public @NotNull List<ItemIdentity> getModifiedItems() {
        return List.copyOf(itemPoses.columnKeySet());
    }

    public int modifiedItemsCount() {
        return itemPoses.size();
    }

    public void clear() {
        itemPoses.clear();
    }

    public void save() {
        config.applyData(toConfig());
        try {
            config.save();
        } catch (IOException e) {
            VisorClientImpl.LOGGER.error("Failed to save item poses");
            LoggerUtils.printError(e);
        }
    }

    public void loadFrom(@NotNull Config from) {
        itemPoses.clear();
        for (Config section : from.getSubsectionList(ITEMS)) {
            String id = section.getStringOrNull("item");
            Identifier item = id == null ? null : McIdentifier.tryCreate(id);
            CompoundTag metadata = getMetadata(section, "metadata");
            CompoundTag example = getMetadata(section, "example");
            ItemPoseOffset offset = fromConfig(section);
            if (item == null || metadata == null || offset == null) {
                VisorClientImpl.LOGGER.warn("Skipped the broken pose of item '{}'", id);
                continue;
            }
            if (example == null || !metadata.isEmpty()) {
                example = metadata;
            }
            itemPoses.put(item, new ItemIdentity(item, metadata, example), offset);
        }
    }

    public @NotNull Config toConfig() {
        ConfigManager configManager = ClientContext.visor.getConfigManager();
        List<Config> sections = new ArrayList<>();
        for (var itemPose : itemPoses.cellSet()) {
            ItemIdentity identity = itemPose.getColumnKey();
            ItemPoseOffset offset = itemPose.getValue();
            Config section = configManager.createConfig(ConfigType.YAML, null);
            section.set("item", identity.item().toString());
            if (!identity.isShared()) {
                section.set("metadata", identity.metadata().toString());
            } else if (identity.hasVariants()) {
                section.set("example", identity.example().toString());
            }

            section.set("position.x", offset.position().x());
            section.set("position.y", offset.position().y());
            section.set("position.z", offset.position().z());

            section.set("rotation.x", offset.rotation().x());
            section.set("rotation.y", offset.rotation().y());
            section.set("rotation.z", offset.rotation().z());
            section.set("rotation.w", offset.rotation().w());

            section.set("scale", offset.scale());
            sections.add(section);
        }

        Config result = configManager.createConfig(ConfigType.YAML, null);
        result.set(ITEMS, sections);
        return result;
    }

    private static @Nullable CompoundTag getMetadata(Config section, String key) {
        return section.hasPath(key) ? McCompoundTag.tryParse(section.getString(key)) : new CompoundTag();
    }

    private static @Nullable ItemPoseOffset fromConfig(Config section) {
        Vector3f position = new Vector3f(
                section.getFloat("position.x"),
                section.getFloat("position.y"),
                section.getFloat("position.z")
        );
        Quaternionf rotation = new Quaternionf(
                section.getFloat("rotation.x"),
                section.getFloat("rotation.y"),
                section.getFloat("rotation.z"),
                section.getFloatOrDefault("rotation.w", 1.0f)
        ).normalize();
        float scale = section.getFloatOrDefault("scale", 1.0f);

        if (!position.isFinite() || !rotation.isFinite() || !Float.isFinite(scale)) {
            return null;
        }
        return new ItemPoseOffset(
                position,
                rotation,
                Mth.clamp(scale, ItemPoseOffset.MIN_SCALE, ItemPoseOffset.MAX_SCALE)
        );
    }
}
