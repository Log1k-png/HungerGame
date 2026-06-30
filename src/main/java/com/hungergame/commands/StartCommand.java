package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.game.Game;
import com.hungergame.game.GameManager;
import com.hungergame.game.GameState;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class StartCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        GameManager gameManager = plugin.getGameManager();
        Game game = gameManager.getGameByPlayer(p);

        if (game == null) {
            p.sendMessage(ChatColor.RED + "You are not in a game");
            return;
        }

        if (!game.getCreator().equals(p)) {
            p.sendMessage(ChatColor.RED + "Only the game creator can start the game");
            return;
        }

        if (game.getState() != GameState.WAITING) {
            p.sendMessage(ChatColor.RED + "Game already started");
            return;
        }

        if (game.getPlayers().size() < 2) {
            p.sendMessage(ChatColor.RED + "Need at least 2 players to start");
            return;
        }

        game.startCountdown();
    }
}
