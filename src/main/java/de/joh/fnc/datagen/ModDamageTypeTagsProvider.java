package de.joh.fnc.datagen;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.util.BloodMagicHelper;
import de.joh.fnc.api.util.ModTags;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * The damage types themselves are maintained by hand in {@code data/fnc/damage_type}.
 * @author Joh0210
 */
public class ModDamageTypeTagsProvider extends TagsProvider<DamageType> {
    private static final ResourceKey<DamageType> BLOOD_SACRIFICE = damageType("blood_sacrifice");
    private static final ResourceKey<DamageType> FINAL_DUAL_BYPASS_ARMOR = damageType("final_dual_bypass_armor");
    private static final ResourceKey<DamageType> FINAL_DUAL_BYPASS_ALL = damageType("final_dual_bypass_all");
    private static final ResourceKey<DamageType> POSTPONEMENT_DAMAGE = damageType("postponement_damage");
    private static final ResourceKey<DamageType> SPELL_MAGIC_SMITE = damageType("spell_magic_smite");
    private static final ResourceKey<DamageType> HEARTBURN = damageType("heartburn");
    private static final ResourceKey<DamageType> FINAL_REST = damageType("final_rest");
    private static final ResourceKey<DamageType> SELF_SACRIFICE = BloodMagicHelper.SELF_SACRIFICE;

    public ModDamageTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, Registries.DAMAGE_TYPE, lookupProvider, FactionsAndCuriosities.MOD_ID, existingFileHelper);
    }

    private static ResourceKey<DamageType> damageType(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create(name));
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(DamageTypeTags.BYPASSES_ARMOR).add(BLOOD_SACRIFICE, FINAL_DUAL_BYPASS_ARMOR, FINAL_DUAL_BYPASS_ALL,
                POSTPONEMENT_DAMAGE, SPELL_MAGIC_SMITE, HEARTBURN, FINAL_REST, SELF_SACRIFICE);
        tag(DamageTypeTags.BYPASSES_ENCHANTMENTS).add(FINAL_DUAL_BYPASS_ALL, POSTPONEMENT_DAMAGE, HEARTBURN, FINAL_REST,
                SELF_SACRIFICE);
        // Heartburn always costs exactly its share of the maximum health,
        // Final Rest always deals exactly the health of its target or the fixed share for resistant targets,
        // a self-sacrifice always costs exactly its amount, so the exchange rate of blood magic cannot be changed
        tag(DamageTypeTags.BYPASSES_EFFECTS).add(HEARTBURN, FINAL_REST, SELF_SACRIFICE);
        tag(DamageTypeTags.BYPASSES_COOLDOWN).add(HEARTBURN, FINAL_REST, SELF_SACRIFICE);
        tag(ModTags.DamageTypes.BYPASSES_DAMAGE_ADJUSTMENT).add(HEARTBURN, FINAL_REST, SELF_SACRIFICE);
        tag(DamageTypeTags.BYPASSES_SHIELD).add(FINAL_REST, SELF_SACRIFICE);
        tag(DamageTypeTags.BYPASSES_RESISTANCE).add(FINAL_REST, SELF_SACRIFICE);
        // no velocity update of the blood mage
        tag(DamageTypeTags.NO_IMPACT).add(SELF_SACRIFICE);
        // the Ender Dragon only takes damage from players and from damage types with this tag
        tag(DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS).add(FINAL_REST);
        tag(TagKey.create(Registries.DAMAGE_TYPE, RLoc.create("is_postponement"))).add(POSTPONEMENT_DAMAGE);
    }
}
