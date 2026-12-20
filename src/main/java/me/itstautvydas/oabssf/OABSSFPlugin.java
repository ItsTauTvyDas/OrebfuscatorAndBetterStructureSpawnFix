package me.itstautvydas.oabssf;

import com.magmaguy.betterstructures.api.BuildPasteCompleteEvent;
import net.imprex.orebfuscator.api.OrebfuscatorService;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public final class OABSSFPlugin extends JavaPlugin implements Listener {

    private static final BlockFace[] FACES = {
            BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    private OrebfuscatorService orebfuscatorService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        orebfuscatorService = getServer().getServicesManager().load(OrebfuscatorService.class);
        if (orebfuscatorService == null) {
            getLogger().severe("OrebfuscatorService is not available, disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBuildPasteComplete(BuildPasteCompleteEvent event) {
        Location low = event.getLowestCorner();
        Location high = event.getHighestCorner();
        World world = low.getWorld();
        if (world == null) {
            return;
        }

        int minX = Math.min(low.getBlockX(), high.getBlockX());
        int minY = Math.clamp(low.getBlockY(), world.getMinHeight(), high.getBlockY());
        int minZ = Math.min(low.getBlockZ(), high.getBlockZ());
        int maxX = Math.max(low.getBlockX(), high.getBlockX());
        int maxY = Math.clamp(high.getBlockY(), low.getBlockY(), world.getMaxHeight() - 1);
        int maxZ = Math.max(low.getBlockZ(), high.getBlockZ());

        List<Block> blocks = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (!block.getType().isAir() || touchesSolid(block)) {
                        blocks.add(block);
                    }
                }
            }
        }

        if (getConfig().getBoolean("debug")) {
            long total = (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
            getLogger().info("Deobfuscating " + blocks.size() + " blocks, skipped " + (total - blocks.size())
                    + " in " + world.getName() + " from " + minX + ", " + minY + ", " + minZ
                    + " to " + maxX + ", " + maxY + ", " + maxZ);
        }

        if (!blocks.isEmpty()) {
            orebfuscatorService.deobfuscate(blocks);
        }
    }

    private static boolean touchesSolid(Block block) {
        for (BlockFace face : FACES) {
            if (block.getRelative(face).getType().isSolid()) {
                return true;
            }
        }
        return false;
    }
}
