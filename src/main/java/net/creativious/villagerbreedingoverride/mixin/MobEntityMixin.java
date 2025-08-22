package net.creativious.villagerbreedingoverride.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Targeter;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin extends LivingEntity {
    @Shadow public abstract boolean canPickUpLoot();

    @Shadow protected abstract Vec3i getItemPickUpRangeExpander();

    @Shadow public abstract boolean canGather(ItemStack stack);

    @Shadow protected abstract void loot(ItemEntity item);

    protected MobEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(at = @At("HEAD"), method = "tickMovement", cancellable = true)
    private void tickMovement(CallbackInfo ci) {
        MobEntity mob = (MobEntity) (Object) this;
        if (!(mob instanceof VillagerEntity)) {
            return;
        }
        super.tickMovement();
        this.getWorld().getProfiler().push("looting");
        if (!this.getWorld().isClient && this.canPickUpLoot() && this.isAlive() && !this.dead) {
            Vec3i vec3i = this.getItemPickUpRangeExpander();

            for(ItemEntity itemEntity : this.getWorld().getNonSpectatingEntities(ItemEntity.class, this.getBoundingBox().expand((double)vec3i.getX(), (double)vec3i.getY(), (double)vec3i.getZ()))) {
                if (!itemEntity.isRemoved() && !itemEntity.getStack().isEmpty() && !itemEntity.cannotPickup() && this.canGather(itemEntity.getStack())) {
                    this.loot(itemEntity);
                }
            }
        }

        this.getWorld().getProfiler().pop();

        ci.cancel();
    }
}
