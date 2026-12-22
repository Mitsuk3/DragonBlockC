package com.jinryuu.dragonblockc.saga;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.ModItems;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Grupo;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.mundo.ModMundos;
import com.jinryuu.dragonblockc.mundo.ModNamek;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import com.jinryuu.dragonblockc.rede.Rede;
import com.jinryuu.dragonblockc.saga.Missao.Objetivo;
import com.jinryuu.dragonblockc.saga.Missao.Tipo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * Sistema de sagas do original, por jogador. Cada trilha guarda a missao em que esta e o passo dela.
 * NBT saga.(trilha): m = missao, ativo, passo, conta, fase (transformacao do inimigo), pronto. saga.atual = trilha mostrada na tela.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class SagaServidor {
    /** Na ordem em que a tela mostra. A ultima depende da raca. */
    public static final String[] TRILHAS = {"principal", "broly", "saibaman", "nulo", "raca"};
    public static final int RACA = 4;
    private static final int ONDA = 6;

    private static List<Missao> lista(PlayerEntity p, int t) { return Missao.da(TRILHAS[t] + (t == RACA ? Math.max(0, CoreDados.raca(p)) : "")); }

    private static CompoundNBT estado(PlayerEntity p, int t) {
        CompoundNBT s = CoreDados.saga(p);
        if (!s.contains("v10")) migrar(p, s);
        if (!s.contains(TRILHAS[t], 10)) s.put(TRILHAS[t], new CompoundNBT());
        return s.getCompound(TRILHAS[t]);
    }

    /** Ate a versao 0.9 a saga tinha 38 capitulos, todos a partir da chegada dos saiyajins. */
    private static void migrar(PlayerEntity p, CompoundNBT s) {
        int antes = s.contains("principal", 99) ? s.getInt("principal") : 0, raca = s.contains("raca", 99) ? s.getInt("raca") : 0;
        for (String k : new java.util.ArrayList<>(s.keySet())) s.remove(k);
        s.putInt("v10", 1);
        if (antes > 0) estado(p, 0).putInt("m", Math.min(91, 48 + antes));
        if (raca > 0) estado(p, RACA).putInt("m", raca);
    }

    private static Missao missao(PlayerEntity p, int t) { List<Missao> l = lista(p, t); int m = estado(p, t).getInt("m"); return m < l.size() ? l.get(m) : null; }
    private static boolean saiyajin(PlayerEntity p) { Raca r = Raca.porIndice(CoreDados.raca(p)); return CoreDados.racaEscolhida(p) && (r == Raca.SAIYAJIN || r == Raca.MEIO_SAIYAJIN); }
    /** Quem termina o Caminho da Raca recarrega a habilidade racial na metade do tempo. */
    public static boolean domDaRaca(PlayerEntity p) { return CoreDados.racaEscolhida(p) && missao(p, RACA) == null; }
    public static int feitas(PlayerEntity p, int t) { return estado(p, t).getInt("m"); }
    public static void pularPara(ServerPlayerEntity p, int t, int m) { limparInimigos(p, t); estado(p, t); CoreDados.saga(p).put(TRILHAS[t], new CompoundNBT()); estado(p, t).putInt("m", Math.max(0, Math.min(lista(p, t).size(), m))); }

    /** Titulo da missao em andamento, para o grupo. */
    public static String titulo(PlayerEntity p) { Missao m = missao(p, CoreDados.saga(p).getInt("atual")); return m == null ? "" : m.titulo; }

    public static CompoundNBT paraCliente(ServerPlayerEntity p) {
        CompoundNBT n = new CompoundNBT();
        n.putInt("atual", CoreDados.saga(p).getInt("atual"));
        for (int t = 0; t < TRILHAS.length; t++) {
            CompoundNBT e = estado(p, t), c = new CompoundNBT();
            for (String k : new String[]{"m", "passo", "conta"}) c.putInt(k, e.getInt(k));
            c.putBoolean("ativo", e.getBoolean("ativo")); c.putBoolean("pronto", e.getBoolean("pronto"));
            n.put(TRILHAS[t], c);
        }
        return n;
    }

    // ------------------------------------------------------------------ botoes da tela

    /** Start, Next, Skip e Restart, conforme o primeiro objetivo da missao. b = 1 abandona a luta em andamento. */
    public static void apertar(ServerPlayerEntity p, int t, int b) {
        if (t < 0 || t >= TRILHAS.length || !CoreDados.racaEscolhida(p)) return;
        CompoundNBT s = estado(p, t);
        CoreDados.saga(p).putInt("atual", t);
        Missao m = missao(p, t);
        if (m == null) { // fim da trilha: so a principal e as paralelas recomecam
            if (t != RACA) { CoreDados.saga(p).putInt("voltas", CoreDados.saga(p).getInt("voltas") + 1); pularPara(p, t, 0); }
            return;
        }
        Tipo bt = m.objetivos(saiyajin(p)).get(0).tipo;
        if (b == 1) { limparInimigos(p, t); s.putBoolean("ativo", false); s.putInt("passo", 0); s.putInt("conta", 0); s.putInt("fase", 0); return; }
        if (bt == Tipo.RESTART) { CoreDados.saga(p).putInt("voltas", CoreDados.saga(p).getInt("voltas") + 1); pularPara(p, t, 0); return; }
        if (bt == Tipo.SKIP) { avancar(p, t, m, 0); return; }
        if (s.getBoolean("pronto")) { if (!m.escolha) avancar(p, t, m, 0); return; }
        if (s.getBoolean("ativo")) return;
        s.putBoolean("ativo", true); s.putInt("passo", 0); s.putInt("conta", 0); s.putInt("fase", 0);
        s.putLong("tpVisto", CoreDados.tp(p)); s.putInt("tpGanho", 0);
        s.putLong("proxima", p.world.getGameTime() + 60);
        PacoteTexto.titulo(p, m.saga, m.titulo);
        ModSons.tocar(p, ModSons.FORMA_PODER.get(), 0.6f);
        andar(p, t);
    }

    /** Escolha do premio: 0 protegi a todos (+10), 1 por mim (0), 2 pelo mal (-10). */
    public static void premio(ServerPlayerEntity p, int t, int escolha) {
        if (t < 0 || t >= TRILHAS.length) return;
        Missao m = missao(p, t);
        if (m != null && estado(p, t).getBoolean("pronto")) avancar(p, t, m, escolha == 0 ? 10 : escolha == 2 ? -10 : 0);
    }

    private static void avancar(ServerPlayerEntity p, int t, Missao m, int alinhamento) {
        int proxima = estado(p, t).getInt("m") + 1;
        pularPara(p, t, proxima);
        if (m.escolha) Ficha.somarAlinhamento(p, alinhamento);
        long tp = m.tp + m.tpNivel * Ficha.nivel(p);
        if (tp > 0) {
            // O premio do original mais uma parte do que o jogador ja tem, para continuar valendo a pena no fim da saga.
            tp = Racas.bonusTp(p, tp + CoreDados.totalPontos(p) / 4);
            CoreDados.setTp(p, CoreDados.tp(p) + tp);
            p.sendMessage(new TranslationTextComponent("dragonblockc.saga.premio", tp));
        }
        for (int i = 0; i < m.itens.size(); i++) dar(p, m.itens.get(i), m.itensN.get(i));
        if (!m.tecnica.isEmpty()) com.jinryuu.dragonblockc.ki.TecnicasKi.premiar(p, m.tecnica);
        ModSons.tocar(p, ModSons.DRAGAO_CONCEDER.get(), 0.6f);
        if (missao(p, t) == null) p.sendMessage(new TranslationTextComponent(t == RACA ? "dragonblockc.saga.fim_raca" : "dragonblockc.saga.fim"));
        Rede.sincronizar(p);
    }

    private static void dar(ServerPlayerEntity p, String id, int n) {
        if (id.equals("!gi")) { for (String s : new String[]{"chest", "legs", "boots"}) dar(p, "roupa_zfighter1_" + s, 1); return; }
        if (id.startsWith("!")) { // esferas: uma que ainda falte ao jogador, das menores para as maiores
            for (int i = 0; i < n; i++) {
                String base = id.equals("!namek") ? "namek_dragon_ball_" : "dragon_ball_";
                int k = 1;
                while (k < 7 && tem(p, base + k)) k++;
                dar(p, base + k, 1);
            }
            return;
        }
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(DragonBlockC.MODID, id));
        if (i != null && i != net.minecraft.item.Items.AIR) ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(i, n));
    }

    private static boolean tem(PlayerEntity p, String id) { return contar(p, id) > 0; }
    private static int contar(PlayerEntity p, String id) {
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(DragonBlockC.MODID, id));
        int n = 0;
        for (int k = 0; k < p.inventory.getSizeInventory(); k++) if (p.inventory.getStackInSlot(k).getItem() == i) n += p.inventory.getStackInSlot(k).getCount();
        return n;
    }

    // ------------------------------------------------------------------ andamento

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 20 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        if (!p.isAlive() || p.isSpectator() || !CoreDados.racaEscolhida(p) || Cenas.emCena(p)) return;
        for (int t = 0; t < TRILHAS.length; t++) andar(p, t);
    }

    /** Objetivo que falta agora, ou null (missao parada, pronta ou trilha acabada). */
    public static Objetivo falta(ServerPlayerEntity p, int t) {
        Missao m = missao(p, t);
        CompoundNBT s = estado(p, t);
        if (m == null || !valendo(s, m, saiyajin(p))) return null;
        List<Objetivo> l = m.objetivos(saiyajin(p));
        return s.getInt("passo") < l.size() ? l.get(s.getInt("passo")) : null;
    }
    public static boolean pronta(ServerPlayerEntity p, int t) { return estado(p, t).getBoolean("pronto"); }
    public static int total(PlayerEntity p, int t) { return lista(p, t).size(); }
    public static Missao missaoAtual(PlayerEntity p, int t) { return missao(p, t); }
    /** Confere ja, sem esperar o proximo segundo nem o tempo de preparo (comando e testes). */
    public static void conferir(ServerPlayerEntity p, int t) { estado(p, t).putLong("proxima", 0); andar(p, t); }

    /** Missoes que comecam com "next" (conversas, formas) valem sem apertar nada; as outras, so depois do Start. */
    private static boolean valendo(CompoundNBT s, Missao m, boolean saiyajin) { return !s.getBoolean("pronto") && (s.getBoolean("ativo") || m.objetivos(saiyajin).get(0).tipo == Tipo.NEXT); }

    private static void andar(ServerPlayerEntity p, int t) {
        Missao m = missao(p, t);
        if (m == null) return;
        CompoundNBT s = estado(p, t);
        List<Objetivo> l = m.objetivos(saiyajin(p));
        if (!valendo(s, m, saiyajin(p))) return;
        for (int guarda = 0; guarda < 20; guarda++) {
            int passo = s.getInt("passo");
            if (passo >= l.size()) {
                s.putBoolean("pronto", true);
                s.putBoolean("ativo", false);
                if (l.size() > 1) {
                    PacoteTexto.titulo(p, "dragonblockc.saga.completo", m.titulo);
                    p.sendMessage(new TranslationTextComponent("dragonblockc.saga.pegue_premio"));
                    ModSons.tocar(p, ModSons.DRAGAO_CONCEDER.get(), 0.7f);
                }
                Rede.sincronizar(p);
                return;
            }
            Objetivo o = l.get(passo);
            if (!cumprido(p, s, o)) {
                if (o.tipo == Tipo.LUTA && condicoes(p, l, passo) && p.world.getGameTime() >= s.getLong("proxima") && !p.isCreative()) chamar(p, t, s, o);
                if (o.tipo == Tipo.FALA) garantirPersonagem(p, s, o);
                return;
            }
            s.putInt("passo", passo + 1);
            s.putInt("conta", 0); s.putInt("fase", 0);
            s.putLong("proxima", p.world.getGameTime() + 60);
        }
    }

    private static boolean condicoes(PlayerEntity p, List<Objetivo> l, int ate) {
        for (int i = 0; i < ate; i++) {
            Objetivo o = l.get(i);
            if (o.continua && !(o.tipo == Tipo.LUGAR ? noLugar(p.world, o.quem) : noBioma(p.world, p.getPosition(), o.quem))) return false;
        }
        return true;
    }

    private static boolean cumprido(PlayerEntity p, CompoundNBT s, Objetivo o) {
        switch (o.tipo) {
            case LUGAR: return noLugar(p.world, o.quem);
            case BIOMA: return noBioma(p.world, p.getPosition(), o.quem);
            case FORMA: { Forma f = CoreRegras.forma(p); return f != null && (f.id.equals(o.quem) || f.id.startsWith("ssj") && f.limiar >= porId(o.quem).limiar); }
            case NIVEL: return Forma.nivel(Raca.porIndice(CoreDados.raca(p)), CoreRegras.forma(p)) >= o.quantos;
            case TP: {
                long tp = CoreDados.tp(p), visto = s.getLong("tpVisto"); // gastar TP nao desfaz o treino
                s.putLong("tpVisto", tp);
                if (tp > visto) s.putInt("conta", (int) Math.min(o.quantos, s.getInt("conta") + tp - visto));
                return s.getInt("conta") >= o.quantos;
            }
            case ITEM: s.putInt("conta", Math.min(o.quantos, contar(p, o.quem))); return s.getInt("conta") >= o.quantos;
            case LUTA: return s.getInt("conta") >= o.quantos;
            case FALA: return s.getInt("conta") > 0;
            default: return true;
        }
    }

    private static Forma porId(String id) { for (Forma f : Forma.values()) if (f.id.equals(id)) return f; return Forma.SSJ; }

    public static boolean noLugar(World m, String l) {
        switch (l) {
            case "namek": return ModNamek.ehNamek(m);
            case "tempo": return ModMundos.ehTempo(m);
            case "nulo": return ModMundos.ehNulo(m);
            case "alem": return ModMundos.ehAlem(m);
            default: return m.getDimension().getType() == DimensionType.OVERWORLD;
        }
    }

    /** O bioma rochoso do original virou montanhas, badlands e praias de pedra. */
    public static boolean servem(Biome b, String qual) {
        Biome.Category c = b.getCategory();
        if (qual.equals("planicie")) return c == Biome.Category.PLAINS;
        return c == Biome.Category.EXTREME_HILLS || c == Biome.Category.MESA || b == net.minecraft.world.biome.Biomes.STONE_SHORE;
    }
    private static boolean noBioma(World m, BlockPos p, String qual) { return servem(m.getBiome(p), qual); }

    // ------------------------------------------------------------------ inimigos

    /** Traz os que faltam (tambem depois de morrer, fugir ou sair do jogo). */
    private static void chamar(ServerPlayerEntity p, int t, CompoundNBT s, Objetivo o) {
        s.putLong("proxima", p.world.getGameTime() + 100);
        ServerWorld m = p.getServerWorld();
        int vivos = 0;
        for (Entity x : m.getEntitiesWithinAABB(ChefeEntity.class, p.getBoundingBox().grow(128))) if (((ChefeEntity) x).da(p, t) && x.isAlive()) vivos++;
        int faltam = Math.min(ONDA, o.quantos - s.getInt("conta")) - vivos;
        if (faltam <= 0) return;
        boolean lacaio = o.quantos > 1;
        int fase = Math.min(s.getInt("fase"), o.formas.size());
        for (int i = 0; i < faltam; i++) {
            ChefeEntity c = criar(p, t, o, fase, lacaio);
            if (c == null) continue;
            colocar(m, p, c, lacaio ? 9 : 7);
            c.setAttackTarget(p);
        }
        if (s.getInt("conta") == 0 && fase == 0 && !o.fala.isEmpty()) PacoteTexto.fala(p, "dragonblockc.npc." + o.quem, o.fala);
    }

    private static ChefeEntity criar(ServerPlayerEntity p, int t, Objetivo o, int fase, boolean lacaio) {
        // Vida e dano do original, presos ao que o jogador aguenta e consegue causar: nem um golpe so, nem impossivel.
        double golpe = Math.max(1 + CoreRegras.bonusDano(p), (4 + CoreRegras.efetivo(p, CoreRegras.ESP) * 0.4) * CoreDados.lib(p) / 100.0), extra = 1 + 0.5 * CoreDados.saga(p).getInt("voltas");
        double vida = preso(o.vida / 20, golpe * (lacaio ? 3 : 14), golpe * (lacaio ? 8 : 45)), defesa = CoreRegras.fatorDefesa(p);
        double dano = preso(o.dano / 40, p.getMaxHealth() / (lacaio ? 34 : 16) / defesa, p.getMaxHealth() / (lacaio ? 16 : 6.5) / defesa);
        if (!o.formas.isEmpty()) vida /= Math.sqrt(1 + o.formas.size());
        for (int i = 0; i < fase; i++) { dano *= o.forca.get(i); vida *= 1.08; }
        int grupo = Grupo.perto(p, 64).size();
        vida *= extra * Ficha.vidaInimigo(p) * (1 + 0.7 * grupo);
        ChefeEntity c = ChefeEntity.criar(p.getServerWorld(), p, fase == 0 ? o.quem : o.formas.get(fase - 1), vida, dano * extra * Ficha.danoInimigo(p), lacaio);
        if (c == null) return null;
        c.daTrilha(t);
        if (o.quem.equals("homem_invisivel")) c.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 1000000, 0, false, false));
        return c;
    }

    private static double preso(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }

    private static void colocar(ServerWorld m, PlayerEntity p, Entity c, double longe) {
        for (int i = 0; i < 24; i++) {
            double a = m.rand.nextDouble() * Math.PI * 2, d = longe + m.rand.nextDouble() * 4 - i * 0.2;
            double x = p.getPosX() + Math.cos(a) * d, z = p.getPosZ() + Math.sin(a) * d;
            double y = p.getPosY();
            BlockPos b = new BlockPos(x, y, z);
            int topo = m.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, b.getX(), b.getZ());
            if (Math.abs(topo - y) < 12) y = topo;
            else { // dentro de uma construcao ou caverna: mesmo andar do jogador
                int k = 0;
                while (k < 6 && m.getBlockState(b).getMaterial().blocksMovement()) { b = b.up(); k++; }
                while (k > -6 && !m.getBlockState(b.down()).getMaterial().blocksMovement()) { b = b.down(); k--; }
                y = b.getY();
            }
            if (i < 20 && (m.getBlockState(new BlockPos(x, y, z)).getMaterial().blocksMovement() || m.getBlockState(new BlockPos(x, y - 1, z)).getMaterial().isLiquid())) continue;
            c.setLocationAndAngles(x, y, z, (float) Math.toDegrees(Math.atan2(p.getPosZ() - z, p.getPosX() - x)) - 90, 0);
            break;
        }
        if (c.getPosX() == 0 && c.getPosZ() == 0) c.setLocationAndAngles(p.getPosX() + 2, p.getPosY(), p.getPosZ() + 2, 0, 0);
        m.addEntity(c);
        ModSons.tocar(c, ModSons.MOV_TELEPORTE.get(), 1.0f);
        m.spawnParticle(net.minecraft.particles.ParticleTypes.CLOUD, c.getPosX(), c.getPosY() + 1, c.getPosZ(), 14, 0.3, 0.8, 0.3, 0.02);
    }

    /** Chamado quando um inimigo da saga morre. */
    static void derrotou(ChefeEntity c) {
        if (!(c.world instanceof ServerWorld)) return;
        PlayerEntity d = c.world.getPlayerByUuid(c.dono());
        if (!(d instanceof ServerPlayerEntity)) return;
        contar((ServerPlayerEntity) d, c, true);
        for (ServerPlayerEntity o : Grupo.perto((ServerPlayerEntity) d, 64)) contar(o, c, false);
    }

    private static void contar(ServerPlayerEntity p, ChefeEntity c, boolean dono) {
        int t = c.trilha();
        Missao m = missao(p, t);
        CompoundNBT s = estado(p, t);
        if (m == null || !s.getBoolean("ativo")) return;
        List<Objetivo> l = m.objetivos(saiyajin(p));
        int passo = s.getInt("passo");
        if (passo >= l.size() || l.get(passo).tipo != Tipo.LUTA) return;
        Objetivo o = l.get(passo);
        int fase = s.getInt("fase");
        if (!c.getSkin().equals(fase == 0 ? o.quem : o.formas.get(Math.min(fase, o.formas.size()) - 1))) return;
        if (fase < o.formas.size()) { // transforma-se em vez de cair
            s.putInt("fase", fase + 1);
            s.putLong("proxima", p.world.getGameTime() + 100);
            if (!dono) return;
            ChefeEntity n = criar(p, t, o, fase + 1, false);
            if (n == null) return;
            n.setLocationAndAngles(c.getPosX(), c.getPosY(), c.getPosZ(), c.rotationYaw, 0);
            c.world.addEntity(n);
            n.setAttackTarget(p);
            n.hurtResistantTime = 40;
            ModSons.tocar(n, ModSons.FORMA_EXPLOSAO.get(), 1.4f);
            ((ServerWorld) c.world).spawnParticle(net.minecraft.particles.ParticleTypes.EXPLOSION, n.getPosX(), n.getPosY() + 1, n.getPosZ(), 8, 1, 1, 1, 0);
            com.jinryuu.dragonblockc.rede.PacoteEfeito.tremor(n, n.getPosX(), n.getPosY(), n.getPosZ(), 40, 2.2f, 14);
            Rede.sincronizar(p);
            return;
        }
        s.putInt("conta", s.getInt("conta") + 1);
        if (s.getInt("conta") >= o.quantos && !o.fim.isEmpty()) PacoteTexto.fala(p, "dragonblockc.npc." + o.quem, o.fim);
        s.putLong("proxima", p.world.getGameTime() + 50);
        Rede.sincronizar(p);
    }

    // ------------------------------------------------------------------ conversas

    /** Sem as construcoes no mundo (config), o personagem vem ate o jogador. */
    private static void garantirPersonagem(ServerPlayerEntity p, CompoundNBT s, Objetivo o) {
        if (com.jinryuu.dragonblockc.Config.CONSTRUCOES.get() || p.world.getGameTime() < s.getLong("proxima")) return;
        s.putLong("proxima", p.world.getGameTime() + 400);
        if (!p.world.getEntitiesWithinAABB(LutadorEntity.class, p.getBoundingBox().grow(48), x -> x.getSkin().equals(o.quem)).isEmpty()) return;
        LutadorEntity n = ModEntidades.LUTADOR.get().create(p.world);
        if (n == null) return;
        n.vestir(o.quem);
        n.comoMorador();
        colocar(p.getServerWorld(), p, n, 6);
    }

    /** true se a conversa fazia parte da saga. */
    static boolean conversou(ServerPlayerEntity p, String skin) {
        for (int t = 0; t < TRILHAS.length; t++) {
            Missao m = missao(p, t);
            CompoundNBT s = estado(p, t);
            if (m == null || !valendo(s, m, saiyajin(p))) continue;
            List<Objetivo> l = m.objetivos(saiyajin(p));
            int passo = s.getInt("passo");
            if (passo == 0 && l.get(0).botao()) s.putInt("passo", ++passo);
            if (passo >= l.size() || l.get(passo).tipo != Tipo.FALA || !l.get(passo).quem.equals(skin)) continue;
            Objetivo o = l.get(passo);
            if (!o.fala.isEmpty()) com.jinryuu.dragonblockc.rede.PacoteConversa.dizer(p, "dragonblockc.npc." + skin, o.fala);
            if (!o.fim.isEmpty()) com.jinryuu.dragonblockc.rede.PacoteConversa.dizer(p, o.fim.endsWith(".b") ? "dragonblockc.saga.voce_fala" : "dragonblockc.npc." + skin, o.fim);
            s.putInt("conta", 1);
            andar(p, t);
            return true;
        }
        return false;
    }

    private static void limparInimigos(ServerPlayerEntity p, int t) {
        for (ChefeEntity x : p.world.getEntitiesWithinAABB(ChefeEntity.class, p.getBoundingBox().grow(128))) if (x.da(p, t)) x.remove();
    }

    // ------------------------------------------------------------------ eventos

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dano(LivingHurtEvent e) {
        if (e.getEntityLiving() instanceof ChefeEntity) e.setAmount(e.getAmount() / ((ChefeEntity) e.getEntityLiving()).divisor());
    }

    @SubscribeEvent
    public static void renasceu(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayerEntity)) return;
        for (int t = 0; t < TRILHAS.length; t++) estado(e.getPlayer(), t).putLong("proxima", e.getPlayer().world.getGameTime() + 400); // 20 s de folga
    }

    @SubscribeEvent
    public static void mudouDeMundo(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
        DimensionType vegeta = ModMundos.tipoVegeta();
        if (e.getTo() == ModNamek.tipo()) PacoteTexto.titulo(p, "dragonblockc.lugar.namek", "dragonblockc.lugar.namek.texto");
        else if (e.getTo() == vegeta) PacoteTexto.titulo(p, "dragonblockc.lugar.vegeta", "dragonblockc.lugar.vegeta.texto");
        else if (e.getFrom() == ModNamek.tipo() || e.getFrom() == vegeta) PacoteTexto.titulo(p, "dragonblockc.lugar.terra", "dragonblockc.lugar.terra.texto");
    }
}
