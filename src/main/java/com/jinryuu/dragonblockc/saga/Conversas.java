package com.jinryuu.dragonblockc.saga;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModItems;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Fusao;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.core.Mestre;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.ki.Tecnica;
import com.jinryuu.dragonblockc.ki.TecnicasKi;
import com.jinryuu.dragonblockc.mundo.ModMundos;
import com.jinryuu.dragonblockc.mundo.Morte;
import com.jinryuu.dragonblockc.mundo.Torneio;
import com.jinryuu.dragonblockc.rede.PacoteConversa;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

/** O que os NPCs pacificos dizem, e os pedidos feitos nas janelas dos mestres. O servidor confere tudo. */
public class Conversas {
    private static final int FALAS_NAMEK = 6, FALAS_GERAL = 4, DIA = 24000;
    public static final int PESO_MAXIMO = 5000;
    private static final double REENCARNA = 0.25;

    /** O que se pode pedir. Novos sempre no fim: o numero viaja no pacote. */
    public enum Pedido { HABILIDADE, TECNICA, PESO, TREINAR, SENZU, NUVEM, CORTAR_CAUDA, CRESCER_CAUDA, RECOMECAR, FACILITAR, MAJIN, SEM_MAJIN, VIAJAR, DESPERTAR, REVIVER, REENCARNAR, INFERNO }

    public static void falar(LutadorEntity n, ServerPlayerEntity p) {
        String skin = n.getSkin();
        if (SagaServidor.conversou(p, skin)) return;
        String nome = "dragonblockc.npc." + skin;
        Mestre m = Mestre.de(skin);
        if (m != null && CoreDados.racaEscolhida(p)) { abrir(p, m, ""); return; }
        if (skin.startsWith("namek0")) { PacoteConversa.dizer(p, "dragonblockc.npc.namek", "dragonblockc.conversa.namek." + p.getRNG().nextInt(FALAS_NAMEK)); return; }
        switch (skin) {
            case "hell01": // a viagem comeca na hora: so a fala aparece
                ModMundos.agendar(p, ModMundos.tipoAlem(), ModMundos.CHEGADA_ALEM, 180);
                PacoteTexto.fala(p, nome, "dragonblockc.conversa.goz");
                return;
            case "tournament_announcer": PacoteTexto.fala(p, nome, "dragonblockc.conversa." + Torneio.comecar(p)); return;
            default: PacoteConversa.dizer(p, nome, "dragonblockc.conversa." + (skin.equals("zeno") ? "zeno" : "geral." + p.getRNG().nextInt(FALAS_GERAL)));
        }
    }

    private static void abrir(ServerPlayerEntity p, Mestre m, String fala) {
        int s = 0;
        if (!CoreDados.emRecarga(p, "karin")) s |= PacoteConversa.SENZU;
        if (m == Mestre.KAIOH ? !CoreDados.dados(p).getBoolean("kaioh") : !CoreDados.emRecarga(p, "mestre_" + m.npc)) s |= PacoteConversa.TREINO;
        if (!CoreDados.dados(p).getBoolean("patriarca")) s |= PacoteConversa.DESPERTAR;
        if (CoreDados.dados(p).getBoolean("majin")) s |= PacoteConversa.MAJIN;
        if (Visual.temCaudaSaiyajin(CoreDados.raca(p))) s |= CoreDados.dados(p).getBoolean("semCauda") ? PacoteConversa.SEM_CAUDA : PacoteConversa.TEM_CAUDA;
        if (tem(p, nuvem(p))) s |= PacoteConversa.NUVEM;
        if (ModMundos.ehNulo(p.world) || ModMundos.ehAlem(p.world)) s |= PacoteConversa.FORA;
        if (CoreDados.morto(p)) s |= PacoteConversa.REENCARNAR;
        PacoteConversa.enviar(p, "dragonblockc.npc." + m.npc, fala, m.ordinal(), s, CoreDados.morto(p) ? (int) Math.min(Integer.MAX_VALUE, Morte.espera(p)) : 0);
    }

    private static Item nuvem(PlayerEntity p) { return (Ficha.alinhamento(p) > 65 ? ModItems.NUVEM_VOADORA : ModItems.NUVEM_NEGRA).get(); }
    private static boolean tem(PlayerEntity p, Item i) { return p.inventory.hasItemStack(new ItemStack(i)); }

    // ------------------------------------------------------------------ pedidos

    /** Pedido vindo da janela: o mestre precisa estar perto e querer ensinar. */
    public static void pedir(ServerPlayerEntity p, String npc, int qual, int b) {
        Mestre m = Mestre.de(npc);
        if (m == null || qual < 0 || qual >= Pedido.values().length || !CoreDados.racaEscolhida(p)) return;
        if (p.world.getEntitiesWithinAABB(LutadorEntity.class, p.getBoundingBox().grow(12), x -> x.isAlive() && !x.inimigo() && x.getSkin().equals(npc)).isEmpty()) return;
        String r = atender(p, m, Pedido.values()[qual], b);
        Rede.sincronizar(p);
        if (r != null) abrir(p, m, "dragonblockc." + r);
    }

    /** Chave da resposta, ou null quando a janela deve fechar (viagens). */
    private static String atender(ServerPlayerEntity p, Mestre m, Pedido q, int b) {
        boolean ensina = m.ensina(Ficha.alinhamento(p));
        switch (q) {
            case HABILIDADE: {
                if (!ensina || b < 0 || b >= Habilidade.values().length || !m.tem(Habilidade.values()[b]) || Habilidade.values()[b].nivel(p) > 0) return "conversa.nao";
                return Habilidade.melhorar(p, b).substring("dragonblockc.".length());
            }
            case TECNICA: {
                if (!ensina || b < 0 || b >= Tecnica.values().length || !m.tem(Tecnica.values()[b])) return "conversa.nao";
                Tecnica t = Tecnica.values()[b];
                if (TecnicasKi.serve(p, t)) return "conversa.ja_sabe";
                if (CoreDados.tp(p) < Mestre.preco(t)) return "hab.sem_tp";
                CoreDados.setTp(p, CoreDados.tp(p) - Mestre.preco(t));
                TecnicasKi.premiar(p, t.id);
                return "conversa.aprendeu";
            }
            case PESO: {
                if (m.peso.isEmpty() || b < 1 || b > PESO_MAXIMO) return "conversa.nao";
                if (CoreDados.emRecarga(p, "peso")) return "conversa.peso_espere";
                CoreDados.iniciarRecarga(p, "peso", 200);
                ItemStack i = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(DragonBlockC.MODID, m.peso)));
                i.getOrCreateTag().putInt("dbcPeso", b * 100);
                ItemHandlerHelper.giveItemToPlayer(p, i);
                return "conversa.peso";
            }
            case TREINAR: return m == Mestre.KAIOH ? kaioh(p) : m == Mestre.ENMA ? "conversa.nao" : licao(p, m);
            case SENZU:
                if (m != Mestre.KARIN || !ensina) return "conversa.nao";
                if (CoreDados.emRecarga(p, "karin")) return "conversa.karin.depois";
                CoreDados.iniciarRecarga(p, "karin", DIA);
                ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ModItems.SENZU.get(), 2));
                return "conversa.karin.senzu";
            case NUVEM:
                if (m != Mestre.KARIN || tem(p, nuvem(p)) || CoreDados.emRecarga(p, "nuvem")) return "conversa.nao";
                CoreDados.iniciarRecarga(p, "nuvem", 1200);
                ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(nuvem(p)));
                return "conversa.karin.nuvem";
            case CORTAR_CAUDA: case CRESCER_CAUDA: return cauda(p, m, q == Pedido.CORTAR_CAUDA);
            case RECOMECAR:
                if (m != Mestre.KAMI || CoreDados.morto(p)) return "conversa.nao";
                return recomecar(p, 0) ? null : "conversa.nao";
            case FACILITAR:
                if (m != Mestre.KAIOH) return "conversa.nao";
                Ficha.setDificuldade(p, 1);
                return "conversa.kaioh.dificuldade";
            case MAJIN:
                if (m != Mestre.BABIDI || !ensina || CoreDados.dados(p).getBoolean("majin")) return "conversa.nao";
                CoreDados.dados(p).putBoolean("majin", true);
                Ficha.somarAlinhamento(p, -100);
                ModSons.tocar(p, ModSons.FORMA_PODER.get(), 1.0f);
                CoreRegras.aplicarVida(p);
                return "conversa.babidi.majin";
            case SEM_MAJIN:
                if (m != Mestre.KAIOH && m != Mestre.BABIDI) return "conversa.nao";
                CoreDados.dados(p).putBoolean("majin", false);
                CoreRegras.aplicarVida(p);
                return "conversa.kaioh.livre";
            case VIAJAR: return viajar(p, m);
            case DESPERTAR: return m == Mestre.GURU ? guru(p) : "conversa.nao";
            case REVIVER:
                if (m != Mestre.ENMA || !CoreDados.morto(p)) return "conversa.nao";
                if (Morte.espera(p) > 0) return "conversa.enma.espere";
                Morte.reviver(p);
                return null;
            case REENCARNAR:
                if (m != Mestre.ENMA || !CoreDados.morto(p) || Fusao.ativa(p)) return "conversa.nao";
                Morte.reviver(p);
                recomecar(p, REENCARNA);
                return null;
            case INFERNO:
                if (m != Mestre.ENMA) return "conversa.nao";
                ModMundos.agendar(p, ModMundos.tipoAlem(), ModMundos.CHEGADA_INFERNO, 0);
                return null;
            default: return "conversa.nao";
        }
    }

    private static String viajar(ServerPlayerEntity p, Mestre m) {
        switch (m) {
            case KAMI:
                if (CoreDados.morto(p)) return "conversa.nao";
                ModMundos.agendar(p, ModMundos.tipoAlem(), ModMundos.CHEGADA_ALEM, 180);
                return null;
            case KAIOH: // quem chegou morto ao fim do Caminho da Serpente volta a vida
                if (CoreDados.morto(p)) Morte.reviver(p); else ModMundos.agendar(p, DimensionType.OVERWORLD, ModMundos.CHEGADA_KAMI, 0);
                return null;
            case ENMA:
                if (CoreDados.morto(p)) return "conversa.nao";
                ModMundos.agendar(p, DimensionType.OVERWORLD, ModMundos.CHEGADA_KAMI, 0);
                return null;
            case WHIS:
                if (CoreDados.morto(p)) return "conversa.nao";
                Torneio.viajar(p);
                return null;
            default: return "conversa.nao";
        }
    }

    /** Cortar nao custa nada; fazer crescer custa 20 TP e um quarto da vida, como avisa a janela. */
    private static String cauda(ServerPlayerEntity p, Mestre m, boolean corta) {
        if (m != Mestre.KAMI || !Visual.temCaudaSaiyajin(CoreDados.raca(p)) || CoreDados.dados(p).getBoolean("semCauda") == corta) return "conversa.nao";
        Forma f = CoreRegras.forma(p);
        if (f != null && f.oozaru()) return "conversa.nao";
        if (!corta) {
            if (CoreDados.tp(p) < 20) return "hab.sem_tp";
            CoreDados.setTp(p, CoreDados.tp(p) - 20);
            p.setHealth(Math.max(1, p.getHealth() - p.getMaxHealth() / 4));
        }
        CoreDados.dados(p).putBoolean("semCauda", corta);
        ModSons.tocar(p, ModSons.FORMA_DESCER.get(), 1.0f);
        return corta ? "conversa.kami.cortou" : "conversa.kami.cresceu";
    }

    /** Volta a escolha do personagem. O que esta nos espacos extras e as opcoes ficam; 'fica' e a parte dos atributos guardada para a nova vida. */
    public static boolean recomecar(ServerPlayerEntity p, double fica) {
        if (Fusao.ativa(p)) return false;
        net.minecraft.nbt.CompoundNBT d = CoreDados.dados(p), n = new net.minecraft.nbt.CompoundNBT(), r = new net.minecraft.nbt.CompoundNBT();
        for (String k : new String[]{"espacos", "opcoes", "vidas"}) if (d.contains(k)) n.put(k, d.get(k));
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) r.putLong("a" + i, (long) (CoreDados.attr(p, i) * fica));
        n.put("reencarna", r);
        CoreRegras.CARREGANDO.remove(p.getUniqueID());
        p.getPersistentData().put("jrmc", n);
        CoreRegras.aplicarVida(p);
        com.jinryuu.dragonblockc.ki.TecnicasProprias.enviar(p);
        Rede.sincronizar(p);
        Rede.enviarVisual(p);
        return true;
    }

    // ------------------------------------------------------------------ licoes

    private static void fortalecer(ServerPlayerEntity p, int divisor, int minimo) {
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) CoreDados.setAttr(p, i, CoreDados.attr(p, i) + Math.max(minimo, CoreDados.attr(p, i) / divisor));
        CoreRegras.aplicarVida(p);
        ModSons.tocar(p, ModSons.FORMA_PODER.get(), 1.0f);
    }

    /** Desperta o potencial uma vez: +10% em cada atributo. */
    private static String guru(ServerPlayerEntity p) {
        if (CoreDados.dados(p).getBoolean("patriarca")) return "conversa.guru.depois";
        CoreDados.dados(p).putBoolean("patriarca", true);
        fortalecer(p, 10, 5);
        return "conversa.guru.dom";
    }

    /** Fim do Caminho da Serpente: treino unico. */
    private static String kaioh(ServerPlayerEntity p) {
        if (CoreDados.dados(p).getBoolean("kaioh")) return "conversa.kaioh.piada";
        CoreDados.dados(p).putBoolean("kaioh", true);
        fortalecer(p, 8, 8);
        CoreDados.somarMaestria(p, Forma.KAIOKEN, 50);
        return "conversa.kaioh.treino";
    }

    /** Uma licao por dia do jogo com cada mestre. */
    private static String licao(ServerPlayerEntity p, Mestre m) {
        String r = "mestre_" + m.npc;
        if (CoreDados.emRecarga(p, r)) return "conversa.mestre.depois";
        CoreDados.iniciarRecarga(p, r, DIA);
        long tp = Racas.bonusTp(p, 60 + CoreDados.totalPontos(p) * 3 / 2);
        CoreDados.setTp(p, CoreDados.tp(p) + tp);
        p.sendStatusMessage(new TranslationTextComponent("dragonblockc.saga.premio", tp), true);
        return "conversa.mestre." + m.npc;
    }
}
