package net.coderbot.iris.pipeline.newshader;

import net.coderbot.iris.shadows.ShadowRenderTargets;

import java.util.function.Supplier;

public class NewWorldRenderingPipeline {
    @SuppressWarnings("unused")
    private ShadowRenderTargets shadowRenderTargets;

    @SuppressWarnings("unused")
    private final Supplier<ShadowRenderTargets> shadowTargetsSupplier = null;

    public boolean shouldDisableVanillaEntityShadows() {
        throw new AssertionError("compile-only stub");
    }
}
