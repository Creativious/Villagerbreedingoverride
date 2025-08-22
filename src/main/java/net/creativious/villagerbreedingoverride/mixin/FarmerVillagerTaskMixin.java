package net.creativious.villagerbreedingoverride.mixin;

import net.minecraft.entity.ai.brain.task.FarmerVillagerTask;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.GameRules;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(FarmerVillagerTask.class)
public abstract class FarmerVillagerTaskMixin {
    @Shadow @Final private List<BlockPos> targetPositions;

    @Shadow protected abstract boolean isSuitableTarget(BlockPos pos, ServerWorld world);

    @Shadow @Nullable private BlockPos currentTarget;

    @Shadow @Nullable protected abstract BlockPos chooseRandomTarget(ServerWorld world);

    @Inject(at = @At("HEAD"), method = "shouldRun*", cancellable = true)
    private void shouldRun(ServerWorld serverWorld, VillagerEntity villagerEntity, CallbackInfoReturnable<Boolean> cir) {
        if (villagerEntity.getVillagerData().getProfession() != VillagerProfession.FARMER) {
            cir.setReturnValue(false);
        } else {
            BlockPos.Mutable mutable = villagerEntity.getBlockPos().mutableCopy();
            this.targetPositions.clear();

            for(int i = -1; i <= 1; ++i) {
                for(int j = -1; j <= 1; ++j) {
                    for(int k = -1; k <= 1; ++k) {
                        mutable.set(villagerEntity.getX() + (double)i, villagerEntity.getY() + (double)j, villagerEntity.getZ() + (double)k);
                        if (this.isSuitableTarget(mutable, serverWorld)) {
                            this.targetPositions.add(new BlockPos(mutable));
                        }
                    }
                }
            }

            this.currentTarget = this.chooseRandomTarget(serverWorld);
            cir.setReturnValue(this.currentTarget != null);
        }
    }
}
