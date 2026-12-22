package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.rede.PacoteMovimento;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.GameSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Voo do proprio jogador, com inercia: flutua devagar, acelera na direcao do olhar, dispara correndo e freia aos poucos.
 * O servidor autoriza e cobra o ki; a velocidade e calculada aqui, porque e o cliente quem move o jogador.
 */
public class Voo {
    private static final double NORMAL = 0.85, VELOZ = 2.1, ACELERA = 0.075, FREIA = 0.045;
    private static Vec3d vel = Vec3d.ZERO, rajada = Vec3d.ZERO;
    private static double vertical;
    /** Rolagem da camera nas curvas e abertura da visao, com o valor do tick anterior para suavizar. */
    private static float rola, rolaAntes, abre, abreAntes, yawAntes;
    static float inclinacao(float p) { return MathHelper.lerp(p, rolaAntes, rola); }
    static float abertura(float p) { return MathHelper.lerp(p, abreAntes, abre); }
    private static int decolando, noAr;
    private static boolean voava, veloz;

    static boolean voando(ClientPlayerEntity p) {
        Visual v = ClienteEstado.VISUAIS.get(p.getUniqueID());
        return v != null && v.voando;
    }

    static void tecla(ClientPlayerEntity p) {
        if (ClienteEstado.raca < 0) return;
        if (voando(p)) { enviar(PacoteMovimento.VOO_OFF); return; }
        if (p.onGround) { p.jump(); decolando = 1; } else enviar(PacoteMovimento.VOO_ON);
    }

    private static void enviar(int acao) { Rede.CANAL.sendToServer(new PacoteMovimento(acao)); }

    /** Dash durante o voo: soma um empurrao que some sozinho. */
    static void impulso(Vec3d v) { rajada = rajada.add(v); }

    static void tick(Minecraft mc, ClientPlayerEntity p) {
        if (decolando > 0) {
            if (++decolando > 6) { decolando = 0; if (!p.onGround) enviar(PacoteMovimento.VOO_ON); }
        }
        boolean voa = voando(p);
        rolaAntes = rola; abreAntes = abre;
        float giro = MathHelper.wrapDegrees(p.rotationYaw - yawAntes);
        yawAntes = p.rotationYaw;
        rola += ((voa && veloz ? MathHelper.clamp(giro * 1.4f, -18, 18) : 0) - rola) * 0.12f;
        abre += ((voa && veloz ? (float) Math.min(0.3, vel.length() * 0.05) : 0) - abre) * 0.1f;
        if (!voa) {
            if (voava) { voava = false; veloz = false; vel = rajada = Vec3d.ZERO; vertical = 0; }
            return;
        }
        if (!voava) { voava = true; vel = p.getMotion().scale(0.6); rajada = Vec3d.ZERO; vertical = 0; noAr = 0; }
        noAr++;
        // O pulo duplo do modo criativo nao pode brigar com o voo do mod.
        if (p.abilities.isFlying) { p.abilities.isFlying = false; p.sendPlayerAbilities(); }

        GameSettings g = mc.gameSettings;
        boolean livre = mc.currentScreen == null && !Cinema.ativo();
        boolean frente = livre && g.keyBindForward.isKeyDown(), tras = livre && g.keyBindBack.isKeyDown();
        boolean esq = livre && g.keyBindLeft.isKeyDown(), dir = livre && g.keyBindRight.isKeyDown();
        boolean sobe = livre && g.keyBindJump.isKeyDown(), desce = livre && g.keyBindSneak.isKeyDown();
        boolean corre = frente && (g.keyBindSprint.isKeyDown() || p.isSprinting());
        if (corre != veloz) {
            veloz = corre;
            enviar(corre ? PacoteMovimento.VOO_RAPIDO : PacoteMovimento.VOO_NORMAL);
            if (corre) p.playSound(com.jinryuu.dragonblockc.ModSons.MOV_VOO.get(), 0.6f, 1.2f);
        }
        if (corre) p.setSprinting(true);

        Vec3d olhar = p.getLookVec();
        double yaw = Math.toRadians(p.rotationYaw);
        Vec3d direita = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d alvo = Vec3d.ZERO;
        if (frente) alvo = alvo.add(olhar);
        if (tras) alvo = alvo.add(olhar.scale(-0.6));
        if (dir) alvo = alvo.add(direita.scale(0.75));
        if (esq) alvo = alvo.add(direita.scale(-0.75));

        double fator = ClienteEstado.velocidade * (0.5 + Math.min(150, ClienteEstado.lib) / 200.0) * (0.95 + 0.05 * ClienteEstado.hab(com.jinryuu.dragonblockc.core.Habilidade.VOO))
                * (ClienteEstado.op(com.jinryuu.dragonblockc.core.Ficha.TURBO) ? 1.5 : 1);
        double max = Math.min(com.jinryuu.dragonblockc.Config.VOO_MAXIMO.get(), (corre ? VELOZ : NORMAL) * fator), rapidez = vel.length();
        if (alvo.lengthSquared() > 0.001) {
            double passo = Math.max(0.12 * fator, Math.min(max, rapidez + ACELERA * fator * (corre ? 2 : 1)));
            Vec3d desejada = alvo.normalize().scale(passo);
            double curva = corre ? 0.30 : 0.16; // quanto menor, mais larga e macia a curva
            vel = new Vec3d(MathHelper.lerp(curva, vel.x, desejada.x), MathHelper.lerp(curva, vel.y, desejada.y), MathHelper.lerp(curva, vel.z, desejada.z));
        } else {
            vel = rapidez < 0.02 ? Vec3d.ZERO : vel.scale(Math.max(0, rapidez - FREIA * fator) / rapidez);
        }

        double altura = sobe ? 0.7 * fator : desce ? -0.7 * fator : 0;
        vertical = MathHelper.lerp(0.14, vertical, altura);
        double flutua = alvo.lengthSquared() < 0.001 && !sobe && !desce ? MathHelper.sin(p.ticksExisted / 10f) * 0.008 : 0;

        // Apanhou: o empurrao do golpe entra no voo em vez de ser ignorado.
        if (p.hurtTime == 9) { rajada = rajada.add(p.getMotion().subtract(vel).scale(0.7)); vel = vel.scale(0.4); }
        rajada = rajada.lengthSquared() < 0.001 ? Vec3d.ZERO : rajada.scale(0.86);

        p.setMotion(vel.x + rajada.x, vel.y + rajada.y + vertical + flutua, vel.z + rajada.z);
        p.fallDistance = 0;
        if (p.onGround && noAr > 10 && !sobe && vel.y <= 0.05) enviar(PacoteMovimento.VOO_OFF); // pousou
    }
}
