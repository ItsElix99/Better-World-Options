package com.itselix99.betterworldoptions.world.worldtypes.indev223.feature;

import com.itselix99.betterworldoptions.api.chunk.BWOChunkGenerator;
import com.itselix99.betterworldoptions.api.theme.Theme;
import net.minecraft.block.Block;
import net.minecraft.block.PlantBlock;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.OakTreeFeature;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;

import java.util.*;

public class InfiniteIndevFeatures {
    public static void generateTrees(World world, Random random, int chance, int x, int z) {
        for(int var1 = 0; var1 < chance; ++var1) {
            int var2 = x + random.nextInt(16) + 8 + (random.nextInt(12) - random.nextInt(12));
            int var3 = z + random.nextInt(16) + 8 + (random.nextInt(12) - random.nextInt(12));
            int var4 = world.getTopY(var2, var3);
            OakTreeFeature treeFeature = new OakTreeFeature();
            treeFeature.prepare(1.0F, 1.0F, 1.0F);
            treeFeature.generate(world, random, var2, var4, var3);
        }
    }

    public static void generatePlant(World world, Random random, PlantBlock plant, int chance, int x, int z) {
        for(int var1 = 0; var1 < chance; ++var1) {
            int var2 = x + random.nextInt(16) + 8 + (random.nextInt(4) - random.nextInt(4));
            int var3 = z + random.nextInt(16) + 8 + (random.nextInt(4) - random.nextInt(4));
            int var4 = world.getTopY(var2, var3);
            if (world.isAir(var2, var4, var3) && Block.BLOCKS[plant.id].canGrow(world, var2, var4, var3)) {
                world.setBlockWithoutNotifyingNeighbors(var2, var4, var3, plant.id);
            }
        }
    }

    public static void placeOre(BWOChunkGenerator chunkGenerator, FlattenedChunk chunk, World world, Random random, int ore, int chance, int minY, int maxY, byte[] blocks) {
        ore = (byte)ore;
        chance = 16 * 16 * 128 / 256 / 64 * chance / 100;

        for(int var1 = 0; var1 < chance; ++var1) {
            float var2 = random.nextFloat() * (float) 16;
            float var3 = random.nextFloat() * (float) 128;
            float var4 = random.nextFloat() * (float) 16;
            if (!(var3 > (float)maxY)) {
                int var5 = (int)((random.nextFloat() + random.nextFloat()) * 75.0F * (float)minY / 100.0F);
                float var6 = random.nextFloat() * (float)Math.PI * 2.0F;
                float var7 = 0.0F;
                float var8 = random.nextFloat() * (float)Math.PI * 2.0F;
                float var9 = 0.0F;

                for(int var10 = 0; var10 < var5; ++var10) {
                    var2 += MathHelper.sin(var6) * MathHelper.cos(var8);
                    var4 += MathHelper.cos(var6) * MathHelper.cos(var8);
                    var3 += MathHelper.sin(var8);
                    var6 += var7 * 0.2F;
                    var7 = (var7 * 0.9F) + (random.nextFloat() - random.nextFloat());
                    var8 = (var8 + var9 * 0.5F) * 0.5F;
                    var9 = (var9 * 0.9F) + (random.nextFloat() - random.nextFloat());
                    float var11 = MathHelper.sin((float)var10 * (float)Math.PI / (float)var5) * (float)minY / 100.0F + 1.0F;

                    for(int var12 = (int)(var2 - var11); var12 <= (int)(var2 + var11); ++var12) {
                        for(int var13 = (int)(var3 - var11); var13 <= (int)(var3 + var11); ++var13) {
                            for(int var14 = (int)(var4 - var11); var14 <= (int)(var4 + var11); ++var14) {
                                float var15 = (float)var12 - var2;
                                float var16 = (float)var13 - var3;
                                float var17 = (float)var14 - var4;
                                if (var15 * var15 + var16 * var16 * 2.0F + var17 * var17 < var11 * var11 && var12 > 0 && var13 > 0 && var14 > 0 && var12 < 16 - 1 && var13 < 128 - 1 && var14 < 16 - 1) {
                                    int var18 = ((var12 * 16 + var14) * net.modificationstation.stationapi.api.util.math.MathHelper.smallestEncompassingPowerOfTwo(world.getHeight()) + var13) - world.getBottomY();
                                    if (chunkGenerator.getBlockId(chunk, var12, var13, var14, blocks, var18) == Block.STONE.id) {
                                        chunkGenerator.setBlock(chunk, var12, var13, var14, blocks, var18, ore);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void placeLakes(BWOChunkGenerator chunkGenerator, FlattenedChunk chunk, World world, Random random, byte[] blocks, Theme theme) {
        int liquid = theme.getLiquidBlock();
        int totalAttempts = 32;

        for (int attempt = 0; attempt < totalAttempts; attempt++) {
            int x = random.nextInt(16);
            int y = random.nextInt(128);
            int z = random.nextInt(16);

            int index = ((x * 16 + z) * net.modificationstation.stationapi.api.util.math.MathHelper.smallestEncompassingPowerOfTwo(world.getHeight()) + y) - world.getBottomY();

            if (chunkGenerator.getBlockId(chunk, x, y, z, blocks, index) == 0) {
                long lakeSize = floodFill(chunkGenerator, chunk, world, x, y, z, 0, 255, blocks);

                if (lakeSize > 0L && lakeSize < 640L) {
                    floodFill(chunkGenerator, chunk, world, x, y, z, 255, liquid, blocks);
                } else {
                    floodFill(chunkGenerator, chunk, world, x, y, z, 255, 0, blocks);
                }
            }
        }
    }

    public static void placeUndergroundLakes(BWOChunkGenerator chunkGenerator, FlattenedChunk chunk, World world, Random random, byte[] blocks) {
        int totalAttempts = 64;
        int maxLakeY = 60;

        for (int attempt = 0; attempt < totalAttempts; attempt++) {
            int x = random.nextInt(16);
            int z = random.nextInt(16);
            int y = Math.min(Math.min(random.nextInt(maxLakeY), random.nextInt(maxLakeY)), Math.min(random.nextInt(maxLakeY), random.nextInt(maxLakeY)));

            int index = ((x * 16 + z) * net.modificationstation.stationapi.api.util.math.MathHelper.smallestEncompassingPowerOfTwo(world.getHeight()) + y) - world.getBottomY();
            if (chunkGenerator.getBlockId(chunk, x, y, z, blocks, index) == 0) {
                long lakeSize = floodFill(chunkGenerator, chunk, world, x, y, z, 0, 255, blocks);

                if (lakeSize > 0L && lakeSize < 640L) {
                    floodFill(chunkGenerator, chunk, world, x, y, z, 255, Block.LAVA.id, blocks);
                } else {
                    floodFill(chunkGenerator, chunk, world, x, y, z, 255, 0, blocks);
                }
            }
        }
    }

    public static long floodFill(BWOChunkGenerator chunkGenerator, FlattenedChunk chunk, World world, int startX, int startY, int startZ, int targetBlock, int fillBlock, byte[] blocks) {
        int height = net.modificationstation.stationapi.api.util.math.MathHelper.smallestEncompassingPowerOfTwo(world.getHeight());
        int bottomY = world.getBottomY();
        int topY = world.getTopY();

        final int WIDTH = 16;
        final int DEPTH = 16;

        final int X_STRIDE = height * 16;
        final int Z_STRIDE = height;
        final int Y_STRIDE = 1;

        ArrayList<int[]> stackPool = new ArrayList<>();
        int[] stack = new int[WIDTH * DEPTH * height];
        int stackSize = 0;

        int startIndex = ((startX * 16 + startZ) * height + startY) - bottomY;

        stack[stackSize++] = startIndex;

        long filled = 0L;

        while (stackSize > 0) {
            int index = stack[--stackSize];

            if (stackSize == 0 && !stackPool.isEmpty()) {
                stack = stackPool.remove(stackPool.size() - 1);
                stackSize = stack.length;
            }

            int relativeY = index % height;
            int y = relativeY + bottomY;

            int xz = index / height;
            int z = xz & 15;
            int x = xz >> 4;

            int leftX = x;
            int scanIndex = index;

            while (leftX > 0 && chunkGenerator.getBlockId(chunk, leftX - 1, y, z, blocks, scanIndex - X_STRIDE) == targetBlock) {
                scanIndex -= X_STRIDE;
                --leftX;
            }

            int rightX = leftX;
            int cursor = scanIndex;

            while (rightX < WIDTH && chunkGenerator.getBlockId(chunk, rightX, y, z, blocks, cursor) == targetBlock) {
                cursor += X_STRIDE;
                ++rightX;
            }

            if (fillBlock == 255 && (leftX == 0 || rightX == WIDTH || y == bottomY || y == topY - 1 || z == 0 || z == DEPTH - 1)) {
                return -1L;
            }

            boolean checkNegZ = false;
            boolean checkPosZ = false;
            boolean checkNegY = false;

            filled += rightX - leftX;

            cursor = scanIndex;

            for (int xi = leftX; xi < rightX; xi++) {
                chunkGenerator.setBlock(chunk, xi, y, z, blocks, cursor, fillBlock);

                boolean match;

                if (z > 0) {
                    int i = cursor - Z_STRIDE;

                    match = chunkGenerator.getBlockId(chunk, xi, y, z - 1, blocks, i) == targetBlock;

                    if (match && !checkNegZ) {
                        if (stackSize == stack.length) {
                            stackPool.add(stack);
                            stack = new int[WIDTH * DEPTH * height];
                            stackSize = 0;
                        }

                        stack[stackSize++] = i;
                    }

                    checkNegZ = match;
                }

                if (z < DEPTH - 1) {
                    int i = cursor + Z_STRIDE;

                    match = chunkGenerator.getBlockId(chunk, xi, y, z + 1, blocks, i) == targetBlock;

                    if (match && !checkPosZ) {
                        if (stackSize == stack.length) {
                            stackPool.add(stack);
                            stack = new int[WIDTH * DEPTH * height];
                            stackSize = 0;
                        }

                        stack[stackSize++] = i;
                    }

                    checkPosZ = match;
                }

                if (y > bottomY) {
                    int i = cursor - Y_STRIDE;
                    int belowY = y - 1;

                    int below = chunkGenerator.getBlockId(chunk, xi, belowY, z, blocks, i);

                    if ((fillBlock == Block.FLOWING_LAVA.id || fillBlock == Block.LAVA.id) && (below == Block.FLOWING_WATER.id || below == Block.WATER.id)) {
                        chunkGenerator.setBlock(chunk, xi, belowY, z, blocks, i, Block.STONE.id);
                    }

                    match = below == targetBlock;

                    if (match && !checkNegY) {
                        if (stackSize == stack.length) {
                            stackPool.add(stack);
                            stack = new int[WIDTH * DEPTH * height];
                            stackSize = 0;
                        }

                        stack[stackSize++] = i;
                    }

                    checkNegY = match;
                }

                cursor += X_STRIDE;
            }
        }

        return filled;
    }
}