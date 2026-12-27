package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

//? if >=1.21.6 {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
//?}
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderSetup;
//?} else {
/*import net.minecraft.client.renderer.RenderStateShard;
*///?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;
import org.vmstudio.visor.api.compatibility.multiversion.framework.MultiversionLib;

import java.io.BufferedReader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cross-version bridge of a shader program
 */
@Bridge
public final class McShaderProgram {
    private static final String BLOCK = "VisorUniforms";
    private static final String UBO_DEFINE = "VISOR_UBO";
    private static final String MAT3_AS_MAT4 = "VISOR_MAT3_AS_MAT4";
    //? if >=26.2 {
    private static final String REVERSED_DEPTH = "VISOR_REVERSED_DEPTH";
    private static final Map<RenderPipeline, McShaderProgram> RENDER_TYPE_PROGRAMS = new HashMap<>();
    //?}
    //? if >=26.3 {
    private static final String SPIRV = "VISOR_SPIRV";
    //?}
    private static final int RING_SLOTS = 8;

    private static final Matrix4f IDENTITY = new Matrix4f();

    private record Slot(String name, String type, int count, int offset, float[] defaults) {
    }

    private final String name;
    private final VertexFormat vertexFormat;
    private final boolean alphaBlend;
    private final List<Slot> slots = new ArrayList<>();
    private final List<String> samplerNames = new ArrayList<>();
    private final boolean usesMatrices;
    private final int blockSize;
    private final McUniformRing ring;
    private final Map<String, float[]> floatUniforms = new HashMap<>();
    private final Map<String, int[]> intUniforms = new HashMap<>();
    private final Map<String, Matrix4f> matrixUniforms = new HashMap<>();
    private final Map<String, McShaderTexture> samplers = new LinkedHashMap<>();
    private final Map<McRenderPipeline, RenderPipeline> pipelines = new HashMap<>();
    private final Map<PrimitiveTopology, McRenderPipeline> levelPipelines = new HashMap<>();
    private GpuBufferSlice pendingBlock;
    private Matrix4f modelView;
    private Matrix4f projection;

    private McShaderProgram(String name, VertexFormat vertexFormat, boolean alphaBlend) throws Exception {
        this.name = name;
        this.vertexFormat = vertexFormat;
        this.alphaBlend = alphaBlend;

        CompoundTag json = readJson(name);
        boolean matrices = false;
        int offset = 0;
        ListTag uniforms = json.getListOrEmpty("uniforms");
        for (int i = 0; i < uniforms.size(); i++) {
            CompoundTag uniform = uniforms.getCompoundOrEmpty(i);
            String uniformName = uniform.getStringOr("name", "");
            if (uniformName.equals("ModelViewMat") || uniformName.equals("ProjMat")) {
                matrices = true;
                continue;
            }
            String type = uniform.getStringOr("type", "float");
            int count = uniform.getIntOr("count", 1);
            int align = alignmentOf(type, count);
            offset = (offset + align - 1) / align * align;
            ListTag values = uniform.getListOrEmpty("values");
            float[] defaults = new float[values.size()];
            for (int v = 0; v < defaults.length; v++) {
                defaults[v] = (float) values.getDoubleOr(v, 0.0);
            }
            slots.add(new Slot(uniformName, type, count, offset, defaults));
            offset += sizeOf(type, count);
        }
        ListTag samplerList = json.getListOrEmpty("samplers");
        for (int i = 0; i < samplerList.size(); i++) {
            samplerNames.add(samplerList.getCompoundOrEmpty(i).getStringOr("name", ""));
        }
        this.usesMatrices = matrices;
        this.blockSize = (offset + 15) / 16 * 16;
        this.ring = slots.isEmpty() ? null : new McUniformRing(MultiversionLib.MOD_ID + " " + name + " uniforms", blockSize, RING_SLOTS);
    }

    public static McShaderProgram core(String name, VertexFormat vertexFormat, boolean alphaBlend) throws Exception {
        return new McShaderProgram(name, vertexFormat, alphaBlend);
    }

    public void reload() throws Exception {
        // Empty, no logic needed for this version range
    }

    public VertexFormat vertexFormat() {
        return vertexFormat;
    }

    public void setUniform(String name, float value) {
        floatUniforms.put(name, new float[]{value});
    }

    public void setUniform(String name, int value) {
        intUniforms.put(name, new int[]{value});
    }

    public void setUniform(String name, float x, float y, float z) {
        floatUniforms.put(name, new float[]{x, y, z});
    }

    public void setUniform(String name, float[] values) {
        floatUniforms.put(name, values);
    }

    public void setUniform(String name, Matrix3f matrix) {
        matrixUniforms.put(name, new Matrix4f(matrix));
    }

    public void setUniform(String name, Matrix4f matrix) {
        matrixUniforms.put(name, new Matrix4f(matrix));
    }

    public void setSampler(String name, RenderTarget target) {
        samplers.put(name, McShaderTexture.color(target));
    }

    public void setDepthSampler(String name, RenderTarget target) {
        samplers.put(name, McShaderTexture.depth(target));
    }

    public void setModelViewMatrix(Matrix4f matrix) {
        modelView = new Matrix4f(matrix);
    }

    public void setProjectionMatrix(Matrix4f matrix) {
        projection = new Matrix4f(matrix);
    }

    boolean alphaBlend() {
        return alphaBlend;
    }

    //? if >=26.2 {
    public RenderType renderType(String name, PrimitiveTopology mode, int bufferSize,
                                 Identifier... textures) {
        RenderPipeline pipeline = levelPipeline(mode);
        RENDER_TYPE_PROGRAMS.put(pipeline, this);
        RenderSetup.RenderSetupBuilder setupBuilder = RenderSetup.builder(pipeline);
        for (int i = 0; i < textures.length; i++) {
            setupBuilder.withTexture("Sampler" + i, textures[i]);
        }
        return new RenderType(name, setupBuilder.createRenderSetup());
    }

    public static void prepareRenderTypeDraw(RenderPipeline pipeline) {
        McShaderProgram program = RENDER_TYPE_PROGRAMS.get(pipeline);
        if (program != null) {
            program.pendingBlock = program.ring == null ? null : program.writeBlock();
        }
    }

    public static void bindRenderTypeDraw(RenderPass pass, RenderPipeline pipeline) {
        McShaderProgram program = RENDER_TYPE_PROGRAMS.get(pipeline);
        if (program != null && program.pendingBlock != null) {
            pass.setUniform(BLOCK, program.pendingBlock);
        }
    }
    //?} elif >=1.21.11 {
    /*public RenderType renderType(String name, VertexFormat.Mode mode, int bufferSize,
                                 Identifier... textures) {
        RenderSetup.RenderSetupBuilder setupBuilder = RenderSetup.builder(levelPipeline(mode)).bufferSize(bufferSize);
        for (int i = 0; i < textures.length; i++) {
            setupBuilder.withTexture("Sampler" + i, textures[i]);
        }
        RenderSetup setup = setupBuilder.createRenderSetup();
        return new RenderType(name, setup) {
            @Override
            public void draw(MeshData mesh) {
                Map<String, RenderSetup.TextureAndSampler> bound = setup.getTextures();
                McShaderTexture[] previous = new McShaderTexture[textures.length];
                for (int i = 0; i < textures.length; i++) {
                    RenderSetup.TextureAndSampler texture = bound.get("Sampler" + i);
                    previous[i] = McShaderTexture.setUnit(i, texture == null ? null
                            : new McShaderTexture(texture.textureView(), texture.sampler()));
                }
                try {
                    McShaderProgram.this.draw(mesh, McRenderTarget.writeTarget(), false, levelPipeline(mode));
                } finally {
                    for (int i = 0; i < textures.length; i++) {
                        McShaderTexture.setUnit(i, previous[i]);
                    }
                }
            }

            @Override
            public VertexFormat format() {
                return vertexFormat;
            }

            @Override
            public VertexFormat.Mode mode() {
                return mode;
            }

            @Override
            public RenderPipeline pipeline() {
                return McShaderProgram.this.levelPipeline(mode);
            }
        };
    }
    *///?} elif >=1.21.9 {
    /*public RenderType renderType(String name, VertexFormat.Mode mode, int bufferSize,
                                 ResourceLocation... textures) {
        RenderStateShard.MultiTextureStateShard.Builder texture =
                RenderStateShard.MultiTextureStateShard.builder();
        for (ResourceLocation location : textures) {
            texture.add(location, false);
        }
        RenderStateShard.MultiTextureStateShard textureState = texture.build();
        return new RenderType(name, bufferSize, false, false,
                textureState::setupRenderState, textureState::clearRenderState) {
            @Override
            public void draw(MeshData mesh) {
                setupRenderState();
                McShaderProgram.this.draw(mesh, McRenderTarget.writeTarget(), false, levelPipeline(mode));
                clearRenderState();
            }

            @Override
            public VertexFormat format() {
                return vertexFormat;
            }

            @Override
            public VertexFormat.Mode mode() {
                return mode;
            }

            @Override
            public RenderPipeline pipeline() {
                return McShaderProgram.this.levelPipeline(mode);
            }
        };
    }
    *///?} else {
    /*public RenderType renderType(String name, VertexFormat.Mode mode, int bufferSize,
                                 ResourceLocation... textures) {
        RenderStateShard.MultiTextureStateShard.Builder texture =
                RenderStateShard.MultiTextureStateShard.builder();
        for (ResourceLocation location : textures) {
            texture.add(location, false);
        }
        RenderStateShard.MultiTextureStateShard textureState = texture.build();
        return new RenderType(name, bufferSize, false, false,
                textureState::setupRenderState, textureState::clearRenderState) {
            @Override
            public void draw(MeshData mesh) {
                setupRenderState();
                McShaderProgram.this.draw(mesh, McRenderTarget.writeTarget(), false, levelPipeline(mode));
                clearRenderState();
            }

            @Override
            public VertexFormat format() {
                return vertexFormat;
            }

            @Override
            public VertexFormat.Mode mode() {
                return mode;
            }
        };
    }
    *///?}

    void draw(MeshData mesh, RenderTarget target, boolean ownMatrices, RenderPipeline pipeline) {
        pendingBlock = ring == null ? null : writeBlock();
        if (!ownMatrices) {
            McVertexBuilder.drawPass(mesh, target, pipeline, this::applyUniforms);
            return;
        }
        McModelViewStack.push();
        RenderSystem.getModelViewStack().set(modelView != null ? modelView : IDENTITY);
        McProjection.State savedProjection = McProjection.save();
        McProjection.setKeepingType(projection != null ? projection : IDENTITY);
        try {
            McVertexBuilder.drawPass(mesh, target, pipeline, this::applyUniforms);
        } finally {
            McProjection.restore(savedProjection);
            McModelViewStack.pop();
        }
    }

    RenderPipeline pipeline(McRenderPipeline pipeline) {
        return pipelines.computeIfAbsent(pipeline, key -> compile(key.topology, key.state));
    }

    private RenderPipeline levelPipeline(PrimitiveTopology mode) {
        return pipeline(levelPipelines.computeIfAbsent(mode, key -> McRenderPipeline.builder(this, key).build()));
    }

    private void applyUniforms(RenderPass pass) {
        for (String sampler : samplerNames) {
            McShaderTexture texture = samplers.get(sampler);
            if (texture == null && sampler.startsWith("Sampler")) {
                texture = McShaderTexture.unit(Integer.parseInt(sampler.substring("Sampler".length())));
            }
            if (texture != null) {
                texture.bind(pass, sampler);
            }
        }
        if (pendingBlock != null) {
            pass.setUniform(BLOCK, pendingBlock);
        }
    }

    private GpuBufferSlice writeBlock() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer buffer = stack.malloc(blockSize);
            for (Slot slot : slots) {
                switch (slot.type()) {
                    case "int" -> {
                        int[] values = intUniforms.get(slot.name());
                        buffer.putInt(slot.offset(), values != null ? values[0] : (int) defaultAt(slot, 0));
                    }
                    case "matrix4x4", "matrix3x3" -> {
                        Matrix4f matrix = matrixUniforms.get(slot.name());
                        if (matrix == null) {
                            matrix = defaultMatrix(slot);
                        }
                        matrix.get(slot.offset(), buffer);
                    }
                    default -> {
                        float[] values = slot.name().equals("GameTime")
                                ? new float[]{McGlState.shaderGameTime()}
                                : floatUniforms.get(slot.name());
                        for (int i = 0; i < slot.count(); i++) {
                            buffer.putFloat(slot.offset() + i * 4,
                                    values != null && i < values.length ? values[i] : defaultAt(slot, i));
                        }
                    }
                }
            }
            return ring.write(buffer.position(0).limit(blockSize));
        }
    }

    private static float defaultAt(Slot slot, int index) {
        return index < slot.defaults().length ? slot.defaults()[index] : 0.0F;
    }

    private static Matrix4f defaultMatrix(Slot slot) {
        float[] values = slot.defaults();
        if (values.length == 16) {
            return new Matrix4f().set(values);
        }
        if (values.length == 9) {
            return new Matrix4f(new Matrix3f().set(values));
        }
        return new Matrix4f();
    }

    private static int sizeOf(String type, int count) {
        return switch (type) {
            case "matrix4x4", "matrix3x3" -> 64;
            case "int" -> 4 * count;
            default -> 4 * count;
        };
    }

    private static int alignmentOf(String type, int count) {
        return switch (type) {
            case "matrix4x4", "matrix3x3" -> 16;
            default -> count == 1 ? 4 : count == 2 ? 8 : 16;
        };
    }

    private static CompoundTag readJson(String name) throws Exception {
        Identifier location = McIdentifier.create("minecraft", "shaders/core/" + name + ".json");
        try (BufferedReader reader = Minecraft.getInstance().getResourceManager().getResourceOrThrow(location).openAsReader()) {
            return TagParser.parseCompoundFully(reader.lines().collect(Collectors.joining("\n")));
        }
    }

    private RenderPipeline compile(PrimitiveTopology mode, McRenderPipeline.State state) {
        RenderPipeline.Builder builder = McRenderPipeline.vanillaBuilder(name, vertexFormat, mode, state)
                //? if >=26.2 {
                .withShaderDefine(REVERSED_DEPTH)
                //?}
                //? if >=26.3 {
                .withShaderDefine(SPIRV)
                //?}
                .withShaderDefine(MAT3_AS_MAT4)
                .withShaderDefine(UBO_DEFINE);
        //? if >=26.2 {
        BindGroupLayout.Builder layout = BindGroupLayout.builder();
        if (usesMatrices) {
            layout.withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                    .withUniform("Projection", UniformType.UNIFORM_BUFFER);
        }
        if (ring != null) {
            layout.withUniform(BLOCK, UniformType.UNIFORM_BUFFER);
        }
        //? if >=26.3 {
        samplerNames.forEach(sampler -> layout.withUniform(sampler, UniformType.COMBINED_IMAGE_SAMPLER));
        //?} else {
        /*samplerNames.forEach(layout::withSampler);
        *///?}
        builder.withBindGroupLayout(layout.build());
        //?} else {
        /*if (usesMatrices) {
            builder.withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                    .withUniform("Projection", UniformType.UNIFORM_BUFFER);
        }
        if (ring != null) {
            builder.withUniform(BLOCK, UniformType.UNIFORM_BUFFER);
        }
        samplerNames.forEach(builder::withSampler);
        *///?}
        return builder.build();
    }
}
//?} elif >=1.21.5 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Bridge
public final class McShaderProgram {
    private static final int SHADER_TEXTURE_UNITS = 3;
    private static final String MAT3_AS_MAT4 = "VISOR_MAT3_AS_MAT4";

    private static final Matrix4f IDENTITY = new Matrix4f();

    private final String name;
    private final VertexFormat vertexFormat;
    private final boolean alphaBlend;
    private final Map<String, float[]> floatUniforms = new LinkedHashMap<>();
    private final Map<String, int[]> intUniforms = new LinkedHashMap<>();
    private final Map<String, Matrix4f> matrixUniforms = new LinkedHashMap<>();
    private final Map<String, GpuTexture> samplers = new LinkedHashMap<>();
    private final Map<PipelineKey, RenderPipeline> pipelines = new HashMap<>();
    private final Map<VertexFormat.Mode, McRenderPipeline> levelPipelines = new HashMap<>();
    private Matrix4f modelView;
    private Matrix4f projection;

    private McShaderProgram(String name, VertexFormat vertexFormat, boolean alphaBlend) {
        this.name = name;
        this.vertexFormat = vertexFormat;
        this.alphaBlend = alphaBlend;
    }

    public static McShaderProgram core(String name, VertexFormat vertexFormat, boolean alphaBlend) throws Exception {
        return new McShaderProgram(name, vertexFormat, alphaBlend);
    }

    public void reload() throws Exception {
        // Empty, no logic needed for this version range
    }

    public VertexFormat vertexFormat() {
        return vertexFormat;
    }

    public void setUniform(String name, float value) {
        floatUniforms.put(name, new float[]{value});
    }

    public void setUniform(String name, int value) {
        intUniforms.put(name, new int[]{value});
    }

    public void setUniform(String name, float x, float y, float z) {
        floatUniforms.put(name, new float[]{x, y, z});
    }

    public void setUniform(String name, float[] values) {
        floatUniforms.put(name, values);
    }

    public void setUniform(String name, Matrix3f matrix) {
        matrixUniforms.put(name, new Matrix4f(matrix));
    }

    public void setUniform(String name, Matrix4f matrix) {
        matrixUniforms.put(name, new Matrix4f(matrix));
    }

    public void setSampler(String name, RenderTarget target) {
        samplers.put(name, target.getColorTexture());
    }

    public void setDepthSampler(String name, RenderTarget target) {
        samplers.put(name, target.getDepthTexture());
    }

    public void setModelViewMatrix(Matrix4f matrix) {
        modelView = new Matrix4f(matrix);
    }

    public void setProjectionMatrix(Matrix4f matrix) {
        projection = new Matrix4f(matrix);
    }

    boolean alphaBlend() {
        return alphaBlend;
    }

    public RenderType renderType(String name, VertexFormat.Mode mode, int bufferSize,
                                 ResourceLocation... textures) {
        RenderStateShard.MultiTextureStateShard.Builder texture =
                RenderStateShard.MultiTextureStateShard.builder();
        for (ResourceLocation location : textures) {
            texture.add(location, false, false);
        }
        RenderStateShard.MultiTextureStateShard textureState = texture.build();
        return new RenderType(name, bufferSize, false, false,
                textureState::setupRenderState, textureState::clearRenderState) {
            @Override
            public void draw(MeshData mesh) {
                setupRenderState();
                McShaderProgram.this.draw(mesh, McRenderTarget.writeTarget(), false, levelPipeline(mode));
                clearRenderState();
            }

            @Override
            public RenderTarget getRenderTarget() {
                return McRenderTarget.writeTarget();
            }

            @Override
            public RenderPipeline getRenderPipeline() {
                return levelPipeline(mode);
            }

            @Override
            public VertexFormat format() {
                return vertexFormat;
            }

            @Override
            public VertexFormat.Mode mode() {
                return mode;
            }
        };
    }

    void draw(MeshData mesh, RenderTarget target, boolean ownMatrices, RenderPipeline pipeline) {
        if (!ownMatrices) {
            McVertexBuilder.drawPass(mesh, target, pipeline, this::applyUniforms);
            return;
        }
        McModelViewStack.push();
        RenderSystem.getModelViewStack().set(modelView != null ? modelView : IDENTITY);
        McProjection.State savedProjection = McProjection.save();
        RenderSystem.setProjectionMatrix(projection != null ? projection : IDENTITY, RenderSystem.getProjectionType());
        try {
            McVertexBuilder.drawPass(mesh, target, pipeline, this::applyUniforms);
        } finally {
            McProjection.restore(savedProjection);
            McModelViewStack.pop();
        }
    }

    private record PipelineKey(McRenderPipeline pipeline, String uniforms) {
    }

    RenderPipeline pipeline(McRenderPipeline pipeline) {
        String uniforms = matrixUniforms.keySet() + "|" + floatUniforms.keySet() + "|"
                + intUniforms.keySet() + "|" + samplers.keySet();
        return pipelines.computeIfAbsent(new PipelineKey(pipeline, uniforms),
                key -> compile(key.pipeline().topology, key.pipeline().state));
    }

    private RenderPipeline levelPipeline(VertexFormat.Mode mode) {
        return pipeline(levelPipelines.computeIfAbsent(mode, key -> McRenderPipeline.builder(this, key).build()));
    }

    private void applyUniforms(RenderPass pass) {
        for (int unit = 0; unit < SHADER_TEXTURE_UNITS; unit++) {
            GpuTexture texture = RenderSystem.getShaderTexture(unit);
            if (texture != null) {
                pass.bindSampler("Sampler" + unit, texture);
            }
        }
        matrixUniforms.forEach(pass::setUniform);
        floatUniforms.forEach(pass::setUniform);
        intUniforms.forEach(pass::setUniform);
        samplers.forEach((sampler, texture) -> {
            if (texture != null) {
                pass.bindSampler(sampler, texture);
            }
        });
    }

    private RenderPipeline compile(VertexFormat.Mode mode, McRenderPipeline.State state) {
        RenderPipeline.Builder builder = McRenderPipeline.vanillaBuilder(name, vertexFormat, mode, state)
                .withShaderDefine(MAT3_AS_MAT4)
                .withUniform("ModelViewMat", UniformType.MATRIX4X4)
                .withUniform("ProjMat", UniformType.MATRIX4X4)
                .withUniform("GameTime", UniformType.FLOAT);
        Set<String> declaredSamplers = new HashSet<>();
        for (int unit = 0; unit < SHADER_TEXTURE_UNITS; unit++) {
            declaredSamplers.add("Sampler" + unit);
            builder.withSampler("Sampler" + unit);
        }
        matrixUniforms.keySet().forEach(uniform -> builder.withUniform(uniform, UniformType.MATRIX4X4));
        floatUniforms.forEach((uniform, values) -> builder.withUniform(uniform, switch (values.length) {
            case 1 -> UniformType.FLOAT;
            case 2 -> UniformType.VEC2;
            case 3 -> UniformType.VEC3;
            default -> UniformType.VEC4;
        }));
        intUniforms.keySet().forEach(uniform -> builder.withUniform(uniform, UniformType.INT));
        samplers.keySet().forEach(sampler -> {
            if (declaredSamplers.add(sampler)) {
                builder.withSampler(sampler);
            }
        });
        return builder.build();
    }
}
*///?} elif >=1.21.2 {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.AbstractUniform;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.ShaderProgram;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL14;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;

@Bridge
public final class McShaderProgram {
    private final VertexFormat vertexFormat;
    private final boolean alphaBlend;
    private final ShaderProgram program;

    private McShaderProgram(String name, VertexFormat vertexFormat, boolean alphaBlend) throws Exception {
        this.vertexFormat = vertexFormat;
        this.alphaBlend = alphaBlend;
        this.program = new ShaderProgram(
                McIdentifier.create("minecraft", "core/" + name),
                vertexFormat,
                ShaderDefines.EMPTY
        );
        Minecraft.getInstance().getShaderManager().getProgramForLoading(program);
    }

    public static McShaderProgram core(String name, VertexFormat vertexFormat, boolean alphaBlend) throws Exception {
        return new McShaderProgram(name, vertexFormat, alphaBlend);
    }

    public void reload() throws Exception {
        Minecraft.getInstance().getShaderManager().getProgramForLoading(program);
    }

    public VertexFormat vertexFormat() {
        return vertexFormat;
    }

    public void setUniform(String name, float value) {
        uniform(name).set(value);
    }

    public void setUniform(String name, int value) {
        uniform(name).set(value);
    }

    public void setUniform(String name, float x, float y, float z) {
        uniform(name).set(x, y, z);
    }

    public void setUniform(String name, float[] values) {
        uniform(name).set(values);
    }

    public void setUniform(String name, Matrix3f matrix) {
        uniform(name).set(matrix);
    }

    public void setUniform(String name, Matrix4f matrix) {
        uniform(name).set(matrix);
    }

    public void setSampler(String name, RenderTarget target) {
        compiled().bindSampler(name, McRenderTarget.colorTextureId(target));
    }

    public void setDepthSampler(String name, RenderTarget target) {
        compiled().bindSampler(name, McRenderTarget.depthTextureId(target));
    }

    public void setModelViewMatrix(Matrix4f matrix) {
        Uniform uniform = compiled().MODEL_VIEW_MATRIX;
        if (uniform != null) {
            uniform.set(matrix);
        }
    }

    public void setProjectionMatrix(Matrix4f matrix) {
        Uniform uniform = compiled().PROJECTION_MATRIX;
        if (uniform != null) {
            uniform.set(matrix);
        }
    }

    boolean alphaBlend() {
        return alphaBlend;
    }

    void apply() {
        applyBlend();
        compiled().apply();
    }

    void use() {
        applyBlend();
        RenderSystem.setShader(program);
    }

    void clear() {
        compiled().clear();
    }

    public RenderType renderType(String name, VertexFormat.Mode mode, int bufferSize,
                                 ResourceLocation... textures) {
        RenderStateShard.MultiTextureStateShard.Builder texture =
                RenderStateShard.MultiTextureStateShard.builder();
        for (ResourceLocation location : textures) {
            texture.add(location, false, false);
        }
        return RenderType.create(name, vertexFormat, mode, bufferSize, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(program))
                        .setTextureState(texture.build())
                        .createCompositeState(false));
    }

    private AbstractUniform uniform(String name) {
        return compiled().safeGetUniform(name);
    }

    private void applyBlend() {
        if (alphaBlend) {
            McGlState.enableBlend();
            McGlState.blendEquation(GL14.GL_FUNC_ADD);
            McGlState.blendFunc(McBlendFactor.SRC_ALPHA, McBlendFactor.ONE_MINUS_SRC_ALPHA);
        }
    }

    private CompiledShaderProgram compiled() {
        CompiledShaderProgram compiled = Minecraft.getInstance().getShaderManager().getProgram(program);
        if (compiled == null) {
            throw new IllegalStateException("Shader program failed to compile: " + program.configId());
        }
        return compiled;
    }
}
*///?} else {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.AbstractUniform;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;

@Bridge
public final class McShaderProgram {
    private final String name;
    private final VertexFormat vertexFormat;
    private final boolean alphaBlend;
    private ShaderInstance instance;

    private McShaderProgram(String name, VertexFormat vertexFormat, boolean alphaBlend) throws Exception {
        this.name = name;
        this.vertexFormat = vertexFormat;
        this.alphaBlend = alphaBlend;
        this.instance = compile();
    }

    public static McShaderProgram core(String name, VertexFormat vertexFormat, boolean alphaBlend) throws Exception {
        return new McShaderProgram(name, vertexFormat, alphaBlend);
    }

    public void reload() throws Exception {
        instance.close();
        instance = compile();
    }

    private ShaderInstance compile() throws Exception {
        return new ShaderInstance(Minecraft.getInstance().getResourceManager(), name, vertexFormat);
    }

    public VertexFormat vertexFormat() {
        return vertexFormat;
    }

    public void setUniform(String name, float value) {
        uniform(name).set(value);
    }

    public void setUniform(String name, int value) {
        uniform(name).set(value);
    }

    public void setUniform(String name, float x, float y, float z) {
        uniform(name).set(x, y, z);
    }

    public void setUniform(String name, float[] values) {
        uniform(name).set(values);
    }

    public void setUniform(String name, Matrix3f matrix) {
        uniform(name).set(matrix);
    }

    public void setUniform(String name, Matrix4f matrix) {
        uniform(name).set(matrix);
    }

    public void setSampler(String name, RenderTarget target) {
        instance.setSampler(name, McRenderTarget.colorTextureId(target));
    }

    public void setDepthSampler(String name, RenderTarget target) {
        instance.setSampler(name, McRenderTarget.depthTextureId(target));
    }

    public void setModelViewMatrix(Matrix4f matrix) {
        Uniform uniform = instance.MODEL_VIEW_MATRIX;
        if (uniform != null) {
            uniform.set(matrix);
        }
    }

    public void setProjectionMatrix(Matrix4f matrix) {
        Uniform uniform = instance.PROJECTION_MATRIX;
        if (uniform != null) {
            uniform.set(matrix);
        }
    }

    boolean alphaBlend() {
        return alphaBlend;
    }

    void apply() {
        instance.apply();
    }

    void use() {
        RenderSystem.setShader(() -> instance);
    }

    void clear() {
        instance.clear();
    }

    public RenderType renderType(String name, VertexFormat.Mode mode, int bufferSize,
                                 ResourceLocation... textures) {
        RenderStateShard.MultiTextureStateShard.Builder texture =
                RenderStateShard.MultiTextureStateShard.builder();
        for (ResourceLocation location : textures) {
            texture.add(location, false, false);
        }
        return RenderType.create(name, vertexFormat, mode, bufferSize, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(() -> instance))
                        .setTextureState(texture.build())
                        .createCompositeState(false));
    }

    private AbstractUniform uniform(String name) {
        return instance.safeGetUniform(name);
    }
}
*///?}
