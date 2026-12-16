package com.itselix99.betterworldoptions.api.chunk;

import com.itselix99.betterworldoptions.BetterWorldOptions;
import com.itselix99.betterworldoptions.api.BiomeProperties;
import com.itselix99.betterworldoptions.api.options.OptionType;
import com.itselix99.betterworldoptions.api.structure.Structure;
import com.itselix99.betterworldoptions.api.theme.Theme;
import com.itselix99.betterworldoptions.api.worldtype.WorldType;
import com.itselix99.betterworldoptions.config.Config;
import com.itselix99.betterworldoptions.interfaces.BWOProperties;
import com.itselix99.betterworldoptions.interfaces.BWOWorld;
import com.itselix99.betterworldoptions.util.noise.BWOOctavePerlinNoiseSampler;
import com.itselix99.betterworldoptions.world.carver.BWOCaveWorldCarver;
import com.itselix99.betterworldoptions.world.carver.RavineWorldCarver;
import com.itselix99.betterworldoptions.world.chunk.BWOLimitChunk;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;
import net.modificationstation.stationapi.api.block.States;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.math.MathHelper;
import net.modificationstation.stationapi.impl.util.math.ChunkPos;
import net.modificationstation.stationapi.impl.world.chunk.ChunkSection;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;

import java.util.*;

public class BWOChunkGenerator extends OverworldChunkGenerator {
    protected Random random;
    protected BWOOctavePerlinNoiseSampler minLimitPerlinNoise;
    protected BWOOctavePerlinNoiseSampler maxLimitPerlinNoise;
    protected BWOOctavePerlinNoiseSampler perlinNoise1;
    protected BWOOctavePerlinNoiseSampler perlinNoise2;
    protected BWOOctavePerlinNoiseSampler perlinNoise3;
    protected BWOOctavePerlinNoiseSampler scaleNoise;
    protected BWOOctavePerlinNoiseSampler depthNoise;
    protected BWOOctavePerlinNoiseSampler forestNoise;
    protected final World world;
    protected double[] heightMap;
    protected double[] densityCache;
    protected double[] sandBuffer = new double[256];
    protected double[] gravelBuffer = new double[256];
    protected double[] depthBuffer = new double[256];
    protected Biome[] biomes;
    protected double[] perlinNoiseBuffer;
    protected double[] minLimitPerlinNoiseBuffer;
    protected double[] maxLimitPerlinNoiseBuffer;
    protected double[] scaleNoiseBuffer;
    protected double[] depthNoiseBuffer;
    protected double[] temperatures;
    protected int shiftX;
    protected int shiftZ;

    protected final Map<Long, Integer> surfaceHeightCache = new HashMap<>();
    protected final Set<Long> validChunksStructures = new HashSet<>();

    protected BWOCaveWorldCarver cave;
    protected final RavineWorldCarver ravine;

    protected final BWOProperties bwoProperties;
    protected final WorldType worldType;
    protected final boolean oldFeatures;
    protected final Theme theme;
    protected final BiomeProperties biomeProperties;
    protected final boolean finiteWorld;
    protected String finiteWorldType;
    protected final int width;
    protected final int length;
    protected final boolean farlands;
    protected final String farlandsShape;
    protected final int farlandsDistance;

    private static int[] sizeLimits;

    public BWOChunkGenerator(World world, long seed) {
        super(world, seed);
        this.world = world;
        this.random = new Random(seed);
        int dz = MathHelper.ceilLog2(world.getHeight());
        this.shiftZ = dz;
        this.shiftX = dz + 4;

        this.bwoProperties = (BWOProperties) world.getProperties();
        this.worldType = ((BWOWorld) world).bwo_getWorldType();
        this.oldFeatures = this.bwoProperties.bwo_isOldFeatures();
        this.theme = Theme.getThemeById(Identifier.of(this.bwoProperties.bwo_getTheme()));
        this.biomeProperties = ((BWOWorld) world).bwo_getBiomeProperties();
        this.finiteWorld = this.bwoProperties.bwo_getOptionValue("FiniteWorld", OptionType.GENERAL_OPTION, false);
        this.finiteWorldType = this.bwoProperties.bwo_getOptionValue("FiniteWorldType", OptionType.GENERAL_OPTION, "");
        this.width = this.bwoProperties.bwo_getOptionValue("Width", OptionType.GENERAL_OPTION, 0);
        this.length = this.bwoProperties.bwo_getOptionValue("Length", OptionType.GENERAL_OPTION, 0);
        this.farlands = this.bwoProperties.bwo_getOptionValue("Farlands", OptionType.GENERAL_OPTION, false);
        this.farlandsShape = this.bwoProperties.bwo_getOptionValue("FarlandsShape", OptionType.GENERAL_OPTION, "");
        this.farlandsDistance = this.bwoProperties.bwo_getOptionValue("FarlandsDistance", OptionType.GENERAL_OPTION, 0) / 2;

        if (this.finiteWorldType.equals("MCPE")) {
            setSizeLimits(0, this.width, 0, this.length);
        } else {
            setSizeLimits(-this.width / 2, this.width / 2, -this.length / 2, this.length / 2);
        }

        this.cave = new BWOCaveWorldCarver(this, world);
        this.ravine = new RavineWorldCarver(this, world);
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
                                } else if (y >= seaLevel - 4 && y <= seaLevel + 1) {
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

    protected void stapiFixNoiseValues(int vertical) {
        if (!BetterWorldOptions.useBlockStates) {
            int height = vertical + 1;
            int length = height * 25;
            int bottom = this.world.getBottomY() >> 3;

            if (this.densityCache == null || this.densityCache.length != length) {
                this.densityCache = new double[this.heightMap.length];
            }

            System.arraycopy(this.heightMap, 0, this.densityCache, 0, this.heightMap.length);

            for (int i = 0; i < length; i++) {
                int y = (i % height) + bottom;
                y = MathHelper.clamp(y, 0, vertical);
                int zx = i / height;
                int index = zx * height + y;
                this.heightMap[i] = this.densityCache[index];
            }
        }
    }

    protected void initBuffers(int chunkX, int chunkZ, double noiseScale) {
        if (!Config.BWOConfig.world.beachFix) {
            this.sandBuffer = this.perlinNoise2.generateNoise(this.sandBuffer, chunkX * 16, chunkZ * 16, 0.0D, 16, 16, 1, noiseScale, noiseScale, 1.0D);
            this.gravelBuffer = this.perlinNoise2.generateNoise(this.gravelBuffer, chunkX * 16, 109.0134D, chunkZ * 16, 16, 1, 16, noiseScale, 1.0D, noiseScale);
            this.depthBuffer = this.perlinNoise3.generateNoise(this.depthBuffer, chunkX * 16, chunkZ * 16, 0.0D, 16, 16, 1, noiseScale * 2.0D, noiseScale * 2.0D, noiseScale * 2.0D);
        }
    }

    protected Biome getBiome(Biome[] biomes, int x, int z) {
        return biomes[Config.BWOConfig.world.beachFix ? z + x * 16 : x + z * 16];
    }

    protected int[] getTopAndSoilBlock(Biome biome) {
        int topBlock = this.theme.getTopBlock() != -1 ? (biome.topBlockId == Block.GRASS_BLOCK.id ? this.theme.getTopBlock() : biome.topBlockId) : biome.topBlockId;
        int soilBlock = this.theme.getSoilBlock() != -1 ? (biome.soilBlockId == Block.DIRT.id ? this.theme.getSoilBlock() : biome.soilBlockId) : biome.soilBlockId;

        return new int[]{topBlock, soilBlock};
    }

    protected int[] generateBeachesAndErosion(int chunkX, int chunkZ, int x, int z, double noiseScale) {
        int sandBeach;
        int gravelBeach;
        int erosion;

        if (!Config.BWOConfig.world.beachFix) {
            sandBeach = this.sandBuffer[x + z * 16] + this.random.nextDouble() * 0.2D > 0.0D ? 1 : 0;
            gravelBeach = this.gravelBuffer[x + z * 16] + this.random.nextDouble() * 0.2D > 3.0D ? 1 : 0;
            erosion = (int)(this.depthBuffer[x + z * 16] / 3.0D + 3.0D + this.random.nextDouble() * 0.25D);
        } else {
            double worldX = (chunkX << 4) + x;
            double worldZ = (chunkZ << 4) + z;
            sandBeach = this.perlinNoise2.sample(worldX * noiseScale, worldZ * noiseScale, 0.0D) + this.random.nextDouble() * 0.2D > 0.0D ? 1 : 0;
            gravelBeach = this.perlinNoise2.sample(worldX * noiseScale, 109.0134D, worldZ * noiseScale) + this.random.nextDouble() * 0.2D > 3.0D ? 1 : 0;
            erosion = (int)(this.perlinNoise3.sample(worldX * noiseScale * 2.0D, worldZ * noiseScale * 2.0D) / 3.0D + 3.0D + this.random.nextDouble() * 0.25D);
        }

        return new int[]{sandBeach, gravelBeach, erosion};
    }

    protected int getBlocksIndex(int x, int z, int y) {
        return ((Config.BWOConfig.world.beachFix ? x * 16 + z : z * 16 + x) * MathHelper.smallestEncompassingPowerOfTwo(this.world.getHeight()) + y) - this.world.getBottomY();
    }

    protected boolean generateBedrock(int y) {
        return y <= this.world.getBottomY() + this.random.nextInt(5);
    }

    protected int getWaterBlock(double temperature, int y, boolean buildSurfaces) {
        double temp = this.theme.isCold() ? 1.1D : 0.5D;
        if (buildSurfaces) {
            if (Config.BWOConfig.world.beachFix && temperature < temp && y == this.getSeaLevel(this.worldType.getSeaLevel() - 1)) {
                return this.theme.getSurfaceLiquidBlock();
            } else {
                return this.theme.getLiquidBlock();
            }
        } else {
            if (temperature < temp && y == this.getSeaLevel(this.worldType.getSeaLevel() - 1)) {
                return this.theme.getSurfaceLiquidBlock();
            } else {
                return this.theme.getLiquidBlock();
            }
        }
    }

    protected int[] generateSandstone(int remainingSoilDepth, int soilBlock) {
        if (remainingSoilDepth == 0 && soilBlock == Block.SAND.id) {
            remainingSoilDepth = this.random.nextInt(4);
            soilBlock = Block.SANDSTONE.id;

            return new int[]{remainingSoilDepth, soilBlock};
        }

        return new int[]{remainingSoilDepth, soilBlock};
    }

    public Chunk getChunk(int chunkX, int chunkZ) {
        this.setChunkSeed(chunkX, chunkZ);
        byte[] blocks = new byte[1 << (MathHelper.ceilLog2(this.world.getHeight()) + 8)];
        FlattenedChunk chunk = new FlattenedChunk(this.world, chunkX, chunkZ);
        this.biomes = this.getBiomes(chunkX, chunkZ);
        double[] temperatures = this.getTemperatures(chunkX, chunkZ);
        this.buildTerrain(chunk, chunkX, chunkZ, blocks, temperatures);
        this.buildSurfaces(chunk, chunkX, chunkZ, blocks, this.biomes);
        this.generateCaves(chunk, chunkX, chunkZ, blocks);
        this.buildStructures(this, this.world, chunkX, chunkZ, blocks);

        if (!BetterWorldOptions.useBlockStates) {
            chunk.fromLegacy(blocks);
        }

        chunk.populateHeightMap();

        return this.getLimitChunkFiniteWorld(chunkX, chunkZ, blocks, this.finiteWorldType, chunk);
    }

    protected void setChunkSeed(int chunkX, int chunkZ) {
        this.random.setSeed((long)chunkX * 341873128712L + (long)chunkZ * 132897987541L);
    }

    protected Biome[] getBiomes(int chunkX, int chunkZ) {
        return this.world.method_1781().getBiomesInArea(this.biomes, chunkX * 16, chunkZ * 16, 16, 16);
    }

    protected double[] getTemperatures(int chunkX, int chunkZ) {
        return this.world.method_1781().temperatureMap;
    }

    protected void generateCaves(FlattenedChunk chunk, int chunkX, int chunkZ, byte[] blocks) {
        this.cave.place(this, this.world, chunk, chunkX, chunkZ, blocks);

        if (Config.BWOConfig.world.ravineGeneration) {
            this.ravine.place(this, this.world, chunk, chunkX, chunkZ, blocks);
        }
    }

    protected void buildStructures(ChunkSource source, World world, int chunkX, int chunkZ, byte[] blocks) {
        for (Structure structure : Structure.getStructuresList()) {
            if (structure.getStructureFeature() != null && this.bwoProperties.bwo_isGenerateStructure(structure.getId())) {
                structure.getStructureFeature().place(source, world, chunkX, chunkZ, blocks);
            }
        }
    }

    public boolean placeStructures(World world, Random random, int chunkX, int chunkZ) {
        boolean largeStructure = false;

        for (Structure structure : Structure.getStructuresList()) {
            if (structure.getStructureFeature() != null && this.bwoProperties.bwo_isGenerateStructure(structure.getId())) {
                boolean valid = structure.getStructureFeature().place(world, random, chunkX, chunkZ);

                if (structure.isLargeStructure()) {
                    largeStructure = valid;
                }
            }
        }

        return largeStructure;
    }

    protected void setSurfaceHeight(int chunkX, int chunkZ, int surfaceHeight) {
        this.surfaceHeightCache.put(ChunkPos.toLong(chunkX, chunkZ), surfaceHeight);
    }

    public void addValidChunksForStructures(int chunkX, int chunkZ) {
        for(int var3 = chunkX - 8; var3 <= chunkX + 8; ++var3) {
            for (int var4 = chunkZ - 8; var4 <= chunkZ + 8; ++var4) {
                this.validChunksStructures.add(ChunkPos.toLong(var3, var4));
            }
        }
    }

    public boolean isValidChunkForStructure(int chunkX, int chunkZ) {
        if (this.validChunksStructures.contains(ChunkPos.toLong(chunkX, chunkZ))) {
            return true;
        }

        int height = this.surfaceHeightCache.getOrDefault(ChunkPos.toLong(chunkX, chunkZ), this.world.getBottomY());
        return height > this.getMinSurfaceHeight();
    }

    public boolean useSurfaceHeightForStructures() {
        return true;
    }

    public int getMinSurfaceHeight() {
        return this.worldType.getSeaLevel() - 4;
    }

    public Random getRandom() {
        return this.random;
    }

    protected double[] generateHeightMap(double[] heightMap, int x, int y, int z, int sizeX, int sizeY, int sizeZ) {
        return heightMap;
    }

    protected Chunk getLimitChunkFiniteWorld(int chunkX, int chunkZ, byte[] blocks, String mode, Chunk defaultChunk) {
        if (this.finiteWorld) {
            int blockX = chunkX * 16;
            int blockZ = chunkZ * 16;
            int[] sizeLimits = getSizeLimits();

            if (blockX < sizeLimits[0] || blockX >= sizeLimits[1] || blockZ < sizeLimits[2] || blockZ >= sizeLimits[3]) {
                BWOLimitChunk bwoLimitChunk = new BWOLimitChunk(this.world, chunkX, chunkZ, mode);

                if (!BetterWorldOptions.useBlockStates) {
                    bwoLimitChunk.fromLegacy(blocks);
                }

                bwoLimitChunk.populateHeightMap();
                return bwoLimitChunk;
            }
        }

        return defaultChunk;
    }

    public static boolean getMultiplayerLimitChunkFiniteWorld(int chunkX, int chunkZ) {
        int blockX = chunkX * 16;
        int blockZ = chunkZ * 16;
        int[] sizeLimits = getSizeLimits();

        if (blockX < sizeLimits[0] || blockX >= sizeLimits[1] || blockZ < sizeLimits[2] || blockZ >= sizeLimits[3]) {
            return true;
        }

        return false;
    }

    protected int[] getFarlandsChunksOrDefault(int chunkX, int chunkZ, int farlandsChunk) {
        if (this.farlands) {
            if (this.farlandsShape.equals("Linear")) {
                if (chunkX > this.farlandsDistance) chunkX += farlandsChunk;
                if (chunkX < -this.farlandsDistance) chunkX -= farlandsChunk;
            } else if (this.farlandsShape.equals("Square")) {
                if (chunkX > this.farlandsDistance) chunkX += farlandsChunk;
                if (chunkX < -this.farlandsDistance) chunkX -= farlandsChunk;
                if (chunkZ > this.farlandsDistance) chunkZ += farlandsChunk;
                if (chunkZ < -this.farlandsDistance) chunkZ -= farlandsChunk;
            }
        }

        return new int[]{chunkX, chunkZ};
    }

    protected float getFiniteWorldFalloff(int chunkX, int chunkZ, int cellLocalX, int cellLocalZ, int cellX, int cellZ) {
        if (this.finiteWorld && !this.finiteWorldType.equals("MCPE")) {
            int worldWidth = this.width;
            int worldLength = this.length;

            int falloffStart = 32;
            float falloffStrength = 128.0F;

            int worldX = (chunkX * 16) + cellLocalX + (cellX * 4);
            int worldZ = (chunkZ * 16) + cellLocalZ + (cellZ * 4);

            int distanceWest = worldX + (worldWidth / 2);
            if (distanceWest < 0) distanceWest = 0;

            int distanceEast = ((worldWidth / 2) - 1) - worldX;
            if (distanceEast < 0) distanceEast = 0;

            int distanceNorth = worldZ + (worldLength / 2);
            if (distanceNorth < 0) distanceNorth = 0;

            int distanceSouth = ((worldLength / 2) - 1) - worldZ;
            if (distanceSouth < 0) distanceSouth = 0;

            int distanceToEdge = Math.min(Math.min(distanceWest, distanceEast), Math.min(distanceNorth, distanceSouth));

            if (this.finiteWorldType.equals("Island")) {
                falloffStart = 16;
                falloffStrength = 40.0F;

                double distanceFromCenter = Math.sqrt((double) worldX * worldX + (double) worldZ * worldZ);
                double islandRadius = Math.min(worldWidth, worldLength) / 2.0D;

                distanceToEdge = (int) (islandRadius - distanceFromCenter);
            }

            float falloff = 0.0F;

            if (distanceToEdge < falloffStart) {
                int falloffDistance = falloffStart - distanceToEdge;
                falloff = ((float) falloffDistance / falloffStart) * falloffStrength;
            }

            return falloff;
        }

        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    public String getDebugInfo() {
        if (this.worldType.getId().equals(WorldType.defaultWorldType.getId())) {
            return super.getDebugInfo();
        }

        return this.worldType.getName() + "LevelSource";
    }

    public static int getTopYWithMultiplier(World world, Random random, int x, int z, int heightMultiplier, int originalHeight) {
        if (world.getHeight() > 128) {
            int topY = world.getTopY(x, z);
            if (topY <= 0) {
                topY = 1;
            }

            return random.nextInt(topY * heightMultiplier);
        }

        return originalHeight;
    }

    public static int getTopYWithOffset(World world, Random random, int x, int z, int heightOffset, int originalHeight) {
        if (world.getHeight() > 128) {
            int topY = world.getTopY(x, z);
            if (topY <= 0) {
                topY = 1;
            }

            return random.nextInt(topY + heightOffset);
        }

        return originalHeight;
    }

    public static void setSizeLimits(int minX, int maxX, int minZ, int maxZ) {
        sizeLimits = new int[]{minX, maxX, minZ, maxZ};
    }

    public static int[] getSizeLimits() {
        return sizeLimits;
    }

    public void setBlock(FlattenedChunk chunk, int x, int y, int z, byte[] blocks, int index, int blockId) {
        if (BetterWorldOptions.useBlockStates) {
//            chunk.setBlockState(x, y, z, blockId != 0 ? Block.BLOCKS[blockId].getDefaultState() : States.AIR.get());
            ChunkSection section = chunk.getOrCreateSection(y, true);
            if (section == null) {
                return;
            }

            section.setBlockState(x, y & 15, z, blockId != 0 ? Block.BLOCKS[blockId].getDefaultState() : States.AIR.get());
            chunk.dirty = true;
        } else {
            blocks[index] = (byte) blockId;
        }
    }

    public int getBlockId(FlattenedChunk chunk, int x, int y, int z, byte[] blocks, int index) {
        if (BetterWorldOptions.useBlockStates) {
            return chunk.getBlockId(x, y, z);
        } else {
            return blocks[index];
        }
    }

    protected int getSeaLevel(int seaLevel) {
        if (BetterWorldOptions.useBlockStates) {
            return seaLevel;
        }

        return seaLevel - this.world.getBottomY();
    }
}