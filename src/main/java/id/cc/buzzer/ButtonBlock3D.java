package id.cc.buzzer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Buzzer regu (team >= 0) atau tombol juri (aksi != null). */
public class ButtonBlock3D extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final int team;
    private final String aksi;

    public ButtonBlock3D(Properties properties, int team, String aksi) {
        super(properties);
        this.team = team;
        this.aksi = aksi;
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(2, 0, 2, 14, 9, 14);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            if (aksi != null) {
                if (!player.isCreative()) {
                    Game.actionbar(server.getServer(), player.getScoreboardName(), "Hanya juri (Creative)!", "red");
                    return InteractionResult.SUCCESS;
                }
                flash(server, pos, state, 8);
                Game.juri(server.getServer(), aksi);
            } else if (Game.buzz(server.getServer(), team, player.getScoreboardName(), server, pos)) {
                flash(server, pos, state, 100);
            } else {
                Game.sound(server.getServer(), "ccbuzzer:klik");
            }
        }
        return InteractionResult.SUCCESS;
    }

    private void flash(ServerLevel level, BlockPos pos, BlockState state, int ticks) {
        level.setBlock(pos, state.setValue(LIT, true), 3);
        level.scheduleTick(pos, this, ticks);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(LIT, false), 3);
    }
}
