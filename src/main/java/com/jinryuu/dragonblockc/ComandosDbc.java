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
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraft.world.dimension.DimensionType;
import com.jinryuu.dragonblockc.mundo.Lugares;
import com.jinryuu.dragonblockc.mundo.ModMundos;
import net.minecraft.world.server.ServerWorld;

import java.util.Map;

/** /dbc esferas espalhar|espalhar_namek|remover|listar, /dbc viajar  e  /dbc npc <nome>|listar  (somente administradores) */
public class ComandosDbc {
    public static void registrar(CommandDispatcher<CommandSource> d) {
        d.register(Commands.literal("dbc")
                .then(Commands.literal("loc").executes(ComandosDbc::locTodos)
                        .then(Commands.argument("lugar", StringArgumentType.word()).suggests((c, b) -> {
                            java.util.List<String> l = new java.util.ArrayList<>();
                            for (Ponto q : PONTOS) l.add(q.id);
                            l.add("rochoso"); l.add("planicie");
                            return ISuggestionProvider.suggest(l, b);
                        }).executes(ComandosDbc::loc)))
                .then(Commands.literal("locations").executes(ComandosDbc::locTodos))
                .then(Commands.literal("saga").requires(s -> s.hasPermissionLevel(2))
                        .then(Commands.argument("trilha", IntegerArgumentType.integer(0, 4)).then(Commands.argument("missao", IntegerArgumentType.integer(0, 200)).executes(ComandosDbc::saga))))
                .then(Commands.literal("esferas").requires(s -> s.hasPermissionLevel(2))
                        .then(espalharCom("espalhar", false))
                        .then(espalharCom("espalhar_namek", true))
                        .then(Commands.literal("remover").executes(ComandosDbc::remover))
                        .then(Commands.literal("listar").executes(ComandosDbc::listar)))
                .then(Commands.literal("viajar").requires(s -> s.hasPermissionLevel(2)).executes(c -> {
                    ModNamek.agendarViagem(c.getSource().asPlayer());
                    return 1;
                }))
                .then(Commands.literal("npc").requires(s -> s.hasPermissionLevel(2))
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

    // ------------------------------------------------------------------ /dbc loc

    /** Tudo o que se pode localizar. mundo: terra, namek, alem, tempo, nulo. */
    private static class Ponto {
        final String id, mundo; final Lugares.Tipo tipo; final int x, y, z;
        Ponto(String id, String mundo, Lugares.Tipo tipo, int x, int y, int z) { this.id = id; this.mundo = mundo; this.tipo = tipo; this.x = x; this.y = y; this.z = z; }
    }
    private static final Ponto[] PONTOS = {
            new Ponto("kami", "terra", null, 86, 217, 50), new Ponto("torre_karin", "terra", null, 77, 127, 40),
            new Ponto("casa_kame", "terra", Lugares.Tipo.CASA_KAME, 0, 1, 0), new Ponto("casa_goku", "terra", Lugares.Tipo.CASA_GOKU, 0, 1, 0),
            new Ponto("arena_cell", "terra", Lugares.Tipo.ARENA_CELL, 0, 1, 0), new Ponto("nave_babidi", "terra", Lugares.Tipo.NAVE_BABIDI, 0, 1, 0),
            new Ponto("nave_freeza", "namek", Lugares.Tipo.NAVE_FREEZA, 0, 1, 0), new Ponto("casa_patriarca", "namek", Lugares.Tipo.CASA_PATRIARCA, 0, 1, 0),
            new Ponto("vila_namek", "namek", Lugares.Tipo.VILA_NAMEK, 0, 1, 0),
            new Ponto("alem", "alem", null, 75, 91, 53), new Ponto("kaioh", "alem", null, 107, 116, -3719), new Ponto("inferno", "alem", null, 76, 31, 68),
            new Ponto("tempo", "tempo", null, 55, 36, 48),
            new Ponto("nulo", "nulo", null, 73, 129, 108), new Ponto("expo", "nulo", null, 387, 82, 72), new Ponto("zeno", "nulo", null, 179, 158, 71)};

    private static DimensionType dimensao(String m) {
        switch (m) {
            case "namek": return ModNamek.tipo();
            case "alem": return ModMundos.tipoAlem();
            case "tempo": return ModMundos.tipoTempo();
            case "nulo": return ModMundos.tipoNulo();
            default: return DimensionType.OVERWORLD;
        }
    }

    /** null se as construcoes estiverem desligadas na config. */
    public static BlockPos achar(net.minecraft.server.MinecraftServer s, String id) {
        for (Ponto p : PONTOS) {
            if (!p.id.equals(id)) continue;
            if (p.tipo == null) return new BlockPos(p.x, p.y, p.z);
            ServerWorld m = s.getWorld(dimensao(p.mundo));
            Lugares l = Lugares.obter(m);
            if (com.jinryuu.dragonblockc.Config.CONSTRUCOES.get()) l.planejar(m, 99);
            BlockPos b = l.onde(p.tipo);
            return b == null ? null : b.add(p.x, p.y, p.z);
        }
        return null;
    }

    private static int locTodos(CommandContext<CommandSource> c) {
        c.getSource().sendFeedback(new TranslationTextComponent("dragonblockc.loc.titulo").applyTextStyle(TextFormatting.GOLD), false);
        String antes = "";
        for (Ponto p : PONTOS) {
            if (!p.mundo.equals(antes)) c.getSource().sendFeedback(new TranslationTextComponent("dragonblockc.loc.mundo." + p.mundo).applyTextStyle(TextFormatting.AQUA), false);
            antes = p.mundo;
            mostrar(c, p);
        }
        for (String b : new String[]{"rochoso", "planicie"}) bioma(c, b);
        return PONTOS.length;
    }

    private static int loc(CommandContext<CommandSource> c) {
        String id = StringArgumentType.getString(c, "lugar");
        if (id.equals("rochoso") || id.equals("planicie")) { bioma(c, id); return 1; }
        for (Ponto p : PONTOS) if (p.id.equals(id)) {
            c.getSource().sendFeedback(new TranslationTextComponent("dragonblockc.loc.mundo." + p.mundo).applyTextStyle(TextFormatting.AQUA), false);
            mostrar(c, p);
            return 1;
        }
        c.getSource().sendErrorMessage(new TranslationTextComponent("dragonblockc.loc.desconhecido"));
        return 0;
    }

    private static void mostrar(CommandContext<CommandSource> c, Ponto p) {
        BlockPos b = achar(c.getSource().getServer(), p.id);
        linha(c, "dragonblockc.lugar." + p.id, b, dimensao(p.mundo));
    }

    private static void bioma(CommandContext<CommandSource> c, String qual) {
        ServerWorld m = c.getSource().getServer().getWorld(DimensionType.OVERWORLD);
        java.util.List<net.minecraft.world.biome.Biome> l = new java.util.ArrayList<>();
        for (net.minecraft.world.biome.Biome b : net.minecraftforge.registries.ForgeRegistries.BIOMES) if (com.jinryuu.dragonblockc.saga.SagaServidor.servem(b, qual)) l.add(b);
        Vec3d q = c.getSource().getPos();
        BlockPos a = null; // aneis cada vez maiores: o primeiro resultado e o mais perto
        for (int raio = 128; raio <= 6400 && a == null; raio *= 2) a = m.getChunkProvider().getChunkGenerator().getBiomeProvider().func_225531_a_((int) q.x, 64, (int) q.z, raio, l, new java.util.Random(7));
        linha(c, "dragonblockc.lugar." + qual, a == null ? null : new BlockPos(a.getX(), 70, a.getZ()), DimensionType.OVERWORLD);
    }

    private static void linha(CommandContext<CommandSource> c, String nome, BlockPos b, DimensionType d) {
        ITextComponent t = new StringTextComponent(" - ").appendSibling(new TranslationTextComponent(nome)).appendText(": ");
        if (b == null) { c.getSource().sendFeedback(t.appendSibling(new TranslationTextComponent("dragonblockc.loc.nada")), false); return; }
        String xyz = b.getX() + " " + b.getY() + " " + b.getZ();
        ITextComponent e = new StringTextComponent("[" + xyz + "]").applyTextStyle(TextFormatting.GREEN);
        if (c.getSource().hasPermissionLevel(2)) {
            String cmd = "/execute in " + DimensionType.getKey(d) + " run tp @s " + xyz;
            e.applyTextStyle(s -> s.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, cmd)).setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslationTextComponent("dragonblockc.loc.ir"))));
        }
        t.appendSibling(e);
        if (c.getSource().getWorld().getDimension().getType() == d) {
            Vec3d q = c.getSource().getPos();
            t.appendText(" " + Math.round(Math.sqrt((q.x - b.getX()) * (q.x - b.getX()) + (q.z - b.getZ()) * (q.z - b.getZ()))) + " m");
        }
        c.getSource().sendFeedback(t, false);
    }

    /** /dbc saga <trilha> <missao>: para administradores e testes. */
    private static int saga(CommandContext<CommandSource> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int m = IntegerArgumentType.getInteger(c, "missao");
        com.jinryuu.dragonblockc.saga.SagaServidor.pularPara(c.getSource().asPlayer(), IntegerArgumentType.getInteger(c, "trilha"), m);
        com.jinryuu.dragonblockc.rede.Rede.sincronizar(c.getSource().asPlayer());
        return 1;
    }
}
