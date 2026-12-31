package org.vmstudio.visor.core.client.gui.overlays.builtin.debug;

import lombok.Getter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.client.gui.overlays.VROverlayHelper;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.api.client.gui.widgets.lists.WidgetSetList;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.addon.component.ComponentPriority;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McDebugScreen;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McScreen;
import org.vmstudio.visor.compatibility.betterf3.BetterF3CompatHelper;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageF3;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageFrame;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageSystem;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageTracking;

import java.util.List;

public class VROverlayDebugPanel extends VROverlayScreen {
    public static final String ID = "debug_panel";

    // Public Constants
    public static final int MARGIN = 6;
    public static final int HEADER_HEIGHT = 26;
    public static final int FOOTER_HEIGHT = 26;

    public static final int ACCENT_COLOR = 0xFF6AE3EA;

    // Private Constants
    private static final int BUTTON_HEIGHT = 20;
    private static final int TAB_WIDTH = 90;

    private static final int BACKGROUND_COLOR = 0xD8101418;


    // State Fields
    private final List<DebugPage> pages = List.of(
            new DebugPageF3(), new DebugPageFrame(), new DebugPageTracking(), new DebugPageSystem()
    );
    @Getter
    private DebugPage page = pages.get(0);

    private DebugColumn leftColumn;
    private DebugColumn rightColumn;

    private Vector3fc relativePosition;
    private Matrix4f relativeRotation;


    private int nextFooterX;
    private int ticksToRefresh;

    public VROverlayDebugPanel(@NotNull VisorAddon owner, @NotNull String id) {
        super(owner, id, ComponentPriority.NORMAL, 1.1f);
        setEnabled(true);
    }

    @Override
    protected void init() {
        clearWidgets();

        int posX = MARGIN;
        for (DebugPage it : pages) {
            Button tab = addButton(
                    it.getTitle(), posX, MARGIN / 2,
                    TAB_WIDTH,
                    button -> openPage(it)
            );
            tab.active = it != page;
            posX += TAB_WIDTH + MARGIN / 2;
        }
        addButton(
                Component.literal("x"),
                width - MARGIN - BUTTON_HEIGHT, MARGIN / 2, BUTTON_HEIGHT,
                button -> McDebugScreen.toggle()
        );

        int columnHeight = height - HEADER_HEIGHT - page.getBottomSpace();
        leftColumn = addRenderableWidget(
                new DebugColumn(0, width / 2, columnHeight, page.getLineHeight())
        );
        rightColumn = addRenderableWidget(
                new DebugColumn(width / 2, width / 2, columnHeight, page.getLineHeight())
        );
        ticksToRefresh = 0;

        nextFooterX = MARGIN;
        page.init(this);
    }

    @Override
    protected void onPreRender(GuiGraphicsExtractor guiGraphics,
                               int mouseX, int mouseY,
                               float partialTicks) {
        guiGraphics.fill(0, 0, width, height, BACKGROUND_COLOR);
        int tabX = MARGIN + pages.indexOf(page) * (TAB_WIDTH + MARGIN / 2);
        guiGraphics.fill(tabX, HEADER_HEIGHT - 3, tabX + TAB_WIDTH, HEADER_HEIGHT - 2, ACCENT_COLOR);
    }

    @Override
    protected void onRender(GuiGraphicsExtractor guiGraphics,
                            int mouseX, int mouseY,
                            float partialTicks) {
        page.render(this, guiGraphics);
        if (ticksToRefresh <= 0) {
            ticksToRefresh = 5;
            refreshColumns();
        }
    }

    @Override
    protected void onTick() {
        ticksToRefresh--;
        BetterF3CompatHelper.finishClosing();
    }

    private void refreshColumns() {
        McMinecraftClient.profiler().push("refresh columns");
        double leftScroll = leftColumn.getScrollAmount();
        double rightScroll = rightColumn.getScrollAmount();
        leftColumn.clearEntries();
        rightColumn.clearEntries();
        page.refresh(leftColumn, rightColumn);
        leftColumn.setScrollAmount(leftScroll);
        rightColumn.setScrollAmount(rightScroll);
        McMinecraftClient.profiler().pop();
    }


    // POSE AND VISIBILITY
    @Override
    protected void onUpdatePose(float partialTicks) {
        if (relativePosition == null) {
            orient();
        }
        VROverlayHelper.applyRelativePose(
                this,
                getPose().getScale(),
                relativePosition, relativeRotation
        );
    }

    @Override
    protected void onStoppedDragging() {
        var roomPose = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM);
        relativePosition = roomPose.convertPositionFrom(
                PlayerPoseType.RENDER,
                getPose().getPosition()
        );
        relativeRotation = roomPose.convertRotationFrom(
                PlayerPoseType.RENDER,
                getPose().getRotation()
        );
    }

    @Override
    protected boolean updateVisibility() {
        return McDebugScreen.isOpen();
    }

    @Override
    protected void onVisibilityChanged() {
        if (isVisible()) {
            orient();
        }
    }



    protected void orient() {
        VRPose head = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM).getHmd();
        Vector3f ahead = new Vector3f(head.getDirection());
        ahead.y = 0;
        if (ahead.lengthSquared() < 1.0e-4f) {
            ahead.set(0, 0, -1);
        }
        ahead.normalize(1f);

        relativePosition = head.getPosition().add(ahead, new Vector3f());
        relativeRotation = new Matrix4f().rotationY(
                (float) (Math.PI + Mth.atan2(ahead.x, ahead.z))
        );
    }


    public void addFooterButton(@NotNull Component text, int buttonWidth, @NotNull Button.OnPress onPress) {
        addButton(
                text,
                nextFooterX, height - FOOTER_HEIGHT + MARGIN / 2,
                buttonWidth, onPress
        );
        nextFooterX += buttonWidth + MARGIN / 2;
    }

    public void addList(@NotNull WidgetSetList list) {
        addRenderableWidget(list);
    }


    private void openPage(DebugPage newPage) {
        page = newPage;
        initAgain = true;
    }


    private Button addButton(Component text, int x, int y, int buttonWidth, Button.OnPress onPress) {
        return addRenderableWidget(
                Button.builder(text, onPress)
                        .pos(x, y).size(buttonWidth, BUTTON_HEIGHT)
                        .build()
        );
    }



    // FIXED GUI SCALE AND RESOLUTION
    @Override
    public void updateSize() {
        guiScaleFactor = 2;
        McScreen.initScreen(this, getRequestedWidthScaled(), getRequestedHeightScaled());
    }
    @Override
    public int getRequestedWidth() {
        return 1240;
    }
    @Override
    public int getRequestedHeight() {
        return 800;
    }


    // OVERLAY SETUP
    @Override
    public boolean isInViewDistance() {
        return true;
    }

    @Override
    public boolean supportsLight() {
        return false;
    }

    @Override
    public boolean supportsDragging() {
        return true;
    }

    @Override
    public boolean supportsResizing() {
        return true;
    }

    @Override
    public @NotNull Component getName() {
        return Component.translatable("visor.overlay.%s.name".formatted(getId()));
    }

    @Override
    public @NotNull Component getDescription() {
        return Component.translatable("visor.overlay.%s.description".formatted(getId()));
    }
}
