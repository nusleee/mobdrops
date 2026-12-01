package com.example.mobdrops;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** "vanilla:ZOMBIE" / "mythic:Name" 형식의 몹 키 도우미 */
public final class MobKeys {

    private MobKeys() {
    }

    public static String vanilla(EntityType type) {
        return "vanilla:" + type.name();
    }

    public static String mythic(String name) {
        return "mythic:" + name;
    }

    public static boolean isMythic(String key) {
        return key.startsWith("mythic:");
    }

    public static String name(String key) {
        int i = key.indexOf(':');
        return i < 0 ? key : key.substring(i + 1);
    }

    /** 드랍 설정이 의미 있는 바닐라 생명체 목록 */
    public static List<EntityType> vanillaTypes() {
        List<EntityType> list = new ArrayList<>();
        for (EntityType t : EntityType.values()) {
            if (t == EntityType.PLAYER || t == EntityType.ARMOR_STAND || t == EntityType.UNKNOWN) {
                continue;
            }
            Class<?> c = t.getEntityClass();
            if (c != null && LivingEntity.class.isAssignableFrom(c)) {
                list.add(t);
            }
        }
        list.sort(Comparator.comparing(EntityType::name));
        return list;
    }

    public static Material icon(String key) {
        if (isMythic(key)) {
            return Material.WITHER_SKELETON_SKULL;
        }
        String n = name(key).toUpperCase(Locale.ROOT);
        if (n.equals("MUSHROOM_COW")) {
            n = "MOOSHROOM";
        }
        Material m = Material.matchMaterial(n + "_SPAWN_EGG");
        return m != null ? m : Material.PAPER;
    }

    /** 사용자가 입력한 문자열을 정식 키로 변환 (못 찾으면 null) */
    public static String resolve(MobDropsPlugin plugin, String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        String lower = input.toLowerCase(Locale.ROOT);
        if (lower.startsWith("vanilla:")) {
            return vanillaKey(input.substring(8));
        }
        if (lower.startsWith("mythic:")) {
            return mythicKey(plugin, input.substring(7));
        }
        String m = mythicKey(plugin, input);
        return m != null ? m : vanillaKey(input);
    }

    private static String vanillaKey(String n) {
        try {
            return "vanilla:" + EntityType.valueOf(n.toUpperCase(Locale.ROOT)).name();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String mythicKey(MobDropsPlugin plugin, String n) {
        for (String name : plugin.mythic().getMobNames()) {
            if (name.equalsIgnoreCase(n)) {
                return "mythic:" + name;
            }
        }
        return null;
    }
}
