package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.core.Grupo;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.ki.TecnicasKi;
import com.jinryuu.dragonblockc.movimento.Teleporte;
import com.jinryuu.dragonblockc.saga.SagaServidor;
import com.jinryuu.dragonblockc.treino.Treino;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: pedidos dos menus. O servidor confere tudo. */
public class PacoteComando {
    public enum Tipo { HABILIDADE, ESQUECER, OPCAO, FORMA, DIFICULDADE, CLASSE, SAGA, PREMIO_SAGA, GRUPO_CONVIDAR, GRUPO_ACEITAR, GRUPO_SAIR, GRUPO_TIRAR, TREINO, TREINO_FIM, TREINO_PREMIO, TELEPORTE, TESTE, TECNICA, ENSINAR, MESTRE, ESPACOS, GRAVIDADE }
    private final Tipo tipo;
    private final int a, b;
    private final String s;

    public PacoteComando(Tipo tipo, int a, int b, String s) { this.tipo = tipo; this.a = a; this.b = b; this.s = s; }
    public static void enviar(Tipo t, int a, int b) { Rede.CANAL.sendToServer(new PacoteComando(t, a, b, "")); }
    public static void enviar(Tipo t, String s) { Rede.CANAL.sendToServer(new PacoteComando(t, 0, 0, s)); }

    public static void codificar(PacoteComando p, PacketBuffer b) { b.writeEnumValue(p.tipo); b.writeInt(p.a); b.writeInt(p.b); b.writeString(p.s, 64); }
    public static PacoteComando decodificar(PacketBuffer b) { return new PacoteComando(b.readEnumValue(Tipo.class), b.readInt(), b.readInt(), b.readString(64)); }

    public static void tratar(PacoteComando p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null || !j.isAlive() || Cenas.emCena(j) || !CoreDados.racaEscolhida(j)) return;
            switch (p.tipo) {
                case HABILIDADE:
                    if (p.a >= 0 && p.a < Habilidade.values().length && Habilidade.values()[p.a] != Habilidade.RACIAL && Habilidade.values()[p.a].nivel(j) == 0) { j.sendStatusMessage(new TranslationTextComponent("dragonblockc.hab.mestre"), true); break; } // o primeiro nivel e com um mestre
                    j.sendStatusMessage(new TranslationTextComponent(Habilidade.melhorar(j, p.a)), true); break;
                case ESQUECER: Habilidade.esquecer(j, p.a); break;
                case OPCAO: opcao(j, p.a, p.b != 0); break;
                case FORMA: CoreRegras.escolherForma(j, p.a); break;
                case DIFICULDADE: Ficha.setDificuldade(j, p.a); break;
                case CLASSE: if (Ficha.classe(j) < 0) { Ficha.setClasse(j, p.a); CoreRegras.aplicarVida(j); } break;
                case SAGA: SagaServidor.apertar(j, p.a, p.b); break;
                case PREMIO_SAGA: SagaServidor.premio(j, p.a, p.b); break;
                case GRUPO_CONVIDAR: Grupo.convidar(j, p.s); break;
                case GRUPO_ACEITAR: Grupo.aceitar(j); break;
                case GRUPO_SAIR: Grupo.sair(j); break;
                case GRUPO_TIRAR: Grupo.tirar(j, p.s); break;
                case TREINO: Treino.comecar(j, p.a); break;
                case TREINO_FIM: Treino.terminar(j, p.a, p.b); break;
                case TREINO_PREMIO: Treino.receber(j, p.a); break;
                case TELEPORTE: Teleporte.usar(j, p.a); break;
                case TESTE: Treino.teste(j, p.a != 0); break;
                case TECNICA: TecnicasKi.escolher(j, p.a, true); break;
                case MESTRE: com.jinryuu.dragonblockc.saga.Conversas.pedir(j, p.s, p.a, p.b); break;
                case ESPACOS: com.jinryuu.dragonblockc.Recipientes.abrirExtras(j); break;
                case GRAVIDADE: {
                    if (!(j.openContainer instanceof com.jinryuu.dragonblockc.Recipientes.Gravidade)) break;
                    com.jinryuu.dragonblockc.mundo.GravidadeTile t = ((com.jinryuu.dragonblockc.Recipientes.Gravidade) j.openContainer).aparelho;
                    if (t != null) t.escolher(p.a);
                    break;
                }
                default: break;
            }
            Rede.sincronizar(j);
            PacoteStatus.enviar(j);
        });
        ctx.get().setPacketHandled(true);
    }

    private static void opcao(ServerPlayerEntity j, int bit, boolean liga) {
        if (bit < 0 || bit > 15 || bit == Ficha.TESTE) return;
        if (liga && bit == Ficha.PROTECAO && Habilidade.PROTECAO.nivel(j) == 0 || liga && bit == Ficha.PUNHO && Habilidade.PUNHO.nivel(j) == 0 && Habilidade.INFUSAO.nivel(j) == 0) {
            j.sendStatusMessage(new TranslationTextComponent("dragonblockc.hab.falta"), true);
            return;
        }
        Ficha.op(j, bit, liga);
        j.sendStatusMessage(new TranslationTextComponent("dragonblockc.opcao." + bit).appendText(": ").appendSibling(new TranslationTextComponent(liga ? "options.on" : "options.off")), true);
    }
}
