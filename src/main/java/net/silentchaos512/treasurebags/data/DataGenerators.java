package net.silentchaos512.treasurebags.data;

import net.minecraft.data.DataGenerator;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.silentchaos512.treasurebags.TreasureBags;
import net.silentchaos512.treasurebags.loot.BagDropLootModifier;

import java.util.Optional;

public final class DataGenerators {
    private DataGenerators() {}

    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator gen = event.getGenerator();
        var packOutput = gen.getPackOutput();
        var lookupProvider = event.getWorldLookupProvider();

        gen.addProvider(true, new BagTypesProvider(gen));

        gen.addProvider(true, new GlobalLootModifierProvider(packOutput, lookupProvider, TreasureBags.MOD_ID) {
            @Override
            protected void start() {
                add("bag_drops", new BagDropLootModifier(Optional.empty(), IGlobalLootModifier.DEFAULT_PRIORITY));
            }
        });
    }

    /**
     * Loot tables became a reloadable datapack registry in 26.3, so they are generated from registry bootstraps
     * instead of a standalone data provider.
     */
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        ModLootTables.gather(event);
    }
}
