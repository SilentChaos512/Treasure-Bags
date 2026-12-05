package net.silentchaos512.treasurebags.data;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.functions.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.data.event.DatapackRegistryGatherer;
import net.silentchaos512.treasurebags.lib.Const;
import net.silentchaos512.treasurebags.lib.StandardEntityGroups;
import net.silentchaos512.treasurebags.loot.SelectBagByRarity;
import net.silentchaos512.treasurebags.loot.SetBagTypeFunction;
import net.silentchaos512.treasurebags.setup.TbItems;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

/**
 * Loot tables are a reloadable datapack registry as of 26.3, so they are gathered in
 * {@link net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent} instead of being a standalone provider.
 */
public final class ModLootTables {
    private ModLootTables() {}

    public static DatapackRegistryGatherer gather(DatapackRegistryGatherer gatherer) {
        return gatherer.lootTable(
                new SubProviderEntry(Entities::new, LootContextParamSets.ENTITY),
                new SubProviderEntry(Gifts::new, LootContextParamSets.GIFT)
        );
    }

    private static UniformContainerBase.Builder<?> treasureBag(Identifier bagType) {
        return LootItem.lootTableItem(TbItems.TREASURE_BAG)
                .apply(SetBagTypeFunction.builder(bagType));
    }

    private static UniformContainerBase.Builder<?> bagOfRarity(Rarity rarity) {
        return LootItem.lootTableItem(TbItems.TREASURE_BAG)
                .apply(SelectBagByRarity.builder(rarity));
    }

    @Nonnull
    private static LootItemConditionalFunction.Builder<?> setName(Component text) {
        return SetNameFunction.setName(text, SetNameFunction.Target.CUSTOM_NAME);
    }

    private static LootItemConditionalFunction.Builder<?> setCount(int count) {
        return SetItemCountFunction.setCount(ContextIntProviders.exactly(count));
    }

    private static LootItemConditionalFunction.Builder<?> setCount(int min, int max) {
        return SetItemCountFunction.setCount(ContextIntProviders.between(min, max));
    }

    private static class Gifts implements LootTableSubProvider {
        private final LootTableSubProvider.Context output;
        private final HolderGetter<Item> items;

        public Gifts(LootTableSubProvider.Context output) {
            this.output = output;
            this.items = output.lookup(Registries.ITEM);
        }

        private UniformContainerBase.Builder<?> expandTag(TagKey<Item> tag) {
            return TagEntry.expandTag(this.items.getOrThrow(tag));
        }

        @Override
        public void run() {
            this.output.accept(Const.LootTables.STARTING_INVENTORY, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .add(treasureBag(Const.Bags.SPAWN))
                    )
            );

            generateSpawnBag();

            generateDungeonBag();
            generateEnderBag();
            generateFoodBag();
            generateGagBag();
            generateIngotsBag();
            generateLiteracyBag();
            generateNatureBag();
            generateNetherBag();
            generateOceanBag();
            generatePlayerBag();
            generateSticksAndStonesBag();

            generateDefaultBag();
            generateTestBag();
        }

        private void generateSpawnBag() {
            this.output.accept(Const.LootTables.BAGS_SPAWN, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.STONE_AXE)
                                    .apply(setName(Component.literal("Crude Stone Axe")))
                                    .apply(SetComponentsFunction.setComponent(DataComponents.MAX_DAMAGE, 72))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.STONE_PICKAXE)
                                    .apply(setName(Component.literal("Crude Stone Pickaxe")))
                                    .apply(SetComponentsFunction.setComponent(DataComponents.MAX_DAMAGE, 72))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.STONE_SHOVEL)
                                    .apply(setName(Component.literal("Crude Stone Shovel")))
                                    .apply(SetComponentsFunction.setComponent(DataComponents.MAX_DAMAGE, 72))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.OAK_LOG)
                                    .apply(setCount(16))
                            )
                            .add(lootItem(Items.SPRUCE_LOG)
                                    .apply(setCount(16))
                            )
                            .add(lootItem(Items.BIRCH_LOG)
                                    .apply(setCount(16))
                            )
                            .add(lootItem(Items.JUNGLE_LOG)
                                    .apply(setCount(16))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(expandTag(ItemTags.BEDS))
                    )
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.APPLE)
                                    .apply(setCount(10))
                            )
                            .add(lootItem(Items.BREAD)
                                    .apply(setCount(8))
                            )
                            .add(lootItem(Items.CHICKEN)
                                    .apply(setCount(8))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.TORCH)
                                    .apply(setCount(16, 32))
                            )
                    )
            );
        }

        private void generateDungeonBag() {
            this.output.accept(Const.LootTables.BAGS_DUNGEON, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .add(NestedLootTable.lootTableReference(this.output.lookup(Registries.LOOT_TABLE).getOrThrow(BuiltInLootTables.SIMPLE_DUNGEON)))
                    )
            );
        }

        private void generateEnderBag() {
            this.output.accept(Const.LootTables.BAGS_ENDER, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .setBonusRolls(ContextFloatProviders.between(0, 1))
                            .add(lootItem(Items.ENDER_PEARL)
                                    .setWeight(20)
                            )
                            .add(lootItem(Items.ENDER_EYE)
                                    .setWeight(5)
                            )
                            .add(lootItem(Items.ENDER_CHEST)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.GRASS_BLOCK)
                                    .setWeight(8)
                            )
                            .add(lootItem(Items.END_STONE)
                                    .setWeight(5)
                            )
                            .add(lootItem(Items.PURPUR_BLOCK)
                                    .setWeight(4)
                            )
                            .add(lootItem(Items.END_ROD)
                                    .setWeight(2)
                            )
                            .add(lootItem(Items.CHORUS_FLOWER)
                                    .setWeight(1)
                            )
                    )
            );
        }

        private void generateFoodBag() {
            this.output.accept(Const.LootTables.BAGS_FOOD, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(2, 3))
                            .add(lootItem(Items.COOKED_COD)
                                    .setWeight(10)
                                    .apply(setCount(2, 4))
                            )
                            .add(lootItem(Items.COOKED_SALMON)
                                    .setWeight(10)
                                    .apply(setCount(2, 4))
                            )
                            .add(lootItem(Items.COOKED_PORKCHOP)
                                    .setWeight(7)
                                    .apply(setCount(1, 3))
                            )
                            .add(lootItem(Items.COOKED_BEEF)
                                    .setWeight(7)
                                    .apply(setCount(1, 3))
                            )
                            .add(lootItem(Items.COOKED_CHICKEN)
                                    .setWeight(8)
                                    .apply(setCount(2, 4))
                            )
                            .add(lootItem(Items.BREAD)
                                    .setWeight(12)
                                    .apply(setCount(2, 6))
                            )
                            .add(lootItem(Items.GOLDEN_CARROT)
                                    .setWeight(3)
                                    .apply(setCount(1, 2))
                            )
                            .add(lootItem(Items.GOLDEN_APPLE)
                                    .setWeight(1)
                            )
                    )
            );
        }

        private void generateGagBag() {
            HolderGetter<Enchantment> registrylookup = this.output.lookup(Registries.ENCHANTMENT);
            this.output.accept(Const.LootTables.BAGS_GAG, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.HOPPER)
                                    .apply(setName(Component.literal("Franz")))
                            )
                            .add(lootItem(Items.GLAZED_TERRACOTTA.lightBlue())
                                    .apply(setName(Component.literal("Loginar Egg?")))
                            )
                            .add(lootItem(Items.WOOL.pink())
                                    .apply(setName(Component.literal("Larry's Wool")))
                            )
                            .add(lootItem(Items.STICK)
                                    .apply(setCount(2))
                                    .apply(setName(Component.literal("Drumsticks")))
                            )
                            .add(lootItem(Items.RECOVERY_COMPASS)
                                    .apply(SetLoreFunction.setLore().addLine(Component.literal("You're too good to need this, right?")))
                            )
                            .add(lootItem(Items.FURNACE_MINECART)
                                    .apply(SetLoreFunction.setLore().addLine(Component.literal("Choo Choo!")))
                            )
                            .add(lootItem(Items.GOLDEN_PICKAXE)
                                    .apply(SetLoreFunction.setLore().addLine(Component.literal("Don't blink")))
                                    .apply(SetComponentsFunction.setComponent(DataComponents.MAX_DAMAGE, 1))
                                    .apply(new SetEnchantmentsFunction.Builder()
                                            .withEnchantment(registrylookup.getOrThrow(Enchantments.SILK_TOUCH), ContextIntProviders.exactly(1))
                                            .withEnchantment(registrylookup.getOrThrow(Enchantments.UNBREAKING), ContextIntProviders.exactly(3))
                                            .withEnchantment(registrylookup.getOrThrow(Enchantments.EFFICIENCY), ContextIntProviders.exactly(5))
                                            .withEnchantment(registrylookup.getOrThrow(Enchantments.MENDING), ContextIntProviders.exactly(1))
                                    )
                            )
                    )
            );
        }

        private void generateIngotsBag() {
            this.output.accept(Const.LootTables.BAGS_INGOTS, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(1, 2))
                            .setBonusRolls(ContextFloatProviders.between(0, 1))
                            .add(lootItem(Items.IRON_INGOT)
                                    .setWeight(50)
                                    .apply(setCount(2, 5))
                            )
                            .add(lootItem(Items.COPPER_INGOT)
                                    .setWeight(35)
                                    .apply(setCount(3, 9))
                            )
                            .add(lootItem(Items.GOLD_INGOT).setWeight(20)
                                    .apply(setCount(1, 3))
                            )
                            .add(lootItem(Items.NETHERITE_INGOT)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(0, 1))
                            .add(lootItem(Items.IRON_INGOT)
                                    .setWeight(5)
                                    .apply(setCount(1, 3))
                            )
                            .add(expandTag(Tags.Items.INGOTS)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.COAL)
                                    .setWeight(20)
                                    .apply(setCount(5, 10))
                            )
                            .add(lootItem(Items.COAL_BLOCK)
                                    .setWeight(5)
                                    .apply(setCount(1, 2))
                            )
                            .add(lootItem(Items.LAVA_BUCKET)
                                    .setWeight(1)
                            )
                    )
            );
        }

        private void generateLiteracyBag() {
            this.output.accept(Const.LootTables.BAGS_LITERACY, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(1, 2))
                            .add(lootItem(Items.BOOK)
                                    .setWeight(12)
                                    .apply(setCount(2, 4))
                            )
                            .add(lootItem(Items.PAPER)
                                    .setWeight(15)
                                    .apply(setCount(4, 10))
                            )
                            .add(lootItem(Items.BOOKSHELF)
                                    .setWeight(3)
                                    .apply(setCount(1, 2))
                            )
                            .add(lootItem(Items.WRITABLE_BOOK)
                                    .setWeight(1)
                            )
                    )
                    // TODO: enchanted books
                    .withPool(LootPool.lootPool()
                            .when(LootItemRandomChanceCondition.randomChance(0.5f))
                            .add(lootItem(Items.BOOK)
                                    .apply(setName(Component.literal("That Time I Was Slapped With a Salmon, Vol. 4")))
                            )
                            .add(lootItem(Items.BOOK)
                                    .apply(setName(Component.literal("The Adventures of Tardigrade Man")))
                            )
                            .add(lootItem(Items.BOOK)
                                    .apply(setName(Component.literal("Reading For Dummies")))
                            )
                            .add(lootItem(Items.BOOK)
                                    .apply(setName(Component.literal("The Story of Larry the Sheep")))
                            )
                    )
            );
        }

        private void generateNatureBag() {
            this.output.accept(Const.LootTables.BAGS_NATURE, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.SUGAR_CANE)
                                    .setWeight(10)
                                    .apply(setCount(1, 4))
                            )
                            .add(lootItem(Items.SHORT_GRASS)
                                    .setWeight(12)
                                    .apply(setCount(4, 12))
                            )
                            .add(lootItem(Items.FERN)
                                    .setWeight(8)
                                    .apply(setCount(2, 5))
                            )
                            .add(lootItem(Items.VINE)
                                    .setWeight(7)
                                    .apply(setCount(1, 4))
                            )
                            .add(lootItem(Items.LILY_PAD)
                                    .setWeight(6)
                                    .apply(setCount(1, 3))
                            )
                            .add(lootItem(Items.CACTUS)
                                    .setWeight(5)
                                    .apply(setCount(1, 3))
                            )
                            .add(lootItem(Items.PUMPKIN)
                                    .setWeight(3)
                                    .apply(setCount(1, 2))
                            )
                            .add(lootItem(Items.MELON)
                                    .setWeight(3)
                                    .apply(setCount(1, 2))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(1, 2))
                            .add(lootItem(Items.CARROT)
                                    .setWeight(5)
                                    .apply(setCount(1, 4))
                            )
                            .add(lootItem(Items.POTATO)
                                    .setWeight(5)
                                    .apply(setCount(1, 4))
                            )
                            .add(lootItem(Items.COCOA_BEANS)
                                    .setWeight(2)
                                    .apply(setCount(1, 2))
                            )
                            .add(
                                    expandTag(Tags.Items.SEEDS)
                                            .setWeight(10)
                                            .apply(setCount(1, 4))
                            )
                            .add(
                                    expandTag(Tags.Items.CROPS)
                                            .setWeight(5)
                                            .apply(setCount(1, 4))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(0, 1))
                            .add(
                                    expandTag(ItemTags.SAPLINGS)
                                            .apply(setCount(2, 4))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(0, 1))
                            .add(
                                    expandTag(Tags.BlockItems.FLOWERS.item())
                                            .apply(setCount(2, 4))
                            )
                    )
            );
        }

        private void generateNetherBag() {
            this.output.accept(Const.LootTables.BAGS_NETHER, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.between(1, 2))
                            .add(lootItem(Items.NETHERRACK)
                                    .setWeight(10)
                                    .apply(setCount(3, 12))
                            )
                            .add(lootItem(Items.SOUL_SAND)
                                    .setWeight(7)
                                    .apply(setCount(2, 6))
                            )
                            .add(lootItem(Items.BASALT)
                                    .setWeight(5)
                                    .apply(setCount(3, 9))
                            )
                            .add(lootItem(Items.QUARTZ)
                                    .setWeight(3)
                                    .apply(setCount(2, 7))
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.GOLD_NUGGET)
                                    .setWeight(5)
                                    .apply(setCount(8, 28))
                            )
                            .add(lootItem(Items.BLAZE_ROD)
                                    .setWeight(10)
                                    .apply(setCount(1, 2))
                            )
                            .add(lootItem(Items.MAGMA_CREAM)
                                    .setWeight(6)
                                    .apply(setCount(2, 3))
                            )
                            .add(lootItem(Items.GHAST_TEAR)
                                    .setWeight(3)
                            )
                            .add(lootItem(Items.WITHER_SKELETON_SKULL)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(
                                    EmptyLootItem.emptyItem()
                                            .setWeight(99)
                            )
                            .add(lootItem(Items.ANCIENT_DEBRIS)
                                    .setWeight(1)
                            )
                    )
            );
        }

        private void generateOceanBag() {
            this.output.accept(Const.LootTables.BAGS_OCEAN, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.KELP)
                                    .setWeight(6)
                                    .apply(setCount(6, 18))
                            )
                            .add(lootItem(Items.SEAGRASS)
                                    .setWeight(3)
                                    .apply(setCount(4, 10))
                            )
                            .add(lootItem(Items.SEA_PICKLE)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.COPPER_INGOT)
                                    .setWeight(5)
                                    .apply(setCount(1, 3))
                            )
                            .add(lootItem(Items.WATER_BUCKET)
                                    .setWeight(1)
                            )
                            .add(lootItem(Items.COD_BUCKET)
                                    .setWeight(1)
                            )
                            .add(lootItem(Items.TROPICAL_FISH_BUCKET)
                                    .setWeight(1)
                            )
                            .add(lootItem(Items.NAUTILUS_SHELL)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .add(EmptyLootItem.emptyItem()
                                    .setWeight(299)
                            )
                            .add(lootItem(Items.TRIDENT)
                                    .setWeight(1)
                            )
                    )
            );
        }

        private void generatePlayerBag() {
            this.output.accept(Const.LootTables.BAGS_PLAYER, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .add(lootItem(Items.GOLDEN_APPLE))
                    )
            );
        }

        private void generateSticksAndStonesBag() {
            this.output.accept(Const.LootTables.BAGS_STICKS_AND_STONES, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.STICK)
                                    .setWeight(24)
                                    .apply(setCount(4, 8))
                            )
                            .add(expandTag(Tags.Items.RODS)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .setBonusRolls(ContextFloatProviders.between(0, 1))
                            .add(lootItem(Items.COBBLESTONE)
                                    .setWeight(36)
                                    .apply(setCount(6, 12))
                            )
                            .add(lootItem(Items.STONE)
                                    .setWeight(24)
                                    .apply(setCount(3, 7))
                            )
                            .add(lootItem(Items.ANDESITE)
                                    .setWeight(15)
                                    .apply(setCount(4, 8))
                            )
                            .add(lootItem(Items.DIORITE)
                                    .setWeight(15)
                                    .apply(setCount(4, 8))
                            )
                            .add(lootItem(Items.GRANITE)
                                    .setWeight(15)
                                    .apply(setCount(4, 8))
                            )
                            .add(lootItem(Items.DIAMOND)
                                    .setWeight(1)
                            )
                            .add(lootItem(Items.EMERALD)
                                    .setWeight(1)
                            )
                    )
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.BONE)
                                    .setWeight(10)
                                    .apply(setCount(2, 4))
                            )
                            .add(lootItem(Items.BONE_MEAL)
                                    .setWeight(4)
                                    .apply(setCount(3, 8))
                            )
                            .add(lootItem(Items.BONE_BLOCK)
                                    .setWeight(1)
                                    .apply(setCount(1, 2))
                            )
                    )
            );
        }

        private void generateDefaultBag() {
            this.output.accept(Const.LootTables.BAGS_DEFAULT, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.STICK)
                                    .apply(setCount(4))
                            )
                    )
            );
        }

        private void generateTestBag() {
            this.output.accept(Const.LootTables.BAGS_TEST, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(lootItem(Items.IRON_INGOT)
                                    .apply(setCount(5))
                            )
                            .add(lootItem(Items.GOLD_INGOT)
                                    .apply(setCount(2))
                            )
                            .add(lootItem(Items.DIAMOND))
                    )
            );
        }
    }

    @NotNull
    private static UniformContainerBase.Builder<?> lootItem(Item item) {
        return LootItem.lootTableItem(item);
    }

    private static class Entities implements LootTableSubProvider {
        private final LootTableSubProvider.Context output;

        protected Entities(LootTableSubProvider.Context output) {
            this.output = output;
        }

        @Override
        public void run() {
            this.output.accept(StandardEntityGroups.BOSS.getLootTable(), LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .when(LootItemKilledByPlayerCondition.killedByPlayer())
                            .setRolls(ContextIntProviders.exactly(2))
                            .add(bagOfRarity(Rarity.COMMON)
                                    .setWeight(3)
                            )
                            .add(bagOfRarity(Rarity.UNCOMMON)
                                    .setWeight(6)
                            )
                            .add(bagOfRarity(Rarity.RARE)
                                    .setWeight(10)
                            )
                            .add(bagOfRarity(Rarity.EPIC)
                                    .setWeight(7)
                            )
                    )
            );
            this.output.accept(StandardEntityGroups.HOSTILE.getLootTable(), LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .when(LootItemKilledByPlayerCondition.killedByPlayer())
                            .add(EmptyLootItem.emptyItem()
                                    .setWeight(200)
                            )
                            .add(bagOfRarity(Rarity.COMMON)
                                    .setWeight(10)
                            )
                            .add(bagOfRarity(Rarity.UNCOMMON)
                                    .setWeight(5)
                            )
                            .add(bagOfRarity(Rarity.RARE)
                                    .setWeight(2)
                            )
                            .add(bagOfRarity(Rarity.EPIC)
                                    .setWeight(1)
                            )
                    )
            );
            this.output.accept(StandardEntityGroups.PEACEFUL.getLootTable(), LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .when(LootItemKilledByPlayerCondition.killedByPlayer())
                            .add(EmptyLootItem.emptyItem()
                                    .setWeight(500)
                            )
                            .add(bagOfRarity(Rarity.COMMON)
                                    .setWeight(12)
                            )
                            .add(bagOfRarity(Rarity.UNCOMMON)
                                    .setWeight(6)
                            )
                    )
            );
            this.output.accept(StandardEntityGroups.PLAYER.getLootTable(), LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .when(LootItemKilledByPlayerCondition.killedByPlayer())
                            .add(treasureBag(Const.Bags.PLAYER))
                    )
            );
        }
    }
}
