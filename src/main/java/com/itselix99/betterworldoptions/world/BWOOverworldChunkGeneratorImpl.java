package com.itselix99.betterworldoptions.world;

import com.itselix99.betterworldoptions.api.chunk.BWOChunkGenerator;
import com.itselix99.betterworldoptions.api.options.OptionType;
import com.itselix99.betterworldoptions.api.structure.Structure;
import com.itselix99.betterworldoptions.api.theme.Theme;
import com.itselix99.betterworldoptions.api.worldtype.WorldType;
import com.itselix99.betterworldoptions.interfaces.BWOProperties;
import com.itselix99.betterworldoptions.interfaces.BWOWorld;
import com.itselix99.betterworldoptions.world.carver.RavineWorldCarver;
import com.itselix99.betterworldoptions.world.chunk.BWOLimitChunk;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.gen.Generator;
import net.modificationstation.stationapi.impl.world.CaveGenBaseImpl;

import java.util.Random;

public class BWOOverworldChunkGeneratorImpl {
    private final World world;
    public final BWOProperties bwoProperties;
    public final WorldType worldType;
    public final Theme theme;
    public final boolean finiteWorld;
    public final String finiteWorldType;
    public final int width;
    public final int length;
    public final boolean farlands;
    public final String farlandsShape;
    public final int farlandsDistance;

    public final Generator ravine;

    public BWOOverworldChunkGeneratorImpl(World world) {
        this.world = world;
        this.bwoProperties = (BWOProperties) world.getProperties();
        this.worldType = ((BWOWorld) world).bwo_getWorldType();
        this.theme = ((BWOWorld) world).bwo_getTheme();
        this.finiteWorld = this.bwoProperties.bwo_getOptionValue("FiniteWorld", OptionType.GENERAL_OPTION, false);
        this.finiteWorldType = this.bwoProperties.bwo_getOptionValue("FiniteWorldType", OptionType.GENERAL_OPTION, "");
        this.width = this.bwoProperties.bwo_getOptionValue("Width", OptionType.GENERAL_OPTION, 0);
        this.length = this.bwoProperties.bwo_getOptionValue("Length", OptionType.GENERAL_OPTION, 0);
        this.farlands = this.bwoProperties.bwo_getOptionValue("Farlands", OptionType.GENERAL_OPTION, false);
        this.farlandsShape = this.bwoProperties.bwo_getOptionValue("FarlandsShape", OptionType.GENERAL_OPTION, "");
        this.farlandsDistance = this.bwoProperties.bwo_getOptionValue("FarlandsDistance", OptionType.GENERAL_OPTION, 0) / 2;

        if (this.finiteWorldType.equals("MCPE")) {
            BWOChunkGenerator.setSizeLimits(0, this.width, 0, this.length);
        } else {
            BWOChunkGenerator.setSizeLimits(-this.width / 2, this.width / 2, -this.length / 2, this.length / 2);
        }

        this.ravine = new RavineWorldCarver(null, world);
    }

    public void buildStructures(ChunkSource source, World world, int chunkX, int chunkZ, byte[] blocks) {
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

    public Chunk getLimitChunkFiniteWorld(int chunkX, int chunkZ, byte[] blocks, String mode, Chunk defaultChunk) {
        if (this.finiteWorld) {
            int blockX = chunkX * 16;
            int blockZ = chunkZ * 16;
            int[] sizeLimits = BWOChunkGenerator.getSizeLimits();

            if (blockX < sizeLimits[0] || blockX >= sizeLimits[1] || blockZ < sizeLimits[2] || blockZ >= sizeLimits[3]) {
                BWOLimitChunk bwoLimitChunk = new BWOLimitChunk(this.world, chunkX, chunkZ, mode);
                bwoLimitChunk.fromLegacy(blocks);
                bwoLimitChunk.populateHeightMap();
                return bwoLimitChunk;
            }
        }

        return defaultChunk;
    }

    public int[] getFarlandsChunksOrDefault(int chunkX, int chunkZ, int farlandsChunk) {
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

    public float getFiniteWorldFalloff(int chunkX, int chunkZ, int cellLocalX, int cellLocalZ, int cellX, int cellZ) {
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
}