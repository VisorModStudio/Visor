package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.vertex.BufferBuilder;
//? if >=26.2 {
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
//?} else {
/*import com.mojang.blaze3d.vertex.Tesselator;
*///?}
import com.mojang.renderpearl.api.vertex.VertexFormat;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix4f;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;
import org.vmstudio.visor.api.compatibility.multiversion.framework.MultiversionLib;

import java.util.function.Supplier;
//? if >=1.21.9 {
import org.joml.Vector3f;
//?}
//? if >=1.21.5 {
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;

import java.util.OptionalDouble;
//? if >=26.2 {
import java.util.Optional;
//?} else {
/*import java.util.OptionalInt;
*///?}
import java.util.function.Consumer;
//?} else {
/*import com.mojang.blaze3d.vertex.BufferUploader;
*///?}
//? if >=1.21.6 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.ScissorState;
//?}
//? if >=26.2 {
import com.mojang.renderpearl.api.commands.CommandEncoder;
//?}

/**
 * Cross-version bridge for drawing
 */
@Bridge
public final class McVertexBuilder {

    private static final McVertexBuilder INSTANCE = new McVertexBuilder();
    private static final McDrawInputs NO_INPUTS = new McDrawInputs();

    private static volatile BuilderGuard builderGuard = Supplier::get;

    private BufferBuilder builder;
    private McRenderPipeline pipeline;

    //? if >=26.2 {
    private ByteBufferBuilder scratch;
    //?}

    private McVertexBuilder() {
    }

    public static McVertexBuilder get() {
        //? if <1.21 {
        /*INSTANCE.builder = Tesselator.getInstance().getBuilder();
        *///?}
        return INSTANCE;
    }

    public McVertexBuilder begin(McRenderPipeline pipeline) {
        this.pipeline = pipeline;
        PrimitiveTopology mode = pipeline.topology;
        VertexFormat format = pipeline.format;
        //? if >=26.2 {
        if (scratch == null) {
            scratch = new ByteBufferBuilder(786432);
        }
        this.builder = builderGuard.create(() -> new BufferBuilder(scratch, mode, format));
        //?} elif >=1.21 {
        /*this.builder = builderGuard.create(() -> Tesselator.getInstance().begin(mode, format));
        *///?} else {
        /*this.builder.begin(mode, format);
        *///?}
        return this;
    }

    public McVertexBuilder vertex(Matrix4f matrix, float x, float y, float z) {
        //? if >=1.21 {
        builder.addVertex(matrix, x, y, z);
        //?} else {
        /*builder.vertex(matrix, x, y, z);
        *///?}
        return this;
    }

    public McVertexBuilder vertex(float x, float y, float z) {
        //? if >=1.21 {
        builder.addVertex(x, y, z);
        //?} else {
        /*builder.vertex(x, y, z);
        *///?}
        return this;
    }

    public McVertexBuilder vertex(double x, double y, double z) {
        return vertex((float) x, (float) y, (float) z);
    }

    public McVertexBuilder uv(float u, float v) {
        //? if >=1.21 {
        builder.setUv(u, v);
        //?} else {
        /*builder.uv(u, v);
        *///?}
        return this;
    }

    public McVertexBuilder color(int red, int green, int blue, int alpha) {
        //? if >=1.21 {
        builder.setColor(red, green, blue, alpha);
        //?} else {
        /*builder.color(red, green, blue, alpha);
        *///?}
        return this;
    }

    public McVertexBuilder color(float red, float green, float blue, float alpha) {
        //? if >=1.21 {
        builder.setColor(red, green, blue, alpha);
        //?} else {
        /*builder.color(red, green, blue, alpha);
        *///?}
        return this;
    }

    public McVertexBuilder normal(float x, float y, float z) {
        //? if >=1.21 {
        builder.setNormal(x, y, z);
        //?} else {
        /*builder.normal(x, y, z);
        *///?}
        return this;
    }

    public McVertexBuilder uv2(int packedLight) {
        //? if >=1.21 {
        builder.setLight(packedLight);
        //?} else {
        /*builder.uv2(packedLight);
        *///?}
        return this;
    }

    public McVertexBuilder overlayCoords(int packedOverlay) {
        //? if >=1.21 {
        builder.setOverlay(packedOverlay);
        //?} else {
        /*builder.overlayCoords(packedOverlay);
        *///?}
        return this;
    }

    public McVertexBuilder endVertex() {
        //? if <1.21 {
        /*builder.endVertex();
        *///?}
        return this;
    }

    public void draw() {
        draw(NO_INPUTS);
    }

    public void draw(McDrawInputs inputs) {
        McDrawInputs.Bound bound = inputs.bind();
        try {
            //? if >=1.21.5 {
            pipeline.draw(builder.buildOrThrow(), McRenderTarget.writeTarget());
            //?} else {
            /*McRenderPipeline.Applied previous = pipeline.apply();
            try {
                //? if >=1.21 {
                var mesh = builder.buildOrThrow();
                //?} else {
                /^var mesh = builder.end();
                ^///?}
                if (pipeline.ownMatrices) {
                    BufferUploader.draw(mesh);
                } else {
                    BufferUploader.drawWithShader(mesh);
                }
            } finally {
                previous.restore();
            }
            *///?}
        } finally {
            bound.restore();
        }
    }

    //? if >=1.21.5 {
    static void drawPass(MeshData mesh, RenderTarget target, RenderPipeline pipeline,
                         Consumer<RenderPass> uniforms) {
        try (mesh) {
            MeshData.DrawState state = mesh.drawState();
            //? if >=26.2 {
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            GpuBufferSlice vertices = encoder.transientMemory().uploadGpu(
                    mesh.vertexBuffer(), state.format().getVertexSize(), GpuBuffer.USAGE_VERTEX);
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(state.primitiveTopology());
            GpuBuffer indexBuffer = indices.getBuffer(state.indexCount());
            GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                    RenderSystem.getModelViewMatrixCopy(), McGlState.shaderColor(), new Vector3f(), new Matrix4f());
            try (RenderPass pass = encoder.createRenderPass(
                    () -> MultiversionLib.MOD_ID + " immediate draw",
                    target.getColorTextureView(), Optional.empty(),
                    target.getDepthTextureView(), OptionalDouble.empty())) {
                //? if >=26.3 {
                pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
                //?} else {
                /*pass.setPipeline(pipeline);
                *///?}
                ScissorState scissor = RenderSystem.getScissorStateForRenderTypeDraws();
                if (scissor.enabled()) {
                    int left = Math.max(0, scissor.x());
                    int bottom = Math.max(0, scissor.y());
                    int right = Math.min(target.width, scissor.x() + scissor.width());
                    int top = Math.min(target.height, scissor.y() + scissor.height());
                    if (left >= right || bottom >= top) {
                        return;
                    }
                    pass.enableScissor(left, bottom, right - left, top - bottom);
                }
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                uniforms.accept(pass);
                pass.setVertexBuffer(0, vertices);
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(state.indexCount(), 1, 0, 0, 0);
            }
            //?} else {
            /*GpuBuffer vertices = state.format().uploadImmediateVertexBuffer(mesh.vertexBuffer());
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(state.mode());
            GpuBuffer indexBuffer = indices.getBuffer(state.indexCount());
            //? if >=1.21.6 {
            //? if >=1.21.11 {
            GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                    RenderSystem.getModelViewMatrix(), McGlState.shaderColor(), new Vector3f(), new Matrix4f());
            //?} elif >=1.21.9 {
            /^GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                    RenderSystem.getModelViewMatrix(), McGlState.shaderColor(), new Vector3f(),
                    RenderSystem.getTextureMatrix(), RenderSystem.getShaderLineWidth());
            ^///?} else {
            /^GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                    RenderSystem.getModelViewMatrix(), McGlState.shaderColor(), RenderSystem.getModelOffset(),
                    RenderSystem.getTextureMatrix(), RenderSystem.getShaderLineWidth());
            ^///?}
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    () -> MultiversionLib.MOD_ID + " immediate draw",
                    target.getColorTextureView(), OptionalInt.empty(),
                    target.getDepthTextureView(), OptionalDouble.empty())) {
                pass.setPipeline(pipeline);
                ScissorState scissor = RenderSystem.getScissorStateForRenderTypeDraws();
                if (scissor.enabled()) {
                    pass.enableScissor(scissor.x(), scissor.y(), scissor.width(), scissor.height());
                }
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                uniforms.accept(pass);
                pass.setVertexBuffer(0, vertices);
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(0, 0, state.indexCount(), 1);
            }
            //?} else {
            /^try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    target.getColorTexture(), OptionalInt.empty(),
                    target.getDepthTexture(), OptionalDouble.empty())) {
                pass.setPipeline(pipeline);
                if (RenderSystem.SCISSOR_STATE.isEnabled()) {
                    pass.enableScissor(RenderSystem.SCISSOR_STATE);
                }
                uniforms.accept(pass);
                pass.setVertexBuffer(0, vertices);

                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(0, state.indexCount());
            }
            ^///?}
            *///?}
        }
    }
    //?}

    public BufferBuilder handle() {
        return builder;
    }

    @ApiStatus.Internal
    public static void setBuilderGuard(BuilderGuard guard) {
        builderGuard = guard;
    }

    @ApiStatus.Internal
    @FunctionalInterface
    public interface BuilderGuard {
        BufferBuilder create(Supplier<BufferBuilder> factory);
    }
}
