package org.vmstudio.visor.api.client.events.provider;

import lombok.Getter;
import me.phoenixra.atumvr.core.input.profile.tracker.XRTrackerProvider;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.common.eventbus.event.VREvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Register Body tracker providers
 * <p>
 *     Use it if you want to add more or other devices
 * </p>
 */
@Getter
public class RegisterBodyTrackersVREvent extends VREvent {
    private final List<XRTrackerProvider> providers;

    public RegisterBodyTrackersVREvent(@NotNull List<XRTrackerProvider> providers){
        super(VisorAPI.addonManager().getCoreAddon());
        this.providers = new ArrayList<>(providers);
    }

    public void addProvider(@NotNull XRTrackerProvider provider){
        providers.add(provider);
    }
}
