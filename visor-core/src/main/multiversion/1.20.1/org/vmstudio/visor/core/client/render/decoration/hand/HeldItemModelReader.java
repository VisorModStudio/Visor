//? if >=1.20.1 <=1.21.4 {
/*package org.vmstudio.visor.core.client.render.decoration.hand;

import com.google.common.collect.MapMaker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.vmstudio.visor.api.ModLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;


final class HeldItemModelReader {
    private static final Map<BakedModel, HeldItemModel> READINGS = new MapMaker().weakKeys().makeMap();
    //? if >=1.21.4 {
    private static final FirstLayer FIRST_LAYER = new FirstLayer();
    //?}

    private HeldItemModelReader() {
        throw new UnsupportedOperationException("This is an utility class and cannot be instantiated");
    }

    static @NotNull HeldItemModel read(@NotNull ItemStack itemStack,
                                       @NotNull AbstractClientPlayer player) {
        //? if >=1.21.4 {
        MC.getItemModelResolver().updateForTopItem(FIRST_LAYER, itemStack,
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, MC.level, player, 0);
        BakedModel model = FIRST_LAYER.modelInHand;
        //?} else {
        /^BakedModel model = MC.getItemRenderer().getModel(itemStack, MC.level, player, 0);
        ^///?}
        return READINGS.computeIfAbsent(model, HeldItemModelReader::measure);
    }

    private static HeldItemModel measure(BakedModel model) {
        PoseStack handTransform = new PoseStack();
        BakedModel shownModel = ModLoader.get().applyItemTransform(
                model, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, handTransform
        );

        List<Vector3f> corners = new ArrayList<>();
        RandomSource random = RandomSource.create(42L);
        addCorners(corners, shownModel.getQuads(null, null, random));
        for (Direction side : Direction.values()) {
            addCorners(corners, shownModel.getQuads(null, side, random));
        }
        return HeldItemModel.measure(handTransform.last().pose(), corners);
    }

    private static void addCorners(List<Vector3f> corners, List<BakedQuad> quads) {
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices();
            for (int i = 0; i < vertices.length; i += vertices.length / 4) {
                corners.add(new Vector3f(
                        Float.intBitsToFloat(vertices[i]),
                        Float.intBitsToFloat(vertices[i + 1]),
                        Float.intBitsToFloat(vertices[i + 2])
                ));
            }
        }
    }

    //? if >=1.21.4 {
    private static final class FirstLayer extends net.minecraft.client.renderer.item.ItemStackRenderState {
        private BakedModel modelInHand;
        private boolean filled;

        private final LayerRenderState layer = new LayerRenderState() {
            @Override
            public void setupBlockModel(BakedModel model, net.minecraft.client.renderer.RenderType renderType) {
                modelInHand = model;
            }

            @Override
            public <T> void setupSpecialModel(net.minecraft.client.renderer.special.SpecialModelRenderer<T> renderer,
                                              T argument, BakedModel model) {
                modelInHand = model;
            }
        };

        @Override
        public void clear() {
            super.clear();
            modelInHand = MC.getModelManager().getMissingModel();
            filled = false;
        }

        @Override
        public @NotNull LayerRenderState newLayer() {
            if (filled) {
                return super.newLayer();
            }
            filled = true;
            return layer;
        }
    }
    //?}
}
*///?}
