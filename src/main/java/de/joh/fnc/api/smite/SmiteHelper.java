package de.joh.fnc.api.smite;

import com.mna.api.sound.SFX;
import com.mna.api.spells.base.ISpellDefinition;
import de.joh.fnc.api.event.AddSmiteEvent;
import de.joh.fnc.api.event.PerformSmiteEvent;
import de.joh.fnc.api.spell.component.SmiteComponent;
import de.joh.fnc.common.capability.SmiteEntry;
import de.joh.fnc.common.capability.SmitePlayerCapability;
import de.joh.fnc.common.effect.beneficial.PaladinSmiteMobEffect;
import de.joh.fnc.common.init.AttachmentInit;
import de.joh.fnc.common.event.DamageEventHandler;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;

/**
 * A Helper for Smites.
 * @see SmiteMobEffect
 * @see SmiteComponent
 * @author Joh0210
 */
public class SmiteHelper {
    /**
     * Adds the Smite Effect to a Player as a Mob Effect and in the smite data of the player.
     * <br>The Duration of the SmiteMobEffect is defined by the {@link CommonConfig}; (Base 30s)
     * @see SmiteComponent
     * @see SmitePlayerCapability
     */
    public static void addSmite(Player player, SmiteMobEffect smiteEffect, int damage, int range, int magnitude, int duration, int precision) {
        AddSmiteEvent event = new AddSmiteEvent(player);
        NeoForge.EVENT_BUS.post(event);
        if(!event.isCanceled()) {
            player.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(smiteEffect), event.getDuration(), 0));
            player.getData(AttachmentInit.PLAYER_SMITE).addSmite(smiteEffect, damage, range, magnitude, duration, precision);
        }
    }

    /**
     * Removes a Smite Effect from the smite data of a player.
     * <br>Called when the {@link SmiteMobEffect#onEffectEnd(LivingEntity, int) SmiteMobEffect} runes out.
     * @see SmiteMobEffect
     * @see SmitePlayerCapability
     */
    public static void removeSmite(Player player, SmiteMobEffect smiteEffect){
        player.getData(AttachmentInit.PLAYER_SMITE).removeSmite(smiteEffect);
    }

    public static void removeSmiteFromShape(Player player){
        player.getData(AttachmentInit.PLAYER_SMITE).removeSmiteFromShape();
    }

    /**
     * Applies the Smite Effect on the Target.
     * <br>Called when the source makes a direct melee attack against the target.
     * <br><br>In addition to the actual {@link SmiteMobEffect#performSmite(Player, LivingEntity, int, int, int, int) Smite-Effects}, a certain amount of damage is also added.
     * The base value cannot exceed the amount defined by the {@link CommonConfig}, but the {@link PerformSmiteEvent#getDamageMod() damageMod} is not effected by this rule.
     * @see DamageEventHandler
     */
    public static void applySmite(Player source, LivingEntity target, boolean isMagic){
        SmitePlayerCapability smiteCapability = source.getData(AttachmentInit.PLAYER_SMITE);
        ArrayList<SmiteEntry> smites = smiteCapability.getSmites();
        ISpellDefinition smiteFromShape = smiteCapability.getSmiteFromShape();

        if(smites.isEmpty() && smiteFromShape == null){
            return;
        }

        PerformSmiteEvent event = new PerformSmiteEvent(source, target, smites, smiteFromShape);
        NeoForge.EVENT_BUS.post(event);
        if(!event.isCanceled()) {
            target.hurt(new DamageSource(
                    source.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(isMagic ? getMagicSmiteDamage() : getSmiteDamage()),
                    source,
                    source), event.getDamage(false));
            if(event.getSmiteFromShape() != null){
                PaladinSmiteMobEffect.performSmite(source, target, event.getSmiteFromShape());
            }
            for(SmiteEntry entry : event.getSmites()){
                entry.getSmite().performSmite(source, target, entry.getRange(), entry.getMagnitude(), entry.getDuration(), entry.getPrecision());
            }
        }

        source.level().playSeededSound(null, source.getX(), source.getY(), source.getZ(), SFX.Spell.Cast.KABLAM.get(), SoundSource.PLAYERS, 0.23F, 0.9F + (float)Math.random() * 0.2F, 0);
    }

    public static ResourceKey<DamageType> getSmiteDamage(){
        return ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("spell_smite"));
    }

    public static ResourceKey<DamageType> getMagicSmiteDamage(){
        return ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("spell_magic_smite"));
    }
}
