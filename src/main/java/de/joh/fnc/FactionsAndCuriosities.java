package de.joh.fnc;

import com.mna.api.guidebook.RegisterGuidebooksEvent;
import com.mojang.logging.LogUtils;
import de.joh.fnc.api.util.AttributeInit;
import de.joh.fnc.common.init.AttachmentInit;
import de.joh.fnc.common.init.CreativeModeTabInit;
import de.joh.fnc.common.init.DataComponentInit;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.init.ItemInit;
import de.joh.fnc.common.item.material.ArmorMaterials;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.fnc.common.util.ModItemProperties;
import de.joh.fnc.common.util.RLoc;
import de.joh.fnc.compat.AddonCompatibleManager;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

/**
 * Main class of this mod, and initialization of some elements.
 * @author Joh0210
 */
@Mod(FactionsAndCuriosities.MOD_ID)
public class FactionsAndCuriosities {
    public static FactionsAndCuriosities instance;
    public static final String MOD_ID = "fnc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FactionsAndCuriosities(IEventBus modEventBus, ModContainer modContainer) {
        instance = this;

        CreativeModeTabInit.register(modEventBus);
        ItemInit.register(modEventBus);
        ArmorMaterials.register(modEventBus);
        DataComponentInit.register(modEventBus);
        AttachmentInit.register(modEventBus);
        EffectInit.register(modEventBus);
        AttributeInit.register(modEventBus);

        modEventBus.addListener(this::setup);
        modEventBus.addListener(this::clientSetup);

        AddonCompatibleManager.visit(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC, MOD_ID+"-common.toml");

        NeoForge.EVENT_BUS.register(this);
    }

    private void setup(final FMLCommonSetupEvent event){
        LOGGER.info(MOD_ID + ": init");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        ModItemProperties.addCustomItemProperties();
    }

    /**
     * Registration of the ingame guide.
     */
    @SubscribeEvent
    public void onRegisterGuidebooks(final RegisterGuidebooksEvent event) {
        event.getRegistry().addGuidebookPath(RLoc.create("guide/base"));
    }
}