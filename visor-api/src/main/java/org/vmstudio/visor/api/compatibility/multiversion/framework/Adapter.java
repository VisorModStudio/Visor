package org.vmstudio.visor.api.compatibility.multiversion.framework;

import java.lang.annotation.*;

/**
 * Adapter is a cross-version class extending or implementing targeted Minecraft class/interface
 * <ul>
 *     <li>What it covers: Single Minecraft class or interface.</li>
 *     <li>Class naming: Named after the Minecraft class with the 'Mc' prefix.</li>
 *     <li>Methods logic: Overrides the vanilla methods, so they use hooks instead.</li>
 *     <li>Hooks: Stable cross-version methods instead of vanilla.</li>
 *     <li>Hooks naming: Each hook method is named a general way to keep being meaningful in all versions, with the 'mc'
 *     prefix.</li>
 * </ul>
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface Adapter {
}
