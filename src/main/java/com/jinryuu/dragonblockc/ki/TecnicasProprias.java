package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.rede.PacoteTecnicas;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Tecnicas criadas por cada jogador. */
public class TecnicasProprias {
    public static final int MAXIMO = 12;
    private static final String TAG = "tecnicas";

    public static List<Golpe> lista(PlayerEntity p) {
        ListNBT l = CoreDados.dados(p).getList(TAG, 10);
        List<Golpe> r = new ArrayList<>();
        for (int i = 0; i < l.size() && i < MAXIMO; i++) r.add(Golpe.ler(l.getCompound(i)));
        return r;
    }

    private static void gravar(ServerPlayerEntity p, List<Golpe> l) {
        ListNBT n = new ListNBT();
        for (Golpe g : l) n.add(g.nbt());
        CoreDados.dados(p).put(TAG, n);
        enviar(p);
    }

    public static void enviar(ServerPlayerEntity p) { Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> p), new PacoteTecnicas(CoreDados.dados(p).getList(TAG, 10))); }

    /** Editar cobra so a diferenca de preco, com um minimo pelo treino. */
    public static long preco(Golpe novo, Golpe antes) { return antes == null ? novo.precoTp() : Math.max(10, novo.precoTp() - antes.precoTp()); }

    /** i = -1 cria; caso contrario substitui. */
    public static void salvar(ServerPlayerEntity p, int i, Golpe g) {
        if (!CoreDados.racaEscolhida(p)) return;
        g.limitar();
        List<Golpe> l = lista(p);
        if (i < 0 && l.size() >= MAXIMO || i >= l.size()) return;
        if (g.nome.isEmpty()) g.nome = "Ki " + (i < 0 ? l.size() + 1 : i + 1);
        long preco = p.isCreative() ? 0 : preco(g, i < 0 ? null : l.get(i));
        if (CoreDados.tp(p) < preco) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.tecnica.sem_tp", preco), true); return; }
        CoreDados.setTp(p, CoreDados.tp(p) - preco);
        if (i < 0) { l.add(g); i = l.size() - 1; } else l.set(i, g);
        gravar(p, l);
        TecnicasKi.escolher(p, TecnicasKi.PROPRIA + i);
        Rede.sincronizar(p);
    }

    public static void apagar(ServerPlayerEntity p, int i) {
        List<Golpe> l = lista(p);
        if (i < 0 || i >= l.size()) return;
        l.remove(i);
        gravar(p, l);
        CoreDados.setTecnica(p, 0);
        Rede.sincronizar(p);
    }
}
