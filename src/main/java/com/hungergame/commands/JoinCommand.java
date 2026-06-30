package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.game.GameManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class JoinCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        String name = args[0];
        GameManager gameManager = plugin.getGameManager();

        if (gameManager.joinGame(name, p)) {
            p.sendMessage(ChatColor.GREEN + "You joined the game on " + name + "!");
        }
    }
}
