package com.itselix99.betterworldoptions.world.worldtypes.flat;

import com.itselix99.betterworldoptions.api.chunk.BWOChunkGenerator;
import com.itselix99.betterworldoptions.api.options.OptionType;
import com.itselix99.betterworldoptions.config.Config;
import com.itselix99.betterworldoptions.util.noise.BWOOctavePerlinNoiseSampler;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.modificationstation.stationapi.api.util.math.MathHelper;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;

public class FlatChunkGenerator extends BWOChunkGenerator {
    private final boolean superflat;

    public FlatChunkGenerator(World world, long seed) {
        super(world, seed);
        this.minLimitPerlinNoise = new BWOOctavePerlinNoiseSampler(this.random, 16, true);
        this.maxLimitPerlinNoise = new BWOOctavePerlinNoiseSampler(this.random, 16, true);
        this.perlinNoise1 = new BWOOctavePerlinNoiseSampler(this.random, 8, true);
        this.perlinNoise2 = new BWOOctavePerlinNoiseSampler(this.random, 4, true);
        this.perlinNoise3 = new BWOOctavePerlinNoiseSampler(this.random, 4, true);
        this.scaleNoise = new BWOOctavePerlinNoiseSampler(this.random, 10, true);
        this.depthNoise = new BWOOctavePerlinNoiseSampler(this.random, 16, true);
        this.forestNoise = new BWOOctavePerlinNoiseSampler(this.random, 8, true);
        this.superflat = this.bwoProperties.bwo_getOptionValue("Superflat", OptionType.WORLD_TYPE_OPTION, false);
    }

    public void buildTerrain(FlattenedChunk chunk, int chunkX, int chunkZ, byte[] blocks, double[] temperatures) {
        int[] farlandsChunks = this.getFarlandsChunksOrDefault(chunkX, chunkZ, 784426);
        chunkX = farlandsChunks[0];
        chunkZ = farlandsChunks[1];

        int dz = MathHelper.ceilLog2(this.world.getHeight());
        int var5 = 1 << (dz - 3);
        int var6 = 4;
        int var7 = this.getSeaLevel(this.worldType.getSeaLevel());
        int var8 = var6 + 1;
        int var9 = var5 + 1;
        int var10 = var6 + 1;
        this.heightMap = this.generateHeightMap(this.heightMap, chunkX * var6, 0, chunkZ * var6, var8, var9, var10);
        this.stapiFixNoiseValues(var5);

        int maxSurfaceHeight = this.world.getBottomY();
        this.setSurfaceHeight(chunkX, chunkZ, maxSurfaceHeight);

        for (int var11 = 0; var11 < var6; ++var11) {
            for (int var12 = 0; var12 < var6; ++var12) {
                for (int var13 = 0; var13 < var5; ++var13) {
                    double var14 = 0.125D;
                    int var54 = (var11 * var10 + var12 + 1) * (var9);
                    int var55 = ((var11 + 1) * var10 + var12) * (var9);
                    int var56 = ((var11 + 1) * var10 + var12 + 1) * (var9);
                    double var16 = this.heightMap[(var11 * var10 + var12) * (var9) + var13];
                    double var18 = this.heightMap[var54 + var13];
                    double var20 = this.heightMap[var55 + var13];
                    double var22 = this.heightMap[var56 + var13];
                    double var24 = (this.heightMap[(var11 * var10 + var12) * (var9) + var13 + 1] - var16) * var14;
                    double var26 = (this.heightMap[var54 + var13 + 1] - var18) * var14;
                    double var28 = (this.heightMap[var55 + var13 + 1] - var20) * var14;
                    double var30 = (this.heightMap[var56 + var13 + 1] - var22) * var14;

                    for (int var32 = 0; var32 < 8; ++var32) {
                        double var33 = 0.25D;
                        double var35 = var16;
                        double var37 = var18;
                        double var39 = (var20 - var16) * var33;
                        double var41 = (var22 - var18) * var33;

                        for (int var43 = 0; var43 < 4; ++var43) {
                            int var44 = var43 + var11 * 4 << this.shiftX | var12 * 4 << this.shiftZ | var13 * 8 + var32;
                            int var45 = 1 << dz;
                            double var46 = 0.25D;
                            double var48 = var35;
                            double var50 = (var37 - var35) * var46;

                            for (int var52 = 0; var52 < 4; ++var52) {
                                float falloff = this.getFiniteWorldFalloff(chunkX, chunkZ, var43, var52, var11, var12);
                                double temperature = temperatures[(var11 * 4 + var43) * 16 + var12 * 4 + var52];

                                int var53 = 0;
                                if (var13 * 8 + var32 <= var7) {
                                    if (var13 * 8 + var32 < var7) {
                                        var53 = this.getWaterBlock(temperature, var13 * 8 + var32, false);
                                    }

                                    if (var48 > falloff) {
                                        var53 = Block.STONE.id;

                                        int surfaceHeight = var13 * 8 + var32 + this.world.getBottomY() + 1;

                                        if (surfaceHeight > maxSurfaceHeight) {
                                            this.setSurfaceHeight(chunkX, chunkZ, surfaceHeight);
                                        }
                                    }
                                }

                                this.setBlock(chunk, var11 * 4 + var43, var13 * 8 + var32, var12 * 4 + var52, blocks, var44, var53);
                                var44 += var45;
                                var48 += var50;
                            }

                            var35 += var39;
                            var37 += var41;
                        }

                        var16 += var24;
                        var18 += var26;
                        var20 += var28;
                        var22 += var30;
                    }
                }
            }
        }
    }

    public void buildSurfaces(FlattenedChunk chunk, int chunkX, int chunkZ, byte[] blocks, Biome[] biomes) {
        int seaLevel = this.worldType.getSeaLevel();
        double noiseScale = 0.03125D;

        this.initBuffers(chunkX, chunkZ, noiseScale);
        double[] temperatures = this.getTemperatures(chunkX, chunkZ);

        for(int x = 0; x < 16; ++x) {
            for(int z = 0; z < 16; ++z) {
                double temperature = temperatures[z + x * 16];
                Biome biome = this.getBiome(biomes, x, z);
                int[] beachesAndErosion = this.generateBeachesAndErosion(chunkX, chunkZ, x, z, noiseScale);
                boolean sandBeach = beachesAndErosion[0] == 1;
                boolean gravelBeach = beachesAndErosion[1] == 1;
                int erosion = beachesAndErosion[2];
                int remainingSoilDepth = -1;
                int[] topAndSoilBlock = this.getTopAndSoilBlock(biome);
                int topBlock = topAndSoilBlock[0];
                int soilBlock = topAndSoilBlock[1];

                for(int y = this.world.getTopY() - 1; y >= this.world.getBottomY(); --y) {
                    int index = this.getBlocksIndex(x, z, y);
                    if (this.generateBedrock(y)) {
                        this.setBlock(chunk, x, y, z, blocks, index, Block.BEDROCK.id);
                    } else {
                        if (this.getBlockId(chunk, x, y, z, blocks, index) == 0) {
                            remainingSoilDepth = -1;
                        } else if (this.getBlockId(chunk, x, y, z, blocks, index) == Block.STONE.id) {
                            if (remainingSoilDepth == -1) {
                                if (erosion <= 0) {
                                    topBlock = 0;
                                    soilBlock = Block.STONE.id;
                                } else if (y >= seaLevel - 4 && y <= seaLevel - 1) {
                                    topBlock = topAndSoilBlock[0];
                                    soilBlock = topAndSoilBlock[1];

                                    if (gravelBeach) {
                                        topBlock = 0;
                                    }

                                    if (gravelBeach) {
                                        soilBlock = Block.GRAVEL.id;
                                    }

                                    if (sandBeach) {
                                        topBlock = this.theme.getBeachTopBlock();
                                    }

                                    if (sandBeach) {
                                        soilBlock = this.theme.getBeachSoilBlock();
                                    }
                                }

                                if (y < seaLevel && topBlock == 0) {
                                    topBlock = this.getWaterBlock(temperature, y, true);
                                }

                                remainingSoilDepth = erosion;
                                if (y >= seaLevel - 1) {
                                    this.setBlock(chunk, x, y, z, blocks, index, topBlock);
                                } else {
                                    this.setBlock(chunk, x, y, z, blocks, index, soilBlock);
                                }
                            } else if (remainingSoilDepth > 0) {
                                --remainingSoilDepth;
                                this.setBlock(chunk, x, y, z, blocks, index, soilBlock);
                                int[] sandstone = this.generateSandstone(remainingSoilDepth, soilBlock);
                                remainingSoilDepth = sandstone[0];
                                soilBlock = sandstone[1];
                            }
                        }
                    }
                }
            }
        }
    }

    protected void initBuffers(int chunkX, int chunkZ, double noiseScale) {
        if (this.superflat && !Config.BWOConfig.world.beachFix) {
            this.depthBuffer = this.perlinNoise3.generateNoise(this.depthBuffer, chunkX * 16, chunkZ * 16, 0.0D, 16, 16, 1, noiseScale * 2.0D, noiseScale * 2.0D, noiseScale * 2.0D);
        }
    }

    protected int[] generateBeachesAndErosion(int chunkX, int chunkZ, int x, int z, double noiseScale) {
        if (this.superflat) {
            return super.generateBeachesAndErosion(chunkX, chunkZ, x, z, noiseScale);
        } else {
            return new int[]{0, 0, 1};
        }
    }

    protected void generateCaves(FlattenedChunk chunk, int chunkX, int chunkZ, byte[] blocks) {
        if (this.superflat) {
            this.cave.place(this, this.world, chunk, chunkX, chunkZ, blocks);
        }

        if (Config.BWOConfig.world.ravineGeneration) {
            if (this.superflat) {
                this.ravine.place(this, this.world, chunk, chunkX, chunkZ, blocks);
            }
        }
    }

    public boolean useSurfaceHeightForStructures() {
        return this.superflat;
    }

    protected double[] generateHeightMap(double[] heightMap, int x, int y, int z, int sizeX, int sizeY, int sizeZ) {
        if (heightMap == null) {
            heightMap = new double[sizeX * sizeY * sizeZ];
        }

        if (this.superflat) {
            double var8 = 684.412D;
            double var10 = 684.412D;
            double[] var12 = this.world.method_1781().temperatureMap;
            double[] var13 = this.world.method_1781().downfallMap;
            this.scaleNoiseBuffer = this.scaleNoise.generateNoise(this.scaleNoiseBuffer, x, z, sizeX, sizeZ, 1.121D, 1.121D, 0.5D);
            this.depthNoiseBuffer = this.depthNoise.generateNoise(this.depthNoiseBuffer, x, z, sizeX, sizeZ, 200.0D, 200.0D, 0.5D);
            this.perlinNoiseBuffer = this.perlinNoise1.generateNoise(this.perlinNoiseBuffer, x, y, z, sizeX, sizeY, sizeZ, var8 / 80.0D, var10 / 160.0D, var8 / 80.0D);
            this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.generateNoise(this.minLimitPerlinNoiseBuffer, x, y, z, sizeX, sizeY, sizeZ, var8, var10, var8);
            this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.generateNoise(this.maxLimitPerlinNoiseBuffer, x, y, z, sizeX, sizeY, sizeZ, var8, var10, var8);
            int var14 = 0;
            int var15 = 0;
            int var16 = 16 / sizeX;

            for (int var17 = 0; var17 < sizeX; ++var17) {
                int var18 = var17 * var16 + var16 / 2;

                for (int var19 = 0; var19 < sizeZ; ++var19) {
                    int var20 = var19 * var16 + var16 / 2;
                    double var21 = var12[var18 * 16 + var20];
                    double var23 = var13[var18 * 16 + var20] * var21;
                    double var25 = 1.0D - var23;
                    var25 *= var25;
                    var25 *= var25;
                    var25 = 1.0D - var25;
                    double var27 = (this.scaleNoiseBuffer[var15] + 256.0D) / 512.0D;
                    var27 *= var25;
                    if (var27 > 1.0D) {
                        var27 = 1.0D;
                    }

                    double var29 = this.depthNoiseBuffer[var15] / 8000.0D;
                    if (var29 < 0.0D) {
                        var29 = -var29 * 0.3D;
                    }

                    var29 = var29 * 3.0D - 2.0D;
                    if (var29 < 0.0D) {
                        var29 /= 2.0D;
                        if (var29 < -1.0D) {
                            var29 = -1.0D;
                        }

                        var29 /= 1.4D;
                        var29 /= 2.0D;
                        var27 = 0.0D;
                    } else {
                        if (var29 > 1.0D) {
                            var29 = 1.0D;
                        }

                        var29 /= 8.0D;
                    }

                    if (var27 < 0.0D) {
                        var27 = 0.0D;
                    }

                    var27 += 0.5D;
                    var29 = var29 * 17.0D / 16.0D;
                    double var31 = 17.0D / 2.0D + var29 * 4.0D;
                    ++var15;

                    for (int var33 = 0; var33 < sizeY; ++var33) {
                        double var34;
                        double var36 = ((double) var33 - var31) * 12.0D / var27;
                        if (var36 < 0.0D) {
                            var36 *= 4.0D;
                        }

                        double var38 = this.minLimitPerlinNoiseBuffer[var14] / 512.0D;
                        double var40 = this.maxLimitPerlinNoiseBuffer[var14] / 512.0D;
                        double var42 = (this.perlinNoiseBuffer[var14] / 10.0D + 1.0D) / 2.0D;
                        if (var42 < 0.0D) {
                            var34 = var38;
                        } else if (var42 > 1.0D) {
                            var34 = var40;
                        } else {
                            var34 = var38 + (var40 - var38) * var42;
                        }

                        var34 -= var36;
                        if (var33 > sizeY - 4) {
                            double var44 = (float) (var33 - (sizeY - 4)) / 3.0D;
                            var34 = var34 * (1.0D - var44) + -10.0D * var44;
                        }

                        heightMap[var14] = var34;
                        ++var14;
                    }
                }
            }
        } else {
            int index = 0;

            for (int posX = 0; posX < sizeX; ++posX) {
                for (int posZ = 0; posZ < sizeZ; ++posZ) {
                    for (int posY = 0; posY < sizeY; ++posY) {
                        heightMap[index] = 8.125D - posY;
                        ++index;
                    }
                }
            }
        }

        return heightMap;
    }

    protected Chunk getLimitChunkFiniteWorld(int chunkX, int chunkZ, byte[] blocks, String mode, Chunk defaultChunk) {
        if (this.superflat || this.finiteWorldType.equals("MCPE")) {
            return super.getLimitChunkFiniteWorld(chunkX, chunkZ, blocks, mode, defaultChunk);
        }

        return defaultChunk;
    }

    protected float getFiniteWorldFalloff(int chunkX, int chunkZ, int cellLocalX, int cellLocalZ, int cellX, int cellZ) {
        if (this.superflat) {
            return super.getFiniteWorldFalloff(chunkX, chunkZ, cellLocalX, cellLocalZ, cellX, cellZ);
        }

        return 0.0F;
    }
}
