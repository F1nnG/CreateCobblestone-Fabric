package net.createcobblestone.fabric.blocks;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.data.GeneratorType;
import net.createcobblestone.fabric.index.BlockEntities;
import net.createcobblestone.fabric.index.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

import static java.lang.Math.abs;
import static java.lang.Math.min;

public class MechanicalGeneratorBlockEntity extends KineticBlockEntity implements Container {

    final NonNullList<ItemStack> items;
    private final int size = 1;
    private double available = 0d;

    public GeneratorType type;

    public MechanicalGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntities.MECHANICAL_GENERATOR, pos, state);

        items = NonNullList.withSize(size, ItemStack.EMPTY);
        type = GeneratorType.NONE;
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);

        view.putString("type", type.getId());
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);

        String id = view.getStringOr("type", "");
        changeType(id.isEmpty() ? GeneratorType.NONE : GeneratorType.fromId(id));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NotNull Builder builder) {
        super.collectImplicitComponents(builder);

        // Emit BLOCK_ENTITY_DATA so the `minecraft:copy_components` loot function
        // (source = block_entity, include = block_entity_data) actually has data
        // to copy when the block is broken, and the dropped item keeps its type.
        builder.set(DataComponents.BLOCK_ENTITY_DATA, type.toBlockEntityData());
    }

    @Override
    public int getContainerSize() {
        return this.size;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemstack : this.items) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int index) {
        return this.items.get(index);
    }

    @Override
    public @NotNull ItemStack removeItem(int index, int count) {
        ItemStack itemstack = ContainerHelper.removeItem(this.items, index, count);
        if (!itemstack.isEmpty()) {
            this.setChanged();
        }
        return itemstack;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(this.items, index);
    }

    @Override
    public void setItem(int index, @NotNull ItemStack stack) {
        this.items.set(index, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    /**
     * Allows a generator to hold more than a normal slot, as configured.
     */
    @Override
    public int getMaxStackSize() {
        return type.getStorage();
    }

    /**
     * Items can only be taken out. Anything put in would be replaced by the next generated block.
     */
    @Override
    public boolean canPlaceItem(int index, @NotNull ItemStack stack) {
        return false;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide() || type == GeneratorType.NONE) {
            return;
        }

        // A reload can change or remove the type
        GeneratorType current = type.current();
        if (current != type) {
            updateType(current);
        }

        if (!Config.common().isEnabled(type)) {
            updateType(GeneratorType.NONE);
        }

        if (type == GeneratorType.NONE) {
            return;
        }

        int storage = type.getStorage();

        if (this.available < storage) {
            this.available = min(this.available + abs(getSpeed() * type.getOutputPerSecondPerRpm())/20, storage);
        }

        int added = (int) this.available;
        if (added == 0) {
            return;
        }
        this.available -= added;

        int stored = this.items.getFirst().getCount();
        this.items.set(0, new ItemStack(type.getBlock(), min(stored + added, storage)));
    }

    @Override
    public float calculateStressApplied() {
        float impact = type.getGeneratorStress();
        this.lastStressApplied = impact;
        return impact;
    }

    public void updateType(GeneratorType newType) {
        changeType(newType);

        this.setChanged();
        this.sendData();

        // The new type can have a different stress impact
        if (level != null && !level.isClientSide() && hasNetwork()) {
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
        }
    }

    public void changeType(GeneratorType newType) {
        if (newType == null) {
            if (Config.common().enableDebugLogging.get()) {
                CreateCobblestoneFabric.LOGGER.error("Attempted to update generator type to null");
            }
            return;
        }

        if (Config.common().enableDebugLogging.get()) {
            CreateCobblestoneFabric.LOGGER.info("Trying to update generator type from \"{}\" to \"{}\"", type.getId(), newType.getId());
        }

        if (!Config.common().isEnabled(newType)){
            if (!Config.common().isEnabled(type)) {
                newType = GeneratorType.NONE;
            } else {
                CreateCobblestoneFabric.LOGGER.error("Disabled generator type \"{}\", not changing old generator type. ({})", newType.getId(), type.getId());
                return;
            }
        }

        if (Config.common().enableDebugLogging.get()) {
            CreateCobblestoneFabric.LOGGER.info("Changing generator type from \"{}\" to \"{}\"", type.getId(), newType.getId());
        }

        this.type = newType;

        // Make sure no items get ghosted to the new generator to avoid generator rate issues
        this.available = 0;
        this.items.clear();
    }
}
