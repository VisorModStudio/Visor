package org.vmstudio.visor.api.compatibility.multiversion.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.21.11 {
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
//?}
//? if <1.20.5 {
/*import net.minecraft.server.network.ServerGamePacketListenerImpl;
*///?}

/**
 * Cross-version facade over [Player]
 */
@Facade
public final class McPlayer {
    private McPlayer(){
    }

    public static ServerLevel serverLevel(ServerPlayer player) {
        //? if >=1.21.6 {
        return player.level();
        //?} else {
        /*return player.serverLevel();
         *///?}
    }

    public static boolean hasPermissions(Player player, int level) {
        //? if >=1.21.11 {
        return player.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
        //?} else {
        /*return player.hasPermissions(level);
         *///?}
    }

    public static boolean isOnCooldown(Player player, ItemStack stack) {
        //? if >=1.21.2 {
        return player.getCooldowns().isOnCooldown(stack);
        //?} else {
        /*return player.getCooldowns().isOnCooldown(stack.getItem());
         *///?}
    }



    public static boolean canInteractWithEntity(Player player,
                                                AABB boundingBox){
        //? if >=1.21.11 {
        return player.isWithinEntityInteractionRange(boundingBox, 1.0);
        //?} elif >=1.20.5 {
        /*return player.canInteractWithEntity(boundingBox, 1.0);
         *///?} else {
        /*return boundingBox.distanceToSqr(player.getEyePosition())
                < ServerGamePacketListenerImpl.MAX_INTERACTION_DISTANCE;
        *///?}
    }

    public static boolean canInteractWithBlock(Player player,
                                               BlockPos blockPos){
        //? if >=1.21.11 {
        return player.isWithinBlockInteractionRange(blockPos, 1.0);
        //?} elif >=1.20.5 {
        /*return player.canInteractWithBlock(blockPos, 1.0);
         *///?} else {
        /*return blockPos.distToCenterSqr(player.getEyePosition())
                < ServerGamePacketListenerImpl.MAX_INTERACTION_DISTANCE;
        *///?}
    }
}
