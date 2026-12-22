package com.jinryuu.dragonblockc.saga;

import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModItems;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.mundo.ModMundos;
import com.jinryuu.dragonblockc.mundo.Morte;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.items.ItemHandlerHelper;

/** O que os NPCs pacificos dizem e fazem ao clicar neles. */
public class Conversas {
    private static final int FALAS_NAMEK = 6, FALAS_GERAL = 4;

    public static void falar(LutadorEntity n, ServerPlayerEntity p) {
        String skin = n.getSkin();
        if (SagaServidor.conversou(p, skin)) return;
        String nome = "dragonblockc.npc." + skin;
        if (skin.startsWith("namek0")) {
            PacoteTexto.fala(p, "dragonblockc.npc.namek", "dragonblockc.conversa.namek." + p.getRNG().nextInt(FALAS_NAMEK));
            return;
        }
        String resposta;
        switch (skin) {
            case "guru": resposta = guru(p); break;
            case "enma": resposta = enma(p); break;
            case "kaionorth": resposta = kaioh(p); break;
            case "kami": resposta = kami(p); break;
            case "hell01": ModMundos.agendar(p, ModMundos.tipoAlem(), ModMundos.CHEGADA_ALEM, 180); resposta = "goz"; break;
            case "whis": resposta = whis(p); break;
            case "zeno": resposta = "zeno"; break;
            case "tournament_announcer": resposta = com.jinryuu.dragonblockc.mundo.Torneio.comecar(p); break;
            case "karin": resposta = karin(p); break;
            case "goku": case "master_roshi": case "piccolo1": case "vegeta2": resposta = mestre(p, skin); break;
            default: resposta = "geral." + p.getRNG().nextInt(FALAS_GERAL);
        }
        PacoteTexto.fala(p, nome, "dragonblockc.conversa." + resposta);
    }

    private static void fortalecer(ServerPlayerEntity p, int divisor, int minimo) {
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) CoreDados.setAttr(p, i, CoreDados.attr(p, i) + Math.max(minimo, CoreDados.attr(p, i) / divisor));
        CoreRegras.aplicarVida(p);
        ModSons.tocar(p, ModSons.FORMA_PODER.get(), 1.0f);
        Rede.sincronizar(p);
    }

    /** Desperta o potencial uma vez: +10% em cada atributo. */
    private static String guru(ServerPlayerEntity p) {
        if (CoreDados.dados(p).getBoolean("patriarca") || !CoreDados.racaEscolhida(p)) return "guru.depois";
        CoreDados.dados(p).putBoolean("patriarca", true);
        fortalecer(p, 10, 5);
        return "guru.dom";
    }

    /** Vivo: agachado, manda de volta. Morto: libera depois do julgamento; agachado, manda ao inferno. */
    private static String enma(ServerPlayerEntity p) {
        if (!CoreDados.morto(p)) {
            if (!p.isSneaking()) return "enma.vivo";
            ModMundos.agendar(p, DimensionType.OVERWORLD, ModMundos.CHEGADA_KAMI, 0);
            return "enma.volta";
        }
        if (p.isSneaking()) { ModMundos.agendar(p, ModMundos.tipoAlem(), ModMundos.CHEGADA_INFERNO, 0); return "enma.inferno"; }
        long s = Morte.espera(p);
        if (s > 0) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.enma.faltam", s), true); return "enma.espere"; }
        Morte.reviver(p);
        return "enma.liberado";
    }

    /** Fim do Caminho da Serpente: treino unico, e quem chega morto volta a vida. */
    private static String kaioh(ServerPlayerEntity p) {
        String r = "kaioh.piada";
        if (!CoreDados.dados(p).getBoolean("kaioh") && CoreDados.racaEscolhida(p)) {
            CoreDados.dados(p).putBoolean("kaioh", true);
            fortalecer(p, 8, 8);
            CoreDados.somarMaestria(p, Forma.KAIOKEN, 50);
            r = "kaioh.treino";
        }
        if (CoreDados.morto(p)) { Morte.reviver(p); return r.equals("kaioh.treino") ? r : "kaioh.volta"; }
        if (p.isSneaking()) { ModMundos.agendar(p, DimensionType.OVERWORLD, ModMundos.CHEGADA_KAMI, 0); return "kaioh.volta"; }
        return r;
    }

    /** Agachado, leva um vivo para visitar o Outro Mundo. */
    private static String kami(ServerPlayerEntity p) {
        if (!p.isSneaking() || !CoreDados.racaEscolhida(p)) return "kami.dica";
        ModMundos.agendar(p, ModMundos.tipoAlem(), ModMundos.CHEGADA_ALEM, 180);
        return "kami.viagem";
    }

    private static String whis(ServerPlayerEntity p) {
        boolean la = ModMundos.ehNulo(p.world);
        if (!CoreDados.racaEscolhida(p) || CoreDados.morto(p) || !p.isSneaking() && !la) return "whis.dica";
        if (la && !p.isSneaking()) return "whis.dica_volta";
        com.jinryuu.dragonblockc.mundo.Torneio.viajar(p);
        return "whis.viagem";
    }

    private static String karin(ServerPlayerEntity p) {
        if (CoreDados.emRecarga(p, "karin")) return "karin.depois";
        CoreDados.iniciarRecarga(p, "karin", 24000);
        ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ModItems.SENZU.get(), 2));
        return "karin.senzu";
    }

    /** Uma licao por dia do jogo com cada mestre. */
    private static String mestre(ServerPlayerEntity p, String quem) {
        String r = "mestre_" + quem;
        if (!CoreDados.racaEscolhida(p) || CoreDados.emRecarga(p, r)) return "mestre.depois";
        CoreDados.iniciarRecarga(p, r, 24000);
        long tp = Racas.bonusTp(p, 60 + CoreDados.totalPontos(p) * 3 / 2);
        CoreDados.setTp(p, CoreDados.tp(p) + tp);
        p.sendStatusMessage(new TranslationTextComponent("dragonblockc.saga.premio", tp), true);
        Rede.sincronizar(p);
        return "mestre." + quem;
    }
}
