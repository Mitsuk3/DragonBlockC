package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.rede.Rede;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;

/** /jrmc status | raca <raca> | melhorar <atributo> <qtd> | tp dar <qtd> (admin) */
public class CoreComandos {

    public static void registrar(CommandDispatcher<CommandSource> d) {
        LiteralArgumentBuilder<CommandSource> raiz = Commands.literal("jrmc");
        raiz.then(Commands.literal("status").executes(CoreComandos::status));

        LiteralArgumentBuilder<CommandSource> raca = Commands.literal("raca");
        for (Raca r : Raca.values()) {
            raca.then(Commands.literal(r.chave).executes(c -> escolherRaca(c, r)));
        }
        raiz.then(raca);

        LiteralArgumentBuilder<CommandSource> mel = Commands.literal("melhorar");
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) {
            final int idx = i;
            mel.then(Commands.literal(CoreDados.ATRIBUTOS[i]).then(Commands.argument("quantidade", LongArgumentType.longArg(1))
                    .executes(c -> melhorar(c, idx))));
        }
        raiz.then(mel);

        raiz.then(Commands.literal("tp").requires(s -> s.hasPermissionLevel(2))
                .then(Commands.literal("dar").then(Commands.argument("quantidade", LongArgumentType.longArg(1))
                        .executes(CoreComandos::darTp))));
        raiz.then(Commands.literal("lugares").executes(CoreComandos::lugares));
        raiz.then(Commands.literal("reviver").requires(s -> s.hasPermissionLevel(2)).executes(c -> {
            ServerPlayerEntity p = c.getSource().asPlayer();
            if (CoreDados.morto(p)) com.jinryuu.dragonblockc.mundo.Morte.reviver(p);
            return 1;
        }));
        d.register(raiz);
    }

    private static void msg(CommandContext<CommandSource> c, String t) {
        c.getSource().sendFeedback(new StringTextComponent(t), false);
    }

    private static int status(CommandContext<CommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().asPlayer();
        int r = CoreDados.raca(p);
        msg(c, "Raça: " + (r < 0 ? "(escolha com /jrmc raca <raça>)" : Raca.porIndice(r).chave)
                + " | TP: " + CoreDados.tp(p) + " | Liberação: " + CoreDados.lib(p) + "%");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) {
            sb.append(CoreDados.ATRIBUTOS_NOME[i]).append(": ").append(CoreDados.attr(p, i)).append("  ");
        }
        msg(c, sb.toString());
        msg(c, "Ki: " + CoreDados.ki(p) + "/" + CoreRegras.kiMax(p));
        return 1;
    }

    /** Onde estao as construcoes ja encontradas neste mundo. */
    private static int lugares(CommandContext<CommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().asPlayer();
        com.jinryuu.dragonblockc.mundo.Lugares l = com.jinryuu.dragonblockc.mundo.Lugares.obter(p.getServerWorld());
        for (com.jinryuu.dragonblockc.mundo.Lugares.Tipo t : com.jinryuu.dragonblockc.mundo.Lugares.Tipo.values()) {
            net.minecraft.util.math.BlockPos o = l.onde(t);
            if (o == null) continue;
            if (t == com.jinryuu.dragonblockc.mundo.Lugares.Tipo.KAMI) o = new net.minecraft.util.math.BlockPos(77, 217, 42);
            c.getSource().sendFeedback(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.lugar." + t.id).appendText(": " + o.getX() + " " + o.getY() + " " + o.getZ()), false);
        }
        return 1;
    }

    private static int escolherRaca(CommandContext<CommandSource> c, Raca r) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().asPlayer();
        if (CoreDados.racaEscolhida(p) && !c.getSource().hasPermissionLevel(2)) {
            msg(c, "Você já escolheu sua raça. Só administradores podem trocar.");
            return 0;
        }
        CoreDados.setRaca(p, r.ordinal());
        CoreRegras.aplicarVida(p);
        CoreDados.setKi(p, CoreRegras.kiMax(p));
        Rede.sincronizar(p);
        msg(c, "Raça escolhida: " + r.chave);
        return 1;
    }

    private static int melhorar(CommandContext<CommandSource> c, int i) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().asPlayer();
        long qtd = LongArgumentType.getLong(c, "quantidade");
        long custo = CoreRegras.custoMelhoria(CoreDados.attr(p, i), qtd);
        long tp = CoreDados.tp(p);
        if (custo > tp) {
            msg(c, "TP insuficiente: custa " + (custo == Long.MAX_VALUE ? "uma quantia enorme" : custo) + " e você tem " + tp + ".");
            return 0;
        }
        CoreDados.setTp(p, tp - custo);
        CoreDados.setAttr(p, i, CoreDados.attr(p, i) + qtd);
        CoreRegras.aplicarVida(p);
        Rede.sincronizar(p);
        msg(c, "+" + qtd + " em " + CoreDados.ATRIBUTOS_NOME[i] + " (custo: " + custo + " TP). Sem limite de pontos.");
        return 1;
    }

    private static int darTp(CommandContext<CommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().asPlayer();
        long q = LongArgumentType.getLong(c, "quantidade");
        CoreDados.setTp(p, CoreDados.tp(p) + q);
        Rede.sincronizar(p);
        msg(c, "+" + q + " TP.");
        return 1;
    }
}
