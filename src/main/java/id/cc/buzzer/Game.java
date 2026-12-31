package id.cc.buzzer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Game {
    public static final String[] TEAMS = {"merah", "biru", "kuning", "hijau"};
    private static final String[] COLORS = {"red", "blue", "yellow", "green"};
    private static final int[] RGB = {0xE53935, 0x1E88E5, 0xFDD835, 0x43A047};

    static final String[] names = {"REGU MERAH", "REGU BIRU", "REGU KUNING", "REGU HIJAU"};
    static final int[] score = new int[4];
    static int duration = 10;
    static int penalty = 50;

    private static boolean open;
    private static int question;
    private static int winner = -1;
    private static int timer;
    private static long openedAt;
    private static final boolean[] locked = new boolean[4];
    private static final List<Integer> order = new ArrayList<>();
    private static int cleanup;

    private Game() {}

    static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private static String text(String value, String color) {
        String safe = value.replace("\\", "").replace("\"", "");
        return "{\"text\":\"" + safe + "\",\"color\":\"" + color + "\",\"bold\":true}";
    }

    static void title(MinecraftServer s, String main, String color, String sub) {
        run(s, "title @a times 5 40 10");
        run(s, "title @a subtitle " + text(sub, "white"));
        run(s, "title @a title " + text(main, color));
    }

    static void actionbar(MinecraftServer s, String target, String msg, String color) {
        run(s, "title " + target + " actionbar " + text(msg, color));
    }

    private static void say(MinecraftServer s, String msg, String color) {
        run(s, "tellraw @a " + text(msg, color));
    }

    static void sound(MinecraftServer s, String id) {
        run(s, "execute as @a at @s run playsound " + id + " master @s ~ ~ ~ 1 1");
    }

    private static void bar(MinecraftServer s, String label, String color, int value, int max) {
        run(s, "bossbar add ccbuzzer:bar \"Cerdas Cermat\"");
        run(s, "bossbar set ccbuzzer:bar name " + text(label, "white"));
        run(s, "bossbar set ccbuzzer:bar color " + color);
        run(s, "bossbar set ccbuzzer:bar max " + Math.max(1, max));
        run(s, "bossbar set ccbuzzer:bar value " + value);
        run(s, "bossbar set ccbuzzer:bar players @a");
    }

    static void board(MinecraftServer s) {
        run(s, "scoreboard objectives add cc_skor dummy");
        run(s, "scoreboard objectives modify cc_skor displayname " + text("★ CERDAS CERMAT ★", "gold"));
        run(s, "scoreboard objectives setdisplay sidebar cc_skor");
        for (int i = 0; i < 4; i++) {
            run(s, "scoreboard players set " + TEAMS[i] + " cc_skor " + score[i]);
            run(s, "scoreboard players display name " + TEAMS[i] + " cc_skor " + text(names[i], COLORS[i]));
        }
    }

    /** Pertanyaan baru: dibacakan juri, buzzer langsung aktif. */
    static void start(MinecraftServer s) {
        question++;
        for (int i = 0; i < 4; i++) locked[i] = false;
        openBuzzers(s);
        board(s);
        title(s, "PERTANYAAN " + question, "gold", "Dengarkan... tekan buzzer!");
        sound(s, "ccbuzzer:mulai");
    }

    private static void openBuzzers(MinecraftServer s) {
        open = true;
        winner = -1;
        timer = 0;
        order.clear();
        openedAt = System.currentTimeMillis();
        bar(s, "Pertanyaan " + question + " - BUZZER AKTIF", "green", 1, 1);
    }

    static boolean buzz(MinecraftServer s, int team, String player, ServerLevel level, BlockPos pos) {
        if (locked[team]) {
            actionbar(s, player, "Regu kamu sudah menjawab salah!", "red");
            return false;
        }
        if (!open) {
            if (winner >= 0 && winner != team && !order.contains(team)) {
                order.add(team);
                say(s, "#" + (order.size() + 1) + " " + names[team] + " (" + player + ") " + elapsed(), "gray");
            } else {
                actionbar(s, player, "Buzzer belum dibuka!", "gray");
            }
            return false;
        }
        open = false;
        winner = team;
        timer = duration * 20;
        title(s, names[team], COLORS[team], player + " tercepat! (" + elapsed() + ")");
        sound(s, "ccbuzzer:buzz");
        String dim = level.dimension().identifier().toString();
        run(s, "execute in " + dim + " run particle minecraft:dust{color:" + RGB[team] + ",scale:2.0} "
                + (pos.getX() + 0.5) + " " + (pos.getY() + 1.2) + " " + (pos.getZ() + 0.5)
                + " 0.6 0.8 0.6 0 120 force");
        bar(s, names[team] + " menjawab!", COLORS[team], timer, timer);
        return true;
    }

    private static String elapsed() {
        return String.format(Locale.US, "%.2f detik", (System.currentTimeMillis() - openedAt) / 1000.0);
    }

    static void juri(MinecraftServer s, String aksi) {
        switch (aksi) {
            case "mulai" -> start(s);
            case "benar" -> correct(s, 100);
            default -> wrong(s);
        }
    }

    static void correct(MinecraftServer s, int points) {
        if (winner < 0) return;
        int team = winner;
        score[team] += points;
        winner = -1;
        timer = 0;
        board(s);
        title(s, "BENAR!", "green", names[team] + " +" + points);
        sound(s, "ccbuzzer:benar");
        bar(s, names[team] + " +" + points, "green", 1, 1);
        fireworks(s, team);
    }

    static void wrong(MinecraftServer s) {
        if (winner < 0) return;
        int team = winner;
        locked[team] = true;
        score[team] -= penalty;
        board(s);
        title(s, "SALAH!", "red", names[team] + " -" + penalty);
        sound(s, "ccbuzzer:salah");
        boolean anyLeft = false;
        for (boolean l : locked) anyLeft |= !l;
        if (anyLeft) {
            openBuzzers(s);
            say(s, "Buzzer dibuka lagi untuk regu lain!", "yellow");
        } else {
            close(s);
        }
    }

    static void close(MinecraftServer s) {
        open = false;
        winner = -1;
        timer = 0;
        bar(s, "Buzzer ditutup", "white", 1, 1);
    }

    static void finish(MinecraftServer s) {
        close(s);
        int best = score[0];
        for (int v : score) best = Math.max(best, v);
        List<String> champions = new ArrayList<>();
        int first = -1;
        for (int i = 0; i < 4; i++) {
            if (score[i] == best) {
                champions.add(names[i]);
                if (first < 0) first = i;
                fireworks(s, i);
            }
        }
        title(s, champions.size() > 1 ? "SERI!" : "JUARA 1", "gold", String.join(" & ", champions) + " - " + best + " poin");
        sound(s, "ccbuzzer:juara");
    }

    static void reset(MinecraftServer s) {
        close(s);
        question = 0;
        for (int i = 0; i < 4; i++) score[i] = 0;
        board(s);
        run(s, "bossbar remove ccbuzzer:bar");
    }

    private static void fireworks(MinecraftServer s, int team) {
        String rocket = "summon minecraft:firework_rocket ~%d ~1 ~ {LifeTime:18,FireworksItem:{id:\"minecraft:firework_rocket\",count:1,"
                + "components:{\"minecraft:fireworks\":{explosions:[{shape:\"large_ball\",colors:[I;" + RGB[team] + "],has_twinkle:true}]}}}}";
        for (int dx : new int[]{-2, 2}) {
            run(s, "execute at @a[gamemode=!creative] run " + String.format(rocket, dx));
        }
    }

    static void tick(MinecraftServer s) {
        if (timer > 0) {
            timer--;
            run(s, "bossbar set ccbuzzer:bar value " + timer);
            if (timer > 0 && timer % 20 == 0 && timer <= 100) {
                sound(s, "ccbuzzer:tik");
                actionbar(s, "@a", String.valueOf(timer / 20), "red");
            }
            if (timer == 0) {
                title(s, "WAKTU HABIS!", "red", "Juri, tentukan: benar atau salah");
                sound(s, "ccbuzzer:salah");
            }
        }
        if (++cleanup >= 20) {
            cleanup = 0;
            run(s, "tag @e[type=minecraft:interaction,tag=cc_seat] add cc_empty");
            run(s, "execute as @e[tag=cc_empty] on passengers on vehicle run tag @s remove cc_empty");
            run(s, "kill @e[tag=cc_empty]");
        }
    }
}
