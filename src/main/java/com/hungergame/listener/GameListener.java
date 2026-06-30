package com.hungergame.listener;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.game.Game;
import com.hungergame.game.GameManager;
import com.hungergame.game.GameState;
import com.hungergame.player.GamePlayer;
import com.hungergame.player.PlayerState;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GameListener implements Listener {

    private final HungerGame plugin;

    public GameListener(HungerGame plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player p = (Player) event.getEntity();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p);
        if (game == null) return;
        GameState state = game.getState();
        if (state == GameState.WAITING || state == GameState.COUNTDOWN) {
            event.setCancelled(true);
            return;
        }
        GamePlayer gp = game.getGamePlayer(p);
        if (gp.getState() == PlayerState.SPECTATOR) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player p = event.getEntity();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p);
        if (game == null) return;
        event.getDrops().clear();
        event.setDroppedExp(0);
        Bukkit.getScheduler().runTask(plugin, () -> game.killPlayer(p));
    }

    @EventHandler
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        Player p = event.getPlayer();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p);
        if (game == null) return;
        GamePlayer gp = game.getGamePlayer(p);
        if (gp.getState() == PlayerState.SPECTATOR) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player p = event.getPlayer();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p);
        if (game == null) return;
        GameState state = game.getState();
        if (state == GameState.COUNTDOWN) {
            event.setCancelled(true);
            return;
        }
        if (state == GameState.RUNNING) {
            Arena arena = game.getArena();
            Location min = arena.getArenaMin();
            Location max = arena.getArenaMax();
            if (min == null || max == null) return;
            Location to = event.getTo();
            double minX = Math.min(min.getX(), max.getX());
            double maxX = Math.max(min.getX(), max.getX());
            double minZ = Math.min(min.getZ(), max.getZ());
            double maxZ = Math.max(min.getZ(), max.getZ());
            if (to.getX() < minX || to.getX() > maxX || to.getZ() < minZ || to.getZ() > maxZ) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p);
        if (game == null) return;
        if (game.getState() == GameState.WAITING && p.equals(game.getCreator())) {
            game.cancelLobby();
            return;
        }
        game.leaveAsSpectator(p);
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player p = (Player) event.getEntity();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p);
        if (game == null) return;
        if (game.getState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }
}
