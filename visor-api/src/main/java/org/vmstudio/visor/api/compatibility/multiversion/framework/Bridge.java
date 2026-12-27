package org.vmstudio.visor.api.compatibility.multiversion.framework;

import java.lang.annotation.*;

/**
 * Bridge is the single cross-version API for a part of Minecraft's logic that works differently between versions,
 * such as shaders or the rendering pipeline.
 * <ul>
 *     <li>What it covers: One part of the Minecraft logic,
 *     which can't be described just as a facade/adapter or replica.</li>
 *     <li>Class naming: Named after that logic with the 'Mc' prefix.</li>
 * </ul>
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface Bridge {
}
