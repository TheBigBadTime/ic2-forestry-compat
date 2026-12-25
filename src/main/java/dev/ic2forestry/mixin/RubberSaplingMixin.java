package dev.ic2forestry.mixin;

import forestry.core.blocks.BlockHumus;
import ic2.core.block.resource.RubberwoodSaplingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** IC2 pops its sapling off any ground not on its own list; Forestry tree farms plant on humus. */
@Mixin(value = RubberwoodSaplingBlock.class, remap = false)
public class RubberSaplingMixin {
    // isValidGround is IC2's own method, so its name is not obfuscated
    @Inject(method = "isValidGround", at = @At("HEAD"), cancellable = true, remap = false)
    private void ic2forestry$allowHumus(BlockState state, BlockGetter level, BlockPos pos,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (state.m_60734_() instanceof BlockHumus) {
            cir.setReturnValue(true);
        }
    }
}
