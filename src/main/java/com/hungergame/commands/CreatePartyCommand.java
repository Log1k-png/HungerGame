package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.game.GameManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class CreatePartyCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        GameManager gameManager = plugin.getGameManager();

        if (gameManager.isPlayerInGame(p)) {
            p.sendMessage(ChatColor.RED + "You are already in a game");
            return;
        }

        String name = args[0];
        if (gameManager.createGame(name, p)) {
            p.sendMessage(ChatColor.GREEN + "Game created on " + name + "! Waiting for players...");
        }
    }
}
