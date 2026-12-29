package de.joh.fnc.compat;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Abstract loader for optional other mods
 * @author Joh0210
 */
public abstract class AddonCompatibleMod
{
    private boolean isLoaded;

    public abstract String getModID();

    public void tryLoad(IEventBus modEventBus)
    {
        if (ModList.get().isLoaded(this.getModID()))
        {
            this.isLoaded = true;

            try
            {
                this.onLoad(modEventBus);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }

        }

    }

    protected abstract void onLoad(IEventBus modEventBus);

    public boolean isLoaded()
    {
        return this.isLoaded;
    }

    public ResourceLocation getLocation(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(this.getModID(), path);
    }
}
