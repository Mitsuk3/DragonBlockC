package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.mundo.ModNamek;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

import java.util.Map;

/** /dbc esferas espalhar|espalhar_namek|remover|listar, /dbc viajar  e  /dbc npc <nome>|listar  (somente administradores) */
public class ComandosDbc {
    public static void registrar(CommandDispatcher<CommandSource> d) {
        d.register(Commands.literal("dbc").requires(s -> s.hasPermissionLevel(2))
                .then(Commands.literal("esferas")
                        .then(espalharCom("espalhar", false))
                        .then(espalharCom("espalhar_namek", true))
                        .then(Commands.literal("remover").executes(ComandosDbc::remover))
                        .then(Commands.literal("listar").executes(ComandosDbc::listar)))
                .then(Commands.literal("viajar").executes(c -> {
                    ModNamek.agendarViagem(c.getSource().asPlayer());
                    return 1;
                }))
                .then(Commands.literal("npc")
                        .then(Commands.literal("listar").executes(ComandosDbc::listarNpcs))
                        .then(Commands.argument("nome", StringArgumentType.word())
                                .suggests((c, b) -> ISuggestionProvider.suggest(Npcs.nomes().keySet(), b))
                                .executes(ComandosDbc::criarNpc))));
    }

    private static LiteralArgumentBuilder<CommandSource> espalharCom(String nome, boolean namek) {
        return Commands.literal(nome).executes(c -> espalhar(c, 500, namek))
                .then(Commands.argument("raio", IntegerArgumentType.integer(50, 20000))
                        .executes(c -> espalhar(c, IntegerArgumentType.getInteger(c, "raio"), namek)));
    }

    private static int criarNpc(CommandContext<CommandSource> c) {
        String id = StringArgumentType.getString(c, "nome");
        String nome = Npcs.nomes().get(id);
        if (nome == null) {
            c.getSource().sendFeedback(new StringTextComponent("NPC desconhecido. Use /dbc npc listar."), false);
            return 0;
        }
        ServerWorld mundo = c.getSource().getWorld();
        LutadorEntity e = ModEntidades.LUTADOR.get().create(mundo);
        if (e == null) return 0;
        Vec3d pos = c.getSource().getPos();
        e.setLocationAndAngles(pos.x, pos.y, pos.z, mundo.rand.nextFloat() * 360.0f, 0.0f);
        e.setSkin(id);
        e.setCustomName(new StringTextComponent(nome));
        mundo.addEntity(e);
        c.getSource().sendFeedback(new StringTextComponent(nome + " apareceu."), true);
        return 1;
    }

    private static int listarNpcs(CommandContext<CommandSource> c) {
        c.getSource().sendFeedback(new StringTextComponent(Npcs.nomes().size() + " NPCs: " + String.join(", ", Npcs.nomes().keySet())), false);
        return 1;
    }

    private static int remover(CommandContext<CommandSource> c) {
        int n = EsferasMundo.removerTodas(c.getSource().getWorld());
        c.getSource().sendFeedback(new StringTextComponent(n + " esferas removidas."), true);
        return n;
    }

    private static int listar(CommandContext<CommandSource> c) {
        ServerWorld mundo = c.getSource().getWorld();
        for (Map.Entry<Long, Integer> e : BolasDragaoDados.obter(mundo).todas().entrySet()) {
            BlockPos p = BlockPos.fromLong(e.getKey());
            c.getSource().sendFeedback(new StringTextComponent(BolasDragaoDados.estrelas(e.getValue()) + "★" + (BolasDragaoDados.ehPedra(e.getValue()) ? " (pedra)" : "") + " em " + p.getX() + " " + p.getY() + " " + p.getZ()), false);
        }
        return 1;
    }

    private static int espalhar(CommandContext<CommandSource> c, int raio, boolean namek) {
        ServerWorld mundo = c.getSource().getWorld();
        EsferasMundo.removerTodas(mundo);
        BolasDragaoDados.obter(mundo).marcarGeradas();
        int colocadas = EsferasMundo.espalhar(mundo, new BlockPos(c.getSource().getPos()), raio, namek ? "namek_dragon_ball" : "dragon_ball");
        c.getSource().sendFeedback(new StringTextComponent(colocadas + " Esferas do Dragão espalhadas num raio de " + raio
                + " blocos. Use o Radar para encontrá-las."), true);
        return colocadas;
    }
}
