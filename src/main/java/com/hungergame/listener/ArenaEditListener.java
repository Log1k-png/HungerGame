package com.hungergame.listener;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.arena.ArenaManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ArenaEditListener implements Listener {

    private final HungerGame plugin;

    public static Map<UUID, ItemStack[]> savedInventories = new HashMap<>();
    public static Map<UUID, ItemStack[]> savedArmor = new HashMap<>();

    public ArenaEditListener(HungerGame plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player p = event.getPlayer();
        ArenaManager am = plugin.getArenaManager();
        String arenaName = am.getEditingArena(p);
        if (arenaName == null) return;

        Arena arena = am.getArena(arenaName);
        Action action = event.getAction();

        if (action == Action.LEFT_CLICK_BLOCK || action == Action.RIGHT_CLICK_BLOCK) {
            Material tool = event.getMaterial();
            Location loc = event.getClickedBlock().getLocation();

            if (tool == Material.GOLDEN_AXE) {
                if (action == Action.LEFT_CLICK_BLOCK) {
                    arena.setArenaMin(loc);
                    p.sendMessage("Arena corner 1 set at " + formatCoords(loc));
                } else {
                    arena.setArenaMax(loc);
                    p.sendMessage("Arena corner 2 set at " + formatCoords(loc));
                }
                event.setCancelled(true);
            } else if (tool == Material.WOODEN_AXE) {
                if (action == Action.LEFT_CLICK_BLOCK) {
                    arena.setLobbyMin(loc);
                    p.sendMessage("Lobby corner 1 set at " + formatCoords(loc));
                } else {
                    arena.setLobbyMax(loc);
                    p.sendMessage("Lobby corner 2 set at " + formatCoords(loc));
                }
                event.setCancelled(true);
            } else if (tool == Material.WOODEN_HOE) {
                if (action == Action.RIGHT_CLICK_BLOCK) {
                    Location spawn = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    arena.setLobbySpawn(spawn);
                    p.sendMessage("Lobby spawn set at " + formatCoords(spawn));
                }
                event.setCancelled(true);
            } else if (tool == Material.GOLDEN_SWORD) {
                if (action == Action.RIGHT_CLICK_BLOCK) {
                    Location spawn = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    if (!isInsideArena(arena, spawn)) {
                        p.sendMessage(ChatColor.RED + "Spawnpoint must be inside the arena region!");
                    } else {
                        arena.getSpawnPoints().add(spawn);
                        p.sendMessage("Spawnpoint number " + arena.getSpawnPoints().size() + " set at " + formatCoords(spawn));
                    }
                }
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player p = event.getPlayer();
        if (plugin.getArenaManager().getEditingArena(p) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        UUID uuid = p.getUniqueId();
        if (plugin.getArenaManager().getEditingArena(p) != null) {
            plugin.getArenaManager().removeEditing(p);
            if (savedInventories.containsKey(uuid)) {
                p.getInventory().setContents(savedInventories.remove(uuid));
            }
            if (savedArmor.containsKey(uuid)) {
                p.getInventory().setArmorContents(savedArmor.remove(uuid));
            }
        }
    }

    private String formatCoords(Location loc) {
        return "[" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + "]";
    }

    private boolean isInsideArena(Arena arena, Location loc) {
        Location min = arena.getArenaMin();
        Location max = arena.getArenaMax();
        if (min == null || max == null) return false;
        if (!loc.getWorld().equals(min.getWorld())) return false;
        double x = loc.getX(), y = loc.getY(), z = loc.getZ();
        return x >= Math.min(min.getX(), max.getX()) && x <= Math.max(min.getX(), max.getX())
            && y >= Math.min(min.getY(), max.getY()) && y <= Math.max(min.getY(), max.getY())
            && z >= Math.min(min.getZ(), max.getZ()) && z <= Math.max(min.getZ(), max.getZ());
    }
}
