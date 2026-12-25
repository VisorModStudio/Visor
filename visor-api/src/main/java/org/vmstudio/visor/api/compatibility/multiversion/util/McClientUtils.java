package org.vmstudio.visor.api.compatibility.multiversion.util;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.player.Player;

import java.net.URI;
//? if >=26.3 {
import com.mojang.blaze3d.Blaze3D;
import com.mojang.logging.LogUtils;
import java.net.URISyntaxException;
//?} else {
/*import net.minecraft.Util;
 *///?}

/**
 * Cross-version utility class for client-side methods that couldn't go anywhere else
 */
public final class McClientUtils {

    private McClientUtils(){
    }

    // ------- LINKS -------
    public static void openUri(URI uri) {
        //? if >=26.3 {
        Blaze3D.openUri(uri);
        //?} else {
        /*Util.getPlatform().openUri(uri);
         *///?}
    }

    public static void openUri(String uri) {
        //? if >=26.3 {
        // what Util.OS.openUri(String) did up to 26.2
        try {
            Blaze3D.openUri(new URI(uri));
        } catch (URISyntaxException | IllegalArgumentException e) {
            LogUtils.getLogger().error("Couldn't open uri '{}'", uri, e);
        }
        //?} else {
        /*Util.getPlatform().openUri(uri);
         *///?}
    }

    // ------- INTERACTION -------

    // 1.20.5 replaced MultiPlayerGameMode.getPickRange() with the interaction range attributes
    public static double blockPickRange(MultiPlayerGameMode gameMode, Player player) {
        //? if >=1.20.5 {
        return player.blockInteractionRange();
        //?} else {
        /*return gameMode.getPickRange();
         *///?}
    }

    // ------- NETWORK -------

    public static ServerboundMovePlayerPacket.Rot rotationPacket(Player player, float yRot, float xRot) {
        //? if >=1.21.2 {
        return new ServerboundMovePlayerPacket.Rot(yRot, xRot, player.onGround(), player.horizontalCollision);
        //?} else {
        /*return new ServerboundMovePlayerPacket.Rot(yRot, xRot, player.onGround());
         *///?}
    }

    // ------- KEY MAPPINGS -------

    public static Component keyMappingCategory(KeyMapping keyMapping) {
        //? if >=1.21.9 {
        return keyMapping.getCategory().label();
        //?} else {
        /*return Component.translatable(keyMapping.getCategory());
         *///?}
    }

    public static boolean isDebugKeyMapping(KeyMapping keyMapping) {
        //? if >=1.21.11 {
        return keyMapping.getCategory() == KeyMapping.Category.DEBUG;
        //?} else {
        /*return false;
         *///?}
    }
}
