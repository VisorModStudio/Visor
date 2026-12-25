package org.vmstudio.visor.api.compatibility.multiversion.util;

import net.minecraft.util.StringUtil;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if <1.20.5 {
/*import net.minecraft.SharedConstants;
*///?}

/**
 * Cross-version facade over {@link StringUtil}
 */
@Facade
public final class McStringUtil {
    private McStringUtil() {
    }

    /**
     * {@code text} filtered by {@link #isAllowedChatCharacter(int)}
     */
    public static String filterText(String text) {
        //? if >=1.20.5 {
        return StringUtil.filterText(text);
        //?} else {
        /*return SharedConstants.filterText(text);
        *///?}
    }

    /**
     * Same as {@link #filterText(String)}, but keeps the line breaks ({@code \n}) when {@code allowLineBreaks} is true.
     */
    public static String filterText(String text, boolean allowLineBreaks) {
        //? if >=1.20.5 {
        return StringUtil.filterText(text, allowLineBreaks);
        //?} else {
        /*return SharedConstants.filterText(text, allowLineBreaks);
        *///?}
    }

    /**
     * Whether chat allows the character {@code codePoint}: any from the space on, except DEL and {@code §}, which starts
     * a formatting code.
     */
    public static boolean isAllowedChatCharacter(int codePoint) {
        //? if >=1.21.9 {
        return StringUtil.isAllowedChatCharacter(codePoint);
        //?} elif >=1.20.5 {
        /*return Character.isBmpCodePoint(codePoint)
                ? StringUtil.isAllowedChatCharacter((char) codePoint)
                : codePoint > Character.MAX_VALUE;
        *///?} else {
        /*return Character.isBmpCodePoint(codePoint)
                ? SharedConstants.isAllowedChatCharacter((char) codePoint)
                : codePoint > Character.MAX_VALUE;
        *///?}
    }
}
