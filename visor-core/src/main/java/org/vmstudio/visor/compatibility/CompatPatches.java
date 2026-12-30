package org.vmstudio.visor.compatibility;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Which mods Visor patched successfully and not
 */
public final class CompatPatches {
    private CompatPatches() {
    }

    private static final Set<String> APPLIED = new ConcurrentSkipListSet<>();
    private static final Set<String> BROKEN = new ConcurrentSkipListSet<>();


    public static boolean addApplied(String mod) {
        return APPLIED.add(mod);
    }
    public static boolean addBroken(String mod) {
        return BROKEN.add(mod);
    }

    public static Set<String> getApplied() {
        return Collections.unmodifiableSet(APPLIED);
    }
    public static Set<String> getBroken() {
        return Collections.unmodifiableSet(BROKEN);
    }
}
