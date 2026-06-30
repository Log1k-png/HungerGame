package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.arena.ArenaManager;
import com.hungergame.listener.ArenaEditListener;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class ArenaReadyCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        String name = args[0];
        ArenaManager arenaManager = plugin.getArenaManager();

        String editing = arenaManager.getEditingArena(p);
        if (editing == null || !editing.equals(name)) {
            p.sendMessage(ChatColor.RED + "You are not editing this arena");
            return;
        }

        Arena arena = arenaManager.getArena(name);

        UUID uuid = p.getUniqueId();
        ItemStack[] savedInv = ArenaEditListener.savedInventories.remove(uuid);
        ItemStack[] savedArmor = ArenaEditListener.savedArmor.remove(uuid);

        p.getInventory().clear();
        if (savedInv != null) {
            p.getInventory().setContents(savedInv);
        }
        if (savedArmor != null) {
            p.getInventory().setArmorContents(savedArmor);
        }

        arenaManager.removeEditing(p);

        if (arena != null && arena.isReady()) {
            p.sendMessage(ChatColor.GREEN + name + " is ready!");
        } else {
            p.sendMessage(ChatColor.RED + name + " is not ready, some settings are missing");
        }
    }
}
