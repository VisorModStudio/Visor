package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import com.mojang.blaze3d.systems.RenderSystem;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over the GL model-view stack.
 */
@Facade
public final class McModelViewStack {
    private McModelViewStack() {
    }

    public static void push() {
        //? if >=1.20.5 {
        RenderSystem.getModelViewStack().pushMatrix();
        //?} else {
        /*RenderSystem.getModelViewStack().pushPose();
        *///?}
    }

    public static void pop() {
        //? if >=1.20.5 {
        RenderSystem.getModelViewStack().popMatrix();
        //?} else {
        /*RenderSystem.getModelViewStack().popPose();
        *///?}
    }

    public static void identity() {
        //? if >=1.20.5 {
        RenderSystem.getModelViewStack().identity();
        //?} else {
        /*RenderSystem.getModelViewStack().setIdentity();
        *///?}
    }

    public static void translate(float x, float y, float z) {
        RenderSystem.getModelViewStack().translate(x, y, z);
    }

    public static void apply() {
        //? if <1.21.2 {
        /*RenderSystem.applyModelViewMatrix();
        *///?}
    }
}
