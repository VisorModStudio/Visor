package org.vmstudio.visor.core.client.render.helpers;

import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderPipeline;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McVertexBuilder;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import org.joml.Matrix4f;

public class RenderShaderHelper {
    private RenderShaderHelper() {
        throw new UnsupportedOperationException("This is an utility class and cannot be instantiated");
    }


    private static final double[] POS_X = { -1.0,  1.0, -1.0,  1.0 };
    private static final double[] POS_Y = { -1.0, -1.0,  1.0,  1.0 };
    private static final float[]  UV_U   = {  0.0F,  1.0F,  0.0F,  1.0F };
    private static final float[]  UV_V   = {  0.0F,  0.0F,  1.0F,  1.0F };

    // a TRIANGLE_STRIP pipeline
    public static void renderFullscreenQuad(McRenderPipeline pipeline) {
        McVertexBuilder buf = McVertexBuilder.get().begin(pipeline);
        for (int i = 0; i < 4; i++) {
            putFullscreenVertex(buf, pipeline.format(), i);
        }
        buf.draw();
    }

    // a QUADS pipeline
    public static void renderQuad(McRenderPipeline pipeline,
                                  Matrix4f matrix,
                                  float x0,
                                  float y,
                                  float z0,
                                  float x1,
                                  float z1) {
        VertexFormat format = pipeline.format();
        McVertexBuilder buf = McVertexBuilder.get().begin(pipeline);

        putQuadVertex(buf, format, matrix, x0, y, z0, 0.0F, 0.0F);
        putQuadVertex(buf, format, matrix, x1, y, z0, 1.0F, 0.0F);
        putQuadVertex(buf, format, matrix, x1, y, z1, 1.0F, 1.0F);
        putQuadVertex(buf, format, matrix, x0, y, z1, 0.0F, 1.0F);

        buf.draw();
    }

    private static void putFullscreenVertex(McVertexBuilder buf, VertexFormat format, int index) {
        var vertex = buf.vertex(POS_X[index], POS_Y[index], 0.0);
        if (format == DefaultVertexFormat.POSITION_TEX) {
            vertex.uv(UV_U[index], UV_V[index]).endVertex();
        } else if (format == DefaultVertexFormat.POSITION_TEX_COLOR) {
            vertex.uv(UV_U[index], UV_V[index])
                    .color(255, 255, 255, 255)
                    .endVertex();
        } else {
            throw new IllegalArgumentException("fullscreen quad: unsupported vertex format " + format);
        }
    }

    private static void putQuadVertex(McVertexBuilder buf,
                                      VertexFormat format,
                                      Matrix4f matrix,
                                      float x,
                                      float y,
                                      float z,
                                      float u,
                                      float v) {
        var vertex = buf.vertex(matrix, x, y, z);
        if (format == DefaultVertexFormat.POSITION) {
            vertex.endVertex();
        } else if (format == DefaultVertexFormat.POSITION_TEX) {
            vertex.uv(u, v).endVertex();
        } else if (format == DefaultVertexFormat.POSITION_TEX_COLOR) {
            vertex.uv(u, v)
                    .color(255, 255, 255, 255)
                    .endVertex();
        } else {
            throw new IllegalArgumentException("textured quad: unsupported vertex format " + format);
        }
    }
}
