package de.joh.fnc.common.util;

import de.joh.fnc.FactionsAndCuriosities;
import net.minecraft.resources.ResourceLocation;

/**
 * Creation of the ResourceLocations for this mod.
 * @author Joh0210
 */
public class RLoc
{
    public static ResourceLocation create(final String path) {
        return ResourceLocation.fromNamespaceAndPath(FactionsAndCuriosities.MOD_ID, path);
    }
}
