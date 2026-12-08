package com.itselix99.betterworldoptions.mixin.chunk;

import com.itselix99.betterworldoptions.config.Config;
import com.itselix99.betterworldoptions.interfaces.BWONoise;
import com.itselix99.betterworldoptions.world.BWOOverworldChunkGeneratorImpl;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.block.Block;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;
import net.minecraft.world.gen.feature.LakeFeature;
import net.minecraft.world.gen.feature.PlantPatchFeature;
import net.modificationstation.stationapi.api.util.math.MathHelper;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.Random;

@Mixin(OverworldChunkGenerator.class)
public class OverworldChunkGeneratorMixin {
    @Shadow private World world;
    @Shadow private Random random;
    @Shadow private OctavePerlinNoiseSampler perlinNoise2;
    @Shadow private OctavePerlinNoiseSampler perlinNoise3;
    @Unique private BWOOverworldChunkGeneratorImpl bwoOverworldChunkGenImpl;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void bwo_init(World world, long seed, CallbackInfo ci) {
        this.bwoOverworldChunkGenImpl = new BWOOverworldChunkGeneratorImpl(world);
    }

    @ModifyConstant(method = "buildTerrain", constant = @Constant(doubleValue = 0.5D, ordinal = 0))
    private double bwo_changeTempInColdTheme(double constant) {
        if (this.bwoOverworldChunkGenImpl.theme.isCold()) {
            return 1.1D;
        }

        return constant;
    }

    @ModifyConstant(method = "buildTerrain", constant = @Constant(doubleValue = 0.0D, ordinal = 0))
    private double bwo_finiteWorldFalloff(double constant, @Local(ordinal = 0, argsOnly = true)int chunkX, @Local(ordinal = 1, argsOnly = true)int chunkZ, @Local(name = "var43")int var43, @Local(name = "var52")int var52, @Local(name = "var11")int var11, @Local(name = "var12")int var12) {
        return this.bwoOverworldChunkGenImpl.getFiniteWorldFalloff(chunkX, chunkZ, var43, var52, var11, var12);
    }

    @WrapOperation(
            method = "buildTerrain",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 0,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_placeSurfaceLiquidBlock(Block block, Operation<Integer> original) {
        return this.bwoOverworldChunkGenImpl.theme.getSurfaceLiquidBlock();
    }

    @WrapOperation(
            method = "buildTerrain",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 1,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_placeLiquidBlock(Block block, Operation<Integer> original) {
        return this.bwoOverworldChunkGenImpl.theme.getLiquidBlock();
    }

    @ModifyVariable(
            method = "buildSurfaces",
            at = @At("STORE"),
            ordinal = 0
    )
    private Biome bwo_beachFixBiomeIndex(Biome original, @Local(ordinal = 0, argsOnly = true)Biome[] biomes, @Local(name = "var8")int var8, @Local(name = "var9")int var9) {
        if (Config.BWOConfig.world.beachFix) {
            return biomes[var9 + var8 * 16];
        }

        return original;
    }

    @ModifyVariable(
            method = "buildSurfaces",
            at = @At("STORE"),
            name = "var11"
    )
    private int bwo_fixSandBeach(int original, @Local(ordinal = 0, argsOnly = true)int chunkX, @Local(ordinal = 1, argsOnly = true)int chunkZ, @Local(name = "var6")double var6, @Local(name = "var8")int var8, @Local(name = "var9")int var9) {
        if (Config.BWOConfig.world.beachFix) {
            double x = (chunkX << 4) + var8;
            double z = (chunkZ << 4) + var9;
            return ((BWONoise)this.perlinNoise2).bwo_sample(x * var6, z * var6, 0.0D) + this.random.nextDouble() * 0.2D > 0.0D ? 1 : 0;
        }

        return original;
    }

    @ModifyVariable(
            method = "buildSurfaces",
            at = @At("STORE"),
            name = "var12"
    )
    private int bwo_fixGravelBeach(int original, @Local(ordinal = 0, argsOnly = true)int chunkX, @Local(ordinal = 1, argsOnly = true)int chunkZ, @Local(name = "var6")double var6, @Local(name = "var8")int var8, @Local(name = "var9")int var9) {
        if (Config.BWOConfig.world.beachFix) {
            double x = (chunkX << 4) + var8;
            double z = (chunkZ << 4) + var9;
            return ((BWONoise)this.perlinNoise2).bwo_sample(x * var6, 109.0134D, z * var6) + this.random.nextDouble() * 0.2D > 3.0D ? 1 : 0;
        }

        return original;
    }

    @ModifyVariable(
            method = "buildSurfaces",
            at = @At("STORE"),
            name = "var13"
    )
    private int bwo_fixErosion(int original, @Local(ordinal = 0, argsOnly = true)int chunkX, @Local(ordinal = 1, argsOnly = true)int chunkZ, @Local(name = "var6")double var6, @Local(name = "var8")int var8, @Local(name = "var9")int var9) {
        if (Config.BWOConfig.world.beachFix) {
            double x = (chunkX << 4) + var8;
            double z = (chunkZ << 4) + var9;
            return (int)(this.perlinNoise3.sample(x * var6 * 2.0D, z * var6 * 2.0D) / 3.0D + 3.0D + this.random.nextDouble() * 0.25D);
        }

        return original;
    }

    @ModifyVariable(
            method = "buildSurfaces",
            at = @At("STORE"),
            name = "var18"
    )
    private int bwo_beachFixIndex(int original, @Local(name = "var8")int var8, @Local(name = "var9")int var9, @Local(name = "var17")int var17) {
        if (Config.BWOConfig.world.beachFix) {
            return (var8 * 16 + var9) * MathHelper.smallestEncompassingPowerOfTwo(this.world.getHeight()) + var17;
        }

        return original;
    }

    @WrapOperation(
            method = "buildSurfaces",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 6,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_fixIceNearBeach(Block block, Operation<Integer> original, @Local(name = "var5")int var5, @Local(ordinal = 0)Biome var10, @Local(name = "var17")int var17) {
        if (Config.BWOConfig.world.beachFix) {
            if ((this.bwoOverworldChunkGenImpl.theme.isCold() || var10.canSnow()) && var17 >= var5 - 1) {
                return (byte) (this.bwoOverworldChunkGenImpl.theme.getSurfaceLiquidBlock());
            } else {
                return original.call(block);
            }
        }

        return original.call(block);
    }

    @ModifyExpressionValue(
            method = "buildSurfaces",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/Biome;topBlockId:B",
                    opcode = Opcodes.GETFIELD
            )
    )
    private byte bwo_placeThemeTopBlock(byte original) {
        return (byte) this.bwoOverworldChunkGenImpl.theme.getTopBlock() != -1 ? (byte) (original == Block.GRASS_BLOCK.id ? this.bwoOverworldChunkGenImpl.theme.getTopBlock() : original) : original;
    }

    @ModifyExpressionValue(
            method = "buildSurfaces",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/Biome;soilBlockId:B",
                    opcode = Opcodes.GETFIELD
            )
    )
    private byte bwo_placeThemeSoilBlock(byte original) {
        return (byte) this.bwoOverworldChunkGenImpl.theme.getSoilBlock() != -1 ? (byte) (original == Block.DIRT.id ? this.bwoOverworldChunkGenImpl.theme.getSoilBlock() : original) : original;
    }

    @WrapOperation(
            method = "buildSurfaces",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 4,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_placeBeachTopBlock(Block block, Operation<Integer> original) {
        return (byte) (this.bwoOverworldChunkGenImpl.theme.getBeachTopBlock());
    }

    @WrapOperation(
            method = "buildSurfaces",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 5,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_placeBeachSoilBlock(Block block, Operation<Integer> original) {
        return (byte) (this.bwoOverworldChunkGenImpl.theme.getBeachSoilBlock());
    }

    @WrapOperation(
            method = "buildSurfaces",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 6,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_placeLiquidBlock2(Block block, Operation<Integer> original) {
        return (byte) (this.bwoOverworldChunkGenImpl.theme.getLiquidBlock());
    }

    @ModifyArgs(
            method = "getChunk",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/chunk/OverworldChunkGenerator;buildTerrain(II[B[Lnet/minecraft/world/biome/Biome;[D)V"
            )
    )
    private void bwo_setFarlandsChunks(Args args) {
        int[] farlandsChunks = this.bwoOverworldChunkGenImpl.getFarlandsChunksOrDefault(args.get(0), args.get(1), 784426);
        args.set(0, farlandsChunks[0]);
        args.set(1, farlandsChunks[1]);
    }

    @Inject(
            method = "getChunk",
            at = @At
                    (
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/gen/Generator;place(Lnet/minecraft/world/chunk/ChunkSource;Lnet/minecraft/world/World;II[B)V",
                            shift = At.Shift.AFTER
                    )
    )
    private void bwo_ravineAndStructuresGeneration(int chunkX, int chunkZ, CallbackInfoReturnable<Chunk> cir, @Local byte[] var3) {
        if (Config.BWOConfig.world.ravineGeneration) {
            this.bwoOverworldChunkGenImpl.ravine.place(OverworldChunkGenerator.class.cast(this), this.world, chunkX, chunkZ, var3);
        }

        this.bwoOverworldChunkGenImpl.buildStructures(OverworldChunkGenerator.class.cast(this), this.world, chunkX, chunkZ, var3);
    }

    @ModifyReturnValue(method = "getChunk", at = @At(value = "RETURN"))
    private Chunk bwo_finiteWorld(Chunk original, @Local(ordinal = 0, argsOnly = true) int chunkX,  @Local(ordinal = 1, argsOnly = true) int chunkZ, @Local (ordinal = 0) byte[] blocks) {
        return this.bwoOverworldChunkGenImpl.getLimitChunkFiniteWorld(chunkX, chunkZ, blocks, this.bwoOverworldChunkGenImpl.finiteWorldType, original);
    }

    @Inject(
            method = "decorate",
            at = @At
                    (
                            value = "INVOKE",
                            target = "Ljava/util/Random;setSeed(J)V",
                            ordinal = 1,
                            shift = At.Shift.AFTER
                    )
    )
    private void bwo_generateStructures(ChunkSource source, int x, int z, CallbackInfo ci, @Share("largeStructure") LocalBooleanRef largeStructure) {
        boolean isLargeStructure = this.bwoOverworldChunkGenImpl.placeStructures(this.world, this.random, x, z);
        largeStructure.set(isLargeStructure);
    }

    @WrapOperation(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/LakeFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 0
            )
    )
    private boolean bwo_cancelLakeGenerationWithLargeStructures(LakeFeature instance, World world, Random random, int x, int y, int z, Operation<Boolean> original, @Share("largeStructure") LocalBooleanRef largeStructure) {
        if (!largeStructure.get()) {
            return original.call(instance, world, random, x, y, z);
        }

        return false;
    }

    @WrapOperation(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/LakeFeature;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z",
                    ordinal = 1
            )
    )
    private boolean bwo_cancelLakeGenerationWithLargeStructures2(LakeFeature instance, World world, Random random, int x, int y, int z, Operation<Boolean> original, @Share("largeStructure") LocalBooleanRef largeStructure) {
        if (!largeStructure.get()) {
            return original.call(instance, world, random, x, y, z);
        }

        return false;
    }

    @WrapOperation(
            method = "decorate",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 0,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_placeLiquidBlock3(Block block, Operation<Integer> original) {
        return this.bwoOverworldChunkGenImpl.theme.getLiquidBlock();
    }

    @WrapOperation(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/noise/OctavePerlinNoiseSampler;sample(DD)D",
                    ordinal = 0
            )
    )
    private double bwo_captureForestNoiseValue(OctavePerlinNoiseSampler instance, double x, double z, Operation<Double> original, @Share("forestNoiseValue") LocalDoubleRef forestNoiseValue) {
        double value = original.call(instance, x, z);
        forestNoiseValue.set(value);
        return value;
    }

    @WrapOperation(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextDouble()D",
                    ordinal = 0
            )
    )
    private double bwo_captureForestNextDoubleValue(Random instance, Operation<Double> original, @Share("forestNextDoubleValue") LocalDoubleRef forestNextDoubleValue) {
        double value = original.call(instance);
        forestNextDoubleValue.set(value);
        return value;
    }

    @ModifyConstant(
            method = "decorate",
            constant = @Constant(intValue = 0, ordinal = 10)
    )
    private int bwo_themeDenseWoods(int original, @Local(ordinal = 0) Biome var6, @Share("forestNoiseValue") LocalDoubleRef forestNoiseValue, @Share("forestNextDoubleValue") LocalDoubleRef forestNextDoubleValue) {
        if (this.bwoOverworldChunkGenImpl.theme.isDenseWoods()) {
            int treeCount = (int)((forestNoiseValue.get() / 8.0D + forestNextDoubleValue.get() * 4.0D + 4.0D) / 3.0D);

            if (var6 == Biome.DESERT || var6 == Biome.TUNDRA || var6 == Biome.PLAINS) {
                return 20 + (treeCount + 5);
            } else if (var6 != Biome.FOREST || var6 != Biome.RAINFOREST || var6 != Biome.SEASONAL_FOREST || var6 != Biome.TAIGA) {
                return treeCount + 5;
            }
        }

        return original;
    }

    @Inject(
            method = "decorate",
            at = @At(
                    value = "CONSTANT",
                    args = "intValue=0",
                    ordinal = 12
            )
    )
    private void bwo_dandelionGenThemeFloweryLand(ChunkSource source, int x, int z, CallbackInfo ci, @Local Biome var6, @Local(ordinal = 2) int var4, @Local(ordinal = 3) int var5) {
        if (this.bwoOverworldChunkGenImpl.theme.isFloweryLand()) {
            byte var62 = 24;
            if (var6 == Biome.FOREST) {
                var62 += 2;
            }

            if (var6 == Biome.SEASONAL_FOREST) {
                var62 += 4;
            }

            if (var6 == Biome.TAIGA) {
                var62 += 2;
            }

            if (var6 == Biome.PLAINS) {
                var62 += 3;
            }

            for (int var120 = 0; var120 < var62; var120++) {
                int var79 = var4 + this.random.nextInt(16) + 8;
                int var88 = this.random.nextInt(this.world.getTopY());
                int var99 = var5 + this.random.nextInt(16) + 8;
                (new PlantPatchFeature(Block.DANDELION.id)).generate(this.world, this.random, var79, var88, var99);
            }
        }
    }

    @ModifyConstant(method = "decorate", constant = @Constant(intValue = 0, ordinal = 13))
    private int bwo_cancelDefaultDandelionGen(int constant) {
        return this.bwoOverworldChunkGenImpl.theme.isFloweryLand() ? 100 : constant;
    }

    @Inject(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 54
            )
    )
    private void bwo_roseGenThemeFloweryLand(ChunkSource source, int x, int z, CallbackInfo ci, @Local Biome var6, @Local(ordinal = 2) int var4, @Local(ordinal = 3) int var5) {
        if (this.bwoOverworldChunkGenImpl.theme.isFloweryLand()) {
            byte var62 = 24;
            if (var6 == Biome.FOREST) {
                var62 += 2;
            }

            if (var6 == Biome.SEASONAL_FOREST) {
                var62 += 4;
            }

            if (var6 == Biome.TAIGA) {
                var62 += 2;
            }

            if (var6 == Biome.PLAINS) {
                var62 += 3;
            }

            for (int var120 = 0; var120 < var62; var120++) {
                int var79 = var4 + this.random.nextInt(16) + 8;
                int var88 = this.random.nextInt(this.world.getTopY());
                int var99 = var5 + this.random.nextInt(16) + 8;
                (new PlantPatchFeature(Block.ROSE.id)).generate(this.world, this.random, var79, var88, var99);
            }
        }
    }

    @WrapOperation(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 54
            )
    )
    private int bwo_cancelDefaultRoseGen(Random instance, int bound, Operation<Integer> original) {
        return this.bwoOverworldChunkGenImpl.theme.isFloweryLand() ? 1 : original.call(instance, bound);
    }

    @ModifyConstant(method = "decorate", constant = @Constant(doubleValue = 0.5D, ordinal = 1))
    private double bwo_changeTempTheme(double constant) {
        if (this.bwoOverworldChunkGenImpl.theme.isCold()) {
            return 1.1D;
        } else if (this.bwoOverworldChunkGenImpl.theme.isHot()) {
            return -1.1D;
        }

        return constant;
    }

    @WrapOperation(
            method = "decorate",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/Block;id:I",
                    ordinal = 10,
                    opcode = Opcodes.GETFIELD
            )
    )
    private int bwo_placeFlowingLiquidBlock(Block block, Operation<Integer> original) {
        return this.bwoOverworldChunkGenImpl.theme.getFlowingLiquidBlock();
    }
}