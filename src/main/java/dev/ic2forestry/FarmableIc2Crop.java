package dev.ic2forestry;

import forestry.api.farming.ICrop;
import forestry.api.farming.IFarmable;
import ic2.api.crops.ICropTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Port of FarmableBasicIC2Crop: tends IC2 crop sticks and harvests ripe crops. Never plants. */
public class FarmableIc2Crop implements IFarmable {
    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState state) {
        if (level.m_7702_(pos) instanceof ICropTile tile) {
            babysit(tile);
            return true;
        }
        return false;
    }

    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState state) {
        if (level.m_7702_(pos) instanceof ICropTile tile && isRipe(tile)) {
            return new Ripe(level, pos);
        }
        return null;
    }

    private static void babysit(ICropTile tile) {
        if (tile.getWaterStorage() < 200) {
            tile.setWaterStorage(200);
        }
        if (tile.getFertilizerStorage() <= 100) {
            tile.setFertilizerStorage(tile.getFertilizerStorage() + 100);
        }
    }

    // Same condition as the IC2 Crop Harvester
    private static boolean isRipe(ICropTile tile) {
        ic2.api.crops.ICrop crop = tile.getCrop();
        return crop != null && crop.canBeHarvested(tile)
                && tile.getGrowthStage() >= crop.getOptimalHarvestStep(tile);
    }

    @Override
    public boolean isGermling(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isWindfall(ItemStack stack) {
        return false;
    }

    @Override
    public boolean plantSaplingAt(Player player, ItemStack germling, Level level, BlockPos pos) {
        return false;
    }

    private record Ripe(Level level, BlockPos pos) implements ICrop {
        @Override
        public List<ItemStack> harvest() {
            // The crop may have changed while it waited in the farm queue
            if (level.m_7702_(pos) instanceof ICropTile tile && isRipe(tile)) {
                return tile.performHarvest(false);
            }
            return null;
        }

        @Override
        public BlockPos getPosition() {
            return pos;
        }
    }
}
