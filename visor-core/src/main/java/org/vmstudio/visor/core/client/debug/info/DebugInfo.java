package org.vmstudio.visor.core.client.debug.info;

import org.jetbrains.annotations.NotNull;

public interface DebugInfo {

    @NotNull String getTitle();

    void collect(@NotNull DebugRows rows);
}
