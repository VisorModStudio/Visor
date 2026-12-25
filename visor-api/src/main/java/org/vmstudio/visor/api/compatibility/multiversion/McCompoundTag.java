package org.vmstudio.visor.api.compatibility.multiversion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if <1.21.5 {
/*import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
*///?}

/**
 * Cross-version facade over [CompoundTag]
 */
@Facade
public final class McCompoundTag {
    private McCompoundTag() {
    }


    public static boolean getBoolOrDefault(CompoundTag self, String key, boolean defaultValue) {
        //? if >=1.21.5 {
        return self.getBooleanOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof NumericTag number ? number.getAsByte() != 0 : defaultValue;
        *///?}
    }

    public static byte getByteOrDefault(CompoundTag self, String key, byte defaultValue) {
        //? if >=1.21.5 {
        return self.getByteOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof NumericTag number ? number.getAsByte() : defaultValue;
        *///?}
    }


    public static short getShortOrDefault(CompoundTag self, String key, short defaultValue) {
        //? if >=1.21.5 {
        return self.getShortOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof NumericTag number ? number.getAsShort() : defaultValue;
        *///?}
    }

    public static int getIntOrDefault(CompoundTag self, String key, int defaultValue) {
        //? if >=1.21.5 {
        return self.getIntOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof NumericTag number ? number.getAsInt() : defaultValue;
        *///?}
    }

    public static long getLongOrDefault(CompoundTag self, String key, long defaultValue) {
        //? if >=1.21.5 {
        return self.getLongOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof NumericTag number ? number.getAsLong() : defaultValue;
        *///?}
    }

    public static float getFloatOrDefault(CompoundTag self, String key, float defaultValue) {
        //? if >=1.21.5 {
        return self.getFloatOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof NumericTag number ? number.getAsFloat() : defaultValue;
        *///?}
    }

    public static double getDoubleOrDefault(CompoundTag self, String key, double defaultValue) {
        //? if >=1.21.5 {
        return self.getDoubleOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof NumericTag number ? number.getAsDouble() : defaultValue;
        *///?}
    }

    public static String getStringOrDefault(CompoundTag self, String key, String defaultValue) {
        //? if >=1.21.5 {
        return self.getStringOr(key, defaultValue);
        //?} else {
        /*return self.get(key) instanceof StringTag string ? string.getAsString() : defaultValue;
        *///?}
    }

    public static CompoundTag getCompoundOrEmpty(CompoundTag self, String key) {
        //? if >=1.21.5 {
        return self.getCompoundOrEmpty(key);
        //?} else {
        /*return self.getCompound(key);
        *///?}
    }

    public static ListTag getListOrEmpty(CompoundTag self, String key) {
        //? if >=1.21.5 {
        return self.getListOrEmpty(key);
        //?} else {
        /*return self.get(key) instanceof ListTag list ? list : new ListTag();
        *///?}
    }
}
