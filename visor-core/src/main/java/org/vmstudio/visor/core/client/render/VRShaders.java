package org.vmstudio.visor.core.client.render;


import lombok.Getter;
import me.phoenixra.atumvr.api.utils.GLUtils;
import org.vmstudio.visor.core.client.render.shaders.*;

import java.util.List;


public class VRShaders {

    @Getter
    private static final VRShaderPostProcessEye postProcess = new VRShaderPostProcessEye();

    @Getter
    private static final VRShaderMixedReality mixedReality = new VRShaderMixedReality();

    @Getter
    private static final VRShaderTeleportPoint teleportPoint = new VRShaderTeleportPoint();

    @Getter
    private static final VRShaderEndPortal endPortal = new VRShaderEndPortal();

    @Getter
    private static final VRShaderInBlockVignette inBlockVignette = new VRShaderInBlockVignette();

    @Getter
    private static final VRShaderPumpkinOverlay pumpkinOverlay = new VRShaderPumpkinOverlay();

    private static final List<VRShader> ALL = List.of(
            postProcess,
            mixedReality,
            teleportPoint,
            endPortal,
            inBlockVignette,
            pumpkinOverlay
    );


    private VRShaders() {

    }

    public static void setup() throws Exception {
        for (VRShader shader : ALL) {
            if (shader.getHandle() == null) {
                shader.init();
            } else {
                shader.getHandle().reload();
            }
            GLUtils.checkGLError("setup " + shader.getClass().getSimpleName());
        }
    }


}
