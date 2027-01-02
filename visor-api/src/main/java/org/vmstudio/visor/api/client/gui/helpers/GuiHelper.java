package org.vmstudio.visor.api.client.gui.helpers;

import net.minecraft.util.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.Normalizer;
import java.util.Locale;

public class GuiHelper {
    private GuiHelper() {
        throw new UnsupportedOperationException("This is an utility class and cannot be instantiated");
    }


    /**
     * Renders custom scaled text centered within bounds, scrolling if it overflows.
     *
     * @param guiGraphics the gui graphics context
     * @param font        the font to use
     * @param text        the text to render
     * @param color       the text color
     * @param posX        left edge of the text area
     * @param posY        top edge of the text area
     * @param width       width of the text area
     * @param height      height of the text area
     * @param scale       fixed text scale (1.0 = default)
     * @param center      whether to center the text when it fits
     */
    public static void renderScrollableText(@NotNull GuiGraphicsExtractor guiGraphics,
                                            @NotNull Font font,
                                            @NotNull String text,
                                            int color,
                                            int posX, int posY,
                                            int width, int height,
                                            float scale,
                                            boolean center) {
        if (text.isEmpty()) return;

        if (scale == 1.0f) {
            int textWidth = font.width(text);
            int textHeight = font.lineHeight;

            int x = center ? posX + (width - textWidth) / 2 : posX;
            int y = center ? posY + (height - textHeight) / 2 : posY;

            if (textWidth <= width) {
                McGuiGraphics.drawString(guiGraphics, font, text, x, y, color, false);
            } else {
                int overflow = textWidth - width;
                double d = (double) Util.getMillis() / 1000.0;
                double e = Math.max((double) overflow * 0.5, 3.0);
                double f = Math.sin((Math.PI / 2.0) * Math.cos((Math.PI * 2.0) * d / e)) / 2.0 + 0.5;
                int offset = (int) Mth.lerp(f, 0.0, (double) overflow);

                guiGraphics.enableScissor(posX, posY, posX + width, posY + height);
                McGuiGraphics.drawString(guiGraphics, font, text, posX - offset, y, color, false);
                guiGraphics.disableScissor();
            }
            return;
        }

        float scaledTextWidth = font.width(text) * scale;
        float areaW = width / scale;
        float areaH = height / scale;
        int textWidth = font.width(text);

        int x = posX;
        int y = center
                ? posY + Math.round((areaH - font.lineHeight) / 2f)
                : posY;

        // 1.21.4+ transforms the scissor by the pose, so it must be pushed outside the text scale
        guiGraphics.enableScissor(posX, posY, posX + width, posY + height);
        McGuiGraphics.pushPose(guiGraphics);

        if (scaledTextWidth <= width) {
            if (center) {
                x = posX + Math.round((areaW - textWidth) / 2f);
            }
        } else {
            float overflow = scaledTextWidth - width;
            double d = (double) Util.getMillis() / 1000.0;
            double e = Math.max((double) overflow * 0.5, 3.0);
            double f = Math.sin((Math.PI / 2.0) * Math.cos((Math.PI * 2.0) * d / e)) / 2.0 + 0.5;
            // not truncated: below scale 1 the lost pixel would clip the last glyph
            float offset = (float) Mth.lerp(f, 0.0, (double) overflow);

            McGuiGraphics.translate(guiGraphics, -offset, 0);
        }

        McGuiGraphics.translate(guiGraphics, posX, posY);
        McGuiGraphics.scale(guiGraphics, scale, scale);
        McGuiGraphics.translate(guiGraphics, -posX, -posY);

        McGuiGraphics.drawString(guiGraphics, font, text, x, y, color, false);

        McGuiGraphics.popPose(guiGraphics);
        guiGraphics.disableScissor();
    }

    public static void renderScalableText(@NotNull GuiGraphicsExtractor guiGraphics,
                                          @NotNull Font font,
                                          @NotNull String text,
                                          int color,
                                          int posX, int posY,
                                          int width, int height,
                                          boolean center) {
        renderScalableText(
                guiGraphics,
                font,
                text,
                color,
                posX, posY,
                width, height,
                1.0f,
                center
        );
    }

    public static void renderScalableText(@NotNull GuiGraphicsExtractor guiGraphics,
                                          @NotNull Font font,
                                          @NotNull String text,
                                          int color,
                                          int posX, int posY,
                                          int width, int height,
                                          float maxScale,
                                          boolean center) {
        if (text.isEmpty()) return;

        float textWidth = font.width(text);
        float textHeight = font.lineHeight;

        float heightScale = (float) height / font.lineHeight;

        float scale = Math.min(maxScale, Math.min(width / textWidth, heightScale));


        float dispW = textWidth * scale;
        float dispH = textHeight * scale;

        float drawX = posX;
        float drawY = posY;
        if (center) {
            float targetX = posX + (width  - dispW) * 0.5f;
            float targetY = posY + (height - dispH) * 0.5f;
            drawX = targetX;
            drawY = targetY;
        }

        McGuiGraphics.pushPose(guiGraphics);

        // Apply the transform FIRST, before scissoring
        McGuiGraphics.translate(guiGraphics, drawX, drawY);
        McGuiGraphics.scale(guiGraphics, scale, scale);
        McGuiGraphics.translate(guiGraphics, -drawX, -drawY);

        // Calculate text position in the transformed space
        float baseX = drawX;
        float baseY = drawY;

        McGuiGraphics.drawString(guiGraphics, font, text, Math.round(baseX), Math.round(baseY), color, false);


        // Restore transform state
        McGuiGraphics.popPose(guiGraphics);

    }

    /**
     * If the text contains the searched one, ignoring case and accents
     */
    public static boolean matchesSearch(@Nullable String text, @NotNull String search) {
        return normalizeForSearch(text).contains(normalizeForSearch(search));
    }

    private static String normalizeForSearch(String text) {
        if (text == null) return "";
        String noAccents = Normalizer
                .normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return noAccents.toLowerCase(Locale.ROOT).trim();
    }


}
