package org.vmstudio.visor.api.compatibility.multiversion.render;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.21.11 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.data.AtlasIds;
import net.minecraft.world.level.MoonPhase;

import java.util.Arrays;
//?}

/**
 * Cross-version facade over the sun and moon images of [SkyRenderer]
 */
@Facade
public final class McSkyRenderer {
    //? if >=1.21.11 {
    private static final Identifier SUN_SPRITE = McIdentifier.create("sun");
    private static final Identifier[] MOON_SPRITES = Arrays.stream(MoonPhase.values())
            .map(phase -> McIdentifier.create("moon/" + phase.getSerializedName()))
            .toArray(Identifier[]::new);
    //?} else {
    /*private static final ResourceLocation SUN_TEXTURE = McIdentifier.create("textures/environment/sun.png");
    private static final ResourceLocation MOON_PHASES_TEXTURE = McIdentifier.create("textures/environment/moon_phases.png");
    *///?}

    private McSkyRenderer() {
    }

    /**
     * A sun or moon image: the texture and the UV rect in it
     */
    public record CelestialSprite(Identifier texture, float u0, float v0, float u1, float v1) {
    }

    // null while the celestials atlas of 1.21.11 is not stitched yet
    @Nullable
    public static CelestialSprite sunSprite() {
        //? if >=1.21.11 {
        TextureAtlas atlas = celestialsAtlas();
        return atlas == null ? null : celestialSprite(atlas, SUN_SPRITE);
        //?} else {
        /*return new CelestialSprite(SUN_TEXTURE, 0f, 0f, 1f, 1f);
        *///?}
    }

    // phase 0..7, full moon to waxing gibbous
    @Nullable
    public static CelestialSprite moonSprite(int phase) {
        //? if >=1.21.11 {
        TextureAtlas atlas = celestialsAtlas();
        return atlas == null ? null : celestialSprite(atlas, MOON_SPRITES[phase & 7]);
        //?} else {
        /*float u0 = (phase % 4) / 4f;
        float v0 = ((int) (phase / 4f)) / 2f;
        return new CelestialSprite(MOON_PHASES_TEXTURE, u0, v0, u0 + 0.25f, v0 + 0.5f);
        *///?}
    }

    // 1.21.11 moved sun.png and moon_phases.png into the celestials atlas
    //? if >=1.21.11 {
    @Nullable
    private static TextureAtlas celestialsAtlas() {
        AtlasManager manager = Minecraft.getInstance().getAtlasManager();
        if (manager == null) {
            return null;
        }
        try {
            return manager.getAtlasOrThrow(AtlasIds.CELESTIALS);
        } catch (RuntimeException notStitched) {
            return null;
        }
    }

    private static CelestialSprite celestialSprite(TextureAtlas atlas, Identifier id) {
        TextureAtlasSprite sprite = atlas.getSprite(id);
        return new CelestialSprite(atlas.location(), sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1());
    }
    //?}
}
