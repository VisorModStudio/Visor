package org.vmstudio.visor.api.compatibility.multiversion.framework;

import java.lang.annotation.*;

/**
 * Replica is a type used instead of a Minecraft type that is renamed or reshaped between versions.
 * <ul>
 *     <li>What it covers: Single Minecraft type.</li>
 *     <li>Class naming: Named after the Minecraft type's latest name, with the 'Mc' prefix.</li>
 *     <li>Shape: Usually an enum or an immutable class. It can also own a resource the library manages.</li>
 *     <li>Conversion: Converts from the running version's type, and back to it where that type exists.</li>
 * </ul>
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface Replica {
}
