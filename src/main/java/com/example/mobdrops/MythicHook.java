package com.example.mobdrops;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * MythicMobs 5.x 연동. 컴파일 시 MythicMobs 의존성이 필요 없도록 리플렉션을 사용합니다.
 * - 몹 식별: MythicBukkit.inst().getMobManager().getActiveMob(UUID)
 * - 몹 목록: getMobNames() + Mobs / Packs 폴더 yml 스캔(보완용)
 */
public class MythicHook {

    private final MobDropsPlugin plugin;
    private boolean available;
    private boolean warned;
    private Object mobManager;
    private Method getActiveMob;
    private Method getMobNames;
    private Method mobTypeMethod;

    public MythicHook(MobDropsPlugin plugin) {
        this.plugin = plugin;
        refresh();
    }

    public boolean isInstalled() {
        return Bukkit.getPluginManager().getPlugin("MythicMobs") != null;
    }

    public boolean isAvailable() {
        return available;
    }

    public void refresh() {
        available = false;
        mobTypeMethod = null;
        if (!isInstalled()) {
            return;
        }
        try {
            Class<?> cls = Class.forName("io.lumine.mythic.bukkit.MythicBukkit");
            Object inst = cls.getMethod("inst").invoke(null);
            mobManager = cls.getMethod("getMobManager").invoke(inst);
            getActiveMob = mobManager.getClass().getMethod("getActiveMob", UUID.class);
            try {
                getMobNames = mobManager.getClass().getMethod("getMobNames");
            } catch (NoSuchMethodException ignored) {
                getMobNames = null;
            }
            available = true;
        } catch (Throwable t) {
            plugin.getLogger().warning("MythicMobs API 연결 실패 (5.x 버전인지 확인하세요): " + t);
        }
    }

    /** 이 엔티티가 Mythic 몹이면 내부 이름, 아니면 null */
    public String getMythicId(Entity entity) {
        if (!available) {
            return null;
        }
        try {
            Object opt = getActiveMob.invoke(mobManager, entity.getUniqueId());
            if (opt instanceof Optional<?> o && o.isPresent()) {
                Object am = o.get();
                if (mobTypeMethod == null) {
                    mobTypeMethod = am.getClass().getMethod("getMobType");
                }
                Object r = mobTypeMethod.invoke(am);
                if (r == null) {
                    return null;
                }
                if (r instanceof String s) {
                    return s;
                }
                return String.valueOf(r.getClass().getMethod("getInternalName").invoke(r));
            }
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                plugin.getLogger().warning("Mythic 몹 식별 중 오류 (한 번만 표시): " + t);
            }
        }
        return null;
    }

    /** 서버에 등록된 Mythic 몹 이름 전체 */
    public Set<String> getMobNames() {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (!isInstalled()) {
            return names;
        }
        if (available && getMobNames != null) {
            try {
                Object r = getMobNames.invoke(mobManager);
                if (r instanceof Collection<?> c) {
                    for (Object o : c) {
                        names.add(String.valueOf(o));
                    }
                }
            } catch (Throwable ignored) {
                // 아래 파일 스캔으로 보완
            }
        }
        Plugin mm = Bukkit.getPluginManager().getPlugin("MythicMobs");
        if (mm != null) {
            File base = mm.getDataFolder();
            scan(new File(base, "Mobs"), names);
            File[] packs = new File(base, "Packs").listFiles(File::isDirectory);
            if (packs != null) {
                for (File pack : packs) {
                    scan(new File(pack, "Mobs"), names);
                }
            }
        }
        return names;
    }

    private void scan(File dir, Set<String> out) {
        if (!dir.isDirectory()) {
            return;
        }
        try (Stream<Path> s = Files.walk(dir.toPath())) {
            s.filter(p -> p.toString().toLowerCase().endsWith(".yml")).forEach(p -> {
                YamlConfiguration y = YamlConfiguration.loadConfiguration(p.toFile());
                out.addAll(y.getKeys(false));
            });
        } catch (Exception ignored) {
            // 무시
        }
    }
}
