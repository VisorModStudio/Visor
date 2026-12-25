package org.vmstudio.visor.api.compatibility.multiversion.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Adapter;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
//?}

/**
 * Cross-version adapter for [AbstractWidget]
 */
@Adapter
@Environment(EnvType.CLIENT)
public abstract class McWidget extends AbstractWidget {

    protected McWidget(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }


    // ------- CROSS-VERSION HOOKS -------

    protected abstract void mcRenderWidget(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick);

    public void mcClicked(double mouseX, double mouseY) {
    }

    public void mcReleased(double mouseX, double mouseY) {
    }

    protected void mcDragged(double mouseX, double mouseY, double dragX, double dragY) {
    }

    protected boolean mcIsValidClickButton(int button) {
        //? if >=1.21.9 {
        return super.isValidClickButton(new MouseButtonInfo(button, 0));
        //?} else {
        /*return super.isValidClickButton(button);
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
    protected final void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics,
                                                  int mouseX, int mouseY, float partialTick) {
        mcRenderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?} else {
    /*@Override
    protected final void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}

    //? if >=1.21.9 {
    @Override
    public final void onClick(MouseButtonEvent event, boolean doubleClick) {
        mcClicked(event.x(), event.y());
    }

    @Override
    public final void onRelease(MouseButtonEvent event) {
        mcReleased(event.x(), event.y());
    }

    @Override
    protected final void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        mcDragged(event.x(), event.y(), dragX, dragY);
    }

    @Override
    protected final boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return mcIsValidClickButton(buttonInfo.button());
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
    public final void onClick(double mouseX, double mouseY) {
        mcClicked(mouseX, mouseY);
    }

    @Override
    public final void onRelease(double mouseX, double mouseY) {
        mcReleased(mouseX, mouseY);
    }

    @Override
    protected final void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        mcDragged(mouseX, mouseY, dragX, dragY);
    }

    @Override
    protected final boolean isValidClickButton(int button) {
        return mcIsValidClickButton(button);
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
}
