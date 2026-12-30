package org.vmstudio.visor.api.compatibility.multiversion.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

import java.util.List;
import java.util.Optional;
//? if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?} else {
/*import net.minecraft.client.renderer.RenderType;
*///?}
//? if >=1.21.6 {
import net.minecraft.client.renderer.GameRenderer;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McModelViewStack;
//?}
//? if >=1.21.6 && <26.2 {
/*import net.minecraft.client.renderer.fog.FogRenderer;
*///?}
//? if >=26.2 {
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McFog;
//?}
//? if >=26.1 {
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?}

/**
 * Cross-version facade over [GuiGraphics; GuiGraphicsExtractor],
 * additionally handles frame rendering
 */
@Facade
@Environment(EnvType.CLIENT)
public final class McGuiGraphics {
    private McGuiGraphics() {
    }

    // ------- FRAME -------

    public static GuiGraphicsExtractor begin() {
        return begin(-1, -1);
    }



    public static GuiGraphicsExtractor begin(int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26.1 {
        //? if >=26.2 {
        GuiRenderState guiRenderState = minecraft.gameRenderer.gameRenderState().guiRenderState;
        //?} else {
        /*GuiRenderState guiRenderState = minecraft.gameRenderer.getGameRenderState().guiRenderState;
        *///?}
        guiRenderState.reset();
        return new GuiGraphicsExtractor(minecraft, guiRenderState, mouseX, mouseY);
        //?} elif >=1.21.11 {
        /*GameRenderer gameRenderer = minecraft.gameRenderer;
        gameRenderer.guiRenderState.reset();
        return new GuiGraphics(minecraft, gameRenderer.guiRenderState, mouseX, mouseY);
        *///?} elif >=1.21.6 {
        /*GameRenderer gameRenderer = minecraft.gameRenderer;
        gameRenderer.guiRenderState.reset();
        return new GuiGraphics(minecraft, gameRenderer.guiRenderState);
        *///?} else {
        /*return new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
        *///?}
    }

    public static void end(GuiGraphicsExtractor guiGraphics) {
        //? if >=26.1 {
        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer gameRenderer = minecraft.gameRenderer;
        //? if >=26.2 {
        WindowRenderState windowState = gameRenderer.gameRenderState().windowRenderState;
        McFog.State fog = McFog.save();
        McFog.disable();
        //?} else {
        /*WindowRenderState windowState = gameRenderer.getGameRenderState().windowRenderState;
        *///?}
        Window window = minecraft.getWindow();
        int width = windowState.width;
        int height = windowState.height;
        int guiScale = windowState.guiScale;
        boolean uiLightmap = gameRenderer.useUiLightmap;
        windowState.width = window.getWidth();
        windowState.height = window.getHeight();
        windowState.guiScale = window.getGuiScale();
        gameRenderer.useUiLightmap = true;
        McModelViewStack.push();
        McModelViewStack.identity();
        try {
            //? if >=26.2 {
            gameRenderer.guiRenderer.render();
            //?} else {
            /*gameRenderer.guiRenderer.render(gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
            *///?}
        } finally {
            //? if >=26.2 {
            McFog.restore(fog);
            //?}
            McModelViewStack.pop();
            gameRenderer.useUiLightmap = uiLightmap;
            windowState.width = width;
            windowState.height = height;
            windowState.guiScale = guiScale;
        }
        gameRenderer.guiRenderer.endFrame();
        //?} elif >=1.21.6 {
        /*GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        McModelViewStack.push();
        McModelViewStack.identity();
        try {
            gameRenderer.guiRenderer.render(gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
        } finally {
            McModelViewStack.pop();
        }
        gameRenderer.guiRenderer.incrementFrameNumber();
        *///?} else {
        /*guiGraphics.flush();
        *///?}
    }

    public static void nextStratum(GuiGraphicsExtractor guiGraphics) {
        //? if >=1.21.6 {
        guiGraphics.nextStratum();
        //?}
    }

    public static void drawManaged(GuiGraphicsExtractor guiGraphics, Runnable draw) {
        //? if >=1.21.2 {
        draw.run();
        //?} else {
        /*guiGraphics.drawManaged(draw);
        *///?}
    }

    // ------- POSE -------

    public static void pushPose(GuiGraphicsExtractor guiGraphics) {
        //? if >=1.21.6 {
        guiGraphics.pose().pushMatrix();
        //?} else {
        /*guiGraphics.pose().pushPose();
        *///?}
    }

    public static void popPose(GuiGraphicsExtractor guiGraphics) {
        //? if >=1.21.6 {
        guiGraphics.pose().popMatrix();
        //?} else {
        /*guiGraphics.pose().popPose();
        *///?}
    }

    public static void translate(GuiGraphicsExtractor guiGraphics, float x, float y) {
        //? if >=1.21.6 {
        guiGraphics.pose().translate(x, y);
        //?} else {
        /*guiGraphics.pose().translate(x, y, 0.0F);
        *///?}
    }

    public static void scale(GuiGraphicsExtractor guiGraphics, float x, float y) {
        //? if >=1.21.6 {
        guiGraphics.pose().scale(x, y);
        //?} else {
        /*guiGraphics.pose().scale(x, y, 1.0F);
        *///?}
    }

    public static Matrix4f poseMatrix(GuiGraphicsExtractor guiGraphics) {
        //? if >=1.21.6 {
        var pose = guiGraphics.pose();
        return new Matrix4f(
                pose.m00, pose.m01, 0.0F, 0.0F,
                pose.m10, pose.m11, 0.0F, 0.0F,
                0.0F, 0.0F, 1.0F, 0.0F,
                pose.m20, pose.m21, 0.0F, 1.0F);
        //?} else {
        /*return new Matrix4f(guiGraphics.pose().last().pose());
        *///?}
    }


    // ------- TEXTURES -------

    public static void blit(GuiGraphicsExtractor guiGraphics, Identifier texture,
                            int x, int y, int width, int height,
                            float u, float v, int uWidth, int vHeight,
                            int textureWidth, int textureHeight) {
        //? if >=1.21.6 {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height,
                uWidth, vHeight, textureWidth, textureHeight);
        //?} elif >=1.21.2 {
        /*guiGraphics.blit(RenderType::guiTextured, texture, x, y, u, v, width, height,
                uWidth, vHeight, textureWidth, textureHeight);
        *///?} else {
        /*guiGraphics.blit(texture, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight);
        *///?}
    }

    public static void blit(GuiGraphicsExtractor guiGraphics, Identifier texture,
                            int x, int y, float u, float v,
                            int width, int height, int textureWidth, int textureHeight) {
        //? if >=1.21.6 {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        //?} elif >=1.21.2 {
        /*guiGraphics.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?} else {
        /*guiGraphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?}
    }

    public static void renderOutline(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int color) {
        //? if >=26.1 {
        guiGraphics.outline(x, y, width, height, color);
        //?} elif >=1.21.9 && <1.21.11 {
        /*guiGraphics.submitOutline(x, y, width, height, color);
        *///?} else {
        /*guiGraphics.renderOutline(x, y, width, height, color);
        *///?}
    }

    public static void fillGuiOverlay(GuiGraphicsExtractor guiGraphics, int x0, int y0, int x1, int y1, int color) {
        //? if >=1.21.6 {
        guiGraphics.fill(RenderPipelines.GUI, x0, y0, x1, y1, color);
        //?} else {
        /*guiGraphics.fill(RenderType.guiOverlay(), x0, y0, x1, y1, color);
        *///?}
    }

    public static void fillTextHighlight(GuiGraphicsExtractor guiGraphics, int x0, int y0, int x1, int y1, int color) {
        //? if >=1.21.6 {
        guiGraphics.fill(RenderPipelines.GUI_TEXT_HIGHLIGHT, x0, y0, x1, y1, color);
        //?} else {
        /*guiGraphics.fill(RenderType.guiTextHighlight(), x0, y0, x1, y1, color);
        *///?}
    }


    // ------- TEXT -------

    public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, String text,
                                  int x, int y, int color) {
        drawString(guiGraphics, font, text, x, y, color, true);
    }

    public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, String text,
                                  int x, int y, int color, boolean dropShadow) {
        //? if >=26.1 {
        guiGraphics.text(font, text, x, y, color, dropShadow);
        //?} else {
        /*guiGraphics.drawString(font, text, x, y, color, dropShadow);
        *///?}
    }

    public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, Component text,
                                  int x, int y, int color) {
        drawString(guiGraphics, font, text, x, y, color, true);
    }

    public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, Component text,
                                  int x, int y, int color, boolean dropShadow) {
        //? if >=26.1 {
        guiGraphics.text(font, text, x, y, color, dropShadow);
        //?} else {
        /*guiGraphics.drawString(font, text, x, y, color, dropShadow);
        *///?}
    }

    public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, FormattedCharSequence text,
                                  int x, int y, int color) {
        drawString(guiGraphics, font, text, x, y, color, true);
    }

    public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, FormattedCharSequence text,
                                  int x, int y, int color, boolean dropShadow) {
        //? if >=26.1 {
        guiGraphics.text(font, text, x, y, color, dropShadow);
        //?} else {
        /*guiGraphics.drawString(font, text, x, y, color, dropShadow);
        *///?}
    }

    public static void drawCenteredString(GuiGraphicsExtractor guiGraphics, Font font, String text,
                                          int centerX, int y, int color) {
        //? if >=26.1 {
        guiGraphics.centeredText(font, text, centerX, y, color);
        //?} else {
        /*guiGraphics.drawCenteredString(font, text, centerX, y, color);
        *///?}
    }

    public static void drawCenteredString(GuiGraphicsExtractor guiGraphics, Font font, Component text,
                                          int centerX, int y, int color) {
        //? if >=26.1 {
        guiGraphics.centeredText(font, text, centerX, y, color);
        //?} else {
        /*guiGraphics.drawCenteredString(font, text, centerX, y, color);
        *///?}
    }

    public static void renderTooltip(GuiGraphicsExtractor guiGraphics, Font font,
                                     List<Component> lines, int x, int y) {
        //? if >=1.21.6 {
        guiGraphics.setTooltipForNextFrame(font, lines, Optional.empty(), x, y);
        //?} else {
        /*guiGraphics.renderTooltip(font, lines, Optional.empty(), x, y);
        *///?}
    }


    // ------- ITEMS -------

    public static void renderItem(GuiGraphicsExtractor guiGraphics, ItemStack itemStack, int x, int y) {
        //? if >=26.1 {
        guiGraphics.item(itemStack, x, y);
        //?} else {
        /*guiGraphics.renderItem(itemStack, x, y);
        *///?}
    }

    public static void renderItemDecorations(GuiGraphicsExtractor guiGraphics, Font font,
                                             ItemStack itemStack, int x, int y) {
        //? if >=26.1 {
        guiGraphics.itemDecorations(font, itemStack, x, y);
        //?} else {
        /*guiGraphics.renderItemDecorations(font, itemStack, x, y);
        *///?}
    }

    public static void renderItemDecorations(GuiGraphicsExtractor guiGraphics, Font font,
                                             ItemStack itemStack, int x, int y, @Nullable String countText) {
        //? if >=26.1 {
        guiGraphics.itemDecorations(font, itemStack, x, y, countText);
        //?} else {
        /*guiGraphics.renderItemDecorations(font, itemStack, x, y, countText);
        *///?}
    }
}
