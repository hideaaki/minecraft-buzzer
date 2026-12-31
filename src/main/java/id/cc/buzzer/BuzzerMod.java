package id.cc.buzzer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class BuzzerMod implements ModInitializer {
    public static final String ID = "ccbuzzer";

    @Override
    public void onInitialize() {
        register("meja", p -> new FurnitureBlock(p, FurnitureBlock.Kind.MEJA), props());
        register("kursi", p -> new FurnitureBlock(p, FurnitureBlock.Kind.KURSI), props());
        for (int i = 0; i < Game.TEAMS.length; i++) {
            final int team = i;
            register("buzzer_" + Game.TEAMS[i], p -> new ButtonBlock3D(p, team, null),
                    props().lightLevel(s -> s.getValue(ButtonBlock3D.LIT) ? 14 : 0));
        }
        for (String aksi : new String[]{"mulai", "benar", "salah"}) {
            register("juri_" + aksi, p -> new ButtonBlock3D(p, -1, aksi),
                    props().lightLevel(s -> s.getValue(ButtonBlock3D.LIT) ? 14 : 0));
        }
        CommandRegistrationCallback.EVENT.register((d, access, env) -> Commands3.register(d));
        ServerTickEvents.END_SERVER_TICK.register(Game::tick);
    }

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.WOOD).noOcclusion();
    }

    private static void register(String name, Function<BlockBehaviour.Properties, Block> factory,
                                 BlockBehaviour.Properties properties) {
        Identifier id = Identifier.fromNamespaceAndPath(ID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
    }
}
