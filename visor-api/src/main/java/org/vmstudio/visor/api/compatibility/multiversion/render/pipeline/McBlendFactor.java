package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import org.lwjgl.opengl.GL11;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Replica;
//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.BlendFactor;
//?} elif >=1.21.5 {
/*import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
*///?}

/**
 * Cross-version replica of [BlendFactor / SourceFactor, DestFactor]
 */
@Replica
public enum McBlendFactor {
    ZERO(GL11.GL_ZERO),
    ONE(GL11.GL_ONE),
    SRC_COLOR(GL11.GL_SRC_COLOR),
    ONE_MINUS_SRC_COLOR(GL11.GL_ONE_MINUS_SRC_COLOR),
    DST_COLOR(GL11.GL_DST_COLOR),
    ONE_MINUS_DST_COLOR(GL11.GL_ONE_MINUS_DST_COLOR),
    SRC_ALPHA(GL11.GL_SRC_ALPHA),
    ONE_MINUS_SRC_ALPHA(GL11.GL_ONE_MINUS_SRC_ALPHA),
    DST_ALPHA(GL11.GL_DST_ALPHA),
    ONE_MINUS_DST_ALPHA(GL11.GL_ONE_MINUS_DST_ALPHA);

    public final int glValue;

    McBlendFactor(int glValue) {
        this.glValue = glValue;
    }

    public static McBlendFactor ofGl(int glValue) {
        for (McBlendFactor factor : values()) {
            if (factor.glValue == glValue) {
                return factor;
            }
        }
        return ONE;
    }

    //? if >=26.2 {
    public BlendFactor toSource() {
        return BlendFactor.valueOf(name());
    }

    public BlendFactor toDestination() {
        return BlendFactor.valueOf(name());
    }
    //?} elif >=1.21.5 {
    /*public SourceFactor toSource() {
        return SourceFactor.valueOf(name());
    }

    public DestFactor toDestination() {
        return DestFactor.valueOf(name());
    }
    *///?}
}
