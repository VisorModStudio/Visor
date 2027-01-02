package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.settings.itemposes.ItemIdentity;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseOffset;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseSettings;

import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class HeldItemIdentity {
    private final HandType hand;

    private List<ItemIdentity> identities = List.of();
    private ItemIdentity chosen;

    private @Nullable ItemPoseOffset sharedByChoice;
    private ItemPoseOffset sharedBefore;

    public HeldItemIdentity(@NotNull HandType hand) {
        this.hand = hand;
    }

    public void onTick() {
        ItemStack held = MC.player.getItemInHand(hand.asInteractionHand());
        List<ItemIdentity> found = ItemIdentity.findAll(held);
        if (!found.equals(identities)) {
            identities = found;
            chosen = found.get(0);
            sharedByChoice = null;
        }
        ItemIdentity saved = getItemPoseSettings().findSaved(held);
        if (saved != null && !saved.isShared()) {
            chosen = saved;
        }
    }

    public @NotNull ItemIdentity getChosen() {
        return chosen;
    }

    public boolean hasChoice() {
        return identities.size() > 1;
    }

    /**
     * Passes the pose on to the next identity
     */
    public void chooseNext() {
        ItemStack held = MC.player.getItemInHand(hand.asInteractionHand());
        ItemPoseSettings settings = getItemPoseSettings();
        ItemPoseOffset offset = settings.get(held);

        if (!chosen.isShared()) {
            settings.set(chosen, ItemPoseOffset.NONE);
        } else if (offset.equals(sharedByChoice)) {
            settings.set(chosen, sharedBefore);
        }

        chosen = identities.get((identities.indexOf(chosen) + 1) % identities.size());
        if (chosen.isShared()) {
            sharedByChoice = offset;
            sharedBefore = settings.get(chosen);
        }
        if (!offset.equals(settings.get(held))) {
            settings.set(chosen, offset);
        }
        settings.save();
    }

    private static ItemPoseSettings getItemPoseSettings() {
        return ClientContext.settingsManager.getItemPoseSettings();
    }
}
