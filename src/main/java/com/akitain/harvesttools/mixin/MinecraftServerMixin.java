package com.akitain.harvesttools.mixin;

import com.akitain.harvesttools.HarvestTools;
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
    private void harvestTools$reloadConfig(Collection<String> packs, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        HarvestTools.reload();
    }
}
