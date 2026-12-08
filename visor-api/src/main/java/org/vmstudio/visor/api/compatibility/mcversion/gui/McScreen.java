package org.vmstudio.visor.api.compatibility.mcversion.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import org.vmstudio.visor.api.compatibility.mcversion.framework.Adapter;
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

/**
 * Cross-version adapter for [Screen]
 */
@Adapter
@Environment(EnvType.CLIENT)
public abstract class McScreen extends Screen {

    protected McScreen(Component title) {
        super(title);
        //? if <1.21.11 {
        /*this.minecraft = Minecraft.getInstance();
        this.font = minecraft.font;
        *///?}
    }

    // ------- CROSS-VERSION STATICS -------

    public static void initScreen(Screen screen, int width, int height) {
        //? if >=1.21.11 {
        screen.init(width, height);
        //?} else {
        /*screen.init(Minecraft.getInstance(), width, height);
         *///?}
    }

    public static void renderScreenWithTooltip(Screen screen, GuiGraphicsExtractor guiGraphics,
                                         int mouseX, int mouseY, float partialTick) {
        //? if >=26.1 {
        screen.extractRenderStateWithTooltipAndSubtitles(guiGraphics, mouseX, mouseY, partialTick);
        //?} elif >=1.21.9 {
        /*screen.renderWithTooltipAndSubtitles(guiGraphics, mouseX, mouseY, partialTick);
         *///?} else {
        /*screen.renderWithTooltip(guiGraphics, mouseX, mouseY, partialTick);
         *///?}
    }

    public static void setTooltipForNextRenderPass(Screen screen, GuiGraphicsExtractor guiGraphics,
                                                   Tooltip tooltip, ClientTooltipPositioner positioner,
                                                   int mouseX, int mouseY, boolean focused) {
        //? if >=1.21.6 {
        guiGraphics.setTooltipForNextFrame(
                screen.getFont(), tooltip.toCharSequence(Minecraft.getInstance()),
                positioner, mouseX, mouseY, focused
        );
        //?} else {
        /*screen.setTooltipForNextRenderPass(tooltip, positioner, focused);
         *///?}
    }

    // ------- CROSS-VERSION HOOKS -------

    protected void mcRenderBackground(GuiGraphicsExtractor guiGraphics,
                                      int mouseX, int mouseY,
                                      float partialTick) {
        //? if >=26.1 {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
        //?} elif >=1.20.2 {
        /*super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        *///?} else {
        /*super.renderBackground(guiGraphics);
        *///?}
    }

    protected void mcRenderContents(GuiGraphicsExtractor guiGraphics,
                                    int mouseX, int mouseY,
                                    float partialTick) {
        //? if >=26.1 {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        //?} else {
        /*super.render(guiGraphics, mouseX, mouseY, partialTick);
        *///?}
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

    public boolean mcMouseScrolled(double mouseX, double mouseY, double verticalAmount) {
        //? if >=1.20.2 {
        return super.mouseScrolled(mouseX, mouseY, 0, verticalAmount);
        //?} else {
        /*return super.mouseScrolled(mouseX, mouseY, verticalAmount);
        *///?}
    }

    public void mcMouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);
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

    //? if <1.21.9 {
    /*@Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return McGuiInput.trackDoubleClick(this, button, doubleClick ->
                mcMouseClicked(mouseX, mouseY, button, McGuiInput.currentModifiers(), doubleClick));
    }

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        return mcMouseReleased(mouseX, mouseY, button, McGuiInput.currentModifiers());
    }

    @Override
    public final boolean mouseDragged(double mouseX, double mouseY, int button,
                                      double dragX, double dragY) {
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

    //? if <1.20.2 {
    /*@Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double verticalAmount) {
        return mcMouseScrolled(mouseX, mouseY, verticalAmount);
    }
    *///?}

    //? if >=1.20.2 && <1.21.9 {
    
    /*private boolean contentsPass;
    *///?}

    @Override
    //? if >=26.1 {
    public final void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
    //?} else {
    /*public final void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    *///?}
        //? if <1.20.2 {
        /*mcRenderBackground(guiGraphics, mouseX, mouseY, partialTick);
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
        *///?} elif <1.21.9 {
        /*mcRenderBackground(guiGraphics, mouseX, mouseY, partialTick);
        contentsPass = true;
        try {
            mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
        } finally {
            contentsPass = false;
        }
        *///?} else {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
        //?}
    }

    //? if <1.20.2 {
    /*@Override
    public final void renderBackground(GuiGraphics guiGraphics) {
        mcRenderBackground(guiGraphics, 0, 0, 0);
    }
    *///?} elif <1.21.9 {
    /*@Override
    public final void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!contentsPass) {
            mcRenderBackground(guiGraphics, mouseX, mouseY, partialTick);
        }
    }
    *///?} elif <26.1 {
    /*@Override
    public final void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderBackground(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    @Override
    public final void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderBackground(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?}

    @Override
    public final void mouseMoved(double mouseX, double mouseY) {
        mcMouseMoved(mouseX, mouseY);
    }

    //? if >=1.20.2 {
    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return mcMouseScrolled(mouseX, mouseY, scrollY);
    }
    //?}

    //? if >=1.21.9 {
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
        boolean handled = false;
        for (char chr : Character.toChars(event.codepoint())) {
            handled |= mcCharTyped(chr, McGuiInput.modifiers(event));
        }
        return handled;
    }
    //?}
}
