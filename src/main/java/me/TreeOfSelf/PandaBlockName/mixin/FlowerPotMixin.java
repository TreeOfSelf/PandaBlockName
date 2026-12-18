package me.TreeOfSelf.PandaBlockName.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.TreeOfSelf.PandaBlockName.Contents;
import me.TreeOfSelf.PandaBlockName.PandaBlockNameConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlowerPotBlock.class)
public class FlowerPotMixin {

	@Inject(
			method = "useItemOn",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z",
					shift = At.Shift.AFTER
			)
	)
	private void panda_storePlant(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
		if (!PandaBlockNameConfig.isFeatureEnabled("Block")) return;
		Contents.store(level, pos, itemStack);
	}

	@ModifyExpressionValue(method = "useWithoutItem", at = @At(value = "NEW", target = "net/minecraft/world/item/ItemStack"))
	private ItemStack panda_takePlant(ItemStack plant, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
		if (!PandaBlockNameConfig.isFeatureEnabled("Block")) return plant;
		ItemStack stored = Contents.get(level.getBlockEntity(pos), level.registryAccess());
		Contents.clear(level, pos);
		return ItemStack.isSameItem(stored, plant) ? stored.copyWithCount(plant.getCount()) : plant;
	}
}
