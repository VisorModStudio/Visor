package org.vmstudio.visor.compatibility;

import org.vmstudio.visor.api.ModLoader;
import org.vmstudio.visor.api.common.utils.LoggerUtils;

/**
 * Runs a reflective setup step at most once and remembers whether it worked
 */
public class OneShotSetup {

    public interface Step {
        boolean run() throws ReflectiveOperationException;
    }

    private final String modId;
    private final Step step;
    private volatile Boolean usable;

    public OneShotSetup(String modId, Step step) {
        this.modId = modId;
        this.step = step;
    }

    public boolean ok() {
        Boolean known = usable;
        if (known != null) {
            return known;
        }
        synchronized (this) {
            if (usable == null) {
                usable = attempt();
            }
            return usable;
        }
    }

    public void disable() {
        usable = Boolean.FALSE;
        warnBroken("it stopped working");
    }

    private boolean attempt() {
        try {
            if (step.run()) {
                return true;
            }
            warnBroken("something it needs is missing");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            warnBroken(e.toString());
        }
        return false;
    }

    private void warnBroken(String reason) {
        ModLoader loader = ModLoader.get();
        if (loader.isModLoaded(modId) && CompatPatches.addBroken(modId)) {
            LoggerUtils.getLogger().warn("Visor: '{}' compatibility patch doesn't fit version {}: {}",
                    modId, loader.getModVersion(modId), reason);
        }
    }
}
