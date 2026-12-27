package org.vmstudio.visor.api.compatibility.multiversion.gui.widget.types;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Adapter;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

//? if >=1.20.3 && <1.20.5 {
/*import net.minecraft.client.gui.navigation.ScreenRectangle;
*///?}

/**
 * Cross-version adapter for [AbstractButton]
 */
@Adapter
@Environment(EnvType.CLIENT)
public abstract class McButton extends AbstractButton {

    protected McButton(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message == null ? Component.empty() : message);
    }


    // ------- CROSS-VERSION HOOKS -------

    /**
     * Positioner for the tooltip of this button, null keeps the vanilla one.
     */
    @Nullable
    protected ClientTooltipPositioner mcTooltipPositioner() {
        return null;
    }

    public abstract void mcPressed();

    /**
     * Draws the button, AbstractButton.renderWidget is final around this since 1.21.11.
     */
    protected void mcRenderContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderDefaultButton(guiGraphics, mouseX, mouseY, partialTick);
    }

    /**
     * The vanilla look: the button sprite and the message.
     */
    protected void mcRenderDefaultButton(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        //? if >=26.1 {
        extractDefaultSprite(guiGraphics);
        extractDefaultLabel(guiGraphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        //?} elif >=1.21.11 {
        /*renderDefaultSprite(guiGraphics);
        renderDefaultLabel(guiGraphics.textRendererForWidget(this, GuiGraphics.HoveredTextEffects.NONE));
        *///?} else {
        /*super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
         *///?}
    }

    public void mcReleased(double mouseX, double mouseY) {
    }

    public boolean mcMouseClicked(double mouseX, double mouseY, int button, int modifiers, boolean doubleClick) {
        //? if >=1.21.9 {
        return super.mouseClicked(McGuiInput.mouseButtonEvent(mouseX, mouseY, button, modifiers), doubleClick);
        //?} else {
        /*return super.mouseClicked(mouseX, mouseY, button);
         *///?}
    }

    public boolean mcMouseReleased(double mouseX, double mouseY, int button, int modifiers) {
        //? if >=1.21.9 {
        return super.mouseReleased(McGuiInput.mouseButtonEvent(mouseX, mouseY, button, modifiers));
        //?} else {
        /*return super.mouseReleased(mouseX, mouseY, button);
         *///?}
    }

    public boolean mcMouseDragged(double mouseX, double mouseY, int button, int modifiers,
                                  double dragX, double dragY) {
        //? if >=1.21.9 {
        return super.mouseDragged(McGuiInput.mouseButtonEvent(mouseX, mouseY, button, modifiers), dragX, dragY);
        //?} else {
        /*return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
         *///?}
    }

    public boolean mcKeyPressed(int keyCode, int scanCode, int modifiers) {
        //? if >=1.21.9 {
        return super.keyPressed(new KeyEvent(keyCode, scanCode, modifiers));
        //?} else {
        /*return super.keyPressed(keyCode, scanCode, modifiers);
         *///?}
    }

    public boolean mcKeyReleased(int keyCode, int scanCode, int modifiers) {
        //? if >=1.21.9 {
        return super.keyReleased(new KeyEvent(keyCode, scanCode, modifiers));
        //?} else {
        /*return super.keyReleased(keyCode, scanCode, modifiers);
         *///?}
    }

    public boolean mcCharTyped(char chr, int modifiers) {
        //? if >=1.21.9 {
        return super.charTyped(McGuiInput.characterEvent(chr, modifiers));
        //?} else {
        /*return super.charTyped(chr, modifiers);
         *///?}
    }


    // ------- MC-VERSION SPECIFIC IMPLEMENTATION -------

    //? if >=26.1 {
    @Override
    protected final void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?} elif >=1.21.11 {
    /*@Override
    protected final void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}

    //? if >=1.21.9 {
    @Override
    public final void onPress(InputWithModifiers modifiers) {
        mcPressed();
    }

    @Override
    public final void onRelease(MouseButtonEvent event) {
        mcReleased(event.x(), event.y());
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return mcMouseClicked(event.x(), event.y(), event.button(), event.modifiers(), doubleClick);
    }

    @Override
    public final boolean mouseReleased(MouseButtonEvent event) {
        return mcMouseReleased(event.x(), event.y(), event.button(), event.modifiers());
    }

    @Override
    public final boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return mcMouseDragged(event.x(), event.y(), event.button(), event.modifiers(), dragX, dragY);
    }

    @Override
    public final boolean keyPressed(KeyEvent event) {
        return mcKeyPressed(event.key(), event.keycode(), event.modifiers());
    }

    @Override
    public final boolean keyReleased(KeyEvent event) {
        return mcKeyReleased(event.key(), event.keycode(), event.modifiers());
    }

    @Override
    public final boolean charTyped(CharacterEvent event) {
        return mcCharTyped((char) event.codepoint(), McGuiInput.modifiers(event));
    }
    //?} else {
    /*@Override
    public final void onPress() {
        mcPressed();
    }

    @Override
    public final void onRelease(double mouseX, double mouseY) {
        mcReleased(mouseX, mouseY);
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return McGuiInput.trackDoubleClick(this, button, doubleClick ->
                mcMouseClicked(mouseX, mouseY, button, McGuiInput.currentModifiers(), doubleClick));
    }

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        return mcMouseReleased(mouseX, mouseY, button, McGuiInput.currentModifiers());
    }

    @Override
    public final boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return mcMouseDragged(mouseX, mouseY, button, McGuiInput.currentModifiers(), dragX, dragY);
    }

    @Override
    public final boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return mcKeyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public final boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return mcKeyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public final boolean charTyped(char chr, int modifiers) {
        return mcCharTyped(chr, modifiers);
    }
    *///?}

    //? if >=1.20.3 {
    @Nullable
    private Tooltip tooltipSource;

    @Override
    public void setTooltip(@Nullable Tooltip tooltip) {
        if (tooltip == tooltipSource) {
            return;
        }
        tooltipSource = tooltip;
        ClientTooltipPositioner positioner = mcTooltipPositioner();
        super.setTooltip(tooltip == null || positioner == null
                ? tooltip
                : new PositionedTooltip(tooltip, positioner));
    }

    //? if >=1.21.6 {
    public Tooltip getTooltip() {
        return tooltipSource;
    }
    //?} else {
    /*@Override
    public Tooltip getTooltip() {
        return tooltipSource != null ? tooltipSource : super.getTooltip();
    }
    *///?}

    // 1.20.5 moved the positioner choice onto WidgetTooltipHolder, see TooltipMixins
    public static final class PositionedTooltip extends Tooltip {

        private final ClientTooltipPositioner positioner;

        private PositionedTooltip(Tooltip source, ClientTooltipPositioner positioner) {
            //? if >=26.1 {
            super(source.message, source.narration, source.component(), source.style());
            //?} else {
            /*super(source.message, source.narration);
             *///?}
            this.positioner = positioner;
        }

        public ClientTooltipPositioner positioner() {
            return positioner;
        }

        //? if <1.20.5 {
        /*@Override
        protected ClientTooltipPositioner createTooltipPositioner(boolean hovering,
                                                                  boolean focused,
                                                                  ScreenRectangle rectangle) {
            return positioner;
        }
        *///?}
    }
    //?} else {
    /*@Override
    protected ClientTooltipPositioner createTooltipPositioner() {
        ClientTooltipPositioner positioner = mcTooltipPositioner();
        return positioner != null ? positioner : super.createTooltipPositioner();
    }
    *///?}

}
