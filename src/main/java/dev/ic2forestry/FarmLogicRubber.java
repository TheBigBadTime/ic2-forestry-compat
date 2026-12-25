package dev.ic2forestry;

import forestry.api.farming.ICrop;
import forestry.api.farming.IFarmHousing;
import forestry.api.farming.IFarmType;
import forestry.farming.logic.FarmLogic;
import ic2.core.block.resource.RubberwoodLogBlock;
import ic2.core.item.tool.TreeTapTool;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Port of FarmLogicRubber: taps resin spots on rubber trunks without breaking the tree. */
public class FarmLogicRubber extends FarmLogic {
    private static final int MAX_HEIGHT = 100;

    public FarmLogicRubber(IFarmType type, boolean isManual) {
        super(type, isManual);
    }

    @Override
    public Collection<ICrop> harvest(Level level, IFarmHousing housing, Direction direction, int extent, BlockPos pos) {
        BlockPos position = housing.getValidPosition(direction, pos, extent, pos.m_7494_());
        List<ICrop> crops = new ArrayList<>();
        for (int i = 0; i < MAX_HEIGHT && level.m_46805_(position); i++) {
            BlockState state = level.m_8055_(position);
            if (!(state.m_60734_() instanceof RubberwoodLogBlock)) {
                break;
            }
            if (hasResin(state)) {
                crops.add(new Resin(level, position));
            }
            position = position.m_7494_();
        }
        housing.increaseExtent(direction, pos, extent);
        return crops;
    }

    private static boolean hasResin(BlockState state) {
        return state.m_60734_() instanceof RubberwoodLogBlock
                && (Boolean) state.m_61143_(RubberwoodLogBlock.RESIN)
                && (Boolean) state.m_61143_(RubberwoodLogBlock.COLLECTABLE);
    }

    private record Resin(Level level, BlockPos pos) implements ICrop {
        @Override
        public List<ItemStack> harvest() {
            BlockState state = level.m_8055_(pos);
            if (!hasResin(state)) {
                return null;
            }
            List<ItemStack> drops = new ArrayList<>();
            Direction side = (Direction) state.m_61143_(RubberwoodLogBlock.RESIN_FACING);
            TreeTapTool.extractRubber(state, level, pos, side, ItemStack.f_41583_, drops);
            return drops;
        }

        @Override
        public BlockPos getPosition() {
            return pos;
        }
    }
}
