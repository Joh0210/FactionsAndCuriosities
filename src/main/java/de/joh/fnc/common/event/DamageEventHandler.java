package de.joh.fnc.common.event;

import com.mna.api.entities.DamageHelper;
import com.mna.api.spells.SpellPartTags;
import com.mna.api.spells.targeting.SpellTarget;
import de.joh.fnc.api.smite.SmiteHelper;
import de.joh.fnc.api.util.LockedDamageHelper;
import de.joh.fnc.api.util.ModTags;
import de.joh.fnc.api.util.Quality;
import de.joh.fnc.api.wildmagic.WildMagicHelper;
import de.joh.fnc.common.effect.beneficial.ExplosionResistanceMobEffect;
import de.joh.fnc.common.effect.beneficial.FrenzyMobEffect;
import de.joh.fnc.common.effect.beneficial.PostponementMobEffect;
import de.joh.fnc.common.effect.harmful.HexMobEffect;
import de.joh.fnc.common.effect.harmful.SacrificialLambMobEffect;
import de.joh.fnc.common.effect.neutral.GamblersBlowMobEffect;
import de.joh.fnc.common.faction.PaladinFaction;
import de.joh.fnc.common.init.AttachmentInit;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.init.EnchantmentInit;
import de.joh.fnc.common.init.ItemInit;
import de.joh.fnc.common.item.*;
import de.joh.fnc.common.spell.shape.CounterAttackShape;
import de.joh.fnc.FactionsAndCuriosities;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Handler for NeoForge events that revolve around damage and attacks
 * @author Joh0210
 */
@EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID)
public class DamageEventHandler {
    /**
     * Attacks and the changes of the damage amount. Later effects of a hit, which need to know whether the hit really
     * reaches the target, are in {@link #onLivingDamageStart}.
     * @see ExplosionResistanceMobEffect
     * @see SmiteHelper
     * @see HexMobEffect
     */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event){
        onLivingAttack(event);
        // the event is also fired for hits that are ignored, because the target was hurt shortly before
        if(!event.isCanceled() && !DamageHelper.isOnHurtCooldown(event)){
            adjustDamage(event);
        }
    }

    private static void adjustDamage(LivingIncomingDamageEvent event){
        // e.g. Heartburn: always exactly its share of the maximum health
        if(event.getSource().is(ModTags.DamageTypes.BYPASSES_DAMAGE_ADJUSTMENT)){
            return;
        }

        // postponed damage is adjusted when it is dealt
        if(PostponementMobEffect.isPostponed(event.getEntity(), event.getSource())){
            return;
        }

        if(PaladinFaction.eventHandlePaladinDamageAdjustment(event)){
            return;
        }

        GamblersBlowMobEffect.eventHandleDamageAdjustment(event);
        SecondChanceItem.eventSecondDamage(event);
        HeavyWeaponRingItem.eventHeavyWeapon(event);
        FrenzyMobEffect.eventFrenzyDamage(event);

        LivingEntity targetEntity = event.getEntity();
        MobEffectInstance instance = targetEntity.getEffect(EffectInit.HEX);

        if (instance != null && event.getAmount() >= 1){
            event.setAmount(Math.max(event.getAmount() * (1 + 0.25f * (instance.getAmplifier() + 1)), 1));
        }

        if(isMagic(event.getSource()) && targetEntity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof DivineArmorItem divineArmor && divineArmor.isSetEquipped(targetEntity)){
            event.setAmount(event.getAmount() * (1.0f - 0.5f));
            if(targetEntity instanceof Player){
                divineArmor.usedByPlayer((Player) targetEntity);
            }
        }
    }

    /**
     * Effects that prevent the damage of a hit without ignoring the hit itself: it still causes invulnerability frames.
     * @see PostponementMobEffect
     * @see SecondChanceItem
     * @see CounterAttackShape
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDamageStart(LivingDamageEvent.Pre event){
        if(event.getSource().is(ModTags.DamageTypes.BYPASSES_DAMAGE_ADJUSTMENT)
                || PostponementMobEffect.postponement(event)
                || SecondChanceItem.eventSecondArmor(event)
        ){
            return;
        }

        if(event.getEntity() instanceof Player target && event.getSource().getEntity() instanceof LivingEntity attacker){
            CounterAttackShape.applyCounterAttack(target, attacker);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        FrenzyItem.eventFrenzyKill(event);
        event.getEntity().getData(AttachmentInit.GAMBLER_BLOW).setFinalDualLost(true);
    }

    /**
     * Last handler: reverts changes of other handlers to locked damage (Final Rest, self-sacrifices).
     * @see LockedDamageHelper
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingIncomingDamageLast(LivingIncomingDamageEvent event) {
        LockedDamageHelper.lockHurtAmount(event);
    }

    /**
     * First handler: remembers the locked damage.
     * @see LockedDamageHelper
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDamageFirst(LivingDamageEvent.Pre event) {
        LockedDamageHelper.recordDamageAmount(event);
    }

    /**
     * Last handler: reverts changes of other handlers to locked damage (Final Rest, self-sacrifices).
     * @see LockedDamageHelper
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamageLast(LivingDamageEvent.Pre event) {
        LockedDamageHelper.lockDamageAmount(event);
    }

    /**
     * @see BlackCatBraceletItem
     * @see PaladinSwordItem
     */
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        // e.g. blocked, postponed or prevented by a Second Chance
        if(event.getNewDamage() <= 0){
            return;
        }

        if(event.getSource().getEntity() instanceof LivingEntity source
                && !source.level().isClientSide()
                && (event.getSource().is(SmiteHelper.getSmiteDamage()) || event.getSource().is(SmiteHelper.getMagicSmiteDamage()))
                && source.getMainHandItem().getItem() instanceof PaladinSwordItem sword)
        {
            source.heal(DamageHelper.getHealthDamage(event) * sword.getHealFactor(source));
        }

        if (event.getSource().getEntity() instanceof Player source && source != event.getEntity() && !source.level().isClientSide()) {
            LivingEntity target = event.getEntity();
            BlackCatBraceletItem blackCatBracelet = (BlackCatBraceletItem) ItemInit.BLACK_CAT_BRACELET.get();
            if (source.getMainHandItem().isEmpty() && blackCatBracelet.isEquippedAndHasMana(source, 20.0F, true)) {
               Quality maxQuality = blackCatBracelet.getMaxQuality(source);
               WildMagicHelper.performRandomWildMagic(target, new SpellTarget(target), SpellPartTags.FRIENDLY,(wm, s, t, ct) -> wm.getQuality(SpellPartTags.FRIENDLY).ordinal() <= maxQuality.ordinal());
            }
        }
        SacrificialLambMobEffect.sacrificeLamb(event);
    }

    /**
     * @see ExplosionResistanceMobEffect
     * @see SmiteHelper
     */
    private static void onLivingAttack(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!event.getEntity().level().isClientSide) {
            //protection against explosions
            if (source.is(DamageTypeTags.IS_EXPLOSION) && event.getEntity().hasEffect(EffectInit.EXPLOSION_RESISTANCE)) {
                event.setCanceled(true);
                return;
            }

            //Smites
            if(source.getDirectEntity() instanceof Player && source.is(DamageTypes.PLAYER_ATTACK)){
                SmiteHelper.applySmite((Player) source.getDirectEntity(), event.getEntity(), ((Player) source.getDirectEntity()).getItemBySlot(EquipmentSlot.MAINHAND).getEnchantmentLevel(EnchantmentInit.getHolySmite(event.getEntity().level())) >= 1);
            }
            else if (source.getDirectEntity() instanceof AbstractArrow
                    && source.getDirectEntity().getPersistentData().getBoolean("fnc_smite_arrow")
                    && source.getEntity() instanceof Player
            ) {
                Player shooter = (Player) source.getEntity();
                SmiteHelper.applySmite(shooter, event.getEntity(), ((BlessedBowItem) ItemInit.BLESSED_BOW.get()).isHolySmite(shooter));
            }

            // the Smite may have killed the target already
            if (event.getEntity().isDeadOrDying()) {
                event.setCanceled(true);
            }
        }
    }

    //TODO: use normal damageSource.isMagic() when it's re added
    public static boolean isMagic(DamageSource damageSource){
        return damageSource.is(DamageTypeTags.BYPASSES_ARMOR);
    }
}
