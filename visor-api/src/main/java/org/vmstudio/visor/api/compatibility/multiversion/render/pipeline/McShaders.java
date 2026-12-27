package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;
//? if >=1.21.5 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//? if >=26.2 {
import net.minecraft.client.renderer.BindGroupLayouts;
//?} else {
/*import com.mojang.blaze3d.shaders.UniformType;
*///?}
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.vertex.VertexFormat;
//?} elif >=1.21.2 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.ShaderProgram;
*///?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import java.util.function.Supplier;
*///?}

/**
 * Cross-version selection of vanilla core shaders
 */
@Bridge
public final class McShaders {
    private McShaders() {
    }

    public enum Core {
        POSITION,
        POSITION_COLOR,
        POSITION_TEX,
        POSITION_TEX_COLOR,
        RENDERTYPE_TEXT
    }

    //? if >=1.21.5 {
    static RenderPipeline compile(Core core, VertexFormat format, PrimitiveTopology topology,
                                  McRenderPipeline.State state) {
        RenderPipeline.Builder builder = McRenderPipeline.vanillaBuilder(shaderName(core), format, topology, state);
        //? if >=26.3 {
        builder.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION);
        //?} elif >=26.2 {
        /*builder.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION);
        *///?} elif >=1.21.6 {
        /*// the vanilla core GLSL reads its matrices and colour from the DynamicTransforms / Projection blocks
        builder.withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                .withUniform("Projection", UniformType.UNIFORM_BUFFER);
        *///?} else {
        /*builder.withUniform("ModelViewMat", UniformType.MATRIX4X4)
                .withUniform("ProjMat", UniformType.MATRIX4X4)
                .withUniform("ColorModulator", UniformType.VEC4);
        *///?}
        if (fogged(core)) {
            //? if >=26.2 {
            builder.withBindGroupLayout(BindGroupLayouts.FOG);
            //?} elif >=1.21.6 {
            /*builder.withUniform("Fog", UniformType.UNIFORM_BUFFER);
            *///?} else {
            /*builder.withUniform("FogStart", UniformType.FLOAT)
                    .withUniform("FogEnd", UniformType.FLOAT)
                    .withUniform("FogColor", UniformType.VEC4)
                    .withUniform("FogShape", UniformType.INT);
            *///?}
        }
        //? if >=26.2 {
        if (core == Core.RENDERTYPE_TEXT) {
            builder.withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2);
        } else if (textured(core)) {
            builder.withBindGroupLayout(BindGroupLayouts.SAMPLER0);
        }
        //?} else {
        /*if (textured(core)) {
            builder.withSampler("Sampler0");
        }
        if (core == Core.RENDERTYPE_TEXT) {
            builder.withSampler("Sampler2");
        }
        *///?}
        return builder.build();
    }

    static void applyUniforms(RenderPass pass, Core core) {
        bindSampler(pass, 0, textured(core));
        bindSampler(pass, 2, core == Core.RENDERTYPE_TEXT);
    }

    private static void bindSampler(RenderPass pass, int unit, boolean used) {
        McShaderTexture texture = McShaderTexture.unit(unit);
        if (used && texture != null) {
            texture.bind(pass, "Sampler" + unit);
        }
    }

    private static boolean textured(Core core) {
        return core == Core.POSITION_TEX || core == Core.POSITION_TEX_COLOR || core == Core.RENDERTYPE_TEXT;
    }

    private static boolean fogged(Core core) {
        return core == Core.POSITION || core == Core.RENDERTYPE_TEXT;
    }

    private static String shaderName(Core core) {
        return switch (core) {
            case POSITION -> "position";
            case POSITION_COLOR -> "position_color";
            case POSITION_TEX -> "position_tex";
            case POSITION_TEX_COLOR -> "position_tex_color";
            //? if >=26.2 {
            case RENDERTYPE_TEXT -> "text";
            //?} else {
            /*case RENDERTYPE_TEXT -> "rendertype_text";
            *///?}
        };
    }
    //?} elif >=1.21.2 {
    /*static void bind(Core shader) {
        ShaderProgram program = switch (shader) {
            case POSITION -> CoreShaders.POSITION;
            case POSITION_COLOR -> CoreShaders.POSITION_COLOR;
            case POSITION_TEX -> CoreShaders.POSITION_TEX;
            case POSITION_TEX_COLOR -> CoreShaders.POSITION_TEX_COLOR;
            case RENDERTYPE_TEXT -> CoreShaders.RENDERTYPE_TEXT;
        };
        RenderSystem.setShader(program);
    }
    *///?} else {
    /*static void bind(Core shader) {
        Supplier<ShaderInstance> program = switch (shader) {
            case POSITION -> GameRenderer::getPositionShader;
            case POSITION_COLOR -> GameRenderer::getPositionColorShader;
            case POSITION_TEX -> GameRenderer::getPositionTexShader;
            case POSITION_TEX_COLOR -> GameRenderer::getPositionTexColorShader;
            case RENDERTYPE_TEXT -> GameRenderer::getRendertypeTextShader;
        };
        RenderSystem.setShader(program);
    }
    *///?}
}
