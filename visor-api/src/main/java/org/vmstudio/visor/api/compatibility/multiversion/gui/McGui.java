package org.vmstudio.visor.api.compatibility.multiversion.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if <1.20.2 {
/*import net.minecraft.client.gui.Gui;
*///?}

/**
 * Cross-version facade over [Gui]
 */
@Facade
@Environment(EnvType.CLIENT)
public final class McGui {
    //? if >=1.20.2 {
    private static final Identifier CROSSHAIR_TEXTURE =
            McIdentifier.create("minecraft", "textures/gui/sprites/hud/crosshair.png");
    //?} else {
    /*private static final ResourceLocation CROSSHAIR_TEXTURE = Gui.GUI_ICONS_LOCATION;
    *///?}

    private McGui() {
    }

    public static Identifier crosshairTexture() {
        return CROSSHAIR_TEXTURE;
    }

    public static float crosshairUvSize() {
        //? if >=1.20.2 {
        return 1f;
        //?} else {
        /*return 15f / 256f;
        *///?}
    }
}
