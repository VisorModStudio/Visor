package org.vmstudio.visor.api.compatibility.multiversion.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class McUtils {


    // ------- ITEM USE -------
    public static boolean shouldSwing(InteractionResult result) {
        //? if >=1.21.2 {
        return result instanceof InteractionResult.Success success
                && success.swingSource() == InteractionResult.SwingSource.PREDICTED;
        //?} else {
        /*return result.shouldSwing();
         *///?}
    }

    // ------- BLOCKS -------
    public static boolean isSolidRender(BlockState state, BlockGetter level, BlockPos pos) {
        //? if >=1.21.2 {
        return state.isSolidRender();
        //?} else {
        /*return state.isSolidRender(level, pos);
         *///?}
    }

    public static int maxBuildHeight(LevelHeightAccessor level) {
        //? if >=1.21.2 {
        return level.getMaxY() + 1;
        //?} else {
        /*return level.getMaxBuildHeight();
         *///?}
    }

}
