package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.arena.ArenaManager;
import com.hungergame.game.GameManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class StartItemCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        if (!p.hasPermission("hungergame.admin")) {
            p.sendMessage(ChatColor.RED + "You don't have permission.");
            return;
        }

        ArenaManager arenaManager = plugin.getArenaManager();
        GameManager gameManager = plugin.getGameManager();

        if (arenaManager.getEditingArena(p) != null) {
            p.sendMessage(ChatColor.RED + "You can't use this while editing an arena");
            return;
        }

        if (gameManager.isPlayerInGame(p)) {
            p.sendMessage(ChatColor.RED + "You can't use this while in a game");
            return;
        }

        String name = args[0];
        Arena arena = arenaManager.getArena(name);
        if (arena == null) {
            p.sendMessage(ChatColor.RED + "Arena " + name + " does not exist");
            return;
        }

        ItemStack[] contents = p.getInventory().getContents();
        ItemStack[] items = new ItemStack[contents.length];
        for (int i = 0; i < contents.length; i++) {
            items[i] = contents[i] != null ? contents[i].clone() : null;
        }

        arena.setStartItems(items);
        arenaManager.saveArena(arena);

        p.sendMessage(ChatColor.GREEN + "Start items saved for arena " + name);
    }
}
