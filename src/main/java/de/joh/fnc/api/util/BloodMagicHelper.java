package de.joh.fnc.api.util;

import com.mna.capabilities.playerdata.magic.PlayerMagicProvider;
import com.mna.capabilities.playerdata.progression.PlayerProgressionProvider;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

/**
 * A helper class for blood magic calculations.
 * Used to determine how much blood a blood mage regenerates when sacrificing themselves or others.
 * <br>Every source of blood has a base amount per HP: {@link CommonConfig#BLOOD_PER_SACRIFICED_HP} for the own health
 * (Sacrificial Dagger, Sacrifice Bracelet), {@link CommonConfig#BLOOD_PER_DRAINED_HP} for the health of others (Blood
 * Damage, Sacrificial Lamb). {@link #regenerateMana} multiplies it with the {@link #getBloodModifier} of the player.
 * @see BloodMagicRules
 * @author Joh0210
 */
public class BloodMagicHelper {
    /**
     * Damage type of a blood mage sacrificing their own health, see {@link #sacrificeSelf}
     */
    public static final ResourceKey<DamageType> SELF_SACRIFICE = ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("self_sacrifice"));

    /**
     * How efficiently the player converts health into blood. Everyone gets better with their tier, and Blood Mages are
     * better than all others of the same tier.
     * @param player Player who gains the blood
     * @return Factor on the base amount of blood
     * @see CommonConfig#BLOOD_BONUS_PER_TIER
     * @see CommonConfig#BLOOD_MAGE_FACTOR
     */
    public static float getBloodModifier(@NotNull Player player) {
        int tier = player.getExistingData(PlayerProgressionProvider.PROGRESSION).map(p -> p.getTier()).orElse(BloodMagicRules.MIN_TIER);
        return (float) BloodMagicRules.modifier(tier, BloodPactHelper.isBloodMage(player),
                CommonConfig.BLOOD_BONUS_PER_TIER.get(), CommonConfig.BLOOD_MAGE_FACTOR.get());
    }

    /**
     * Restores the blood gained from a sacrifice: the base amount multiplied by the {@link #getBloodModifier} of the player.
     * @param bloodMage The player performing the sacrifice (does not have to be allied with the Blood Mages).
     * @param sacrifice The entity being sacrificed (can be the blood mage themselves).
     * @param baseBlood The amount of blood before the modifier: the health that was lost * the base amount of the source per HP.
     */
    public static void regenerateMana(@NotNull Player bloodMage, @NotNull LivingEntity sacrifice, float baseBlood) {
        if (baseBlood <= 0) {
            return;
        }

        bloodMage.getExistingData(PlayerMagicProvider.MAGIC).ifPresent(magic -> {
            if (magic.isMagicUnlocked()) {
                magic.getCastingResource().restore(baseBlood * getBloodModifier(bloodMage));
            }
        });
    }

    /**
     * The blood mage sacrifices their own health for blood, e.g. with the Sacrificial Dagger.
     * <br>Nothing may change the exchange rate: the damage ({@link #SELF_SACRIFICE}) ignores armor, shields, effects,
     * enchantments, damage adjustments and invulnerability frames via its tags, and its amount is locked against other
     * event handlers ({@link LockedDamageHelper}), like Final Rest. It has no attacker, so it causes no knockback, and
     * it grants no invulnerability frames against other damage.
     * <br>The blood is calculated from the health that was actually lost (absorption included), so a hit that is
     * cancelled or survived with a totem yields no free blood.
     * @param bloodMage The blood mage sacrificing their health
     * @param amount HP to sacrifice
     * @param baseBloodPerHP Blood per HP lost, before the {@link #getBloodModifier} of the blood mage
     * @return Did the blood mage lose health?
     */
    public static boolean sacrificeSelf(@NotNull Player bloodMage, float amount, float baseBloodPerHP) {
        if (bloodMage.level().isClientSide() || amount <= 0) {
            return false;
        }

        DamageSource source = new DamageSource(bloodMage.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SELF_SACRIFICE));
        float healthBefore = totalHealth(bloodMage);
        int invulnerableTime = bloodMage.invulnerableTime;

        // fails e.g. in creative mode
        boolean hurt = LockedDamageHelper.hurt(bloodMage, source, amount);
        bloodMage.invulnerableTime = invulnerableTime;

        float lost = BloodMagicRules.healthLost(healthBefore, totalHealth(bloodMage));
        if (!hurt || lost <= 0) {
            return false;
        }

        regenerateMana(bloodMage, bloodMage, lost * baseBloodPerHP);
        return true;
    }

    /**
     * The blood mage damages a target and gains blood for it, e.g. with the spell component Blood Damage.
     * <br>Like in {@link #sacrificeSelf}, the blood is calculated from the health that was actually lost (absorption
     * included), so invulnerable targets and overkill yield no free blood.
     * @param bloodMage The blood mage gaining the blood
     * @param target Entity to damage
     * @param source Source of the damage
     * @param amount Damage to deal
     * @param baseBloodPerHP Blood per HP lost, before the {@link #getBloodModifier} of the blood mage
     */
    public static void drain(@NotNull Player bloodMage, @NotNull LivingEntity target, @NotNull DamageSource source, float amount, float baseBloodPerHP) {
        float healthBefore = totalHealth(target);
        if (target.hurt(source, amount)) {
            regenerateMana(bloodMage, target, BloodMagicRules.healthLost(healthBefore, totalHealth(target)) * baseBloodPerHP);
        }
    }

    private static float totalHealth(@NotNull LivingEntity entity) {
        return entity.getHealth() + entity.getAbsorptionAmount();
    }
}
