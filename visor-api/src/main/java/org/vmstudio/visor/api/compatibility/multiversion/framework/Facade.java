package org.vmstudio.visor.api.compatibility.multiversion.framework;

import java.lang.annotation.*;

/**
 * Facade is a utility class for cross-version usage of a Minecraft class.
 * <ul>
 *     <li>What it covers: Single Minecraft class.</li>
 *     <li>Class naming: Named after the Minecraft class with the 'Mc' prefix.</li>
 *     <li>Methods naming: Each method is named a general way to keep being meaningful in all versions</li>
 *     <li>Parameters: For method, which use an instance of Minecraft object, its first parameter named {@code self}.</li>
 *     <li>Methods logic: Methods use latest version logic where it is possible, otherwise compatible approach is used
 *     instead.</li>
 * </ul>
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface Facade {
}
