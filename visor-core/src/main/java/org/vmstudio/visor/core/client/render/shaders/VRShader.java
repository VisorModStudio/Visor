package org.vmstudio.visor.core.client.render.shaders;

import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McShaderProgram;

public interface VRShader {
    @Nullable
    McShaderProgram getHandle();

    void init() throws Exception;

}
