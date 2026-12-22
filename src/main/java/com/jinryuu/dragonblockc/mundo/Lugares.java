package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.Config;
import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Onde ficam as construcoes unicas de cada mundo, e o que ja foi colocado. Funciona tambem em mundos antigos. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Lugares extends WorldSavedData {
    private static final String NOME = "dragonblockc_lugares";

    public enum Onde { FIXO, PLANICIE, AGUA, NAMEK }

    public enum Tipo {
        ALEM("alem", Onde.FIXO, 0, false, npc("enma", 75, 91, 53), npc("kaionorth", 107, 116, -3719), npc("hell01", 76, 31, 68), npc("jin", 80, 91, 58)),
        TEMPO("tempo", Onde.FIXO, 0, false),
        KAMI("kami", Onde.FIXO, 0, true, npc("kami", 86, 217, 50), npc("piccolo1", 97, 217, 80), npc("vegeta2", 73, 217, 58), npc("karin", 77, 127, 40), npc("whis", 83, 217, 58), npc("trunks1", 57, 217, 80)),
        CASA_KAME("casa_kame", Onde.AGUA, 250, true, npc("master_roshi", -2, -1, 6)),
        CASA_GOKU("casa_goku", Onde.PLANICIE, 300, true, npc("goku", 8, -1, 6), npc("gohan1", 8, -1, 11)),
        ARENA_CELL("arena_cell", Onde.PLANICIE, 700, true, npc("cell3", 0, 2, 0)),
        NAVE_FREEZA("nave_freeza", Onde.NAMEK, 150, true, npc("!soldier1", 12, -1, 0), npc("!soldier2", 12, -1, 4), npc("!soldier3", -12, -1, 0), npc("freeza1", 12, -1, -5)),
        CASA_PATRIARCA("casa_patriarca", Onde.NAMEK, 200, true, npc("guru", -5, 1, -7), npc("namek01", -5, 1, -2)),
        /** No original a nave do Babidi fica enterrada: so a cupula aparece no fundo da cratera. */
        NAVE_BABIDI("nave_babidi", Onde.PLANICIE, 500, false, npc("babidi", 6, -20, 0), npc("!puipui", -9, -33, 4)),
        VILA_NAMEK("vila_namek", Onde.NAMEK, 60, true, npc("namek01", 3, -1, 4), npc("namek02", -5, -1, 2), npc("namek03", 5, -1, -4), npc("namek04", -3, -1, -5)),
        /** Reino Nulo: palco do Torneio do Poder, sala do Zeno e arena da Exposicao Zeno. */
        NULO("nulo", Onde.FIXO, 0, false, npc("whis", 73, 129, 108), npc("tournament_announcer", 78, 129, 104), npc("zeno", 179, 158, 71),
                npc("tournament_announcer", 384, 82, 72), npc("whis", 390, 82, 72));

        public final String id;
        final Onde onde;
        /** Distancia minima do ponto 0, 0. */
        final int longe;
        final boolean alicerce;
        final Npc[] npcs;
        Tipo(String id, Onde onde, int longe, boolean alicerce, Npc... npcs) { this.id = id; this.onde = onde; this.longe = longe; this.alicerce = alicerce; this.npcs = npcs; }
    }

    /** Posicao relativa a origem; y = -1 usa a superficie. "!" no nome = hostil. */
    private static class Npc { String skin; int x, y, z; }
    private static Npc npc(String s, int x, int y, int z) { Npc n = new Npc(); n.skin = s; n.x = x; n.y = y; n.z = z; return n; }

    private static class Lugar {
        Tipo tipo;
        BlockPos origem;
        final Set<Long> feitos = new HashSet<>();
        int npcs;
        /** Montado so quando preciso; null = nada a fazer. */
        Map<Long, List<Integer>> falta;
        boolean conferido;
        /** Lugar escolhido, mas a altura so e medida quando o terreno carregar. */
        boolean pendente;
    }

    private final List<Lugar> lugares = new ArrayList<>();

    public Lugares() { super(NOME); }
    public static Lugares obter(ServerWorld m) { return m.getSavedData().getOrCreate(Lugares::new, NOME); }

    private Lugar achar(Tipo t) { for (Lugar l : lugares) if (l.tipo == t) return l; return null; }
    /** Lugares que nenhum poder pode quebrar: sao unicos e nao voltam. */
    public static boolean protegido(World m, BlockPos p) {
        net.minecraft.world.dimension.DimensionType t = m.getDimension().getType();
        if (t == net.minecraft.world.dimension.DimensionType.OVERWORLD) {
            if (!Config.CONSTRUCOES.get()) return false;
            int x = p.getX(), y = p.getY(), z = p.getZ();
            return y > 160 && x >= 25 && x <= 129 && z >= -10 && z <= 94 || y > 60 && x >= 68 && x <= 86 && z >= 30 && z <= 51;
        }
        return t == ModMundos.tipoTempo() || t == ModMundos.tipoNulo() || t == ModMundos.tipoAlem() && p.getY() > 60;
    }

    /** null se ainda nao foi achado neste mundo. */
    public BlockPos onde(Tipo t) { Lugar l = achar(t); return l == null ? null : l.origem; }
    public boolean pendente(Tipo t) { Lugar l = achar(t); return l != null && l.pendente; }

    private Lugar criar(Tipo t, BlockPos o) {
        Lugar l = new Lugar();
        l.tipo = t; l.origem = o;
        lugares.add(l);
        markDirty();
        return l;
    }

    private static Map<Long, List<Integer>> falta(Lugar l) {
        if (!l.conferido) {
            l.conferido = true;
            l.falta = Obra.ler(l.tipo.id).porChunk(l.origem);
            l.falta.keySet().removeAll(l.feitos);
        }
        return l.falta;
    }

    private void colocar(ServerWorld m, Lugar l, long chunk, List<Integer> blocos) {
        Obra.ler(l.tipo.id).colocar(m, l.origem, blocos, l.tipo.alicerce, l.tipo != Tipo.NAVE_BABIDI && (l.tipo.onde == Onde.PLANICIE || l.tipo.onde == Onde.NAMEK));
        l.feitos.add(chunk);
        markDirty();
    }

    private void povoar(ServerWorld m, Lugar l) {
        for (int i = 0; i < l.tipo.npcs.length; i++) {
            Npc n = l.tipo.npcs[i];
            BlockPos p = l.origem.add(n.x, n.y, n.z);
            if ((l.npcs & 1 << i) != 0 || !l.feitos.contains(ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4)) || !m.isBlockLoaded(p)) continue;
            if (n.y == -1) p = new BlockPos(p.getX(), m.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()), p.getZ());
            else for (int k = 0; k < 6 && m.getBlockState(p).getMaterial().blocksMovement(); k++) p = p.up();
            LutadorEntity e = ModEntidades.LUTADOR.get().create(m);
            if (e == null) continue;
            boolean mau = n.skin.startsWith("!");
            e.vestir(mau ? n.skin.substring(1) : n.skin);
            e.comoMorador();
            if (mau) e.comoInimigo(); else e.fixar(p);
            e.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0);
            m.addEntity(e);
            l.npcs |= 1 << i;
            markDirty();
        }
    }

    /** Garante a construcao em volta do ponto de chegada antes de o jogador aparecer la. */
    public static void preparar(ServerWorld m, BlockPos p) {
        Lugares s = obter(m);
        s.fixos(m);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            m.getChunk((p.getX() >> 4) + x, (p.getZ() >> 4) + z);
            long c = ChunkPos.asLong((p.getX() >> 4) + x, (p.getZ() >> 4) + z);
            for (Lugar l : s.lugares) {
                if (l.pendente) continue;
                List<Integer> b = falta(l).remove(c);
                if (b != null) s.colocar(m, l, c, b);
            }
        }
        for (Lugar l : s.lugares) if (!l.pendente) s.povoar(m, l);
    }

    private void fixos(World m) {
        Tipo t = ModMundos.ehAlem(m) ? Tipo.ALEM : ModMundos.ehTempo(m) ? Tipo.TEMPO : ModMundos.ehNulo(m) ? Tipo.NULO : m.getDimension().getType() == net.minecraft.world.dimension.DimensionType.OVERWORLD ? Tipo.KAMI : null;
        if (t != null && achar(t) == null) criar(t, BlockPos.ZERO);
    }

    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.world instanceof ServerWorld) || e.world.getPlayers().isEmpty() || !Config.CONSTRUCOES.get()) return;
        ServerWorld m = (ServerWorld) e.world;
        long t = m.getGameTime();
        if (t % 5 != 0) return;
        Lugares s = obter(m);
        s.fixos(m);
        int vez = 3; // chunks por passada
        for (Lugar l : s.lugares) {
            if (l.pendente && !assentar(m, l)) continue;
            Map<Long, List<Integer>> f = falta(l);
            for (Iterator<Map.Entry<Long, List<Integer>>> i = f.entrySet().iterator(); vez > 0 && i.hasNext(); ) {
                Map.Entry<Long, List<Integer>> c = i.next();
                int cx = ChunkPos.getX(c.getKey()), cz = ChunkPos.getZ(c.getKey());
                if (!pronto(m, cx, cz)) continue;
                i.remove();
                s.colocar(m, l, c.getKey(), c.getValue());
                vez--;
            }
            if (t % 20 == 0) s.povoar(m, l);
        }
        if (t % 40 == 0) s.planejar(m, 1);
        if (t % 40 == 0) s.anunciar(m);
    }

    private static boolean pronto(World m, int cx, int cz) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (!m.isBlockLoaded(new BlockPos((cx + x) << 4, 64, (cz + z) << 4))) return false;
        return true;
    }

    private static boolean serve(ServerWorld m, Tipo t) {
        if (t.onde == Onde.FIXO) return false;
        return t.onde == Onde.NAMEK ? ModNamek.ehNamek(m) : m.getDimension().getType() == net.minecraft.world.dimension.DimensionType.OVERWORLD;
    }

    /** Escolhe o lugar de ate 'quantos' construcoes que faltam neste mundo, antes mesmo de alguem chegar la: assim /dbc loc sempre responde. */
    public void planejar(ServerWorld m, int quantos) {
        for (Tipo t : Tipo.values()) {
            if (quantos <= 0) return;
            if (!serve(m, t) || achar(t) != null) continue;
            BlockPos b = sortear(m, t);
            Lugar l = criar(t, new BlockPos(b.getX(), t.onde == Onde.AGUA ? 61 : 64, b.getZ()));
            l.pendente = true;
            quantos--;
        }
    }

    private BlockPos sortear(ServerWorld m, Tipo t) {
        net.minecraft.world.gen.ChunkGenerator<?> g = m.getChunkProvider().getChunkGenerator();
        java.util.Random r = new java.util.Random(m.getSeed() * 31 + t.ordinal() * 7919L);
        BlockPos reserva = null;
        int melhor = 999;
        double inicio = r.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 3000; i++) {
            double d = t.longe + 40 + i * 1.6, ang = inicio + i * 2.39996; // espiral
            int x = (int) (Math.cos(ang) * d), z = (int) (Math.sin(ang) * d);
            if (perto(x, z, 170) || gerado(m, x, z)) continue;
            Biome.Category c = g.getBiomeProvider().getNoiseBiome(x >> 2, 0, z >> 2).getCategory();
            if (t.onde == Onde.AGUA) {
                if (c != Biome.Category.OCEAN || g.getBiomeProvider().getNoiseBiome(x + 28 >> 2, 0, z + 28 >> 2).getCategory() != Biome.Category.OCEAN
                        || g.getBiomeProvider().getNoiseBiome(x - 28 >> 2, 0, z - 28 >> 2).getCategory() != Biome.Category.OCEAN) continue;
                return new BlockPos(x, 0, z);
            }
            if (t.onde == Onde.PLANICIE && c != Biome.Category.PLAINS && (i < 1500 || c != Biome.Category.SAVANNA && c != Biome.Category.FOREST && c != Biome.Category.DESERT)) continue;
            int menor = 255, maior = 0;
            for (int[] q : new int[][]{{0, 0}, {-16, -16}, {16, -16}, {-16, 16}, {16, 16}}) {
                int h = g.func_222529_a(x + q[0], z + q[1], Heightmap.Type.WORLD_SURFACE_WG);
                menor = Math.min(menor, h); maior = Math.max(maior, h);
            }
            if (menor < 63) continue; // agua ou lago
            if (maior - menor <= 3) return new BlockPos(x, 0, z);
            if (maior - menor < melhor) { melhor = maior - menor; reserva = new BlockPos(x, 0, z); }
        }
        return reserva != null ? reserva : new BlockPos(Math.cos(inicio) * (t.longe + 60), 0, Math.sin(inicio) * (t.longe + 60));
    }

    /** Nao aparece em cima do que o jogador ja explorou ou construiu. */
    private static boolean gerado(ServerWorld m, int x, int z) { return m.isBlockLoaded(new BlockPos(x, 64, z)); }

    private boolean perto(int x, int z, double d) {
        for (Lugar l : lugares) {
            double cx = l.tipo == Tipo.KAMI ? 77 : l.origem.getX(), cz = l.tipo == Tipo.KAMI ? 42 : l.origem.getZ();
            if ((x - cx) * (x - cx) + (z - cz) * (z - cz) < d * d) return true;
        }
        return false;
    }

    /** O terreno carregou: mede a altura de verdade. */
    private static boolean assentar(ServerWorld m, Lugar l) {
        int x = l.origem.getX(), z = l.origem.getZ(), menor = 255;
        if (!pronto(m, x >> 4, z >> 4)) return false;
        if (l.tipo.onde == Onde.AGUA) menor = 62;
        else {
            int[] h = new int[5];
            int i = 0;
            for (int[] q : new int[][]{{0, 0}, {-12, -12}, {12, -12}, {-12, 12}, {12, 12}}) h[i++] = m.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x + q[0], z + q[1]);
            java.util.Arrays.sort(h);
            menor = Math.max(63, h[1]);
        }
        l.origem = new BlockPos(x, menor - 1, z);
        l.pendente = false;
        obter(m).markDirty();
        return true;
    }

    /** Titulo na primeira vez que cada jogador chega perto. */
    private void anunciar(ServerWorld m) {
        for (Lugar l : lugares) {
            if (l.tipo == Tipo.ALEM || l.tipo == Tipo.TEMPO || l.tipo == Tipo.NULO || l.pendente) continue;
            BlockPos c = l.tipo == Tipo.KAMI ? new BlockPos(77, 200, 42) : l.origem;
            for (ServerPlayerEntity p : m.getPlayers()) {
                if (p.getDistanceSq(c.getX(), c.getY(), c.getZ()) > 45 * 45 || CoreDados.dados(p).getBoolean("viu_" + l.tipo.id)) continue;
                CoreDados.dados(p).putBoolean("viu_" + l.tipo.id, true);
                PacoteTexto.titulo(p, "dragonblockc.lugar." + l.tipo.id, "dragonblockc.lugar." + l.tipo.id + ".texto");
            }
        }
    }

    @Override
    public void read(CompoundNBT n) {
        lugares.clear();
        ListNBT l = n.getList("lugares", 10);
        for (int i = 0; i < l.size(); i++) {
            CompoundNBT c = l.getCompound(i);
            for (Tipo t : Tipo.values()) {
                if (!t.id.equals(c.getString("id"))) continue;
                Lugar g = new Lugar();
                g.tipo = t;
                g.origem = BlockPos.fromLong(c.getLong("origem"));
                g.npcs = c.getInt("npcs");
                g.pendente = c.getBoolean("pendente");
                for (long f : c.getLongArray("feitos")) g.feitos.add(f);
                lugares.add(g);
            }
        }
    }

    @Override
    public CompoundNBT write(CompoundNBT n) {
        ListNBT l = new ListNBT();
        for (Lugar g : lugares) {
            CompoundNBT c = new CompoundNBT();
            c.putString("id", g.tipo.id);
            c.putLong("origem", g.origem.toLong());
            c.putInt("npcs", g.npcs);
            c.putBoolean("pendente", g.pendente);
            long[] f = new long[g.feitos.size()];
            int i = 0;
            for (long v : g.feitos) f[i++] = v;
            c.putLongArray("feitos", f);
            l.add(c);
        }
        n.put("lugares", l);
        return n;
    }
}
