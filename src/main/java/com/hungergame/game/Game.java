package com.hungergame.game;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.player.GamePlayer;
import com.hungergame.player.PlayerState;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Game {

    private final Arena arena;
    private final GameManager manager;
    private final HungerGame plugin;
    private GameState state;
    private final Map<UUID, GamePlayer> players;
    private final Player creator;
    private int countdownTaskId;
    private int endTaskId;
    private boolean pvpEnabled;
    private GameScoreboard scoreboard;

    public Game(HungerGame plugin, Arena arena, Player creator) {
        this.plugin = plugin;
        this.arena = arena;
        this.manager = plugin.getGameManager();
        this.state = GameState.WAITING;
        this.players = new HashMap<>();
        this.creator = creator;
        this.countdownTaskId = -1;
        this.endTaskId = -1;
        this.pvpEnabled = false;
    }

    public void addPlayer(Player p) {
        Location returnLoc = p.getLocation();
        GamePlayer gp = new GamePlayer(p, returnLoc);
        p.getInventory().clear();
        p.getInventory().setHelmet(null);
        p.getInventory().setChestplate(null);
        p.getInventory().setLeggings(null);
        p.getInventory().setBoots(null);
        p.getInventory().setItemInOffHand(null);
        p.teleport(arena.getLobbySpawn());
        p.setGameMode(GameMode.ADVENTURE);
        gp.setState(PlayerState.LOBBY);
        players.put(p.getUniqueId(), gp);
        if (scoreboard == null) {
            scoreboard = new GameScoreboard(plugin, this);
            scoreboard.startUpdating();
        }
    }

    public void removePlayer(Player p) {
        GamePlayer gp = players.remove(p.getUniqueId());
        if (gp == null) return;
        p.getInventory().clear();
        p.getInventory().setContents(gp.getSavedInventory());
        p.getInventory().setArmorContents(gp.getSavedArmor());
        p.setGameMode(GameMode.SURVIVAL);
        p.setWalkSpeed(0.2f);
        p.teleport(gp.getReturnLocation());
        if (players.isEmpty() && scoreboard != null) {
            scoreboard.stopUpdating();
            scoreboard = null;
        }
    }

    public void startCountdown() {
        if (players.size() < 2) return;
        state = GameState.COUNTDOWN;
        arena.saveRegion();

        int index = 0;
        for (GamePlayer gp : players.values()) {
            Location spawn = arena.getSpawnPoints().get(index % arena.getSpawnPoints().size());
            gp.getPlayer().teleport(spawn);
            gp.setState(PlayerState.ALIVE);
            gp.getPlayer().setWalkSpeed(0);
            index++;
        }

        giveStartItems();

        countdownTaskId = new BukkitRunnable() {
            int countdown = 5;

            @Override
            public void run() {
                if (countdown > 0) {
                    for (GamePlayer gp : players.values()) {
                        gp.getPlayer().sendTitle(String.valueOf(countdown), "", 5, 20, 5);
                    }
                    countdown--;
                } else {
                    for (GamePlayer gp : players.values()) {
                        gp.getPlayer().sendTitle("GO!", "", 5, 20, 5);
                        gp.getPlayer().setWalkSpeed(0.2f);
                    }
                    state = GameState.RUNNING;
                    pvpEnabled = true;
                    if (scoreboard != null) scoreboard.markRunning();
                    createWorldBorder();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L).getTaskId();
    }

    private void giveStartItems() {
        ItemStack[] items = arena.getStartItems();
        for (GamePlayer gp : players.values()) {
            Player p = gp.getPlayer();
            p.getInventory().clear();
            if (items != null) {
                for (ItemStack item : items) {
                    if (item != null) {
                        p.getInventory().addItem(item.clone());
                    }
                }
            }
        }
    }

    public void killPlayer(Player p) {
        GamePlayer gp = players.get(p.getUniqueId());
        if (gp == null) return;
        gp.setState(PlayerState.SPECTATOR);
        p.setGameMode(GameMode.SPECTATOR);
        p.getInventory().clear();
        checkWinCondition();
    }

    public void checkWinCondition() {
        if (getAlivePlayers().size() == 1) {
            winGame();
        } else if (getAlivePlayers().isEmpty()) {
            endGame();
        }
    }

    public void winGame() {
        state = GameState.ENDED;
        GamePlayer winner = getAlivePlayers().iterator().next();
        winner.getPlayer().sendTitle("You won!", "", 10, 70, 20);

        if (scoreboard != null) {
            scoreboard.stopUpdating();
            scoreboard = null;
        }

        endTaskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (GamePlayer gp : new HashSet<>(players.values())) {
                removePlayer(gp.getPlayer());
            }
            arena.resetRegion();
            removeWorldBorder();
            manager.removeGame(arena.getName());
        }, 200L).getTaskId();
    }

    public void endGame() {
        state = GameState.ENDED;
        if (countdownTaskId != -1) Bukkit.getScheduler().cancelTask(countdownTaskId);
        if (endTaskId != -1) Bukkit.getScheduler().cancelTask(endTaskId);

        if (scoreboard != null) {
            scoreboard.stopUpdating();
            scoreboard = null;
        }

        endTaskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (GamePlayer gp : new HashSet<>(players.values())) {
                removePlayer(gp.getPlayer());
            }
            arena.resetRegion();
            removeWorldBorder();
            manager.removeGame(arena.getName());
        }, 20L).getTaskId();
    }

    public void cancelLobby() {
        if (scoreboard != null) {
            scoreboard.stopUpdating();
            scoreboard = null;
        }
        for (GamePlayer gp : new HashMap<>(players).values()) {
            Player pl = gp.getPlayer();
            removePlayer(pl);
            if (!pl.equals(creator)) {
                pl.sendMessage(ChatColor.RED + "The game has been cancelled by the host.");
            }
        }
        manager.removeGame(arena.getName());
    }

    public boolean leaveAsSpectator(Player p) {
        GamePlayer gp = players.get(p.getUniqueId());
        if (gp == null) return false;
        if (gp.getState() == PlayerState.LOBBY) {
            if (state == GameState.WAITING && p.equals(creator)) {
                cancelLobby();
                return true;
            }
            removePlayer(p);
            return false;
        } else if (gp.getState() == PlayerState.ALIVE) {
            killPlayer(p);
            return false;
        } else if (gp.getState() == PlayerState.SPECTATOR) {
            removePlayer(p);
            return false;
        }
        return false;
    }

    public Set<GamePlayer> getAlivePlayers() {
        Set<GamePlayer> alive = new HashSet<>();
        for (GamePlayer gp : players.values()) {
            if (gp.getState() == PlayerState.ALIVE) alive.add(gp);
        }
        return alive;
    }

    public Set<GamePlayer> getSpectatorPlayers() {
        Set<GamePlayer> spectators = new HashSet<>();
        for (GamePlayer gp : players.values()) {
            if (gp.getState() == PlayerState.SPECTATOR) spectators.add(gp);
        }
        return spectators;
    }

    public boolean isPlayerInGame(Player p) {
        return players.containsKey(p.getUniqueId());
    }

    public GamePlayer getGamePlayer(Player p) {
        return players.get(p.getUniqueId());
    }

    public boolean canJoin() {
        return state == GameState.WAITING;
    }

    public void createWorldBorder() {
        World world = arena.getRegionCenter().getWorld();
        WorldBorder border = world.getWorldBorder();
        border.setCenter(arena.getRegionCenter());
        border.setSize(Math.max(arena.getRegionWidth(), arena.getRegionLength()));
    }

    public void removeWorldBorder() {
        if (arena.getRegionCenter() == null) return;
        World world = arena.getRegionCenter().getWorld();
        WorldBorder border = world.getWorldBorder();
        border.setSize(60000000);
        border.setCenter(new Location(world, 0, 64, 0));
    }

    public Arena getArena() { return arena; }
    public GameState getState() { return state; }
    public Map<UUID, GamePlayer> getPlayers() { return players; }
    public Player getCreator() { return creator; }
    public boolean isPvpEnabled() { return pvpEnabled; }
}
