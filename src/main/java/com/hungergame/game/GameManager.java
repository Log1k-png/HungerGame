package com.hungergame.game;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.arena.ArenaManager;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class GameManager {

    private final HungerGame plugin;
    private final Map<String, Game> activeGames = new HashMap<>();

    public GameManager(HungerGame plugin) {
        this.plugin = plugin;
    }

    public boolean createGame(String arenaName, Player creator) {
        ArenaManager am = plugin.getArenaManager();
        Arena arena = am.getArena(arenaName);
        if (arena == null) {
            creator.sendMessage("Arena " + arenaName + " does not exist");
            return false;
        }
        if (!arena.isReady()) {
            creator.sendMessage("Arena " + arenaName + " is not ready");
            return false;
        }
        if (activeGames.containsKey(arenaName)) {
            Game existing = activeGames.get(arenaName);
            GameState state = existing.getState();
            if (state == GameState.RUNNING || state == GameState.COUNTDOWN) {
                creator.sendMessage("A game is already playing on " + arenaName + ", please wait the end");
            } else if (state == GameState.WAITING) {
                creator.sendMessage("A game will soon start on " + arenaName + ", please type /hg join " + arenaName + " if you want to play.");
            }
            return false;
        }
        Game game = new Game(plugin, arena, creator);
        activeGames.put(arenaName, game);
        game.addPlayer(creator);
        return true;
    }

    public boolean joinGame(String arenaName, Player player) {
        Game game = activeGames.get(arenaName);
        if (game == null) {
            player.sendMessage("No active game on " + arenaName);
            return false;
        }
        if (game.getState() != GameState.WAITING) {
            player.sendMessage("The game on " + arenaName + " is not accepting players");
            return false;
        }
        if (isPlayerInGame(player)) {
            player.sendMessage("You are already in a game");
            return false;
        }
        game.addPlayer(player);
        return true;
    }

    public Game getGame(String arenaName) { return activeGames.get(arenaName); }

    public Game getGameByPlayer(Player p) {
        for (Game game : activeGames.values()) {
            if (game.isPlayerInGame(p)) return game;
        }
        return null;
    }

    public boolean isPlayerInGame(Player p) { return getGameByPlayer(p) != null; }

    public void removeGame(String arenaName) { activeGames.remove(arenaName); }

    public void endAllGames() {
        for (Game game : new HashMap<>(activeGames).values()) {
            game.endGame();
        }
    }
}
