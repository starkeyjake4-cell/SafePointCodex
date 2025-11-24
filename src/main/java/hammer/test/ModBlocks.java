package hammer.test;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {

    public static Block MINI_BLOCK;
    public static BlockEntityType<MiniBlockEntity> MINI_BLOCK_ENTITY;

    public static void init() {

        // 1) Register the container block
        MINI_BLOCK = Registry.register(
                BuiltInRegistries.BLOCK,
                id("mini_block"),
                new MiniBlockContainerBlock(
                        BlockBehaviour.Properties.of()
                                .strength(1.0F)
                                .noOcclusion()
                )
        );

        // 2) Register the block entity type, using the *already registered* block
        MINI_BLOCK_ENTITY = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                id("mini_block_entity"),
                FabricBlockEntityTypeBuilder
                        .create(MiniBlockEntity::new, MINI_BLOCK)
                        .build()
        );
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(TestMod.MOD_ID, name);
    }
}
