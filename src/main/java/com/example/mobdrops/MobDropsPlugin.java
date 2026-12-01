package com.example.mobdrops;

import com.example.mobdrops.gui.Gui;
import com.example.mobdrops.gui.MenuListener;
import com.example.mobdrops.model.DropStore;
import com.example.mobdrops.model.RollContext;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Random;

public final class MobDropsPlugin extends JavaPlugin {

    private DropStore store;
    private MythicHook mythic;
    private ChatPrompts prompts;
    private DropListener dropListener;
    private final Random random = new Random();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        store = new DropStore(this);
        store.load();
        store.backup();

        mythic = new MythicHook(this);
        prompts = new ChatPrompts(this);
        dropListener = new DropListener(this);

        getServer().getPluginManager().registerEvents(dropListener, this);
        getServer().getPluginManager().registerEvents(new MenuListener(), this);
        getServer().getPluginManager().registerEvents(prompts, this);

        PluginCommand cmd = getCommand("mobdrops");
        if (cmd != null) {
            MobDropsCommand executor = new MobDropsCommand(this);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }

        getLogger().info("MobDrops 활성화! 드랍 테이블 " + store.all().size() + "개 로드, MythicMobs 연동: "
                + (mythic.isAvailable() ? "사용 가능" : (mythic.isInstalled() ? "API 연결 실패(로그 확인)" : "미설치")));
    }

    @Override
    public void onDisable() {
        if (store != null) {
            store.save();
        }
        if (dropListener != null) {
            dropListener.clear();
        }
    }

    public void reload() {
        reloadConfig();
        store.load();
        mythic.refresh();
    }

    public RollContext context(int looting, boolean playerKill) {
        return new RollContext(random, looting, playerKill,
                getConfig().getDouble("looting-bonus-per-level", 0.15),
                getConfig().getDouble("global-chance-multiplier", 1.0));
    }

    public String msg(String text) {
        return Gui.c("&8[&6MobDrops&8] &f" + text);
    }

    public DropStore store() {
        return store;
    }

    public MythicHook mythic() {
        return mythic;
    }

    public ChatPrompts prompts() {
        return prompts;
    }
}
