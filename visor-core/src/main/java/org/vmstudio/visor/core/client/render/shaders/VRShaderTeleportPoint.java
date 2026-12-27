package org.vmstudio.visor.core.client.render.shaders;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import lombok.Getter;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import org.joml.Matrix4f;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderPipeline;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McShaderProgram;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

public class VRShaderTeleportPoint implements VRShader{
    @Getter
    private McShaderProgram handle;
    @Getter
    private McRenderPipeline pipeline;

    @Override
    public void init() throws Exception {
        handle = McShaderProgram.core("vr_teleport_point", DefaultVertexFormat.POSITION, true);
        McRenderPipeline.Builder builder = McRenderPipeline.builder(handle, PrimitiveTopology.QUADS)
                .withDepthWrite(false)
                .withCull(false);
        //? if <1.21.6 {
        /*builder.withOwnMatrices();
        *///?}
        pipeline = builder.build();
    }


    public void prepare(Matrix4f modelView,
                        Matrix4f projection,
                        float time,
                        AtumColor color){
        handle.setModelViewMatrix(modelView);
        handle.setProjectionMatrix(projection);
        setUniforms(time, color);
    }

    // drawn with the engine's current matrices
    public void prepare(float time, AtumColor color) {
        setUniforms(time, color);
    }

    private void setUniforms(float time, AtumColor color) {
        handle.setUniform("uTime", time);
        float[] normColor = new float[] {
                color.getRed(),
                color.getGreen(),
                color.getBlue()
        };
        handle.setUniform("uColor", normColor);
    }


}
