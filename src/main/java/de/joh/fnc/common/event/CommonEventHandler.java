package de.joh.fnc.common.event;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.util.FinalRestHelper;
import de.joh.fnc.api.util.ModTags;
import de.joh.fnc.common.effect.beneficial.KindledHeartMobEffect;
import de.joh.fnc.common.effect.harmful.HexMobEffect;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.item.WildPickaxeItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Handler for Forge-Events that do not belong to any particular category
 * @author Joh0210
 */
@Mod.EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonEventHandler {
    /**
     * @see HexMobEffect
     */
    @SubscribeEvent
    public static void onLivingHeal(final LivingHealEvent event){
        LivingEntity entity = event.getEntity();

        if (entity.hasEffect(EffectInit.HEX.get())){
            event.setCanceled(true);
        }
    }

    /**
     * Only if no other mod keeps the effect.
     * @see KindledHeartMobEffect
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectRemoved(final MobEffectEvent.Remove event){
        KindledHeartMobEffect.onEffectRemoved(event);
    }

    /**
     * @see KindledHeartMobEffect
     */
    @SubscribeEvent
    public static void onEffectExpired(final MobEffectEvent.Expired event){
        KindledHeartMobEffect.onEffectExpired(event);
    }

    /**
     * @see FinalRestHelper
     */
    @SubscribeEvent
    public static void onServerTick(final TickEvent.ServerTickEvent event){
        if (event.phase == TickEvent.Phase.END) {
            FinalRestHelper.tickScheduledChecks();
        }
    }

    /**
     * @see FinalRestHelper
     */
    @SubscribeEvent
    public static void onServerStopped(final ServerStoppedEvent event){
        FinalRestHelper.clearScheduledChecks();
    }

    /**
     * Handles the random block(s) of the WildPickaxe
     * @see WildPickaxeItem
     * @see WildPickaxeItem#getOreDropCount
     */
    @SubscribeEvent
    public static void onBreak(final BlockEvent.BreakEvent event){
        if(ModTags.isBlockIn(event.getState().getBlock(), ModTags.Blocks.ORES) && !event.isCanceled() && (
            event.getPlayer().getMainHandItem().getItem() instanceof WildPickaxeItem   ||
                    event.getPlayer().getOffhandItem().getItem() instanceof WildPickaxeItem ||
                    event.getPlayer().hasEffect(EffectInit.RANDOM_ORE_MINER.get()
            )
        )){

            int oreDropCount = 1;

            if(event.getPlayer().getMainHandItem().getItem() instanceof WildPickaxeItem wp){
                wp.usedByPlayer(event.getPlayer());
                oreDropCount = Math.max(oreDropCount, wp.getOreDropCount(event.getPlayer()));
            }


            if(event.getPlayer().getOffhandItem().getItem() instanceof WildPickaxeItem wp){
                wp.usedByPlayer(event.getPlayer());
                oreDropCount = Math.max(oreDropCount, wp.getOreDropCount(event.getPlayer()));
            }

            Block block = ModTags.getRandomBlocks(ModTags.Blocks.ORES);
            if(block != null) {
                event.setCanceled(true);

                //break effect:
                event.getLevel().setBlock(event.getPos(), block.defaultBlockState(), 3);
                event.getLevel().destroyBlock(event.getPos(), false, null);

                //random drop:
                Block.dropResources(block.defaultBlockState(), event.getPlayer().level(), event.getPos(), null, event.getPlayer(), event.getPlayer().getMainHandItem());

                //additional random drops (each one is rolled independently):
                for(int i = 1; i < oreDropCount; i++) {
                    Block extraBlock = ModTags.getRandomBlocks(ModTags.Blocks.ORES);
                    if(extraBlock != null) {
                        Block.dropResources(extraBlock.defaultBlockState(), event.getPlayer().level(), event.getPos(), null, event.getPlayer(), event.getPlayer().getMainHandItem());
                    }
                }
            }
        }
    }
}
