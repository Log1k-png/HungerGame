package com.hungergame.commands;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.arena.ArenaManager;
import com.hungergame.game.GameManager;
import com.hungergame.listener.ArenaEditListener;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class ArenaEditCommand {

    public static void execute(Player p, String[] args, HungerGame plugin) {
        if (!p.hasPermission("hungergame.admin")) {
            p.sendMessage(ChatColor.RED + "You don't have permission.");
            return;
        }

        ArenaManager arenaManager = plugin.getArenaManager();
        GameManager gameManager = plugin.getGameManager();

        if (arenaManager.getEditingArena(p) != null) {
            p.sendMessage(ChatColor.RED + "You are already editing an arena");
            return;
        }

        if (gameManager.isPlayerInGame(p)) {
            p.sendMessage(ChatColor.RED + "You can't do this while in a game");
            return;
        }

        String name = args[0];
        Arena arena = arenaManager.getArena(name);
        if (arena == null) {
            p.sendMessage(ChatColor.RED + "Arena " + name + " does not exist");
            return;
        }

        arenaManager.setEditing(p, name);

        UUID uuid = p.getUniqueId();
        ItemStack[] contents = p.getInventory().getContents();
        ItemStack[] savedInv = new ItemStack[contents.length];
        for (int i = 0; i < contents.length; i++) {
            savedInv[i] = contents[i] != null ? contents[i].clone() : null;
        }
        ArenaEditListener.savedInventories.put(uuid, savedInv);

        ItemStack[] armor = p.getInventory().getArmorContents();
        ItemStack[] savedArm = new ItemStack[armor.length];
        for (int i = 0; i < armor.length; i++) {
            savedArm[i] = armor[i] != null ? armor[i].clone() : null;
        }
        ArenaEditListener.savedArmor.put(uuid, savedArm);

        p.getInventory().clear();
        p.getInventory().setArmorContents(null);

        ItemStack selector = new ItemStack(Material.GOLDEN_AXE);
        ItemMeta meta = selector.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Arena Region Selector");
        selector.setItemMeta(meta);
        p.getInventory().setItem(0, selector);

        ItemStack lobbySelector = new ItemStack(Material.WOODEN_AXE);
        ItemMeta lobbyMeta = lobbySelector.getItemMeta();
        lobbyMeta.setDisplayName(ChatColor.GOLD + "Lobby Region Selector");
        lobbySelector.setItemMeta(lobbyMeta);
        p.getInventory().setItem(1, lobbySelector);

        ItemStack lobbySpawn = new ItemStack(Material.WOODEN_HOE);
        ItemMeta lobbySpawnMeta = lobbySpawn.getItemMeta();
        lobbySpawnMeta.setDisplayName(ChatColor.GOLD + "Lobby Spawn Point");
        lobbySpawn.setItemMeta(lobbySpawnMeta);
        p.getInventory().setItem(2, lobbySpawn);

        ItemStack spawnSetter = new ItemStack(Material.GOLDEN_SWORD);
        ItemMeta spawnMeta = spawnSetter.getItemMeta();
        spawnMeta.setDisplayName(ChatColor.GOLD + "Spawn Point Setter");
        spawnSetter.setItemMeta(spawnMeta);
        p.getInventory().setItem(3, spawnSetter);

        p.sendMessage(ChatColor.GREEN + "You are now editing arena " + name + ". Use /hg arena " + name + " ready when done.");
    }
}
