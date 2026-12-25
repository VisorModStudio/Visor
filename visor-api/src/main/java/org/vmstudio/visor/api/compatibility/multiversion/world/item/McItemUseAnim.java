package org.vmstudio.visor.api.compatibility.multiversion.world.item;

import net.minecraft.world.item.ItemUseAnimation;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Replica;

/**
 * Cross-version replica of [ItemUseAnimation / UseAnim]
 */
@Replica
public enum McItemUseAnim {
    NONE,
    EAT,
    DRINK,
    BLOCK,
    BOW,
    /**
     * The trident's, named {@code SPEAR} before 1.21.11.
     */
    TRIDENT,
    CROSSBOW,
    SPYGLASS,
    TOOT_HORN,
    BRUSH,
    /**
     * From 1.21.4.
     */
    BUNDLE,
    /**
     * The spears', from 1.21.11.
     */
    SPEAR,
    /**
     * Anything else
     */
    CUSTOM;

    public static McItemUseAnim fromVanilla(ItemUseAnimation animation) {
        return switch (animation) {
            case NONE -> NONE;
            case EAT -> EAT;
            case DRINK -> DRINK;
            case BLOCK -> BLOCK;
            case BOW -> BOW;
            //? if >=1.21.11 {
            case TRIDENT -> TRIDENT;
            case SPEAR -> SPEAR;
            //?} else {
            /*case SPEAR -> TRIDENT;
             *///?}
            case CROSSBOW -> CROSSBOW;
            case SPYGLASS -> SPYGLASS;
            case TOOT_HORN -> TOOT_HORN;
            case BRUSH -> BRUSH;
            //? if >=1.21.4 {
            case BUNDLE -> BUNDLE;
            //?}
            default -> CUSTOM;
        };
    }

    @Nullable
    public ItemUseAnimation toVanilla() {
        return switch (this) {
            case NONE -> ItemUseAnimation.NONE;
            case EAT -> ItemUseAnimation.EAT;
            case DRINK -> ItemUseAnimation.DRINK;
            case BLOCK -> ItemUseAnimation.BLOCK;
            case BOW -> ItemUseAnimation.BOW;
            //? if >=1.21.11 {
            case TRIDENT -> ItemUseAnimation.TRIDENT;
            case SPEAR -> ItemUseAnimation.SPEAR;
            //?} else {
            /*case TRIDENT -> UseAnim.SPEAR;
            case SPEAR -> null;
            *///?}
            case CROSSBOW -> ItemUseAnimation.CROSSBOW;
            case SPYGLASS -> ItemUseAnimation.SPYGLASS;
            case TOOT_HORN -> ItemUseAnimation.TOOT_HORN;
            case BRUSH -> ItemUseAnimation.BRUSH;
            //? if >=1.21.4 {
            case BUNDLE -> ItemUseAnimation.BUNDLE;
            //?} else {
            /*case BUNDLE -> null;
             *///?}
            case CUSTOM -> null;
        };
    }
}
