package com.bettersnowiersnow.task;

import com.bettersnowiersnow.BetterSnowierSnow;
import com.bettersnowiersnow.config.Settings;
import com.bettersnowiersnow.utils.Utilities;
import com.tcoded.folialib.FoliaLib;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Snow;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Pose Snow using the new Smooth Strategy
 * Now Folia-compatible using per-player region scheduling
 *
 * @author JimiIT92
 */
public class SnowPoseTask implements Runnable {

    /**
     * Run the Task
     * For Folia: This schedules per-player region tasks instead of global iteration
     */
    @Override
    public void run() {
        FoliaLib foliaLib = BetterSnowierSnow.getFoliaLib();
        
        // On Folia, we need to process each player's region separately
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!Utilities.isValidWorld(player.getWorld())) {
                continue;
            }
            
            // Schedule a task in the player's region to process nearby chunks
            final Player p = player; // Make effectively final for lambda
            foliaLib.getScheduler().runAtEntity(player, (task) -> {
                processPlayerRegion(p);
            });
        }
    }
    
    /**
     * Process snow placement around a specific player
     * This runs on the player's region thread, making it Folia-safe
     *
     * @param player Player whose region to process
     */
    private void processPlayerRegion(Player player) {
        if (!Utilities.shouldPoseSnow()) {
            return;
        }
        
        Location playerLoc = player.getLocation();
        int playerChunkX = playerLoc.getBlockX() >> 4;
        int playerChunkZ = playerLoc.getBlockZ() >> 4;
        World world = player.getWorld();
        final int viewDistance = Math.min(Bukkit.getViewDistance(), 7);
        
        // Process chunks around the player
        for (int x = playerChunkX - viewDistance; x <= playerChunkX + viewDistance; x++) {
            for (int z = playerChunkZ - viewDistance; z <= playerChunkZ + viewDistance; z++) {
                try {
                    Chunk chunk = world.getChunkAt(x, z);
                    if (chunk.isLoaded() && !Utilities.isChunkExcluded(chunk)) {
                        processChunk(chunk);
                    }
                } catch (Exception ignored) {
                    // Skip inaccessible chunks
                }
            }
        }
    }
    
    /**
     * Process a single chunk for snow placement
     *
     * @param chunk Chunk to process
     */
    private void processChunk(Chunk chunk) {
        Set<Block> blocks = getRandomBlocksAtMinLevel(chunk);
        if (blocks != null && !blocks.isEmpty()) {
            blocks.stream().filter(Objects::nonNull).forEach(block -> {
                Snow snow;
                int increase = 1;
                if (!Utilities.isSnowLayer(block)) {
                    block = Utilities.getRelativeBlock(block, BlockFace.UP);
                    block.setType(Material.SNOW);
                    increase = 0;
                }
                try {
                    snow = Utilities.cast(block);
                    Utilities.increaseSnowLayersFromPosing(block, snow, increase);
                } catch (Exception ignored) { }
            });
        }
    }

    /**
     * Get the Minimum Snow Level inside a Chunk
     *
     * @param chunk Chunk
     * @return Chunk Minimum Snow Level
     */
    private Set<Block> getRandomBlocksAtMinLevel(Chunk chunk) {
        Set<Block> chunkBlocks = getValidChunkBlocks(chunk.getWorld(), chunk.getX(), chunk.getZ());
        int minLevel = chunkBlocks.stream().mapToInt(block -> {
            Block blockAbove = Utilities.getRelativeBlock(block, BlockFace.UP);
            if(Utilities.isSnowLayer(blockAbove)) {
                Snow snow = Utilities.cast(blockAbove);
                return snow.getLayers();
            }
            return 0;
        }).min().orElse(0);
        List<Block> blockPool;
        if(minLevel == 0) {
            blockPool = chunkBlocks.stream().filter(block -> !Utilities.isSnowLayer(Utilities.getRelativeBlock(block, BlockFace.UP))).collect(Collectors.toList());
        } else {
            blockPool = chunkBlocks.stream().filter(block -> Utilities.isSnowLayer(Utilities.getRelativeBlock(block, BlockFace.UP)))
                    .map(block -> Utilities.getRelativeBlock(block, BlockFace.UP)).filter(block -> {
                Snow snow = Utilities.cast(block);
                return snow.getLayers() == minLevel && Utilities.canMoreLayersBePlaced(snow);
            }).collect(Collectors.toList());
        }
        if(blockPool.isEmpty()) {
            return null;
        }
        Collections.shuffle(blockPool);
        return blockPool.stream().limit(Settings.snowPoseBlocks).collect(Collectors.toSet());
    }

    /**
     * Get all the valid blocks for snow posing inside a chunk
     *
     * @param world World
     * @param x Chunk X Coordinate
     * @param z Chunk Z Coordinate
     * @return Valid Blocks for snow posing
     */
    private Set<Block> getValidChunkBlocks(World world, int x, int z) {
        Set<Block> chunkBlocks = new HashSet<>();
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                Block startingBlock = world.getHighestBlockAt(i + (x * 16), j + (z * 16));
                Block highestBlock = Utilities.getRelativeBlock(startingBlock, BlockFace.UP);
                if(Utilities.isSnowLayer(highestBlock) || Utilities.isAir(highestBlock)) {
                    highestBlock = startingBlock;
                }
                chunkBlocks.add(highestBlock);
            }
        }
        return chunkBlocks.stream().filter(block ->
                Utilities.isInColdBiome(block) && Utilities.isValidMaterial(block) && Utilities.isValidBlockAboveForPose(block)).collect(Collectors.toSet());
    }
}
