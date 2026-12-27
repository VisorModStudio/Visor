package org.vmstudio.visor.api.compatibility;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;

import java.util.function.Predicate;

/**
 * How a block is classified in Visor
 */
public enum BlockClassifier {
    FARMABLE_BLOCK(BlockClassifier::isFarmable);

    private static final TagKey<Block> FARMABLE_BLOCKS = TagKey.create(
            Registries.BLOCK, McIdentifier.create("visor:farmable_blocks"));

    private final Predicate<BlockState> rule;

    BlockClassifier(Predicate<BlockState> rule) {
        this.rule = rule;
    }

    public boolean is(BlockState blockState) {
        return rule.test(blockState);
    }

    private static boolean isFarmable(BlockState blockState) {
        Block block = blockState.getBlock();
        return block instanceof CropBlock
                || block instanceof StemBlock
                || block instanceof AttachedStemBlock
                || blockState.is(BlockTags.CROPS)
                || blockState.is(FARMABLE_BLOCKS);
    }
}
