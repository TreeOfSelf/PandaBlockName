package me.TreeOfSelf.PandaBlockName;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

// An item a block holds only through its block state (a plant in a flower pot, a candle on a cake).
// The whole item is kept, so it comes back with its name, lore and everything else.
public final class Contents {
	private static final String KEY = "pandaContents";

	private Contents() {
	}

	public static void store(Level level, BlockPos pos, ItemStack stack) {
		if (stack.isEmpty()) return;
		// A plain item is still stored in a named block, so the block's name stays off it
		boolean plain = stack.getComponentsPatch().isEmpty();
		if (plain && level.getBlockEntity(pos) == null) return;
		if (level.getBlockEntity(pos) == null && !level.getBlockState(pos).hasBlockEntity()) {
			level.setBlockEntity(new EmptyBlockEntity(pos, level.getBlockState(pos)));
		}
		if (!(level.getBlockEntity(pos) instanceof EmptyBlockEntity blockEntity)) return;
		Tag encoded = ItemStack.CODEC.encodeStart(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack.copyWithCount(1)).result().orElse(null);
		if (encoded == null) return;
		CompoundTag customData = customData(blockEntity);
		customData.put(KEY, encoded);
		DataComponentMap.Builder builder = DataComponentMap.builder();
		builder.addAll(blockEntity.components());
		builder.set(DataComponents.CUSTOM_DATA, CustomData.of(customData));
		blockEntity.setComponents(builder.build());
		blockEntity.setChanged();
	}

	public static ItemStack get(BlockEntity blockEntity, HolderLookup.Provider registries) {
		if (blockEntity == null) return ItemStack.EMPTY;
		CompoundTag customData = customData(blockEntity);
		if (!customData.contains(KEY)) return ItemStack.EMPTY;
		return ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), customData.get(KEY)).result().orElse(ItemStack.EMPTY);
	}

	public static void clear(Level level, BlockPos pos) {
		if (!(level.getBlockEntity(pos) instanceof EmptyBlockEntity blockEntity)) return;
		CompoundTag customData = customData(blockEntity);
		if (!customData.contains(KEY)) return;
		customData.remove(KEY);
		DataComponentMap.Builder builder = DataComponentMap.builder();
		builder.addAll(blockEntity.components());
		if (customData.isEmpty()) {
			builder.set(DataComponents.CUSTOM_DATA, null);
		} else {
			builder.set(DataComponents.CUSTOM_DATA, CustomData.of(customData));
		}
		DataComponentMap components = builder.build();
		if (components.isEmpty()) {
			level.removeBlockEntity(pos);
		} else {
			blockEntity.setComponents(components);
			blockEntity.setChanged();
		}
	}

	private static CompoundTag customData(BlockEntity blockEntity) {
		CustomData data = blockEntity.components().get(DataComponents.CUSTOM_DATA);
		return data == null ? new CompoundTag() : data.copyTag();
	}
}
