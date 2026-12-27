package org.vmstudio.visor.core.client.render.decoration.decorators.mainmenu;

import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McDrawInputs;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderPipeline;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McShaders;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McVertexBuilder;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.core.client.utils.ClientUtils;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

/**
 * Renders the play-area floor
 */
public final class VRMenuFloor {
    private static final Identifier floorTexture =
            McIdentifier.create(VRClientSettings.getMainMenuFloor());
    private static final McRenderPipeline PIPELINE = McRenderPipeline.builder(McShaders.Core.POSITION_TEX_COLOR,
                    DefaultVertexFormat.POSITION_TEX_COLOR, PrimitiveTopology.QUADS)
            .withDefaultBlend()
            .build();

    private VRMenuFloor() {
    }

    public static void render(PoseStack poseStack) {
        McVertexBuilder bufferbuilder = McVertexBuilder.get();
        Vector2f area = ClientUtils.getPlayAreaSize();

        for (int i = 0; i < 2; i++) {
            float width = area.x + i * 2;
            float length = area.y + i * 2;

            poseStack.pushPose();

            int r = 128, g = 128, b = 128;

            Matrix4f matrix4f = poseStack.last().pose();
            bufferbuilder.begin(PIPELINE);
            poseStack.translate(-width / 2.0F, 0.0F, -length / 2.0F);

            final int repeat = 4;

            bufferbuilder
                    .vertex(matrix4f, 0, 0.005f * -i, 0)
                    .uv(0, 0)
                    .color(r, g, b, 255).endVertex();
            bufferbuilder
                    .vertex(matrix4f, 0, 0.005f * -i, length)
                    .uv(0, repeat * length)
                    .color(r, g, b, 255).endVertex();
            bufferbuilder
                    .vertex(matrix4f, width, 0.005f * -i, length)
                    .uv(repeat * width, repeat * length)
                    .color(r, g, b, 255).endVertex();
            bufferbuilder
                    .vertex(matrix4f, width, 0.005f * -i, 0)
                    .uv(repeat * width, 0)
                    .color(r, g, b, 255).endVertex();

            bufferbuilder.draw(new McDrawInputs().texture(0, floorTexture));

            poseStack.popPose();
        }
    }
}
