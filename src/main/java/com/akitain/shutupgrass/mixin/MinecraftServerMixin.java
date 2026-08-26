package com.akitain.shutupgrass.mixin;

import com.akitain.shutupgrass.ShutUpGrass;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Inject(method = "reloadResources", at = @At("HEAD"))
    private void shutUpGrass$reloadConfig(Collection<String> packs, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        ShutUpGrass.reload();
    }
}
