package hammer.test;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {

    // The single “mini block container” block (id: testmod:mini_block)
    public static Block MINI_BLOCK;

    // Block entity that stores the 16x16x16 voxel grid
    public static BlockEntityType<MiniBlockEntity> MINI_BLOCK_ENTITY;

    public static void init() {
        // ----- BLOCK REGISTRATION -----
        MINI_BLOCK = registerMiniBlock("mini_block");

        // ----- BLOCK ENTITY REGISTRATION -----
        ResourceLocation beId = id("mini_block_entity");
        ResourceKey<BlockEntityType<?>> beKey =
                ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, beId);

        MINI_BLOCK_ENTITY = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                beKey,
                FabricBlockEntityTypeBuilder
                        .create(MiniBlockEntity::new, MINI_BLOCK)
                        .build()
        );
    }

    /**
     * Registers the mini block with id testmod:<name>, and returns it.
     */
    private static Block registerMiniBlock(String name) {
        ResourceLocation blockId = id(name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, blockId);

        // IMPORTANT: call setId(blockKey) on properties before constructing the block
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .strength(1.0F)
                .noOcclusion()
                .setId(blockKey);

        Block block = new MiniBlockContainerBlock(props);

        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(TestMod.MOD_ID, name);
    }
}
