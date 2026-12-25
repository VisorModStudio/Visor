package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import com.mojang.blaze3d.systems.RenderSystem;
//? if >=1.21.5 {
import com.mojang.renderpearl.api.commands.RenderPass;
//?}
//? if >=1.21.6 {
import com.mojang.blaze3d.pipeline.RenderTarget;
//?}
//? if >=1.21.11 {
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
//?} elif >=1.21.6 {
/*import com.mojang.blaze3d.textures.GpuTextureView;
*///?} elif >=1.21.5 {
/*import com.mojang.blaze3d.textures.GpuTexture;
*///?}

//? if >=1.21.11 {
record McShaderTexture(GpuTextureView view, GpuSampler sampler) {

    private static final McShaderTexture[] UNITS = new McShaderTexture[12];

    static McShaderTexture of(Identifier location) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(location);
        return new McShaderTexture(texture.getTextureView(), texture.getSampler());
    }

    static McShaderTexture color(RenderTarget target) {
        GpuTextureView view = target.getColorTextureView();
        return view == null ? null : new McShaderTexture(view, McRenderTarget.sampler(target));
    }

    static McShaderTexture depth(RenderTarget target) {
        GpuTextureView view = target.getDepthTextureView();
        return view == null ? null : new McShaderTexture(view,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
    }

    static McShaderTexture unit(int unit) {
        return unit >= 0 && unit < UNITS.length ? UNITS[unit] : null;
    }

    static McShaderTexture setUnit(int unit, McShaderTexture texture) {
        McShaderTexture previous = UNITS[unit];
        UNITS[unit] = texture;
        return previous;
    }

    void bind(RenderPass pass, String name) {
        //? if >=26.3 {
        pass.setUniform(name, view, sampler);
        //?} else {
        /*pass.bindTexture(name, view, sampler);
        *///?}
    }
}
//?} elif >=1.21.6 {
/*record McShaderTexture(GpuTextureView view) {
    static McShaderTexture color(RenderTarget target) {
        return of(target.getColorTextureView());
    }

    static McShaderTexture depth(RenderTarget target) {
        return of(target.getDepthTextureView());
    }

    private static McShaderTexture of(GpuTextureView view) {
        return view == null ? null : new McShaderTexture(view);
    }

    static McShaderTexture unit(int unit) {
        GpuTextureView view = RenderSystem.getShaderTexture(unit);
        return view == null ? null : new McShaderTexture(view);
    }

    static McShaderTexture setUnit(int unit, McShaderTexture texture) {
        McShaderTexture previous = unit(unit);
        RenderSystem.setShaderTexture(unit, texture == null ? null : texture.view());
        return previous;
    }

    void bind(RenderPass pass, String name) {
        pass.bindSampler(name, view);
    }
}
*///?} elif >=1.21.5 {
/*record McShaderTexture(GpuTexture texture) {
    static McShaderTexture unit(int unit) {
        GpuTexture texture = RenderSystem.getShaderTexture(unit);
        return texture == null ? null : new McShaderTexture(texture);
    }

    static McShaderTexture setUnit(int unit, McShaderTexture texture) {
        McShaderTexture previous = unit(unit);
        RenderSystem.setShaderTexture(unit, texture == null ? null : texture.texture());
        return previous;
    }

    void bind(RenderPass pass, String name) {
        pass.bindSampler(name, texture);
    }
}
*///?} else {
/*record McShaderTexture(int id) {
    static McShaderTexture unit(int unit) {
        int id = RenderSystem.getShaderTexture(unit);
        return id == 0 ? null : new McShaderTexture(id);
    }

    static McShaderTexture setUnit(int unit, McShaderTexture texture) {
        McShaderTexture previous = unit(unit);
        RenderSystem.setShaderTexture(unit, texture == null ? 0 : texture.id());
        return previous;
    }
}
*///?}
