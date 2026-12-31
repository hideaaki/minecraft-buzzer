package id.cc.buzzer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

import java.util.Arrays;
import java.util.function.Consumer;

import static net.minecraft.commands.Commands.LEVEL_GAMEMASTERS;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.hasPermission;
import static net.minecraft.commands.Commands.literal;

public final class Commands3 {
    private Commands3() {}

    private static int act(CommandContext<CommandSourceStack> c, Consumer<MinecraftServer> action) {
        action.accept(c.getSource().getServer());
        return 1;
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("cc").requires(hasPermission(LEVEL_GAMEMASTERS))
            .then(literal("mulai").executes(c -> act(c, Game::start)))
            .then(literal("benar").executes(c -> act(c, s -> Game.correct(s, 100)))
                .then(argument("poin", IntegerArgumentType.integer(1, 10000))
                    .executes(c -> act(c, s -> Game.correct(s, IntegerArgumentType.getInteger(c, "poin"))))))
            .then(literal("salah").executes(c -> act(c, Game::wrong)))
            .then(literal("tutup").executes(c -> act(c, Game::close)))
            .then(literal("juara").executes(c -> act(c, Game::finish)))
            .then(literal("reset").executes(c -> act(c, Game::reset)))
            .then(literal("waktu").then(argument("detik", IntegerArgumentType.integer(3, 120))
                .executes(c -> act(c, s -> Game.duration = IntegerArgumentType.getInteger(c, "detik")))))
            .then(literal("minus").then(argument("poin", IntegerArgumentType.integer(0, 10000))
                .executes(c -> act(c, s -> Game.penalty = IntegerArgumentType.getInteger(c, "poin")))))
            .then(literal("nama").then(argument("regu", StringArgumentType.word())
                .then(argument("nama", StringArgumentType.greedyString()).executes(c -> act(c, s -> {
                    int i = Arrays.asList(Game.TEAMS).indexOf(StringArgumentType.getString(c, "regu"));
                    if (i >= 0) {
                        Game.names[i] = StringArgumentType.getString(c, "nama");
                        Game.board(s);
                    }
                })))))
            .then(literal("skor").then(argument("regu", StringArgumentType.word())
                .then(argument("tambah", IntegerArgumentType.integer()).executes(c -> act(c, s -> {
                    int i = Arrays.asList(Game.TEAMS).indexOf(StringArgumentType.getString(c, "regu"));
                    if (i >= 0) {
                        Game.score[i] += IntegerArgumentType.getInteger(c, "tambah");
                        Game.board(s);
                    }
                })))))
            .then(literal("kit").executes(c -> {
                String p = c.getSource().getPlayerOrException().getScoreboardName();
                MinecraftServer s = c.getSource().getServer();
                for (String item : new String[]{"meja 16", "kursi 16", "buzzer_merah", "buzzer_biru",
                        "buzzer_kuning", "buzzer_hijau", "juri_mulai", "juri_benar", "juri_salah"}) {
                    Game.run(s, "give " + p + " ccbuzzer:" + item);
                }
                return 1;
            }))
            .then(literal("arena").executes(c -> {
                CommandSourceStack src = c.getSource();
                Arena.build(src.getServer(), src.getLevel().dimension().identifier().toString(),
                        BlockPos.containing(src.getPosition()));
                Game.board(src.getServer());
                return 1;
            })));
    }
}
