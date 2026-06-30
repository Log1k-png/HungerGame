package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.game.Game;
import com.hungergame.game.GameManager;
import com.hungergame.game.GameState;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class LeaveCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        GameManager gameManager = plugin.getGameManager();
        Game game = gameManager.getGameByPlayer(p);

        if (game == null) {
            p.sendMessage(ChatColor.RED + "You are not in a game");
            return;
        }

        if (game.getState() == GameState.WAITING && p.equals(game.getCreator())) {
            game.leaveAsSpectator(p);
            p.sendMessage(ChatColor.RED + "Game cancelled.");
            return;
        }

        game.leaveAsSpectator(p);
        p.sendMessage(ChatColor.GREEN + "You left the game.");
    }
}
