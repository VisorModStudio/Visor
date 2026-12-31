package org.vmstudio.visor.compatibility.betterf3;

import org.vmstudio.visor.api.compatibility.multiversion.gui.McDebugScreen;
import org.vmstudio.visor.compatibility.OneShotSetup;

import java.lang.reflect.Field;

public final class BetterF3CompatHelper {
    private static final OneShotSetup SETUP = new OneShotSetup("betterf3", BetterF3CompatHelper::setup);

    private static Field closingAnimation;
    private static Field enableAnimations;

    private BetterF3CompatHelper() {
    }

    private static boolean setup() throws ReflectiveOperationException {
        closingAnimation = Class.forName("me.cominixo.betterf3.utils.Utils").getField("closingAnimation");
        enableAnimations = Class.forName("me.cominixo.betterf3.config.GeneralOptions").getField("enableAnimations");
        return true;
    }


    public static void finishClosing() {
        if (!SETUP.ok()) {
            return;
        }
        try {
            if (!closingAnimation.getBoolean(null)) {
                return;
            }
            boolean animated = enableAnimations.getBoolean(null);
            closingAnimation.setBoolean(null, false);
            enableAnimations.setBoolean(null, false);
            McDebugScreen.toggle();
            enableAnimations.setBoolean(null, animated);
        } catch (IllegalAccessException e) {
            SETUP.disable();
        }
    }
}
