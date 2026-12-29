package de.joh.fnc.api.util;

import com.mna.capabilities.playerdata.magic.PlayerMagicProvider;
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
 * @author Joh0210
 */
public class BloodMagicHelper {
    /**
     * Damage type of a blood mage sacrificing their own health, see {@link #sacrificeSelf}
     */
    public static final ResourceKey<DamageType> SELF_SACRIFICE = ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("self_sacrifice"));

    /**
     * Calculates the amount of blood regenerated based on the sacrifice.
     * @param bloodMage The blood mage performing the sacrifice.
     * @param sacrifice The entity being sacrificed (can be the blood mage themselves).
     * @param amountPaid The amount of health that was paid/lost for the sacrifice.
     */
    public static void regenerateMana(Player bloodMage, LivingEntity sacrifice, float amountPaid) {
        int regenerationAmount = (int) amountPaid;

        bloodMage.getExistingData(PlayerMagicProvider.MAGIC).ifPresent(magic -> {
            if (magic.isMagicUnlocked()) {
                magic.getCastingResource().restore(regenerationAmount);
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
     * @param bloodPerHP Blood the blood mage regains per HP lost
     * @return Did the blood mage lose health?
     */
    public static boolean sacrificeSelf(@NotNull Player bloodMage, float amount, float bloodPerHP) {
        if (bloodMage.level().isClientSide() || amount <= 0) {
            return false;
        }

        DamageSource source = new DamageSource(bloodMage.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SELF_SACRIFICE));
        float healthBefore = bloodMage.getHealth() + bloodMage.getAbsorptionAmount();
        int invulnerableTime = bloodMage.invulnerableTime;

        // fails e.g. in creative mode
        boolean hurt = LockedDamageHelper.hurt(bloodMage, source, amount);
        bloodMage.invulnerableTime = invulnerableTime;

        float lost = healthBefore - (bloodMage.getHealth() + bloodMage.getAbsorptionAmount());
        if (!hurt || lost <= 0) {
            return false;
        }

        regenerateMana(bloodMage, bloodMage, lost * bloodPerHP);
        return true;
    }
}
