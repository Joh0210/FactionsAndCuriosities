package de.joh.fnc.common.event;

import de.joh.fnc.api.util.EffectEndListener;
import de.joh.fnc.api.util.FinalRestHelper;
import de.joh.fnc.api.util.ModTags;
import de.joh.fnc.common.effect.beneficial.KindledHeartMobEffect;
import de.joh.fnc.common.effect.beneficial.PostponementMobEffect;
import de.joh.fnc.common.effect.harmful.HexMobEffect;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.item.WildPickaxeItem;
import de.joh.fnc.FactionsAndCuriosities;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Handler for NeoForge events that do not belong to any particular category
 * @author Joh0210
 */
@EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID)
public class CommonEventHandler {
    /**
     * @see HexMobEffect
     */
    @SubscribeEvent
    public static void onLivingHeal(final LivingHealEvent event){
        LivingEntity entity = event.getEntity();

        if (entity.hasEffect(EffectInit.HEX)){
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
        onEffectEnd(event);
    }

    /**
     * @see KindledHeartMobEffect
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectExpired(final MobEffectEvent.Expired event){
        KindledHeartMobEffect.onEffectExpired(event);
        onEffectEnd(event);
    }

    /**
     * @see EffectEndListener
     */
    private static void onEffectEnd(final MobEffectEvent event){
        MobEffectInstance instance = event.getEffectInstance();
        if (instance != null && !event.getEntity().level().isClientSide() && instance.getEffect().value() instanceof EffectEndListener listener) {
            listener.onEffectEnd(event.getEntity(), instance.getAmplifier());
        }
    }

    /**
     * Renewing Postponement deals the damage that was postponed so far.
     * @see PostponementMobEffect
     */
    @SubscribeEvent
    public static void onEffectAdded(final MobEffectEvent.Added event){
        MobEffectInstance oldInstance = event.getOldEffectInstance();
        if (oldInstance != null && !event.getEntity().level().isClientSide()
                && oldInstance.getEffect().value() == EffectInit.POSTPONEMENT.get()
                && new MobEffectInstance(oldInstance).update(event.getEffectInstance())
        ) {
            PostponementMobEffect.dealPostponedDamage(event.getEntity());
        }
    }

    /**
     * @see FinalRestHelper
     */
    @SubscribeEvent
    public static void onServerTick(final ServerTickEvent.Post event){
        FinalRestHelper.tickScheduledChecks();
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
                    event.getPlayer().hasEffect(EffectInit.RANDOM_ORE_MINER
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
