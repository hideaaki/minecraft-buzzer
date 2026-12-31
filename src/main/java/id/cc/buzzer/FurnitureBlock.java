package id.cc.buzzer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FurnitureBlock extends Block {
    public enum Kind { MEJA, KURSI }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final Kind kind;

    public FurnitureBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (kind == Kind.MEJA) return Shapes.block();
        return Block.box(2, 0, 2, 14, 9, 14);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (kind != Kind.KURSI || player.isShiftKeyDown()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server && !player.isPassenger()) {
            float yaw = state.getValue(FACING).toYRot();
            String dim = server.dimension().identifier().toString();
            String at = (pos.getX() + 0.5) + " " + (pos.getY() + 0.5625) + " " + (pos.getZ() + 0.5);
            String name = player.getScoreboardName();
            String seat = "@e[type=minecraft:interaction,tag=cc_new,limit=1]";
            Game.run(server.getServer(), "execute in " + dim + " run summon minecraft:interaction " + at
                    + " {width:0.1f,height:0.0f,Tags:[\"cc_seat\",\"cc_new\"]}");
            Game.run(server.getServer(), "ride " + name + " mount " + seat);
            Game.run(server.getServer(), "rotate " + name + " " + yaw + " 10");
            Game.run(server.getServer(), "tag @e[tag=cc_new] remove cc_new");
        }
        return InteractionResult.SUCCESS;
    }
}
