package com.example.mobdrops.model;

import com.example.mobdrops.MobDropsPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Map;
import java.util.TreeMap;

/** drops.yml 읽기/쓰기. 키 형식: "vanilla:ZOMBIE" 또는 "mythic:SkeletonKing" */
public class DropStore {

    private final MobDropsPlugin plugin;
    private final File file;
    private final Map<String, DropTable> tables = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public DropStore(MobDropsPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "drops.yml");
    }

    private static String encode(String key) {
        return key.replace(".", "%2E");
    }

    private static String decode(String key) {
        return key.replace("%2E", ".");
    }

    public void load() {
        tables.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = cfg.getConfigurationSection("tables");
        if (root == null) {
            return;
        }
        for (String enc : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(enc);
            if (s == null) {
                continue;
            }
            DropTable t = new DropTable();
            t.enabled = s.getBoolean("enabled", true);
            t.replaceDefault = s.getBoolean("replace-default", false);
            ConfigurationSection d = s.getConfigurationSection("drops");
            if (d != null) {
                for (String idx : d.getKeys(false)) {
                    ConfigurationSection e = d.getConfigurationSection(idx);
                    if (e == null) {
                        continue;
                    }
                    ItemStack item = e.getItemStack("item");
                    if (item == null) {
                        continue;
                    }
                    DropEntry de = new DropEntry(item);
                    de.chance = e.getDouble("chance", 10.0);
                    de.min = e.getInt("min", 1);
                    de.max = e.getInt("max", 1);
                    de.playerKillOnly = e.getBoolean("player-kill-only", false);
                    de.looting = e.getBoolean("looting", true);
                    t.entries.add(de);
                }
            }
            tables.put(decode(enc), t);
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<String, DropTable> en : tables.entrySet()) {
            String base = "tables." + encode(en.getKey());
            DropTable t = en.getValue();
            cfg.set(base + ".enabled", t.enabled);
            cfg.set(base + ".replace-default", t.replaceDefault);
            int i = 0;
            for (DropEntry e : t.entries) {
                String p = base + ".drops." + (i++);
                cfg.set(p + ".item", e.item);
                cfg.set(p + ".chance", e.chance);
                cfg.set(p + ".min", e.min);
                cfg.set(p + ".max", e.max);
                cfg.set(p + ".player-kill-only", e.playerKillOnly);
                cfg.set(p + ".looting", e.looting);
            }
        }
        try {
            plugin.getDataFolder().mkdirs();
            cfg.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("drops.yml 저장 실패: " + ex.getMessage());
        }
    }

    /** 서버 시작 시 drops.yml 을 backups 폴더에 복사 (최근 10개만 유지) */
    public void backup() {
        if (!file.exists()) {
            return;
        }
        try {
            File dir = new File(plugin.getDataFolder(), "backups");
            dir.mkdirs();
            String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
            Files.copy(file.toPath(), new File(dir, "drops-" + stamp + ".yml").toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            File[] files = dir.listFiles((d, n) -> n.endsWith(".yml"));
            if (files != null && files.length > 10) {
                Arrays.sort(files, Comparator.comparing(File::getName));
                for (int i = 0; i < files.length - 10; i++) {
                    files[i].delete();
                }
            }
        } catch (IOException ex) {
            plugin.getLogger().warning("백업 실패: " + ex.getMessage());
        }
    }

    public DropTable get(String key) {
        return tables.get(key);
    }

    public DropTable getOrCreate(String key) {
        return tables.computeIfAbsent(key, k -> new DropTable());
    }

    public void put(String key, DropTable table) {
        tables.put(key, table);
    }

    public void remove(String key) {
        tables.remove(key);
    }

    public Map<String, DropTable> all() {
        return Collections.unmodifiableMap(tables);
    }
}
