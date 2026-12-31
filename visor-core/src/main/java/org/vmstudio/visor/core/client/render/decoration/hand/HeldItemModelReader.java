//? if >=1.21.5 {
package org.vmstudio.visor.core.client.render.decoration.hand;

import com.google.common.collect.MapMaker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;


final class HeldItemModelReader {
    private static final Map<Object, Reading> READINGS = new MapMaker().weakKeys().makeMap();
    private static final FirstLayer FIRST_LAYER = new FirstLayer();

    private HeldItemModelReader() {
    }

    static @NotNull HeldItemModel read(@NotNull ItemStack itemStack,
                                       @NotNull AbstractClientPlayer player) {
        MC.getItemModelResolver().updateForTopItem(FIRST_LAYER, itemStack,
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, MC.level, player, 0);

        Matrix4fc handTransform = FIRST_LAYER.handTransform.pose();
        Reading reading = READINGS.get(FIRST_LAYER.corners);
        // models drawn by code can share their corners
        if (reading == null || !reading.handTransform.equals(handTransform)) {
            reading = new Reading(
                    new Matrix4f(handTransform),
                    HeldItemModel.measure(handTransform, List.of(FIRST_LAYER.corners.get()))
            );
            READINGS.put(FIRST_LAYER.corners, reading);
        }
        return reading.model;
    }

    private record Reading(Matrix4fc handTransform, HeldItemModel model) {}

    private static final class FirstLayer extends ItemStackRenderState {
        private final PoseStack.Pose handTransform = new PoseStack.Pose();
        private Supplier<? extends Vector3fc[]> corners = LayerRenderState.NO_EXTENTS_SUPPLIER;
        private boolean filled;

        private final LayerRenderState layer = new LayerRenderState() {
            @Override
            //? if >=26.1 {
            public void setItemTransform(net.minecraft.client.resources.model.cuboid.ItemTransform transform) {
            //?} else {
            /*public void setTransform(net.minecraft.client.renderer.block.model.ItemTransform transform) {
            *///?}
                handTransform.setIdentity();
                transform.apply(false, handTransform);
            }

            @Override
            //? if >=1.21.11 {
            public void setExtents(Supplier<Vector3fc[]> extents) {
            //?} else {
            /*public void setExtents(Supplier<org.joml.Vector3f[]> extents) {
            *///?}
                corners = extents;
            }
        };

        @Override
        public void clear() {
            super.clear();
            handTransform.setIdentity();
            corners = LayerRenderState.NO_EXTENTS_SUPPLIER;
            filled = false;
        }

        @Override
        public @NotNull LayerRenderState newLayer() {
            if (filled) {
                return super.newLayer();
            }
            filled = true;
            layer.clear();
            return layer;
        }
    }
}
//?}
