package org.vmstudio.visor.api.compatibility.multiversion.render.device;

import com.mojang.blaze3d.systems.RenderSystem;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=26.1 {
import com.mojang.renderpearl.backend.opengl.GlDevice;
//?}
//? if >=26.3 {
import com.mojang.renderpearl.frontend.FrontendGpuDevice;
//?}

/**
 * Cross-version facade over [GpuDevice]
 */
@Facade
public final class McGpuDevice {
    private McGpuDevice() {
    }

    public static boolean isOpenGl() {
        //? if >=26.3 {
        return "OpenGL".equals(RenderSystem.getDevice().getDeviceInfo().backendName());
        //?} elif >=26.2 {
        /*return RenderSystem.getDevice().backend instanceof GlDevice;
        *///?} else {
        /*return true;
        *///?}
    }

    //? if >=26.1 {
    public static GlDevice glDevice() {
        //? if >=26.3 {
        return (GlDevice) ((FrontendGpuDevice) RenderSystem.getDevice()).backend;
        //?} else {
        /*return (GlDevice) RenderSystem.getDevice().backend;
        *///?}
    }
    //?}

    public static String name() {
        //? if >=26.2 {
        return RenderSystem.getDevice().getDeviceInfo().name();
        //?} elif >=1.21.5 {
        /*return RenderSystem.getDevice().getRenderer();
        *///?} else {
        /*return com.mojang.blaze3d.platform.GlUtil.getRenderer();
        *///?}
    }

    public static int maxSupportedTextureSize() {
        //? if >=26.2 {
        return RenderSystem.getDevice().getDeviceInfo().limits().maxTextureSize();
        //?} elif >=1.21.5 {
        /*return RenderSystem.getDevice().getMaxTextureSize();
        *///?} else {
        /*return RenderSystem.maxSupportedTextureSize();
        *///?}
    }
}
