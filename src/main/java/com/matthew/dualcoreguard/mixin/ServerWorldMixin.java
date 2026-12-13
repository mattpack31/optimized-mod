package com.matthew.dualcoreguard.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public class ServerWorldMixin {

    @Inject(method = "tickEntity", at = @At("HEAD"), cancellable = true)
    private void onTickEntity(Entity entity, CallbackInfo ci) {
        if (entity instanceof PlayerEntity) return;

        ServerWorld world = (ServerWorld) (Object) this;
        double mspt = world.getServer().getAverageTickTime();

        if (mspt > 32.0) {
            PlayerEntity closest = world.getClosestPlayer(entity, 24.0);
            if (closest == null && (entity.age % 4 != 0)) {
                ci.cancel();
            }
        }
    }
}
