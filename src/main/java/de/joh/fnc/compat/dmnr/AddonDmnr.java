package de.joh.fnc.compat.dmnr;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.fnc.compat.AddonCompatibleMod;
import de.joh.fnc.compat.dmnr.common.init.AddonDmnrWildMagicInit;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

public class AddonDmnr extends AddonCompatibleMod {
    public static final String MOD_ID = DragonMagicAndRelics.MOD_ID;

    public static ResourceLocation rl(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public String getModID()
    {
        return MOD_ID;
    }

    @Override
    protected void onLoad(IEventBus modEventBus)
    {
        modEventBus.register(AddonDmnrWildMagicInit.class);
    }
}
