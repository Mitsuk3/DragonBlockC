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
        ALEM("alem", Onde.FIXO, 0, false, npc("enma", 75, 91, 53), npc("kaionorth", 107, 116, -3719), npc("hell01", 76, 31, 68)),
        TEMPO("tempo", Onde.FIXO, 0, false),
        KAMI("kami", Onde.FIXO, 0, true, npc("kami", 86, 217, 50), npc("piccolo1", 97, 217, 80), npc("vegeta2", 73, 217, 58), npc("karin", 77, 127, 40), npc("whis", 83, 217, 58)),
        CASA_KAME("casa_kame", Onde.AGUA, 250, true, npc("master_roshi", -2, -1, 6)),
        CASA_GOKU("casa_goku", Onde.PLANICIE, 300, true, npc("goku", 8, -1, 6)),
        ARENA_CELL("arena_cell", Onde.PLANICIE, 700, true),
        NAVE_FREEZA("nave_freeza", Onde.NAMEK, 150, true, npc("!soldier1", 12, -1, 0), npc("!soldier2", 12, -1, 4), npc("!soldier3", -12, -1, 0)),
        CASA_PATRIARCA("casa_patriarca", Onde.NAMEK, 200, true, npc("guru", -5, 1, -7), npc("namek01", -5, 1, -2)),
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
        Obra.ler(l.tipo.id).colocar(m, l.origem, blocos, l.tipo.alicerce, l.tipo.onde == Onde.PLANICIE || l.tipo.onde == Onde.NAMEK);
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
                List<Integer> b = falta(l).remove(c);
                if (b != null) s.colocar(m, l, c, b);
            }
        }
        for (Lugar l : s.lugares) s.povoar(m, l);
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
        if (t % 100 == 0) s.procurar(m);
        if (t % 40 == 0) s.anunciar(m);
    }

    private static boolean pronto(World m, int cx, int cz) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (!m.isBlockLoaded(new BlockPos((cx + x) << 4, 64, (cz + z) << 4))) return false;
        return true;
    }

    /** Escolhe, ja longe da vista, um lugar para o que ainda falta neste mundo. */
    private void procurar(ServerWorld m) {
        List<ServerPlayerEntity> js = m.getPlayers();
        PlayerEntity j = js.get(m.rand.nextInt(js.size()));
        double ang = m.rand.nextDouble() * Math.PI * 2, d = 90 + m.rand.nextInt(50);
        int x = (int) (j.getPosX() + Math.cos(ang) * d), z = (int) (j.getPosZ() + Math.sin(ang) * d);
        for (PlayerEntity o : js) if (o.getDistanceSq(x, o.getPosY(), z) < 80 * 80) return;
        boolean namek = ModNamek.ehNamek(m), terra = m.getDimension().getType() == net.minecraft.world.dimension.DimensionType.OVERWORLD;
        if (!namek && !terra) return;
        int menor = 255, maior = 0, agua = 0;
        for (int[] q : new int[][]{{0, 0}, {-14, -14}, {14, -14}, {-14, 14}, {14, 14}}) {
            if (!m.isBlockLoaded(new BlockPos(x + q[0], 64, z + q[1]))) return;
            int h = m.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x + q[0], z + q[1]);
            menor = Math.min(menor, h); maior = Math.max(maior, h);
            if (m.getBlockState(new BlockPos(x + q[0], h - 1, z + q[1])).getMaterial() == Material.WATER) agua++;
        }
        Biome.Category c = m.getBiome(new BlockPos(x, 64, z)).getCategory();
        for (Tipo t : Tipo.values()) {
            if (t.onde == Onde.FIXO || achar(t) != null || Math.sqrt((double) x * x + (double) z * z) < t.longe) continue;
            boolean serve = t.onde == Onde.AGUA ? terra && agua == 5 : agua == 0 && maior - menor <= 4
                    && (t.onde == Onde.NAMEK ? namek : terra && (c == Biome.Category.PLAINS || c == Biome.Category.SAVANNA || c == Biome.Category.FOREST));
            if (!serve) continue;
            criar(t, new BlockPos(x, t.onde == Onde.AGUA ? 61 : menor - 1, z));
            return;
        }
    }

    /** Titulo na primeira vez que cada jogador chega perto. */
    private void anunciar(ServerWorld m) {
        for (Lugar l : lugares) {
            if (l.tipo == Tipo.ALEM || l.tipo == Tipo.TEMPO || l.tipo == Tipo.NULO) continue;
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
