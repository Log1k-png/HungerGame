package com.hungergame;

import com.hungergame.arena.ArenaManager;
import com.hungergame.game.GameManager;
import com.hungergame.commands.CommandHandler;
import com.hungergame.listener.ArenaEditListener;
import com.hungergame.listener.GameListener;
import org.bukkit.plugin.java.JavaPlugin;

public class HungerGame extends JavaPlugin {

    private ArenaManager arenaManager;
    private GameManager gameManager;

    @Override
    public void onEnable() {
        arenaManager = new ArenaManager(this);
        arenaManager.loadArenas();

        gameManager = new GameManager(this);

        getCommand("hg").setExecutor(new CommandHandler(this));

        getServer().getPluginManager().registerEvents(new ArenaEditListener(this), this);
        getServer().getPluginManager().registerEvents(new GameListener(this), this);

        getLogger().info("HungerGame enabled!");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.endAllGames();
        }
        getLogger().info("HungerGame disabled!");
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}
