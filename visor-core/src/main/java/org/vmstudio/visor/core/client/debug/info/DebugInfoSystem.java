package org.vmstudio.visor.core.client.debug.info;

import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.ModLoader;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.compatibility.multiversion.render.device.McGpuDevice;
import org.vmstudio.visor.compatibility.CompatPatches;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.provider.openxr.XrProvider;

import java.util.Set;

public class DebugInfoSystem implements DebugInfo {

    @Override
    public @NotNull String getTitle() {
        return "System";
    }

    @Override
    public void collect(@NotNull DebugRows rows) {
        ModLoader loader = ModLoader.get();
        Runtime runtime = Runtime.getRuntime();

        rows.section("Game");
        rows.row("Visor", loader.getModVersion(VisorAPI.MOD_ID));
        rows.row("Minecraft", loader.getModVersion("minecraft") + ", " + loader.getType());
        rows.row("System", System.getProperty("os.name") + ", " + System.getProperty("os.arch"));
        rows.row("Java", System.getProperty("java.version"));
        rows.row("Memory", DebugRows.format("%d of %d MB",
                (runtime.totalMemory() - runtime.freeMemory()) >> 20, runtime.maxMemory() >> 20
        ));
        rows.row("Graphics card", McGpuDevice.name());

        collectVR(rows);
        collectAddons(rows);
        collectPatches(rows);
    }

    private void collectVR(DebugRows rows) {
        rows.section("VR");
        rows.add("State", VisorState.get(), VisorState.get().isNotInitialized());
        rows.row("Play mode", VRClientSettings.getVrPlayMode());
        if (ClientContext.visor == null) {
            return;
        }
        XrProvider provider = (XrProvider) ClientContext.visor.getVrProvider();
        rows.row("Session", provider.getSessionState());
        rows.row("Runtime", provider.describeRuntime());
        if (VisorState.get().isInitialized()) {
            rows.row("Headset", provider.queryHeadsetName());
            rows.row("Graphics API used", provider.getSession().getGraphicsApi());
        }
    }

    private void collectAddons(DebugRows rows) {
        rows.section("Addons");
        for (VisorAddon addon : VisorAPI.addonManager().getAddons()) {
            rows.row(addon.getAddonId(), ModLoader.get().getModVersion(addon.getModId()));
        }
    }

    private void collectPatches(DebugRows rows) {
        Set<String> applied = CompatPatches.getApplied();
        Set<String> broken = CompatPatches.getBroken();

        rows.section("Mod patches");
        if (applied.isEmpty() && broken.isEmpty()) {
            rows.row("Patched mods", "none");
        }
        for (String mod : broken) {
            rows.alert(mod, "broken, version " + ModLoader.get().getModVersion(mod));
        }
        for (String mod : applied) {
            if (!broken.contains(mod)) {
                rows.row(mod, "applied");
            }
        }
    }
}
