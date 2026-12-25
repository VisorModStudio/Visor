package org.vmstudio.visor.api.compatibility.multiversion.world.player;

import net.minecraft.world.entity.player.Inventory;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over the [Inventory]
 */
@Facade
public final class McInventory {
    private McInventory() {
    }

    public static int selectedSlot(Inventory inventory) {
        //? if >=1.21.5 {
        return inventory.getSelectedSlot();
        //?} else {
        /*return inventory.selected;
        *///?}
    }

    public static void setSelectedSlot(Inventory inventory, int slot) {
        //? if >=1.21.5 {
        inventory.setSelectedSlot(slot);
        //?} else {
        /*inventory.selected = slot;
        *///?}
    }
}
