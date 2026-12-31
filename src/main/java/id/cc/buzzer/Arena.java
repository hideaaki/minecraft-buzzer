package id.cc.buzzer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

/** Studio cerdas cermat. Juri berdiri di titik o, peserta di utara. */
public final class Arena {
    private Arena() {}

    static void build(MinecraftServer s, String dim, BlockPos o) {
        String in = "execute in " + dim + " positioned " + o.getX() + " " + o.getY() + " " + o.getZ() + " run ";
        java.util.function.Consumer<String> r = cmd -> Game.run(s, in + cmd);
        r.accept("fill ~-10 ~ ~-14 ~10 ~7 ~2 minecraft:air");
        r.accept("fill ~-10 ~-1 ~-14 ~10 ~-1 ~2 minecraft:dark_oak_planks");
        r.accept("fill ~-9 ~-1 ~-7 ~9 ~-1 ~-5 minecraft:red_wool");
        // dinding, papan tulis, lampu
        r.accept("fill ~-10 ~ ~-14 ~10 ~6 ~-14 minecraft:stripped_spruce_wood");
        r.accept("fill ~-6 ~2 ~-14 ~6 ~5 ~-14 minecraft:dark_oak_planks");
        r.accept("fill ~-5 ~3 ~-14 ~5 ~4 ~-14 minecraft:green_concrete");
        r.accept("fill ~-10 ~6 ~-13 ~10 ~6 ~-13 minecraft:sea_lantern");
        r.accept("kill @e[type=minecraft:text_display,tag=cc_judul,distance=..30]");
        r.accept("summon minecraft:text_display ~0.5 ~3.3 ~-12.9 {Tags:[\"cc_judul\"],background:0,shadow:true,"
                + "text:{text:\"CERDAS CERMAT\",color:\"gold\",bold:true},transformation:{left_rotation:[0f,0f,0f,1f],"
                + "right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[4f,4f,4f]}}");
        String[] wool = {"red", "blue", "yellow", "lime"};
        for (int i = 0; i < 4; i++) {
            int x = -6 + i * 4;
            r.accept("fill ~" + (x - 1) + " ~-1 ~-11 ~" + (x + 1) + " ~-1 ~-9 minecraft:" + wool[i] + "_concrete");
            for (int d = -1; d <= 1; d++) {
                r.accept("setblock ~" + (x + d) + " ~ ~-9 ccbuzzer:meja[facing=north]");
                r.accept("setblock ~" + (x + d) + " ~ ~-10 ccbuzzer:kursi[facing=south]");
            }
            r.accept("setblock ~" + x + " ~1 ~-9 ccbuzzer:buzzer_" + Game.TEAMS[i]);
        }
        String[] juri = {"mulai", "benar", "salah"};
        for (int d = -1; d <= 1; d++) {
            r.accept("setblock ~" + d + " ~ ~-2 ccbuzzer:meja[facing=south]");
            r.accept("setblock ~" + d + " ~1 ~-2 ccbuzzer:juri_" + juri[d + 1]);
        }
        r.accept("setblock ~ ~ ~-1 ccbuzzer:kursi[facing=north]");
    }
}
