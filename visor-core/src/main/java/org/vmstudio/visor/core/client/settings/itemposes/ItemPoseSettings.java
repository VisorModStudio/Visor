package org.vmstudio.visor.core.client.settings.itemposes;

import me.phoenixra.atumconfig.api.ConfigManager;
import me.phoenixra.atumconfig.api.config.Config;
import me.phoenixra.atumconfig.api.config.ConfigFile;
import me.phoenixra.atumconfig.api.config.ConfigType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.vmstudio.visor.api.common.VRException;
import org.vmstudio.visor.api.common.utils.LoggerUtils;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorClientImpl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ItemPoseSettings {
    private static final String ITEMS = "items";

    private final Map<Identifier, ItemPoseOffset> itemPoses = new LinkedHashMap<>();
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

    public @NotNull ItemPoseOffset get(@NotNull Item item) {
        return itemPoses.getOrDefault(BuiltInRegistries.ITEM.getKey(item), ItemPoseOffset.NONE);
    }

    public void set(@NotNull Item item, @NotNull ItemPoseOffset offset) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        if (offset.equals(ItemPoseOffset.NONE)) {
            itemPoses.remove(id);
        } else {
            itemPoses.put(id, offset);
        }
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
            ItemPoseOffset offset = fromConfig(section);
            if (item == null || offset == null) {
                VisorClientImpl.LOGGER.warn("Skipped the broken pose of item '{}'", id);
                continue;
            }
            itemPoses.put(item, offset);
        }
    }

    public @NotNull Config toConfig() {
        ConfigManager configManager = ClientContext.visor.getConfigManager();
        List<Config> sections = new ArrayList<>();
        itemPoses.forEach((item, offset) -> {
            Config section = configManager.createConfig(ConfigType.YAML, null);
            section.set("item", item.toString());

            section.set("position.x", offset.position().x());
            section.set("position.y", offset.position().y());
            section.set("position.z", offset.position().z());

            section.set("rotation.x", offset.rotation().x());
            section.set("rotation.y", offset.rotation().y());
            section.set("rotation.z", offset.rotation().z());
            section.set("rotation.w", offset.rotation().w());

            section.set("scale", offset.scale());
            sections.add(section);
        });

        Config result = configManager.createConfig(ConfigType.YAML, null);
        result.set(ITEMS, sections);
        return result;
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
