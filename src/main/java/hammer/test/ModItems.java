package hammer.test;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class ModItems {

    public static Item SHRINKER;

    public static void init() {
        // id = testmod:shrinker
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TestMod.MOD_ID, "shrinker");
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);

        Item.Properties props = new Item.Properties()
                .stacksTo(1)
                .setId(key);

        SHRINKER = Registry.register(
                BuiltInRegistries.ITEM,
                key,
                new ShrinkerItem(props)
        );
    }
}
