package com.hungergame.commands;

import com.hungergame.HungerGame;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.io.File;

public class ArenaDeleteCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        String name = args[0];
        if (plugin.getArenaManager().getArena(name) == null) {
            p.sendMessage(ChatColor.RED + "Arena " + name + " does not exist");
            return;
        }
        if (plugin.getGameManager().getGame(name) != null) {
            p.sendMessage(ChatColor.RED + "Cannot delete arena " + name + " while a game is active on it");
            return;
        }
        plugin.getArenaManager().deleteArena(name);
        File file = new File(plugin.getDataFolder(), "arenas" + File.separator + name + ".yml");
        if (file.exists()) {
            file.delete();
        }
        p.sendMessage(ChatColor.GREEN + "Arena " + name + " has been deleted");
    }
}
