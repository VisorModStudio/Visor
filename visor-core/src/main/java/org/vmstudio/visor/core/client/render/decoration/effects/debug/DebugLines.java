package org.vmstudio.visor.core.client.render.decoration.effects.debug;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderPipeline;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McShaders;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McVertexBuilder;


public class DebugLines {
    private static final McRenderPipeline PIPELINE = McRenderPipeline
            .builder(McShaders.Core.POSITION_COLOR,
                    DefaultVertexFormat.POSITION_COLOR_NORMAL,
                    PrimitiveTopology.QUADS)
            .withDefaultBlend()
            .withoutDepthTest()
            .withCull(false)
            .build();

    private static final AtumColor X_COLOR = AtumColor.immutable(235, 64, 52);
    private static final AtumColor Y_COLOR = AtumColor.immutable(64, 235, 90);
    private static final AtumColor Z_COLOR = AtumColor.immutable(66, 135, 245);

    private final Matrix4f pose;
    private final Vec3 cameraPos;

    @Nullable
    private McVertexBuilder builder;

    DebugLines(@NotNull Matrix4f pose, @NotNull Vec3 cameraPos) {
        this.pose = pose;
        this.cameraPos = cameraPos;
    }

    void axes(@NotNull Vec3 center, float length, float halfThick,
              @NotNull Vec3 dirX, @NotNull Vec3 dirY, @NotNull Vec3 dirZ) {
        beam(center, center.add(dirX.scale(length)), halfThick, X_COLOR);
        beam(center, center.add(dirY.scale(length)), halfThick, Y_COLOR);
        beam(center, center.add(dirZ.scale(length)), halfThick, Z_COLOR);
    }

    void beam(@NotNull Vec3 from, @NotNull Vec3 to, float halfThick, @NotNull AtumColor color) {
        Vec3 start = from.subtract(cameraPos);
        Vec3 end = to.subtract(cameraPos);
        Vec3 forward = end.subtract(start);
        double len = forward.length();
        if (len < 1.0e-6) {
            return;
        }
        forward = forward.scale(1.0 / len);

        Vec3 ref = Math.abs(forward.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = forward.cross(ref).normalize().scale(halfThick);
        Vec3 up = right.cross(forward).normalize().scale(halfThick);

        Vec3 s0 = start.add(right).add(up);
        Vec3 s1 = start.subtract(right).add(up);
        Vec3 s2 = start.subtract(right).subtract(up);
        Vec3 s3 = start.add(right).subtract(up);
        Vec3 e0 = end.add(right).add(up);
        Vec3 e1 = end.subtract(right).add(up);
        Vec3 e2 = end.subtract(right).subtract(up);
        Vec3 e3 = end.add(right).subtract(up);

        // cull is disabled, so winding does not matter
        quad(s0, s1, s2, s3, color);
        quad(e0, e1, e2, e3, color);
        quad(s0, s3, e3, e0, color);
        quad(s1, s0, e0, e1, color);
        quad(s2, s1, e1, e2, color);
        quad(s3, s2, e2, e3, color);
    }

    void draw() {
        if (builder != null) {
            builder.draw();
        }
    }

    private void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, AtumColor color) {
        if (builder == null) {
            builder = McVertexBuilder.get().begin(PIPELINE);
        }
        vertex(a, color);
        vertex(b, color);
        vertex(c, color);
        vertex(d, color);
    }

    private void vertex(Vec3 p, AtumColor color) {
        builder.vertex(pose, (float) p.x, (float) p.y, (float) p.z)
                .color(color.getRedInt(), color.getGreenInt(), color.getBlueInt(), 255)
                .normal(0f, 1f, 0f)
                .endVertex();
    }
}
