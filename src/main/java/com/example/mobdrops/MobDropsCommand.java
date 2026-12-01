package com.example.mobdrops;

import com.example.mobdrops.gui.EditorMenu;
import com.example.mobdrops.gui.MainMenu;
import com.example.mobdrops.model.DropTable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public class MobDropsCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBS = List.of("edit", "list", "copy", "multiplier", "reload", "help");

    private final MobDropsPlugin plugin;

    public MobDropsCommand(MobDropsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mobdrops.admin")) {
            sender.sendMessage(plugin.msg("&c권한이 없어요."));
            return true;
        }

        if (args.length == 0) {
            if (sender instanceof Player p) {
                new MainMenu(plugin).open(p);
            } else {
                help(sender);
            }
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "edit" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(plugin.msg("&c게임 안에서만 쓸 수 있어요."));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(plugin.msg("&c사용법: /mobdrops edit <vanilla:ZOMBIE | mythic:이름 | 이름>"));
                    return true;
                }
                String key = MobKeys.resolve(plugin, args[1]);
                if (key == null) {
                    sender.sendMessage(plugin.msg("&c그런 몹을 찾을 수 없어요: " + args[1]));
                    return true;
                }
                new EditorMenu(plugin, key, new MainMenu(plugin)).open(p);
            }
            case "list" -> {
                if (plugin.store().all().isEmpty()) {
                    sender.sendMessage(plugin.msg("&7등록된 드랍 테이블이 없어요."));
                } else {
                    sender.sendMessage(plugin.msg("&a등록된 드랍 테이블 (" + plugin.store().all().size() + "개)"));
                    plugin.store().all().forEach((k, t) -> sender.sendMessage(
                            com.example.mobdrops.gui.Gui.c("&7 - &f" + k + " &8(" + t.entries.size() + "개"
                                    + (t.enabled ? "" : ", 비활성") + ")")));
                }
            }
            case "copy" -> {
                if (args.length < 3) {
                    sender.sendMessage(plugin.msg("&c사용법: /mobdrops copy <원본> <대상>"));
                    return true;
                }
                String from = MobKeys.resolve(plugin, args[1]);
                String to = MobKeys.resolve(plugin, args[2]);
                if (from == null || to == null) {
                    sender.sendMessage(plugin.msg("&c몹 이름을 찾을 수 없어요."));
                    return true;
                }
                DropTable src = plugin.store().get(from);
                if (src == null) {
                    sender.sendMessage(plugin.msg("&c'" + from + "' 에는 드랍 테이블이 없어요."));
                    return true;
                }
                plugin.store().put(to, src.copy());
                plugin.store().save();
                sender.sendMessage(plugin.msg("&a" + from + " → " + to + " 로 복사했어요."));
            }
            case "multiplier" -> {
                if (args.length < 2) {
                    sender.sendMessage(plugin.msg("&7현재 전역 확률 배율: &e"
                            + plugin.getConfig().getDouble("global-chance-multiplier", 1.0) + "x"));
                    return true;
                }
                try {
                    double v = Double.parseDouble(args[1]);
                    if (v < 0 || v > 100) {
                        throw new NumberFormatException();
                    }
                    plugin.getConfig().set("global-chance-multiplier", v);
                    plugin.saveConfig();
                    sender.sendMessage(plugin.msg("&a전역 확률 배율을 &e" + v + "x &a로 설정했어요."));
                } catch (NumberFormatException ex) {
                    sender.sendMessage(plugin.msg("&c0 ~ 100 사이의 숫자를 입력해 주세요."));
                }
            }
            case "reload" -> {
                plugin.reload();
                sender.sendMessage(plugin.msg("&a설정과 드랍 테이블을 다시 불러왔어요."));
            }
            default -> help(sender);
        }
        return true;
    }

    private void help(CommandSender s) {
        s.sendMessage(plugin.msg("&6명령어 도움말"));
        s.sendMessage(com.example.mobdrops.gui.Gui.c("&e/mobdrops &7- GUI 열기"));
        s.sendMessage(com.example.mobdrops.gui.Gui.c("&e/mobdrops edit <몹> &7- 해당 몹 편집 바로 열기"));
        s.sendMessage(com.example.mobdrops.gui.Gui.c("&e/mobdrops list &7- 등록된 테이블 목록"));
        s.sendMessage(com.example.mobdrops.gui.Gui.c("&e/mobdrops copy <원본> <대상> &7- 드랍 테이블 복사"));
        s.sendMessage(com.example.mobdrops.gui.Gui.c("&e/mobdrops multiplier [값] &7- 전역 확률 배율 (이벤트용)"));
        s.sendMessage(com.example.mobdrops.gui.Gui.c("&e/mobdrops reload &7- 다시 불러오기"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("mobdrops.admin")) {
            return List.of();
        }
        if (args.length == 1) {
            String pre = args[0].toLowerCase(Locale.ROOT);
            return SUBS.stream().filter(s -> s.startsWith(pre)).toList();
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("edit") && args.length == 2 || sub.equals("copy") && args.length <= 3) {
            String pre = args[args.length - 1].toLowerCase(Locale.ROOT);
            Set<String> keys = new TreeSet<>(plugin.store().all().keySet());
            for (String n : plugin.mythic().getMobNames()) {
                keys.add(MobKeys.mythic(n));
            }
            for (EntityType t : MobKeys.vanillaTypes()) {
                keys.add(MobKeys.vanilla(t));
            }
            List<String> out = new ArrayList<>();
            for (String k : keys) {
                if (k.toLowerCase(Locale.ROOT).startsWith(pre)) {
                    out.add(k);
                }
            }
            return out;
        }
        return List.of();
    }
}
