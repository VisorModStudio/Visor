package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import org.lwjgl.opengl.GL11;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;
//? if >=1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import org.jetbrains.annotations.ApiStatus;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.framework.MultiversionLib;

import java.util.function.BiConsumer;
//? if >=26.1 {
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import java.util.Optional;
//?} else {
/*import com.mojang.blaze3d.platform.DepthTestFunction;
*///?}
//? if >=26.2 {
import com.mojang.renderpearl.api.GpuFormat;
//?}
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
*///?}

/**
 * Cross-version bridge over the rendering pipeline
 */
@Bridge
public final class McRenderPipeline {
    final McShaders.Core core;
    final McShaderProgram program;
    final VertexFormat format;
    final PrimitiveTopology topology;
    final State state;
    final boolean ownMatrices;
    //? if >=1.21.5 {
    private static volatile BiConsumer<RenderPipeline, McShaders.Core> compileListener = (pipeline, shader) -> {};
    private static int compiledCount;
    private RenderPipeline compiled;
    //?}

    private McRenderPipeline(Builder builder) {
        this.core = builder.core;
        this.program = builder.program;
        this.format = builder.format;
        this.topology = builder.topology;
        this.ownMatrices = builder.ownMatrices;
        this.state = new State(builder.blend,
                builder.sourceRgb, builder.destinationRgb, builder.sourceAlpha, builder.destinationAlpha,
                builder.depthTest, builder.depthFunction, builder.depthWrite,
                builder.cull, builder.colorWrite, builder.alphaWrite);
    }

    public static Builder builder(McShaders.Core shader, VertexFormat format, PrimitiveTopology topology) {
        return new Builder(shader, null, format, topology);
    }

    public static Builder builder(McShaderProgram program, PrimitiveTopology topology) {
        return new Builder(null, program, program.vertexFormat(), topology);
    }

    public VertexFormat format() {
        return format;
    }

    public PrimitiveTopology topology() {
        return topology;
    }

    record State(boolean blend,
                 McBlendFactor sourceRgb, McBlendFactor destinationRgb,
                 McBlendFactor sourceAlpha, McBlendFactor destinationAlpha,
                 boolean depthTest, int depthFunction, boolean depthWrite,
                 boolean cull, boolean colorWrite, boolean alphaWrite) {
    }

    //? if >=1.21.5 {
    RenderPipeline compiled() {
        if (program != null) {
            return program.pipeline(this);
        }
        if (compiled == null) {
            compiled = McShaders.compile(core, format, topology, state);
            compileListener.accept(compiled, core);
        }
        return compiled;
    }

    @ApiStatus.Internal
    public static void setCompileListener(BiConsumer<RenderPipeline, McShaders.Core> listener) {
        compileListener = listener;
    }

    void draw(MeshData mesh, RenderTarget target) {
        if (program != null) {
            program.draw(mesh, target, ownMatrices, compiled());
        } else {
            McVertexBuilder.drawPass(mesh, target, compiled(), pass -> McShaders.applyUniforms(pass, core));
        }
    }

    static RenderPipeline.Builder vanillaBuilder(String shader, VertexFormat format, PrimitiveTopology topology,
                                                 State state) {
        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withLocation(McIdentifier.create(MultiversionLib.MOD_ID, "pipeline/" + shader + '_' + compiledCount++))
                .withVertexShader("core/" + shader)
                .withFragmentShader("core/" + shader);
        //? if >=26.2 {
        builder.withVertexBinding(0, format)
                .withPrimitiveTopology(topology);
        //?} else {
        /*builder.withVertexFormat(format, topology);
        *///?}
        //? if >=26.1 {
        builder.withDepthStencilState(depthStencilState(state))
                .withCull(state.cull())
                .withColorTargetState(colorTargetState(state, state.blend() ? blendFunction(state) : null));
        //?} else {
        /*builder.withDepthTestFunction(depthTestFunction(state))
                .withDepthWrite(state.depthWrite())
                .withCull(state.cull())
                .withColorWrite(state.colorWrite(), state.alphaWrite());
        if (state.blend()) {
            builder.withBlend(blendFunction(state));
        } else {
            builder.withoutBlend();
        }
        *///?}
        return builder;
    }

    private static BlendFunction blendFunction(State state) {
        return new BlendFunction(
                state.sourceRgb().toSource(), state.destinationRgb().toDestination(),
                state.sourceAlpha().toSource(), state.destinationAlpha().toDestination());
    }

    //? if >=26.1 {
    private static Optional<DepthStencilState> depthStencilState(State state) {
        if (!state.depthTest() || state.depthFunction() == GL11.GL_ALWAYS) {
            return Optional.empty();
        }
        CompareOp depthTest = switch (state.depthFunction()) {
            case GL11.GL_EQUAL -> CompareOp.EQUAL;
            //? if >=26.2 {
            case GL11.GL_LESS -> CompareOp.GREATER_THAN;
            case GL11.GL_GREATER -> CompareOp.LESS_THAN;
            default -> CompareOp.GREATER_THAN_OR_EQUAL;
            //?} else {
            /*case GL11.GL_LESS -> CompareOp.LESS_THAN;
            case GL11.GL_GREATER -> CompareOp.GREATER_THAN;
            default -> CompareOp.LESS_THAN_OR_EQUAL;
            *///?}
        };
        return Optional.of(new DepthStencilState(depthTest, state.depthWrite()));
    }

    private static ColorTargetState colorTargetState(State state, BlendFunction blend) {
        int writeMask = (state.colorWrite() ? ColorTargetState.WRITE_COLOR : ColorTargetState.WRITE_NONE)
                | (state.alphaWrite() ? ColorTargetState.WRITE_ALPHA : ColorTargetState.WRITE_NONE);
        //? if >=26.2 {
        return new ColorTargetState(Optional.ofNullable(blend), GpuFormat.RGBA8_UNORM, writeMask);
        //?} else {
        /*return new ColorTargetState(Optional.ofNullable(blend), writeMask);
        *///?}
    }
    //?} else {
    /*private static DepthTestFunction depthTestFunction(State state) {
        if (!state.depthTest()) {
            return DepthTestFunction.NO_DEPTH_TEST;
        }
        return switch (state.depthFunction()) {
            case GL11.GL_ALWAYS -> DepthTestFunction.NO_DEPTH_TEST;
            case GL11.GL_EQUAL -> DepthTestFunction.EQUAL_DEPTH_TEST;
            case GL11.GL_LESS -> DepthTestFunction.LESS_DEPTH_TEST;
            case GL11.GL_GREATER -> DepthTestFunction.GREATER_DEPTH_TEST;
            default -> DepthTestFunction.LEQUAL_DEPTH_TEST;
        };
    }
    *///?}
    //?} else {
    /*Applied apply() {
        Applied previous = new Applied(this,
                GlStateManager.BLEND.mode.enabled,
                GlStateManager.BLEND.srcRgb, GlStateManager.BLEND.dstRgb,
                GlStateManager.BLEND.srcAlpha, GlStateManager.BLEND.dstAlpha,
                GlStateManager.DEPTH.mode.enabled, GlStateManager.DEPTH.func, GlStateManager.DEPTH.mask,
                GlStateManager.CULL.enable.enabled,
                GlStateManager.COLOR_MASK.red, GlStateManager.COLOR_MASK.green,
                GlStateManager.COLOR_MASK.blue, GlStateManager.COLOR_MASK.alpha);
        if (state.blend()) {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(state.sourceRgb().glValue, state.destinationRgb().glValue,
                    state.sourceAlpha().glValue, state.destinationAlpha().glValue);
        } else {
            RenderSystem.disableBlend();
        }
        if (state.depthTest()) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(state.depthFunction());
        } else {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.depthMask(state.depthWrite());
        if (state.cull()) {
            RenderSystem.enableCull();
        } else {
            RenderSystem.disableCull();
        }
        RenderSystem.colorMask(state.colorWrite(), state.colorWrite(), state.colorWrite(), state.alphaWrite());
        if (program == null) {
            McShaders.bind(core);
        } else if (ownMatrices) {
            program.apply();
        } else {
            program.use();
        }
        return previous;
    }

    record Applied(McRenderPipeline pipeline, boolean blend,
                   int sourceRgb, int destinationRgb, int sourceAlpha, int destinationAlpha,
                   boolean depthTest, int depthFunction, boolean depthWrite, boolean cull,
                   boolean red, boolean green, boolean blue, boolean alpha) {
        void restore() {
            if (pipeline.program != null && pipeline.ownMatrices) {
                pipeline.program.clear();
            }
            if (blend) {
                RenderSystem.enableBlend();
            } else {
                RenderSystem.disableBlend();
            }
            RenderSystem.blendFuncSeparate(sourceRgb, destinationRgb, sourceAlpha, destinationAlpha);
            if (depthTest) {
                RenderSystem.enableDepthTest();
            } else {
                RenderSystem.disableDepthTest();
            }
            RenderSystem.depthFunc(depthFunction);
            RenderSystem.depthMask(depthWrite);
            if (cull) {
                RenderSystem.enableCull();
            } else {
                RenderSystem.disableCull();
            }
            RenderSystem.colorMask(red, green, blue, alpha);
        }
    }
    *///?}

    public static final class Builder {
        private final McShaders.Core core;
        private final McShaderProgram program;
        private final VertexFormat format;
        private final PrimitiveTopology topology;
        private boolean blend;
        private McBlendFactor sourceRgb = McBlendFactor.ONE;
        private McBlendFactor destinationRgb = McBlendFactor.ZERO;
        private McBlendFactor sourceAlpha = McBlendFactor.ONE;
        private McBlendFactor destinationAlpha = McBlendFactor.ZERO;
        private boolean depthTest = true;
        private int depthFunction = GL11.GL_LEQUAL;
        private boolean depthWrite = true;
        private boolean cull = true;
        private boolean colorWrite = true;
        private boolean alphaWrite = true;
        private boolean ownMatrices;

        private Builder(McShaders.Core core, McShaderProgram program, VertexFormat format, PrimitiveTopology topology) {
            this.core = core;
            this.program = program;
            this.format = format;
            this.topology = topology;
        }

        public Builder withBlend(McBlendFactor source, McBlendFactor destination) {
            return withBlend(source, destination, source, destination);
        }

        public Builder withBlend(McBlendFactor sourceRgb, McBlendFactor destinationRgb,
                                 McBlendFactor sourceAlpha, McBlendFactor destinationAlpha) {
            this.blend = true;
            this.sourceRgb = sourceRgb;
            this.destinationRgb = destinationRgb;
            this.sourceAlpha = sourceAlpha;
            this.destinationAlpha = destinationAlpha;
            return this;
        }

        public Builder withDefaultBlend() {
            return withBlend(McBlendFactor.SRC_ALPHA, McBlendFactor.ONE_MINUS_SRC_ALPHA,
                    McBlendFactor.ONE, McBlendFactor.ZERO);
        }

        public Builder withDepthTest(int function) {
            this.depthTest = true;
            this.depthFunction = function;
            return this;
        }

        public Builder withoutDepthTest() {
            this.depthTest = false;
            return this;
        }

        public Builder withDepthWrite(boolean write) {
            this.depthWrite = write;
            return this;
        }

        public Builder withCull(boolean cull) {
            this.cull = cull;
            return this;
        }

        public Builder withColorWrite(boolean color, boolean alpha) {
            this.colorWrite = color;
            this.alphaWrite = alpha;
            return this;
        }

        public Builder withOwnMatrices() {
            if (program == null) {
                throw new IllegalStateException("Own matrices need a shader program");
            }
            this.ownMatrices = true;
            return this;
        }

        public McRenderPipeline build() {
            if (program != null && program.alphaBlend()) {
                withBlend(McBlendFactor.SRC_ALPHA, McBlendFactor.ONE_MINUS_SRC_ALPHA);
            }
            return new McRenderPipeline(this);
        }
    }
}
