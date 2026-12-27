package org.vmstudio.visor.api.compatibility.multiversion;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [Identifier / ResourceLocation]
 */
@Facade
public final class McIdentifier {
    private McIdentifier() {
    }

    public static Identifier create(String namespace, String path) {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath(namespace, path);
        //?} else {
        /*return new ResourceLocation(namespace, path);
        *///?}
    }

    public static Identifier create(String location) {
        //? if >=1.21 {
        return Identifier.parse(location);
        //?} else {
        /*return new ResourceLocation(location);
         *///?}
    }


    @Nullable
    public static Identifier tryCreate(String namespace, String path) {
        return Identifier.tryBuild(namespace, path);
    }

    @Nullable
    public static Identifier tryCreate(String location) {
        return Identifier.tryParse(location);
    }

}
