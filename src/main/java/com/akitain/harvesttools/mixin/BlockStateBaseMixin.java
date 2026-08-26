package com.akitain.harvesttools.mixin;

import com.akitain.harvesttools.DropRules;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    @Inject(method = "getDrops", at = @At("HEAD"), cancellable = true)
    private void harvestTools$filterDrops(LootParams.Builder params, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (DropRules.allows((BlockBehaviour.BlockStateBase) (Object) this, params)) return;
        cir.setReturnValue(new ArrayList<>());
    }
}
