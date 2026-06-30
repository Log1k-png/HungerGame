package com.hungergame.game;

import com.hungergame.HungerGame;
import com.hungergame.arena.Arena;
import com.hungergame.player.GamePlayer;
import com.hungergame.player.PlayerState;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public class GameScoreboard {

    private final Game game;
    private final HungerGame plugin;
    private int taskId;
    private long startTime;

    public GameScoreboard(HungerGame plugin, Game game) {
        this.plugin = plugin;
        this.game = game;
        this.taskId = -1;
        this.startTime = 0;
    }

    public void markRunning() {
        startTime = System.currentTimeMillis();
    }

    public void startUpdating() {
        taskId = Bukkit.getScheduler().runTaskTimer(plugin, this::update, 0L, 20L).getTaskId();
    }

    public void stopUpdating() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = -1;
        }
        for (GamePlayer gp : game.getPlayers().values()) {
            Player p = gp.getPlayer();
            ScoreboardManager sm = Bukkit.getScoreboardManager();
            if (sm != null) {
                p.setScoreboard(sm.getMainScoreboard());
            }
        }
    }

    private void update() {
        Arena arena = game.getArena();
        int alive = game.getAlivePlayers().size();
        int dead = game.getSpectatorPlayers().size();
        int total = game.getPlayers().size();

        String duration = "Waiting";
        if (game.getState() == GameState.COUNTDOWN) {
            duration = "Starting...";
        } else if (game.getState() == GameState.RUNNING || game.getState() == GameState.ENDED) {
            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            long mins = elapsed / 60;
            long secs = elapsed % 60;
            duration = mins + ":" + (secs < 10 ? "0" : "") + secs;
        }

        ScoreboardManager sm = Bukkit.getScoreboardManager();
        if (sm == null) return;
        Scoreboard sb = sm.getNewScoreboard();
        Objective obj = sb.registerNewObjective("hg", "dummy",
            ChatColor.GOLD + "" + ChatColor.BOLD + arena.getName());
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        Score blank = obj.getScore(ChatColor.WHITE + "");
        blank.setScore(6);

        Score aliveScore = obj.getScore(ChatColor.GREEN + "Alive: " + ChatColor.WHITE + alive);
        aliveScore.setScore(5);

        Score deadScore = obj.getScore(ChatColor.RED + "Dead: " + ChatColor.WHITE + dead);
        deadScore.setScore(4);

        Score totalScore = obj.getScore(ChatColor.YELLOW + "Players: " + ChatColor.WHITE + total);
        totalScore.setScore(3);

        Score blank2 = obj.getScore(ChatColor.DARK_GRAY + "");
        blank2.setScore(2);

        Score timeScore = obj.getScore(ChatColor.AQUA + "Time: " + ChatColor.WHITE + duration);
        timeScore.setScore(1);

        for (GamePlayer gp : game.getPlayers().values()) {
            gp.getPlayer().setScoreboard(sb);
        }
    }
}
