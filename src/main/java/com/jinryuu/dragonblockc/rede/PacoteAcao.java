package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.ki.TecnicasKi;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: acoes das teclas (carregar ki, liberacao de poder, disparar). */
public class PacoteAcao {
    public static final int CARREGAR_ON = 0, CARREGAR_OFF = 1, LIB_MAIS = 2, LIB_MENOS = 3, DISPARAR = 4, FORMA_SUBIR = 5, FORMA_DESCER = 6, TECNICA = 7, RACIAL = 8, PULAR_CENA = 9, FUSAO = 10, TURBO = 11, TECNICA_ANTES = 12;
    private final int acao;

    public PacoteAcao(int acao) { this.acao = acao; }

    public static void codificar(PacoteAcao p, PacketBuffer buf) { buf.writeInt(p.acao); }
    public static PacoteAcao decodificar(PacketBuffer buf) { return new PacoteAcao(buf.readInt()); }

    public static void tratar(PacoteAcao p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null || p.acao != CARREGAR_OFF && (!j.isAlive() || j.isSpectator())) return;
            if (p.acao != PULAR_CENA && p.acao != CARREGAR_OFF && com.jinryuu.dragonblockc.cena.Cenas.emCena(j)) return;
            switch (p.acao) {
                case CARREGAR_ON: CoreRegras.CARREGANDO.add(j.getUniqueID()); break;
                case CARREGAR_OFF: CoreRegras.CARREGANDO.remove(j.getUniqueID()); break;
                case LIB_MAIS: CoreRegras.ajustarLiberacao(j, 5); break;
                case LIB_MENOS: CoreRegras.ajustarLiberacao(j, -5); break;
                case DISPARAR: TecnicasKi.disparar(j); break;
                case FORMA_SUBIR: CoreRegras.subirForma(j); break;
                case FORMA_DESCER: CoreRegras.descerForma(j); break;
                case TECNICA: TecnicasKi.proxima(j, 1); break;
                case TECNICA_ANTES: TecnicasKi.proxima(j, -1); break;
                case RACIAL: com.jinryuu.dragonblockc.core.Racas.habilidade(j); break;
                case FUSAO: com.jinryuu.dragonblockc.core.Fusao.pedir(j); break;
                case TURBO: com.jinryuu.dragonblockc.movimento.Movimento.turbo(j); break;
                case PULAR_CENA: com.jinryuu.dragonblockc.cena.Cenas.pular(j); break;
                default: break;
            }
            Rede.sincronizar(j);
        });
        ctx.get().setPacketHandled(true);
    }
}
