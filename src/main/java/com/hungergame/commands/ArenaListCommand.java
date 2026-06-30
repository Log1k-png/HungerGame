package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class ArenaListCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        if (plugin.getArenaManager().getArenas().isEmpty()) {
            p.sendMessage(ChatColor.RED + "No arenas exist.");
            return;
        }
        p.sendMessage(ChatColor.GOLD + "=== Arenas ===");
        for (Arena arena : plugin.getArenaManager().getArenas()) {
            String status = arena.isReady() ? ChatColor.GREEN + "Ready" : ChatColor.RED + "Not ready";
            p.sendMessage(ChatColor.YELLOW + arena.getName() + " - " + status);
        }
    }
}
