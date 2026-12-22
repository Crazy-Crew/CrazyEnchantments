package com.badbones69.crazyenchantments.paper.support.api.interfaces;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class CropSupport {

    public abstract boolean isCropGrown(final BlockState blockState);

    public abstract void hydrateCrop(final Block block);

    public abstract void growCrop(final Block block);

}