package com.example.mobdrops;

import com.example.mobdrops.model.DropTable;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 몹 사망 시 드랍 테이블 적용.
 * - LOWEST: MythicMobs 가 몹 정보를 지우기 전에 어떤 몹인지 미리 확인
 * - HIGHEST: 다른 플러그인 처리가 끝난 뒤 드랍을 추가/교체
 */
public class DropListener implements Listener {

    private final MobDropsPlugin plugin;
    private final Map<UUID, String> pending = new HashMap<>();

    public DropListener(MobDropsPlugin plugin) {
        this.plugin = plugin;
    }

    public void clear() {
        pending.clear();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeathEarly(EntityDeathEvent e) {
        LivingEntity ent = e.getEntity();
        if (ent instanceof Player) {
            return;
        }
        String mythicId = plugin.mythic().getMythicId(ent);
        String key = mythicId != null ? MobKeys.mythic(mythicId) : MobKeys.vanilla(ent.getType());
        if (plugin.store().get(key) != null) {
            pending.put(ent.getUniqueId(), key);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(EntityDeathEvent e) {
        LivingEntity ent = e.getEntity();
        String key = pending.remove(ent.getUniqueId());
        if (key == null) {
            return;
        }
        DropTable table = plugin.store().get(key);
        if (table == null || !table.enabled) {
            return;
        }
        Player killer = ent.getKiller();
        int looting = 0;
        if (killer != null) {
            looting = killer.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.LOOT_BONUS_MOBS);
        }
        if (table.replaceDefault) {
            e.getDrops().clear();
        }
        e.getDrops().addAll(table.roll(plugin.context(looting, killer != null)));
    }
}
