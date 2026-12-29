package de.joh.fnc.common.spell.component;

import com.mna.api.affinity.Affinity;
import com.mna.api.faction.IFaction;
import com.mna.api.sound.SFX;
import com.mna.api.spells.ComponentApplicationResult;
import com.mna.api.spells.SpellPartTags;
import com.mna.api.spells.attributes.Attribute;
import com.mna.api.spells.attributes.AttributeValuePair;
import com.mna.api.spells.base.IModifiedSpellPart;
import com.mna.api.spells.parts.SpellEffect;
import com.mna.api.spells.targeting.SpellContext;
import com.mna.api.spells.targeting.SpellSource;
import com.mna.api.spells.targeting.SpellTarget;
import de.joh.fnc.common.capability.GamblerBlowCapability;
import de.joh.fnc.common.capability.GamblerBlowCapabilityProvider;
import de.joh.fnc.common.effect.beneficial.KindledHeartMobEffect;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Heartburn: the target pays a share of its maximum health ({@link CommonConfig#HEARTBURN_SELF_COST} for the caster itself,
 * {@link CommonConfig#HEARTBURN_OTHER_COST} for others) and receives {@link KindledHeartMobEffect}, which heals 100% of its maximum health
 * ({@link CommonConfig#HEARTBURN_OTHER_HEAL} for others) over the duration.
 * <br>The cost is dealt as unblockable damage (damage type {@link #DAMAGE_TYPE}). The spell fails if the target cannot pay it,
 * already has the effect, is on cooldown or cannot receive the effect.
 * <br>A shorter duration heals faster, so it is the more expensive one.
 * @author Joh0210
 */
public class HeartburnComponent extends SpellEffect {
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("heartburn"));

    public HeartburnComponent(ResourceLocation guiIcon) {
        // default = maximum, so every step less costs complexity
        // minimum 15 s: no instant full heal, and M&A's Purge (only effects with at least 11 s left) can always remove it
        super(guiIcon, new AttributeValuePair(Attribute.DURATION, 60.0F, 10.0F, 100.0F, 5.0F, 5.0F));
    }

    @Override
    public ComponentApplicationResult ApplyEffect(SpellSource source, SpellTarget target, IModifiedSpellPart<SpellEffect> modificationData, SpellContext context) {
        if (context.getLevel().isClientSide()) {
            return ComponentApplicationResult.SUCCESS;
        }
        if (!target.isLivingEntity()) {
            return ComponentApplicationResult.FAIL;
        }

        LivingEntity entity = target.getLivingEntity();
        LivingEntity caster = source.getCaster();
        boolean self = entity == caster;
        GamblerBlowCapability cap = entity.getCapability(GamblerBlowCapabilityProvider.GAMBLER_BLOW).orElse(null);
        if (cap == null) {
            return ComponentApplicationResult.FAIL;
        }

        if (entity.hasEffect(EffectInit.KINDLED_HEART.get())) {
            sendMessage(source, Component.translatable("fnc:components/heartburn.already_active"));
            return ComponentApplicationResult.FAIL;
        }

        long remainingCooldown = cap.getHeartburnCooldownEnd() - context.getLevel().getGameTime();
        if (remainingCooldown > 0) {
            sendMessage(source, Component.translatable("fnc:components/heartburn.cooldown", (remainingCooldown + 19) / 20));
            return ComponentApplicationResult.FAIL;
        }

        float cost = entity.getMaxHealth() * (self ? CommonConfig.HEARTBURN_SELF_COST.get() : CommonConfig.HEARTBURN_OTHER_COST.get()) * 0.01f;
        // absorption may pay the cost, but the target must survive it
        if (cost >= entity.getHealth() + entity.getAbsorptionAmount()) {
            sendMessage(source, Component.translatable("fnc:components/heartburn.not_enough_health"));
            return ComponentApplicationResult.FAIL;
        }

        // first the effect, so entities that cannot receive it take no damage
        int duration = (int) (modificationData.getValue(Attribute.DURATION) * 20);
        if (!entity.addEffect(new MobEffectInstance(EffectInit.KINDLED_HEART.get(), duration, 0), caster)) {
            return ComponentApplicationResult.FAIL;
        }
        cap.setHeartburnHealPool(self ? 1.0f : CommonConfig.HEARTBURN_OTHER_HEAL.get() * 0.01f);
        cap.setHeartburnCaster(self || caster == null ? null : caster.getUUID());

        if (cost > 0) {
            var damageType = context.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE_TYPE);
            entity.hurt(self || caster == null ? new DamageSource(damageType) : new DamageSource(damageType, caster), cost);
        }

        return ComponentApplicationResult.SUCCESS;
    }

    private static void sendMessage(SpellSource source, Component message) {
        Player player = source.getPlayer();
        if (player != null) {
            player.displayClientMessage(message, true);
        }
    }

    @Override
    public SoundEvent SoundEffect() {
        return SFX.Spell.Buff.BLOOD;
    }

    @Override
    public Affinity getAffinity() {
        return Affinity.BLOOD;
    }

    @Override
    public float initialComplexity() {
        return 20.0F;
    }

    @Override
    public int requiredXPForRote() {
        return 300;
    }

    @Override
    public SpellPartTags getUseTag() {
        return SpellPartTags.FRIENDLY;
    }

    @Override
    public IFaction getFactionRequirement() {
        return FactionInit.BLOOD_MAGE;
    }

    @Override
    public boolean targetsBlocks() {
        return false;
    }
}
