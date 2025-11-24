package hammer.test;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {

    public static Item SHRINKER;
    public static Item MINI_BLOCK_ITEM;

    public static void init() {

        // ---------- SHRINKER ----------
        // id: testmod:shrinker
        SHRINKER = register(
                "shrinker",
                // we can tweak the properties inside the lambda
                props -> new ShrinkerItem(props.stacksTo(1)),
                new Item.Properties()
        );

        // ---------- MINI BLOCK BLOCK-ITEM ----------
        // id: testmod:mini_block
        MINI_BLOCK_ITEM = register(
                "mini_block",
                // BlockItem that points at ModBlocks.MINI_BLOCK
                props -> new BlockItem(ModBlocks.MINI_BLOCK, props.useBlockDescriptionPrefix()),
                new Item.Properties()
        );
    }

    /**
     * Called from TestMod.onInitialize();
     * wires items into vanilla creative tabs.
     */
    public static void addToCreativeTabs() {
        // Shrinker in tools/utilities
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(SHRINKER));

        // Mini block in building blocks
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
                .register(entries -> entries.accept(MINI_BLOCK_ITEM));
    }

    /**
     * Generic 1.21.2+ item registration helper.
     *
     * 1. Makes a ResourceKey<Item> for testmod:<name>
     * 2. Calls settings.setId(key) BEFORE construction
     * 3. Constructs the item with the given factory
     * 4. Registers it in BuiltInRegistries.ITEM
     */
    private static Item register(String name,
                                 Function<Item.Properties, Item> factory,
                                 Item.Properties settings) {

        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TestMod.MOD_ID, name);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

        // CRITICAL for 1.21.2+:
        // write the registry key into the Properties BEFORE making the item
        Item item = factory.apply(settings.setId(itemKey));

        return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
    }
}
