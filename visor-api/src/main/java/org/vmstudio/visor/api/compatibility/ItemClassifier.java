package org.vmstudio.visor.api.compatibility;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.TorchBlock;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * How an item is classified in Visor
 */
public enum ItemClassifier {
    //Default Tags are mostly stated here to keep them work properly on server without Visor

    TOOL(ItemClassifier::isTool, "visor:tools",
            "minecraft:pickaxes", "minecraft:axes", "minecraft:shovels", "minecraft:hoes"),
    FARMING_TOOL(ItemClassifier::isHoe, "visor:farming_tools",
            "minecraft:hoes"),
    FISHING_ROD((item) -> item instanceof FishingRodItem, "visor:fishing_rods",
            "c:tools/fishing_rod", "c:tools/fishing_rods", "forge:tools/fishing_rods"),
    FOOD_STICK((item) -> item instanceof FoodOnAStickItem, "visor:food_sticks"),
    STICK(ItemClassifier::isStick, "visor:sticks"),
    TORCH(ItemClassifier::isTorch, "visor:torches"),
    SHIELD((item) -> item instanceof ShieldItem, "visor:shields",
            "c:tools/shield", "c:tools/shields", "c:shields", "forge:tools/shields"),
    // 1.21.11 renamed enchantable/sword to enchantable/sweeping
    SWORD(ItemClassifier::isSword, "visor:swords",
            "minecraft:swords", "minecraft:enchantable/sword", "minecraft:enchantable/sweeping"),
    MACE(ItemClassifier::isMace, "visor:maces",
            "c:tools/mace", "minecraft:enchantable/mace"),
    TRIDENT((item) -> item instanceof TridentItem, "visor:tridents",
            "c:tools/trident", "forge:tools/tridents", "minecraft:enchantable/trident"),
    SPEAR((item) -> false, "visor:spears",
            "minecraft:spears"),
    BOW((item) -> item instanceof BowItem, "visor:bows",
            "c:tools/bow", "c:tools/bows", "forge:tools/bows"),
    CROSSBOW((item) -> item instanceof CrossbowItem, "visor:crossbows",
            "c:tools/crossbow", "c:tools/crossbows", "forge:tools/crossbows"),
    THROWABLE(ItemClassifier::isThrowable, "visor:throwables");

    private final Predicate<Item> vanillaRule;
    private final List<TagKey<Item>> tags;

    ItemClassifier(Predicate<Item> vanillaRule, String... tags) {
        this.vanillaRule = vanillaRule;
        this.tags = Stream.of(tags)
                .map((tag) -> TagKey.create(Registries.ITEM, McIdentifier.create(tag)))
                .toList();
    }

    public boolean is(ItemStack itemStack) {
        if (vanillaRule.test(itemStack.getItem())) {
            return true;
        }
        for (TagKey<Item> tag : tags) {
            if (itemStack.is(tag)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTool(Item item) {
        //? if >=1.21.5 && <26.3 {
        /*if (item instanceof AxeItem || item instanceof HoeItem || item instanceof ShovelItem) {
            return true;
        }
        *///?} elif <1.21.5 {
        /*if (item instanceof DiggerItem) {
            return true;
        }
        *///?}
        return item instanceof FlintAndSteelItem || item instanceof BrushItem;
    }

    private static boolean isHoe(Item item) {
        //? if >=26.3 {
        return false;
        //?} else {
        /*return item instanceof HoeItem;
        *///?}
    }

    private static boolean isStick(Item item) {
        // a flat item before 1.21.2
        //? if >=1.21.2 {
        if (item == Items.BREEZE_ROD) {
            return true;
        }
        //?}
        return item == Items.STICK
                || item == Items.BONE
                || item == Items.BAMBOO
                || item == Items.BLAZE_ROD
                || item instanceof DebugStickItem;
    }

    private static boolean isTorch(Item item) {
        return item instanceof BlockItem blockItem
                && (blockItem.getBlock() instanceof TorchBlock
                || blockItem.getBlock() instanceof RedstoneTorchBlock);
    }

    private static boolean isSword(Item item) {
        //? if >=1.21.5 {
        return false;
        //?} else {
        /*return item instanceof SwordItem;
        *///?}
    }

    private static boolean isMace(Item item) {
        //? if >=1.20.5 {
        return item instanceof MaceItem;
        //?} else {
        /*return false;
        *///?}
    }

    private static boolean isThrowable(Item item) {
        //? if >=1.20.5 {
        if (item instanceof WindChargeItem) {
            return true;
        }
        //?}
        return item instanceof SnowballItem
                || item instanceof EggItem
                || item instanceof SplashPotionItem
                || item instanceof LingeringPotionItem
                || item instanceof FireChargeItem;
    }
}
