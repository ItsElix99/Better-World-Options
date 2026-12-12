package com.itselix99.betterworldoptions.mixin.stapiFixes;

import com.itselix99.betterworldoptions.api.chunk.BWOChunkGenerator;
import net.minecraft.world.World;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(OverworldChunkGenerator.class)
public class HeightDecorationFixMixin {
    @Shadow private World world;

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 2
            )
    )
    private int bwo_modifyWaterLakeYBound(int bound) {
        return this.world.getTopY() - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/LakeFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private void bwo_offsetWaterLakeY(Args args) {
        args.set(3, (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 7
            )
    )
    private int bwo_modifyLavaLakeYBound(int bound) {
        return (this.world.getTopY() - 8) - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/LakeFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 1
            )
    )
    private void bwo_offsetLavaLakeY(Args args) {
        args.set(3, (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 11
            )
    )
    private int bwo_modifyDungeonsYBound(int bound) {
        return this.world.getTopY() - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/DungeonFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private void bwo_offsetDungeonsY(Args args) {
        args.set(3, (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/ClayOreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z"
            )
    )
    private void bwo_modifyClayY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 17
            )
    )
    private int bwo_modifyDirtYBound(int bound) {
        return this.world.getTopY() - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private void bwo_offsetDirtY(Args args) {
        args.set(3,  (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 20
            )
    )
    private int bwo_modifyGravelYBound(int bound) {
        return this.world.getTopY() - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 1
            )
    )
    private void bwo_offsetGravelY(Args args) {
        args.set(3,  (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 23
            )
    )
    private int bwo_modifyCoalYBound(int bound) {
        return 128 - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 2
            )
    )
    private void bwo_offsetCoalY(Args args) {
        args.set(3,  (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 26
            )
    )
    private int bwo_modifyIronYBound(int bound) {
        return bound - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 3
            )
    )
    private void bwo_offsetIronY(Args args) {
        args.set(3,  (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 29
            )
    )
    private int bwo_modifyGoldYBound(int bound) {
        return bound - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 4
            )
    )
    private void bwo_offsetGoldY(Args args) {
        args.set(3,  (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 32
            )
    )
    private int bwo_modifyRedstoneYBound(int bound) {
        return bound - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 5
            )
    )
    private void bwo_offsetRedstoneY(Args args) {
        args.set(3,  (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 35
            )
    )
    private int bwo_modifyDiamondYBound(int bound) {
        return bound - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 6
            )
    )
    private void bwo_offsetDiamondY(Args args) {
        args.set(3,  (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 38
            )
    )
    private int bwo_modifyLapisYBound1(int bound) {
        int minHeight = this.world.getBottomY() / 4;
        minHeight = minHeight < 0 ? minHeight + 1 : minHeight;
        return bound - minHeight;
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 39
            )
    )
    private int bwo_modifyLapisYBound2(int bound) {
        int minHeight = this.world.getBottomY() / 4;
        minHeight = minHeight < 0 ? minHeight + 1 : minHeight;
        return bound - minHeight;
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/OreFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 7
            )
    )
    private void bwo_offsetLapisY(Args args) {
        int minHeight = this.world.getBottomY() / 4;
        minHeight = minHeight < 0 ? minHeight + 1 : minHeight;
        args.set(3, (int)args.get(3) + (minHeight * 2));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/PlantPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private void bwo_modifyDandelionY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithOffset(args.get(0), args.get(1), args.get(2), args.get(4), 32, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/GrassPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private void bwo_modifyGrassY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/DeadBushPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private void bwo_modifyDeadBushY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/PlantPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 1
            )
    )
    private void bwo_modifyRoseY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithOffset(args.get(0), args.get(1), args.get(2), args.get(4), 32, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/PlantPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 2
            )
    )
    private void bwo_modifyBrownMushroomY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/PlantPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 3
            )
    )
    private void bwo_modifyRedMushroomY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/SugarCanePatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z"
            )
    )
    private void bwo_modifySugarCaneY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/PumpkinPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z"
            )
    )
    private void bwo_modifyPumpkinY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/CactusPatchFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z"
            )
    )
    private void bwo_modifyCactusY(Args args) {
        args.set(3, BWOChunkGenerator.getTopYWithMultiplier(args.get(0), args.get(1), args.get(2), args.get(4), 2, args.get(3)));
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 78
            )
    )
    private int bwo_modifySpringWaterYBound(int bound) {
        return (this.world.getTopY() - 8) - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/SpringFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private void bwo_offsetSpringWaterY(Args args) {
        args.set(3, (int)args.get(3) + this.world.getBottomY());
    }

    @ModifyArg(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 83
            )
    )
    private int bwo_modifySpringLavaYBound(int bound) {
        return (this.world.getTopY() - 16) - this.world.getBottomY();
    }

    @ModifyArgs(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/SpringFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 1
            )
    )
    private void bwo_offsetSpringLavaY(Args args) {
        args.set(3, (int)args.get(3) + this.world.getBottomY());
    }
}