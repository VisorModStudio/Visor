package org.vmstudio.visor.core.client.input.actions;

import me.phoenixra.atumvr.api.input.profile.VRInteractionProfileType;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.input.action.ActionBinding;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.client.input.action.framework.VRActionButton;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McDebugScreen;

import java.util.Map;

public class ActionDebugPanel extends VRActionButton {
    public static final String ID = "debug_panel";

    public ActionDebugPanel(VRActionSet actionSet) {
        super(actionSet, ID);
    }

    @Override
    protected void onPress() {
        McDebugScreen.toggle();
    }

    @Override
    protected void onRelease() {
    }

    @Override
    public boolean isCommon() {
        return true;
    }

    @Override
    public @NotNull Map<VRInteractionProfileType, ActionBinding> getDefaultBindings() {
        return Map.of();
    }
}
