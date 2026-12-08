package com.itselix99.betterworldoptions.mixin.dimensions;

import com.itselix99.betterworldoptions.config.Config;
import com.itselix99.betterworldoptions.world.BWOWorldPropertiesStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.OverworldDimension;
import net.modificationstation.stationapi.api.world.dimension.StationDimension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(OverworldDimension.class)
public class OverworldDimensionMixin extends Dimension implements StationDimension {

    @Override
    public int getHeight() {
        if (Config.BWOConfig.world.modernHeightLimit) {
            return 384;
        }

        BWOWorldPropertiesStorage bwoWorldPropertiesStorage = BWOWorldPropertiesStorage.getInstance();
        if (this.world.isRemote && !bwoWorldPropertiesStorage.isBWOServer) {
            return 128;
        }

        return Config.BWOConfig.world.worldHeightLimit.getIntValue();
    }

    @Override
    public int getBottomY() {
        if (Config.BWOConfig.world.modernHeightLimit) {
            return -64;
        }

        BWOWorldPropertiesStorage bwoWorldPropertiesStorage = BWOWorldPropertiesStorage.getInstance();
        if (this.world.isRemote && !bwoWorldPropertiesStorage.isBWOServer) {
            return 0;
        }

        return 0;
    }
}