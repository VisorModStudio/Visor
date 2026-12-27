package org.vmstudio.visor.api.compatibility.multiversion.world.player;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=26.1 {
import net.minecraft.world.inventory.ContainerInput;
//?} else {
/*import net.minecraft.world.inventory.ClickType;
*///?}

/**
 * Cross-version facade over [MultiPlayerGameMode]
 */
@Facade
public final class McMultiPlayerGameMode {
    private McMultiPlayerGameMode() {
    }

    public static void pickupClick(MultiPlayerGameMode self, Player player,
                                   int containerId, int slotId, int mouseButton) {
        // 26.3 renumbered the mouse buttons, container clicks still use 0 and 1
        int button = mouseButton == InputConstants.MOUSE_BUTTON_LEFT ? 0
                : mouseButton == InputConstants.MOUSE_BUTTON_RIGHT ? 1 : mouseButton;
        //? if >=26.1 {
        self.handleContainerInput(containerId, slotId, button, ContainerInput.PICKUP, player);
        //?} else {
        /*self.handleInventoryMouseClick(containerId, slotId, button, ClickType.PICKUP, player);
        *///?}
    }
}
