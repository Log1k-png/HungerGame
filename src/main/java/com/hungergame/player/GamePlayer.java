package com.hungergame.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class GamePlayer {

    private final Player player;
    private PlayerState state;
    private final Location returnLocation;
    private final ItemStack[] savedInventory;
    private final ItemStack[] savedArmor;

    public GamePlayer(Player player, Location returnLocation) {
        this.player = player;
        this.state = PlayerState.LOBBY;
        this.returnLocation = returnLocation;
        ItemStack[] contents = player.getInventory().getContents();
        this.savedInventory = new ItemStack[contents.length];
        for (int i = 0; i < contents.length; i++) {
            this.savedInventory[i] = contents[i] != null ? contents[i].clone() : null;
        }
        ItemStack[] armor = player.getInventory().getArmorContents();
        this.savedArmor = new ItemStack[armor.length];
        for (int i = 0; i < armor.length; i++) {
            this.savedArmor[i] = armor[i] != null ? armor[i].clone() : null;
        }
    }

    public Player getPlayer() { return player; }
    public PlayerState getState() { return state; }
    public void setState(PlayerState state) { this.state = state; }
    public Location getReturnLocation() { return returnLocation; }
    public ItemStack[] getSavedInventory() { return savedInventory; }
    public ItemStack[] getSavedArmor() { return savedArmor; }
}
