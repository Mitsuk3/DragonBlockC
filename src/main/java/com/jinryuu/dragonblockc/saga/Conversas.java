package com.jinryuu.dragonblockc.saga;

import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.player.ServerPlayerEntity;

/** O que os NPCs pacificos dizem ao clicar neles. */
public class Conversas {
    private static final int FALAS_NAMEK = 6, FALAS_GERAL = 4;

    public static void falar(LutadorEntity n, ServerPlayerEntity p) {
        String skin = n.getSkin();
        if (SagaServidor.conversou(p, skin)) return;
        String nome = "dragonblockc.npc." + skin;
        if (skin.equals("guru")) {
            boolean ja = CoreDados.dados(p).getBoolean("patriarca");
            if (!ja && CoreDados.racaEscolhida(p)) {
                CoreDados.dados(p).putBoolean("patriarca", true);
                // Desperta o potencial: +10% em cada atributo, no minimo 5 pontos.
                for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) CoreDados.setAttr(p, i, CoreDados.attr(p, i) + Math.max(5, CoreDados.attr(p, i) / 10));
                CoreRegras.aplicarVida(p);
                ModSons.tocar(p, ModSons.FORMA_PODER.get(), 1.0f);
                Rede.sincronizar(p);
            }
            PacoteTexto.fala(p, nome, ja ? "dragonblockc.conversa.guru.depois" : "dragonblockc.conversa.guru.dom");
        } else if (skin.startsWith("namek")) {
            PacoteTexto.fala(p, "dragonblockc.npc.namek", "dragonblockc.conversa.namek." + p.getRNG().nextInt(FALAS_NAMEK));
        } else {
            PacoteTexto.fala(p, nome, "dragonblockc.conversa.geral." + p.getRNG().nextInt(FALAS_GERAL));
        }
    }
}
