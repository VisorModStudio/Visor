package org.vmstudio.visor.api.compatibility.multiversion.render.device;

import org.lwjgl.opengl.GL11;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.21.5 {
import com.mojang.renderpearl.backend.opengl.GlStateManager;
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager;
*///?}
//? if <1.21.5 {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}

/**
 * Cross-version facade over [GlStateManager]
 */
@Facade
public final class McGlStateManager {
    private McGlStateManager() {
    }

    // ------- BLEND -------

    public static int blendSourceRgb() {
        //? if >=26.2 && <26.3 {
        /*return GlStateManager.BLEND[0].srcRgb;
        *///?} else {
        return GlStateManager.BLEND.srcRgb;
        //?}
    }

    public static int blendDestinationRgb() {
        //? if >=26.2 && <26.3 {
        /*return GlStateManager.BLEND[0].dstRgb;
        *///?} else {
        return GlStateManager.BLEND.dstRgb;
        //?}
    }

    public static int blendSourceAlpha() {
        //? if >=26.2 && <26.3 {
        /*return GlStateManager.BLEND[0].srcAlpha;
        *///?} else {
        return GlStateManager.BLEND.srcAlpha;
        //?}
    }

    public static int blendDestinationAlpha() {
        //? if >=26.2 && <26.3 {
        /*return GlStateManager.BLEND[0].dstAlpha;
        *///?} else {
        return GlStateManager.BLEND.dstAlpha;
        //?}
    }

    // ------- VIEWPORT -------

    public static void viewport(int x, int y, int width, int height) {
        //? if >=1.21.5 {
        GlStateManager._viewport(x, y, width, height);
        //?} else {
        /*RenderSystem.viewport(x, y, width, height);
        *///?}
    }

    // ------- SCISSOR -------

    public static void disableScissorTest() {
        GlStateManager._disableScissorTest();
    }

    // ------- STENCIL -------


    public static void stencilFunc(int function, int reference, int mask) {
        //? if >=1.21.5 {
        GL11.glStencilFunc(function, reference, mask);
        //?} else {
        /*RenderSystem.stencilFunc(function, reference, mask);
        *///?}
    }

    public static void stencilMask(int mask) {
        //? if >=1.21.5 {
        GL11.glStencilMask(mask);
        //?} else {
        /*RenderSystem.stencilMask(mask);
        *///?}
    }

    public static void stencilOp(int stencilFail, int depthFail, int pass) {
        //? if >=1.21.5 {
        GL11.glStencilOp(stencilFail, depthFail, pass);
        //?} else {
        /*RenderSystem.stencilOp(stencilFail, depthFail, pass);
        *///?}
    }

    public static void clearStencil(int value) {
        //? if >=1.21.5 {
        GL11.glClearStencil(value);
        //?} else {
        /*RenderSystem.clearStencil(value);
        *///?}
    }

    // ------- FRAME BUFFERS -------

    public static int genFramebuffer() {
        return GlStateManager.glGenFramebuffers();
    }

    public static void bindFramebuffer(int target, int framebufferId) {
        GlStateManager._glBindFramebuffer(target, framebufferId);
    }

    public static void blitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1,
                                       int dstX0, int dstY0, int dstX1, int dstY1,
                                       int mask, int filter) {
        GlStateManager._glBlitFrameBuffer(srcX0, srcY0, srcX1, srcY1,
                dstX0, dstY0, dstX1, dstY1, mask, filter);
    }
}
