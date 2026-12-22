package com.badbones69.crazyenchantments.paper.support.crops;

import com.badbones69.crazyenchantments.paper.support.api.interfaces.CropSupport;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.type.Farmland;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class VanillaCropSupport extends CropSupport {

    @Override
    public boolean isCropGrown(final BlockState blockState) {
        return blockState.getBlockData() instanceof Ageable age && age.getAge() == age.getMaximumAge();
    }

    @Override
    public void hydrateCrop(final Block block) {
        if (block.getBlockData() instanceof Farmland farmland) {
            farmland.setMoisture(farmland.getMaximumMoisture());

            block.setBlockData(farmland);
        }
    }

    @Override
    public void growCrop(final Block block) {
        if (block.getBlockData() instanceof Ageable age) {
            final int maximumAge = age.getMaximumAge();

            final int current = age.getAge();

            if (current < maximumAge) {
                age.setAge(maximumAge);

                block.setBlockData(age);
            }
        }
    }
}