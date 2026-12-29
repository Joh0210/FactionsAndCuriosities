package de.joh.fnc.datagen;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.util.FinalRestHelper;
import de.joh.fnc.api.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Entity type tags of F&C.
 * @author Joh0210
 */
public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, FactionsAndCuriosities.MOD_ID, existingFileHelper);
    }

    /**
     * @see FinalRestHelper
     */
    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        // bosses are not killed, so their own phases and death still play out
        tag(ModTags.EntityTypes.FINAL_REST_RESISTANT).addTag(Tags.EntityTypes.BOSSES);
        // empty: for modpacks, e.g. bosses whose fight breaks when they take damage outside their own mechanics
        tag(ModTags.EntityTypes.FINAL_REST_IMMUNE);
    }
}
