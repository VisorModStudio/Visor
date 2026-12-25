package org.vmstudio.visor.core.client.render.shaders;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import lombok.Getter;
import org.lwjgl.opengl.GL11C;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderPipeline;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McShaderProgram;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

public class VRShaderInBlockVignette implements VRShader {

    @Getter
    private McShaderProgram handle;
    @Getter
    private McRenderPipeline pipeline;

    @Override
    public void init() throws Exception {
        handle = McShaderProgram.core("vr_in_block_vignette", DefaultVertexFormat.POSITION_TEX, true);
        pipeline = McRenderPipeline.builder(handle, PrimitiveTopology.QUADS)
                .withDepthTest(GL11C.GL_ALWAYS)
                .withDepthWrite(false)
                .withCull(false)
                .build();
    }

    public void prepare(float proximity) {
        handle.setUniform("uInBlockProximity", proximity);
    }
}
