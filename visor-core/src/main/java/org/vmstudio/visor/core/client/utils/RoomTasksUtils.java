package org.vmstudio.visor.core.client.utils;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.AABB;
import org.vmstudio.visor.core.client.ClientContext;

import java.util.function.Predicate;

public final class RoomTasksUtils {
    public static final float CHEST_DROP = 0.3f;
    private static final double VANILLA_STEP_HEIGHT = 0.6D;
    private static final double ABOVE_EYE = 0.1D;

    private RoomTasksUtils() {
    }

    public static boolean isBodyFree(LocalPlayer player) {
        return player.isAlive()
                && !player.isPassenger()
                && !player.isSleeping()
                && !player.isSpectator()
                && !player.getAbilities().flying
                && !player.isFallFlying()
                && !player.isAutoSpinAttack();
    }

    public static boolean canSneakOrCrawl(LocalPlayer player) {
        return isBodyFree(player)
                && !isSubmerged(player)
                && !ClientContext.localPlayer.isClimbing();
    }

    public static boolean isSubmerged(LocalPlayer player) {
        if (!player.isInWater() && !player.isInLava()) {
            return false;
        }
        BlockPos body = player.blockPosition();
        return hasSwimFluid(player, body) && hasSwimFluid(player, body.above());
    }

    public static boolean hasGround(AABB body, Predicate<AABB> isFree) {
        return !isFree.test(body.move(0.0D, -VANILLA_STEP_HEIGHT, 0.0D));
    }

    public static boolean hasHeadroom(AABB body, double eyeAboveFeet, Predicate<AABB> isFree) {
        return isFree.test(body.setMaxY(body.minY + eyeAboveFeet + ABOVE_EYE));
    }

    private static boolean hasSwimFluid(LocalPlayer player, BlockPos pos) {
        var fluid = player.level().getFluidState(pos);
        return fluid.is(FluidTags.WATER) || fluid.is(FluidTags.LAVA);
    }
}
