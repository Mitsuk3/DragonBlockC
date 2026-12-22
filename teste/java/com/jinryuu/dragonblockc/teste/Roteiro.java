package com.jinryuu.dragonblockc.teste;

import com.jinryuu.dragonblockc.client.*;
import com.jinryuu.dragonblockc.core.*;
import com.jinryuu.dragonblockc.ki.*;
import com.jinryuu.dragonblockc.rede.*;
import net.minecraft.entity.player.ServerPlayerEntity;
import static com.jinryuu.dragonblockc.teste.TesteNoJogo.*;

class Roteiro {
    static ServerPlayerEntity eu() { return sv().getPlayerList().getPlayers().get(0); }
    static void noServidor(Acao a) { sv().execute(() -> { try { a.faz(); } catch (Throwable x) { diz("ERRO servidor " + x); x.printStackTrace(); } }); }
    static void montar() {
        passo(60, "tela de criacao", () -> foto("01_criacao"));
        passo(5, "confirma raca", () -> { mc.displayGuiScreen(null); Visual v = new Visual(); v.raca = 1; Rede.CANAL.sendToServer(new PacotePersonagem(v)); cmd("gamerule doDaylightCycle false"); cmd("time set 6000"); cmd("weather clear 100000"); });
        passo(40, "pontos", () -> { noServidor(() -> { for (int k = 0; k < 6; k++) CoreDados.setAttr(eu(), k, 400); CoreDados.setTp(eu(), 100000); CoreRegras.aplicarVida(eu()); CoreDados.setKi(eu(), CoreRegras.kiMax(eu())); }); mc.gameSettings.thirdPersonView = 0; });
        passo(200, "mundo", () -> foto("02_mundo"));
        passo(5, "status", () -> mc.displayGuiScreen(new TelaStatus()));
        passo(30, "foto status", () -> foto("03_status"));
        passo(5, "saga", () -> mc.displayGuiScreen(new TelaSaga()));
        passo(20, "foto saga", () -> foto("04_saga"));
        passo(5, "tecnicas", () -> mc.displayGuiScreen(new TelaTecnicas()));
        passo(20, "foto tecnicas", () -> foto("05_tecnicas"));
        passo(5, "nave", () -> { mc.displayGuiScreen(null); mc.gameSettings.thirdPersonView = 1; noServidor(() -> { CoreDados.setTecnica(eu(), 1); TecnicasKi.disparar(eu()); }); });
        for (int k = 0; k < 6; k++) { int q = k; passo(8, "kame" + k, () -> foto("06_kame" + q)); }
        passo(5, "cena", () -> noServidor(() -> CoreRegras.subirForma(eu())));
        for (int k = 0; k < 6; k++) { int q = k; passo(26, "cena" + k, () -> foto("07_cena" + q)); }
        passo(40, "aura", () -> foto("08_forma"));
    }
}
