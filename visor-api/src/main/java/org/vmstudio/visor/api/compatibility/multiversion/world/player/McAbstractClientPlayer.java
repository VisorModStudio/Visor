package org.vmstudio.visor.api.compatibility.multiversion.world.player;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
//? if >=1.21.9 {
import net.minecraft.world.entity.player.PlayerModelType;
//?}
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [AbstractClientPlayer]
 */
@Facade
public final class McAbstractClientPlayer {
    private McAbstractClientPlayer() {
    }

    public static Identifier getSkinTexture(AbstractClientPlayer self) {
        //? if >=1.21.9 {
        return self.getSkin().body().texturePath();
        //?} elif >=1.20.2 {
        /*return self.getSkin().texture();
        *///?} else {
        /*return self.getSkinTextureLocation();
        *///?}
    }

    public static String getModelName(AbstractClientPlayer self) {
        //? if >=1.21.9 {
        // PlayerModelType.getSerializedName() is "wide", the model registry key stayed "default"
        return self.getSkin().model() == PlayerModelType.SLIM ? "slim" : "default";
        //?} elif >=1.20.2 {
        /*return self.getSkin().model().id();
        *///?} else {
        /*return self.getModelName();
        *///?}
    }
}
