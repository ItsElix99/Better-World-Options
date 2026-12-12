package com.itselix99.betterworldoptions.mixin.stapiFixes;

import net.minecraft.world.World;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import java.util.Random;

@Mixin(SpruceTreeFeature.class)
public class SpruceTreeFeatureMixin {
    @ModifyConstant(
            method = "generate",
            constant = @Constant(
                    intValue = 1,
                    ordinal = 2
            )
    )
    private int bwo_changeBottomYPlus1(int constant, World world, Random random, int x, int y, int z) {
        return world.getBottomY() + 1;
    }

    @ModifyConstant(
            method = "generate",
            constant = @Constant(intValue = 128)
    )
    private int bwo_changeMaxHeight(int constant, World world, Random random, int x, int y, int z) {
        return world.getTopY();
    }

    @ModifyConstant(
            method = "generate",
            constant = @Constant(expandZeroConditions = Constant.Condition.LESS_THAN_ZERO)
    )
    private int bwo_changeBottomYLT(int constant, World world, Random random, int x, int y, int z) {
        return world.getBottomY();
    }
}