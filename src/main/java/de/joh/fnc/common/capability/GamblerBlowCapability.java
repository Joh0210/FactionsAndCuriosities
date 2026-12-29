package de.joh.fnc.common.capability;

import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

/**
 * Capability for GamblersBlowMobEffect to store the precision of the applied spell.
 * @author Joh0210
 */
public class GamblerBlowCapability {
    private int offensivePrecision = 1;
    private int defensivePrecision = 1;
    private int finalDualPrecision = 1;
    private boolean finalDualLost = true;
    private UUID finalDualEnemie = null;
    private UUID sacrificialLambSource = null;
    private float postponedDamage = 0.0f;
    /** Share of the maximum health that Kindled Heart still has to heal (1.0 = 100%). */
    private float heartburnHealPool = 0.0f;
    /** Caster of Heartburn if the target is not the caster itself, otherwise null. */
    private UUID heartburnCaster = null;
    /** Game time until which Heartburn cannot be applied to this entity again. */
    private long heartburnCooldownEnd = 0L;

    public void copyFrom(GamblerBlowCapability source) {
        this.offensivePrecision = source.offensivePrecision;
        this.defensivePrecision = source.defensivePrecision;
        this.finalDualPrecision = source.finalDualPrecision;
        this.finalDualLost = source.finalDualLost;
        this.finalDualEnemie = source.finalDualEnemie;
        this.sacrificialLambSource = source.sacrificialLambSource;
        this.postponedDamage = source.postponedDamage;
        this.heartburnHealPool = source.heartburnHealPool;
        this.heartburnCaster = source.heartburnCaster;
        this.heartburnCooldownEnd = source.heartburnCooldownEnd;
    }

    public void saveNBT(CompoundTag compound) {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("offensivePrecision", offensivePrecision);
        nbt.putInt("defensivePrecision", defensivePrecision);
        nbt.putInt("finalDualPrecision", finalDualPrecision);
        nbt.putBoolean("finalDualLost", finalDualLost);
        if (finalDualEnemie != null) {
            nbt.putUUID("finalDualEnemie", finalDualEnemie);
        }
        if (sacrificialLambSource != null) {
            nbt.putUUID("sacrificialLambSource", sacrificialLambSource);
        }
        nbt.putFloat("postponedDamage", postponedDamage);
        nbt.putFloat("heartburnHealPool", heartburnHealPool);
        if (heartburnCaster != null) {
            nbt.putUUID("heartburnCaster", heartburnCaster);
        }
        nbt.putLong("heartburnCooldownEnd", heartburnCooldownEnd);
        compound.put("fnc_gambler_blow_data", nbt);
    }

    public void loadNBT(CompoundTag compound) {
        if (compound.contains("fnc_gambler_blow_data")) {
            CompoundTag nbt = compound.getCompound("fnc_gambler_blow_data");
            offensivePrecision = nbt.getInt("offensivePrecision");
            defensivePrecision = nbt.getInt("defensivePrecision");
            finalDualPrecision = nbt.getInt("finalDualPrecision");
            finalDualLost = nbt.getBoolean("finalDualLost");
            if (nbt.hasUUID("finalDualEnemie")) {
                finalDualEnemie = nbt.getUUID("finalDualEnemie");
            } else {
                finalDualEnemie = null;
            }
            if (nbt.hasUUID("sacrificialLambSource")) {
                sacrificialLambSource = nbt.getUUID("sacrificialLambSource");
            } else {
                sacrificialLambSource = null;
            }
            postponedDamage = nbt.getFloat("postponedDamage");
            heartburnHealPool = nbt.getFloat("heartburnHealPool");
            if (nbt.hasUUID("heartburnCaster")) {
                heartburnCaster = nbt.getUUID("heartburnCaster");
            } else {
                heartburnCaster = null;
            }
            heartburnCooldownEnd = nbt.getLong("heartburnCooldownEnd");
        }
    }

    public int getOffensivePrecision() {
        return offensivePrecision;
    }

    public void setOffensivePrecision(int offensivePrecision) {
        this.offensivePrecision = offensivePrecision;
    }

    public int getDefensivePrecision() {
        return defensivePrecision;
    }

    public void setDefensivePrecision(int defensivePrecision) {
        this.defensivePrecision = defensivePrecision;
    }

    public int getFinalDualPrecision() {
        return finalDualPrecision;
    }

    public void setFinalDualPrecision(int finalDualPrecision) {
        this.finalDualPrecision = finalDualPrecision;
    }

    public boolean isFinalDualLost() {
        return finalDualLost;
    }

    public void setFinalDualLost(boolean finalDualLost) {
        this.finalDualLost = finalDualLost;
    }

    public UUID getFinalDualEnemie() {
        return finalDualEnemie;
    }

    public void setFinalDualEnemie(UUID finalDualEnemie) {
        this.finalDualEnemie = finalDualEnemie;
    }

    public UUID getSacrificialLambSource() {
        return sacrificialLambSource;
    }

    public void setSacrificialLambSource(UUID sacrificialLambSource) {
        this.sacrificialLambSource = sacrificialLambSource;
    }

    public float getPostponedDamage() {
        return postponedDamage;
    }

    public void setPostponedDamage(float postponedDamage) {
        this.postponedDamage = postponedDamage;
    }

    public void addPostponedDamage(float postponedDamage) {
        this.postponedDamage += postponedDamage;
    }

    public float getHeartburnHealPool() {
        return heartburnHealPool;
    }

    public void setHeartburnHealPool(float heartburnHealPool) {
        this.heartburnHealPool = heartburnHealPool;
    }

    public UUID getHeartburnCaster() {
        return heartburnCaster;
    }

    public void setHeartburnCaster(UUID heartburnCaster) {
        this.heartburnCaster = heartburnCaster;
    }

    public long getHeartburnCooldownEnd() {
        return heartburnCooldownEnd;
    }

    public void setHeartburnCooldownEnd(long heartburnCooldownEnd) {
        this.heartburnCooldownEnd = heartburnCooldownEnd;
    }
}
