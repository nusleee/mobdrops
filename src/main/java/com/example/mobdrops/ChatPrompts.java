package com.example.mobdrops;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** GUI에서 채팅으로 값을 입력받는 도우미 (cancel / 취소 입력 시 콜백에 null 전달) */
public class ChatPrompts implements Listener {

    private final MobDropsPlugin plugin;
    private final Map<UUID, Consumer<String>> prompts = new ConcurrentHashMap<>();

    public ChatPrompts(MobDropsPlugin plugin) {
        this.plugin = plugin;
    }

    public void ask(Player p, String message, Consumer<String> callback) {
        prompts.put(p.getUniqueId(), callback);
        Bukkit.getScheduler().runTask(plugin, () -> {
            p.closeInventory();
            p.sendMessage(plugin.msg(message));
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent e) {
        Consumer<String> cb = prompts.remove(e.getPlayer().getUniqueId());
        if (cb == null) {
            return;
        }
        e.setCancelled(true);
        String text = e.getMessage();
        boolean cancel = text.equalsIgnoreCase("cancel") || text.equals("취소");
        Bukkit.getScheduler().runTask(plugin, () -> cb.accept(cancel ? null : text));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        prompts.remove(e.getPlayer().getUniqueId());
    }
}
