package com.universalmods.universal_clips.block.entity;

import com.universalmods.universal_clips.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class SolarFarmBlockEntity extends BlockEntity {
    public static final int MAX_ENERGY = 250_000;
    public static final int MAX_EXTRACT = 5_000;
    public static final int FE_PER_TICK = 250;

    private int lastGeneration = 0;

    private final GeneratorEnergyStorage energyStorage = new GeneratorEnergyStorage(MAX_ENERGY, MAX_EXTRACT);

    public SolarFarmBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.SOLAR_FARM.get(), pos, blockState);
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public int getLastGeneration() {
        return lastGeneration;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SolarFarmBlockEntity be) {
        int gen = 0;
        if (level.isDay() && level.canSeeSky(pos.above())) {
            gen = level.isRaining() ? FE_PER_TICK / 2 : FE_PER_TICK;
            be.energyStorage.generateEnergy(gen);
        }
        be.lastGeneration = gen;
        be.pushEnergy(level, pos);
    }

    private void pushEnergy(Level level, BlockPos pos) {
        if (energyStorage.getEnergyStored() <= 0) {
            return;
        }

        for (Direction direction : Direction.values()) {
            int available = Math.min(energyStorage.getEnergyStored(), MAX_EXTRACT);
            if (available <= 0) {
                break;
            }

            IEnergyStorage target = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null && target.canReceive()) {
                int accepted = target.receiveEnergy(available, false);
                if (accepted > 0) {
                    energyStorage.extractEnergy(accepted, false);
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(tag.getInt("Energy"));
    }

    private class GeneratorEnergyStorage extends EnergyStorage {
        GeneratorEnergyStorage(int capacity, int maxExtract) {
            super(capacity, 0, maxExtract);
        }

        int generateEnergy(int amount) {
            int added = Math.min(capacity - energy, Math.max(0, amount));
            if (added > 0) {
                energy += added;
                setChanged();
            }
            return added;
        }

        void setEnergy(int value) {
            energy = Math.clamp(value, 0, capacity);
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int extracted = super.extractEnergy(toExtract, simulate);
            if (!simulate && extracted > 0) {
                setChanged();
            }
            return extracted;
        }
    }
}
