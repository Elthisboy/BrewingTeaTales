package com.elthisboy.brewingteatales.blocks;

import com.elthisboy.brewingteatales.compat.SyncedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que hay sobre una bandeja: cuatro lugares, una cosa en cada uno. */
public class TeaTrayBlockEntity extends SyncedBlockEntity {

    public static final int SLOTS = 4;

    /** Lo completa el loader al registrar. */
    public static BlockEntityType<TeaTrayBlockEntity> type;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    public TeaTrayBlockEntity(BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStack get(int slot) {
        return items.get(slot);
    }

    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    /** Cambia un lugar y le avisa al cliente, que lo tiene que dibujar. */
    public void set(int slot, ItemStack stack) {
        items.set(slot, stack);
        changed();
    }

    /** Pone lo que trae la bandeja en la mano al apoyarla. */
    public void fillFrom(ItemStack tray) {
        ItemContainerContents contents = tray.get(DataComponents.CONTAINER);
        if (contents != null) {
            items.clear();
            contents.copyInto(items);
        }
        // Vanilla guarda aparte los componentes del item: ya estan en items
        setComponents(DataComponentMap.EMPTY);
        changed();
    }

    /** La bandeja como item, con todo encima. */
    public ItemStack asItem() {
        ItemStack tray = new ItemStack(getBlockState().getBlock());
        if (!isEmpty()) {
            tray.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        }
        return tray;
    }

    private void changed() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }
}
