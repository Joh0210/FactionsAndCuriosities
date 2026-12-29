package de.joh.fnc.datagen;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.common.init.ItemInit;
import de.joh.fnc.compat.AddonCompatibleManager;
import de.joh.fnc.compat.AddonCompatibleMod;
import de.joh.tnl.api.datagen.DataGenValidation;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

/**
 * @author Joh0210
 */
@EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID)
public class DataGenerators {
    /**
     * Whether the thread that ends the JVM after the data generation was already started
     */
    private static boolean exitThreadStarted = false;

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        exitAfterDataGeneration();

        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        // The providers run in this order, so the checks run before any file is generated
        generator.addProvider(true, new ValidationProvider());
        generator.addProvider(event.includeClient(), new ModItemModelProvider(output, existingFileHelper));

        ModBlockTagsProvider blockTags = generator.addProvider(event.includeServer(), new ModBlockTagsProvider(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new ModItemTagsProvider(output, lookupProvider, blockTags.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), new ModDamageTypeTagsProvider(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new ModEnchantmentTagsProvider(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new ModEntityTypeTagsProvider(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, lookupProvider, existingFileHelper));
    }

    /**
     * Mana and Artifice loads its auras with a thread pool that it never shuts down, and its threads are no daemons.
     * The game ends with System.exit, but the data generation only returns from main, so the JVM (and with it runData)
     * would never end and would keep the Minecraft artifacts of the build locked. A daemon thread waits until the main
     * thread has ended (after every provider and the hash cache) and then ends the JVM: with exit code 1 if the main
     * thread ended with an exception, so a failed data generation still fails runData.
     */
    private static synchronized void exitAfterDataGeneration() {
        if (exitThreadStarted) {
            return;
        }

        Thread main = Thread.getAllStackTraces().keySet().stream()
                .filter(thread -> "main".equals(thread.getName()))
                .findFirst().orElse(null);
        if (main == null) {
            FactionsAndCuriosities.LOGGER.warn(FactionsAndCuriosities.MOD_ID + ": main thread not found, the JVM may not end after the data generation");
            return;
        }

        AtomicBoolean failed = new AtomicBoolean(false);
        Thread.UncaughtExceptionHandler handler = main.getUncaughtExceptionHandler();
        main.setUncaughtExceptionHandler((thread, throwable) -> {
            failed.set(true);
            handler.uncaughtException(thread, throwable);
        });

        Thread exitThread = new Thread(() -> {
            try {
                main.join();
            } catch (InterruptedException e) {
                return;
            }
            System.exit(failed.get() ? 1 : 0);
        }, FactionsAndCuriosities.MOD_ID + "-datagen-exit");
        exitThread.setDaemon(true);
        exitThread.start();
        exitThreadStarted = true;
    }

    static List<DeferredRegister<Item>> itemRegisters() {
        return List.of(ItemInit.ITEMS);
    }

    static Stream<DeferredHolder<Item, Item>> itemEntries() {
        return itemRegisters().stream().flatMap(DataGenerators::entries);
    }

    // The holder is only read, so the exact type of the entry does not matter
    @SuppressWarnings("unchecked")
    private static <T> Stream<DeferredHolder<T, T>> entries(DeferredRegister<T> register) {
        return register.getEntries().stream().map(entry -> (DeferredHolder<T, T>) entry);
    }

    /**
     * NeoForge fires the GatherDataEvent for every loaded mod, also when another mod's data is generated (e.g. an addon
     * with this mod in its development runs), and the event does not tell whose data is generated. Only the providers
     * of the generated mods run, so the checks are a provider instead of being part of the event handler.
     */
    private static class ValidationProvider implements DataProvider {
        @Override
        public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
            for (AddonCompatibleMod mod : AddonCompatibleManager.MODS) {
                if (!mod.isLoaded()) {
                    throw new IllegalStateException(FactionsAndCuriosities.MOD_ID + ": data generation needs all optional mods with code integration, missing: " + mod.getModID());
                }
            }
            DataGenValidation.validateRegisters(FactionsAndCuriosities.MOD_ID, "DataGenerators.itemRegisters()",
                    BuiltInRegistries.ITEM.keySet(), itemEntries());
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public @NotNull String getName() {
            return "Validation: " + FactionsAndCuriosities.MOD_ID;
        }
    }
}
