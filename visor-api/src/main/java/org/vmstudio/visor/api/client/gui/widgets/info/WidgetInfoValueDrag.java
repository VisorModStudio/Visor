package org.vmstudio.visor.api.client.gui.widgets.info;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import org.vmstudio.visor.api.client.gui.GuiTexture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;


public class WidgetInfoValueDrag extends WidgetInfoImage{

    @Setter @Getter
    @Accessors(chain = true)
    private GuiTexture textureHovered;
    @Setter @Getter
    @Accessors(chain = true)
    private GuiTexture textureDragged;
    @Setter @Getter
    @Accessors(chain = true)
    private GuiTexture textureInactive;

    @Setter @Getter
    @Accessors(chain = true)
    private boolean highlightEnabled = false;
    @Setter @Getter
    @Accessors(chain = true)
    private boolean highlightCorners = true;
    @Getter
    @Accessors(chain = true)
    private AtumColor highlightHovered = AtumColor.WHITE;
    @Getter
    @Accessors(chain = true)
    private AtumColor highlightDragged = AtumColor.WHITE;

    @Setter @Getter
    @Accessors(chain = true)
    private float highlightThickness = 0.65f;



    @Accessors(chain = true)
    @Setter @Getter
    private Direction direction;

    @Accessors(chain = true)
    @Setter @Getter
    private NumericAdapter adapter;

    @Accessors(chain = true)
    @Setter @Getter
    private double step = 1;

    @Accessors(chain = true)
    @Setter @Getter
    private double sensitivity = 1;



    private int highlightHoveredInt = AtumColor.WHITE.asInt();
    private int highlightDraggedInt = AtumColor.WHITE.asInt();

    private int highlightCornerHoveredInt = AtumColor.WHITE.asInt();
    private int highlightCornerDraggedInt = AtumColor.WHITE.asInt();

    public WidgetInfoValueDrag(@NotNull WidgetInfoValueDrag copyFrom) {
        super(copyFrom);
        direction = copyFrom.direction;
        adapter = copyFrom.adapter;
        step = copyFrom.step;
        sensitivity = copyFrom.sensitivity;
    }

    public WidgetInfoValueDrag() {

    }



    @Override
    public WidgetInfoValueDrag pos(int x, int y) {
        return (WidgetInfoValueDrag) super.pos(x, y);
    }

    @Override
    public WidgetInfoValueDrag size(int width, int height) {
        return (WidgetInfoValueDrag) super.size(width, height);
    }

    @Override
    public WidgetInfoValueDrag setTexture(GuiTexture texture) {
        return (WidgetInfoValueDrag) super.setTexture(texture);
    }


    public WidgetInfoValueDrag highlight(AtumColor hovered,
                                         AtumColor dragged,
                                         float thickness){
        return setHighlightEnabled(true)
                .setHighlightHovered(hovered)
                .setHighlightDragged(dragged)
                .setHighlightThickness(thickness);
    }
    public WidgetInfoValueDrag highlight(AtumColor hovered,
                                         AtumColor dragged){
        return setHighlightEnabled(true)
                .setHighlightHovered(hovered)
                .setHighlightDragged(dragged);
    }

    public WidgetInfoValueDrag setHighlightHovered(AtumColor color) {
        this.highlightHovered = color;
        this.highlightHoveredInt = color.asInt();
        this.highlightCornerHoveredInt = color.lighten(0.25f).asInt();
        return this;
    }
    public WidgetInfoValueDrag setHighlightDragged(AtumColor color) {
        this.highlightDragged = color;
        this.highlightDraggedInt = color.asInt();
        this.highlightCornerDraggedInt = color.lighten(0.25f).asInt();
        return this;
    }

    public void drawHighlight(GuiGraphicsExtractor guiGraphics,
                              int x, int y, int width, int height,
                              boolean active,
                              boolean hovered,
                              boolean dragged) {
        if (!highlightEnabled) return;
        if (!active) return;
        if(!hovered && !dragged) return;

        // Choose base color based on state
        int baseColor;
        int cornerColor;

        baseColor = hovered
                ? highlightHoveredInt
                : highlightDraggedInt;
        cornerColor = hovered
                ? highlightCornerHoveredInt
                : highlightCornerDraggedInt;



        float s = Math.max(0f, highlightThickness);
        if (s <= 0f) return;


        float x0 = x;
        float y0 = y;
        float x1 = x + width;
        float y1 = y + height;

        float innerW = Math.max(0f, x1 - x0);
        float innerH = Math.max(0f, y1 - y0);
        if (innerW <= 0f || innerH <= 0f) return;

        float innerHAvail = Math.max(0f, innerH - 2f * s);

        // Top
        McGuiGraphics.pushPose(guiGraphics);
        McGuiGraphics.translate(guiGraphics, x0, y0);
        McGuiGraphics.scale(guiGraphics, innerW, s);
        guiGraphics.fill(0, 0, 1, 1, baseColor);
        McGuiGraphics.popPose(guiGraphics);

        // Bottom
        McGuiGraphics.pushPose(guiGraphics);
        McGuiGraphics.translate(guiGraphics, x0, y1 - s);
        McGuiGraphics.scale(guiGraphics, innerW, s);
        guiGraphics.fill(0, 0, 1, 1, baseColor);
        McGuiGraphics.popPose(guiGraphics);

        if (innerHAvail > 0f) {
            // Left (between corners)
            McGuiGraphics.pushPose(guiGraphics);
            McGuiGraphics.translate(guiGraphics, x0, y0 + s);
            McGuiGraphics.scale(guiGraphics, s, innerHAvail);
            guiGraphics.fill(0, 0, 1, 1, baseColor);
            McGuiGraphics.popPose(guiGraphics);

            // Right (between corners)
            McGuiGraphics.pushPose(guiGraphics);
            McGuiGraphics.translate(guiGraphics, x1 - s, y0 + s);
            McGuiGraphics.scale(guiGraphics, s, innerHAvail);
            guiGraphics.fill(0, 0, 1, 1, baseColor);
            McGuiGraphics.popPose(guiGraphics);
        }

        // Corners
        if(highlightCorners) {
            // Top-left
            McGuiGraphics.pushPose(guiGraphics);
            McGuiGraphics.translate(guiGraphics, x0, y0);
            McGuiGraphics.scale(guiGraphics, s, s);
            guiGraphics.fill(0, 0, 1, 1, cornerColor);
            McGuiGraphics.popPose(guiGraphics);

            // Top-right
            McGuiGraphics.pushPose(guiGraphics);
            McGuiGraphics.translate(guiGraphics, x1 - s, y0);
            McGuiGraphics.scale(guiGraphics, s, s);
            guiGraphics.fill(0, 0, 1, 1, cornerColor);
            McGuiGraphics.popPose(guiGraphics);

            // Bottom-left
            McGuiGraphics.pushPose(guiGraphics);
            McGuiGraphics.translate(guiGraphics, x0, y1 - s);
            McGuiGraphics.scale(guiGraphics, s, s);
            guiGraphics.fill(0, 0, 1, 1, cornerColor);
            McGuiGraphics.popPose(guiGraphics);

            // Bottom-right
            McGuiGraphics.pushPose(guiGraphics);
            McGuiGraphics.translate(guiGraphics, x1 - s, y1 - s);
            McGuiGraphics.scale(guiGraphics, s, s);
            guiGraphics.fill(0, 0, 1, 1, cornerColor);
            McGuiGraphics.popPose(guiGraphics);
        }
    }

    public enum Direction {
        LEFT, RIGHT;
        public boolean isPositive(){
         return this == RIGHT;
        }
        public boolean isNegative(){
            return this == LEFT;
        }
    }

    public interface NumericAdapter {
        double get();
        void set(double value);

        static NumericAdapter of(@NotNull DoubleSupplier getter, @NotNull DoubleConsumer setter) {
            Objects.requireNonNull(getter, "getter");
            Objects.requireNonNull(setter, "setter");
            return new NumericAdapter() {
                @Override
                public double get() { return getter.getAsDouble(); }
                @Override
                public void set(double value) { setter.accept(value); }
            };
        }
    }
}
