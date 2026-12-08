package org.vmstudio.visor.api.client.gui.overlays.framework.screen;

import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;

import org.vmstudio.visor.api.common.addon.component.ComponentPriority;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.compatibility.mcversion.gui.McGuiUtils;
import org.vmstudio.visor.api.compatibility.mcversion.gui.McGuiInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.mcversion.gui.McScreen;

/**
 * The {@link VROverlayScreen} that renders other {@link Screen}
 */
@Getter
public abstract class VROverlayScreenInScreen<T extends Screen> extends VROverlayScreen {
    protected T screen;

    public VROverlayScreenInScreen(@NotNull VisorAddon owner,
                                   @NotNull String id,
                                   @Nullable T screen) {
        this(owner, id, ComponentPriority.NORMAL, 1.0f, screen);

    }

    public VROverlayScreenInScreen(@NotNull VisorAddon owner,
                                   @NotNull String id,
                                   @NotNull ComponentPriority priority,
                                   float overlayScale,
                                   @Nullable T screen) {
        super(owner, id, priority, overlayScale);
        this.screen = screen;

    }


    @Override
    protected void init() {
        if(screen!=null){
            McScreen.initScreen(screen, width, height);
        }
    }

    @Override
    protected void onRender(GuiGraphicsExtractor guiGraphics,
                            int mouseX, int mouseY,
                            float partialTicks) {

        if(screen!=null) {
            McScreen.renderScreenWithTooltip(screen, guiGraphics, mouseX, mouseY, partialTicks);
        }

    }


    @Override
    public boolean mcMouseClicked(double mouseX, double mouseY, int buttonType, int modifiers, boolean doubleClick) {
        if (buttonType == InputConstants.MOUSE_BUTTON_LEFT && isCursorOnResizeHandle(getRawMouseX(), getRawMouseY())) {
            startResizing();
            return true;
        }
        if (buttonType == InputConstants.MOUSE_BUTTON_LEFT && isCursorOnDragHandle(getRawMouseX(), getRawMouseY())) {
            startDragging();
            return true;
        }
        if(screen==null) return true;
        return McGuiInput.mouseClicked(screen, mouseX, mouseY, buttonType, modifiers, doubleClick);
    }

    @Override
    public boolean mcMouseReleased(double mouseX, double mouseY, int buttonType, int modifiers) {
        if (buttonType == InputConstants.MOUSE_BUTTON_LEFT && isBeingResized()) {
            stopResizing();
            return true;
        }
        if (buttonType == InputConstants.MOUSE_BUTTON_LEFT && isBeingDragged()) {
            stopDragging();
            return true;
        }
        if(screen==null) return true;
        return McGuiInput.mouseReleased(screen, mouseX, mouseY, buttonType, modifiers);
    }

    @Override
    public void mcMouseMoved(double mouseX, double mouseY) {
        if(screen==null) return;
        screen.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mcMouseDragged(double mouseX, double mouseY,
                                  int buttonType, int modifiers,
                                  double dragX, double dragY
    ) {
        if(screen==null) return true;
        return McGuiInput.mouseDragged(screen, mouseX, mouseY, buttonType, modifiers, dragX, dragY);
    }


    @Override
    public boolean mcMouseScrolled(double mouseX, double mouseY, double scrollDelta) {
        if(screen==null) return true;
        return McGuiInput.mouseScrolled(screen, mouseX, mouseY, scrollDelta);
    }

    @Override
    public boolean mcKeyPressed(int keyCode, int keyScan, int modifiers) {
        if(screen==null) return true;
        return McGuiInput.keyPressed(screen, keyCode, keyScan, modifiers);
    }

    @Override
    public boolean mcKeyReleased(int keyCode, int keyScan, int modifiers) {
        if(screen==null) return true;
        return McGuiInput.keyReleased(screen, keyCode, keyScan, modifiers);
    }

    @Override
    public boolean mcCharTyped(char chr, int modifiers) {
        if(screen==null) return true;
        return McGuiInput.charTyped(screen, chr, modifiers);
    }

    @Override
    protected void onTick() {
        if(screen != null && isVisible()){
            screen.tick();
        }
    }
}
