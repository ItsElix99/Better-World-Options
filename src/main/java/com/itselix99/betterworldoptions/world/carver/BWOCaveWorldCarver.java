package com.itselix99.betterworldoptions.world.carver;

import java.util.Random;

import com.itselix99.betterworldoptions.api.chunk.BWOChunkGenerator;
import com.itselix99.betterworldoptions.config.Config;
import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.gen.Generator;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;

public class BWOCaveWorldCarver extends Generator {
    protected BWOChunkGenerator chunkGenerator;
    protected World world;
    protected FlattenedChunk chunk;
    public boolean fixCaves;

    public BWOCaveWorldCarver(BWOChunkGenerator chunkGenerator, World world) {
        this.chunkGenerator = chunkGenerator;
        this.world = world;
        this.fixCaves = Config.BWOConfig.world.caveFix;
    }

    protected void place(long seed, int chunkX, int chunkZ, byte[] blocks, double x, double y, double z) {
        this.placeTunnels(seed, chunkX, chunkZ, blocks, x, y, z, 1.0F + this.random.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, 0.5D);
    }

    protected void placeTunnels(long seed, int chunkX, int chunkZ, byte[] blocks, double x, double y, double z, float baseWidth, float yaw, float pitch, int tunnel, int tunnelCount, double widthHeightRatio) {
        double var17 = chunkX * 16 + 8;
        double var19 = chunkZ * 16 + 8;
        float var21 = 0.0F;
        float var22 = 0.0F;
        Random var23 = new Random(this.fixCaves ? seed : this.random.nextLong());
        if (tunnelCount <= 0) {
            int var24 = this.range * 16 - 16;
            tunnelCount = var24 - var23.nextInt(var24 / 4);
        }

        boolean var55 = false;
        if (tunnel == -1) {
            tunnel = tunnelCount / 2;
            var55 = true;
        }

        int var25 = var23.nextInt(tunnelCount / 2) + tunnelCount / 4;

        for(boolean var26 = var23.nextInt(6) == 0; tunnel < tunnelCount; ++tunnel) {
            double var27 = 1.5D + (double)(MathHelper.sin((float)tunnel * (float)Math.PI / (float)tunnelCount) * baseWidth * 1.0F);
            double var29 = var27 * widthHeightRatio;
            float var31 = MathHelper.cos(pitch);
            float var32 = MathHelper.sin(pitch);
            x += MathHelper.cos(yaw) * var31;
            y += var32;
            z += MathHelper.sin(yaw) * var31;
            if (var26) {
                pitch *= 0.92F;
            } else {
                pitch *= 0.7F;
            }

            pitch += var22 * 0.1F;
            yaw += var21 * 0.1F;
            var22 *= 0.9F;
            var21 *= 0.75F;
            var22 += (var23.nextFloat() - var23.nextFloat()) * var23.nextFloat() * 2.0F;
            var21 += (var23.nextFloat() - var23.nextFloat()) * var23.nextFloat() * 4.0F;
            if (!var55 && tunnel == var25 && baseWidth > 1.0F && (!this.fixCaves || tunnelCount > 0)) {
                this.placeTunnels(this.fixCaves ? var23.nextLong() : 0, chunkX, chunkZ, blocks, x, y, z, var23.nextFloat() * 0.5F + 0.5F, yaw - ((float)Math.PI / 2F), pitch / 3.0F, tunnel, tunnelCount, 1.0D);
                this.placeTunnels(this.fixCaves ? var23.nextLong() : 0, chunkX, chunkZ, blocks, x, y, z, var23.nextFloat() * 0.5F + 0.5F, yaw + ((float)Math.PI / 2F), pitch / 3.0F, tunnel, tunnelCount, 1.0D);
                return;
            }

            if (var55 || var23.nextInt(4) != 0) {
                double var33 = x - var17;
                double var35 = z - var19;
                double var37 = tunnelCount - tunnel;
                double var39 = baseWidth + 2.0F + 16.0F;
                if (var33 * var33 + var35 * var35 - var37 * var37 > var39 * var39) {
                    return;
                }

                if (!(x < var17 - 16.0D - var27 * 2.0D) && !(z < var19 - 16.0D - var27 * 2.0D) && !(x > var17 + 16.0D + var27 * 2.0D) && !(z > var19 + 16.0D + var27 * 2.0D)) {
                    int var56 = MathHelper.floor(x - var27) - chunkX * 16 - 1;
                    int var34 = MathHelper.floor(x + var27) - chunkX * 16 + 1;
                    int var57 = MathHelper.floor(y - var29) - 1;
                    int var36 = MathHelper.floor(y + var29) + 1;
                    int var58 = MathHelper.floor(z - var27) - chunkZ * 16 - 1;
                    int var38 = MathHelper.floor(z + var27) - chunkZ * 16 + 1;
                    if (var56 < 0) {
                        var56 = 0;
                    }

                    if (var34 > 16) {
                        var34 = 16;
                    }

                    if (var57 < this.world.getBottomY() + 1) {
                        var57 = this.world.getBottomY() + 1;
                    }

                    if (var36 > this.world.getTopY() - 8) {
                        var36 = this.world.getTopY() - 8;
                    }

                    if (var58 < 0) {
                        var58 = 0;
                    }

                    if (var38 > 16) {
                        var38 = 16;
                    }

                    boolean var59 = false;

                    for(int var40 = var56; !var59 && var40 < var34; ++var40) {
                        for(int var41 = var58; !var59 && var41 < var38; ++var41) {
                            for(int var42 = var36 + 1; !var59 && var42 >= var57 - 1; --var42) {
                                int var43 = ((var40 * 16 + var41) * net.modificationstation.stationapi.api.util.math.MathHelper.smallestEncompassingPowerOfTwo(this.world.getHeight()) + var42) - this.world.getBottomY();
                                if (var42 >= this.world.getBottomY() && var42 < this.world.getTopY()) {
                                    int blockId = this.chunkGenerator.getBlockId(this.chunk, var40, var42, var41, blocks, var43);
                                    if (blockId == Block.FLOWING_WATER.id || blockId == Block.WATER.id) {
                                        var59 = true;
                                    }

                                    if (var42 != var57 - 1 && var40 != var56 && var40 != var34 - 1 && var41 != var58 && var41 != var38 - 1) {
                                        var42 = var57;
                                    }
                                }
                            }
                        }
                    }

                    if (!var59) {
                        for(int var60 = var56; var60 < var34; ++var60) {
                            double var61 = ((double)(var60 + chunkX * 16) + (double)0.5F - x) / var27;

                            for(int var62 = var58; var62 < var38; ++var62) {
                                double var44 = ((double)(var62 + chunkZ * 16) + (double)0.5F - z) / var27;
                                int var46 = ((var60 * 16 + var62) * net.modificationstation.stationapi.api.util.math.MathHelper.smallestEncompassingPowerOfTwo(this.world.getHeight()) + var36) - this.world.getBottomY();
                                boolean var47 = false;
                                if (var61 * var61 + var44 * var44 < (double)1.0F) {
                                    for(int var48 = var36 - 1; var48 >= var57; --var48) {
                                        double var49 = ((double)var48 + (double)0.5F - y) / var29;
                                        if (var49 > -0.7 && var61 * var61 + var49 * var49 + var44 * var44 < (double)1.0F) {
                                            int var51 = this.chunkGenerator.getBlockId(this.chunk, var60, var48, var62, blocks, var46);
                                            if (var51 == Block.GRASS_BLOCK.id) {
                                                var47 = true;
                                            }

                                            if (var51 == Block.STONE.id || var51 == Block.DIRT.id || var51 == Block.GRASS_BLOCK.id) {
                                                if (var48 < this.world.getBottomY() + 10) {
                                                    this.chunkGenerator.setBlock(this.chunk, var60, var48, var62, blocks, var46, Block.FLOWING_LAVA.id);
                                                } else {
                                                    this.chunkGenerator.setBlock(this.chunk, var60, var48, var62, blocks, var46, 0);
                                                    if (var47 && this.chunkGenerator.getBlockId(this.chunk, var60, var48 - 1, var62, blocks, var46 - 1) == Block.DIRT.id) {
                                                        this.chunkGenerator.setBlock(this.chunk, var60, var48 - 1, var62, blocks, var46 - 1, Block.GRASS_BLOCK.id);
                                                    }
                                                }
                                            }
                                        }

                                        --var46;
                                    }
                                }
                            }
                        }

                        if (var55) {
                            break;
                        }
                    }
                }
            }
        }

    }

    protected void place(World world, int startChunkX, int startChunkZ, int chunkX, int chunkZ, byte[] blocks) {
        int var7 = this.random.nextInt(this.random.nextInt(this.random.nextInt(40) + 1) + 1);
        if (this.random.nextInt(15) != 0) {
            var7 = 0;
        }

        for(int var8 = 0; var8 < var7; ++var8) {
            double var9 = startChunkX * 16 + this.random.nextInt(16);
            double var11 = this.random.nextInt(this.random.nextInt((this.world.getTopY() - 8) - this.world.getBottomY()) + 8) + this.world.getBottomY();
            double var13 = startChunkZ * 16 + this.random.nextInt(16);
            int var15 = 1;
            if (this.random.nextInt(4) == 0) {
                this.place(this.fixCaves ? this.random.nextLong() : 0, chunkX, chunkZ, blocks, var9, var11, var13);
                var15 += this.random.nextInt(4);
            }

            for(int var16 = 0; var16 < var15; ++var16) {
                float var17 = this.random.nextFloat() * (float)Math.PI * 2.0F;
                float var18 = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float var19 = this.random.nextFloat() * 2.0F + this.random.nextFloat();
                if(this.fixCaves && this.random.nextInt(10) == 0) {
                    var19 *= this.random.nextFloat() * this.random.nextFloat() * 3.0F + 1.0F;
                }

                this.placeTunnels(this.fixCaves ? this.random.nextLong() : 0, chunkX, chunkZ, blocks, var9, var11, var13, var19, var17, var18, 0, 0, 1.0D);
            }
        }

    }

    public void place(ChunkSource source, World world, FlattenedChunk chunk, int chunkX, int chunkZ, byte[] blocks) {
        this.chunk = chunk;
        this.place(source, world, chunkX, chunkZ, blocks);
    }
}