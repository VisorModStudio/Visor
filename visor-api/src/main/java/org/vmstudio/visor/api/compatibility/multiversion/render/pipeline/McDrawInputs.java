package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;

/**
 * Draw inputs for rendering pipeline
 */
public final class McDrawInputs {
    private static final int UNITS = 3;
    private static final int LIGHTMAP_UNIT = 2;

    private final Identifier[] locations = new Identifier[UNITS];
    private final RenderTarget[] targets = new RenderTarget[UNITS];
    private boolean lightmap;
    private float red = 1.0F;
    private float green = 1.0F;
    private float blue = 1.0F;
    private float alpha = 1.0F;

    public McDrawInputs texture(int unit, Identifier location) {
        locations[unit] = location;
        targets[unit] = null;
        return this;
    }

    public McDrawInputs texture(int unit, RenderTarget target) {
        targets[unit] = target;
        locations[unit] = null;
        return this;
    }

    public McDrawInputs lightmap() {
        lightmap = true;
        return this;
    }

    public McDrawInputs color(float red, float green, float blue, float alpha) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
        return this;
    }

    Bound bind() {
        McShaderTexture[] previous = new McShaderTexture[UNITS];
        boolean[] bound = new boolean[UNITS];
        for (int unit = 0; unit < UNITS; unit++) {
            if (lightmap && unit == LIGHTMAP_UNIT) {
                previous[unit] = McShaderTexture.unit(unit);
                bound[unit] = true;
                McGlState.turnOnLightLayer();
            } else if (locations[unit] != null) {
                previous[unit] = McShaderTexture.unit(unit);
                bound[unit] = true;
                McGlState.setShaderTexture(unit, locations[unit]);
            } else if (targets[unit] != null) {
                previous[unit] = McShaderTexture.unit(unit);
                bound[unit] = true;
                McGlState.setShaderTexture(unit, targets[unit]);
            }
        }
        Vector4f color = McGlState.shaderColor();
        McGlState.setShaderColor(red, green, blue, alpha);
        return new Bound(previous, bound, color);
    }

    record Bound(McShaderTexture[] previous, boolean[] bound, Vector4f color) {
        void restore() {
            McGlState.setShaderColor(color.x(), color.y(), color.z(), color.w());
            for (int unit = 0; unit < previous.length; unit++) {
                if (bound[unit]) {
                    McShaderTexture.setUnit(unit, previous[unit]);
                }
            }
        }
    }
}
