package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.ki.Tecnica;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

/** Poses de voo, luta, ki e cena. Usadas pelo corpo e pelas roupas, para nunca se separarem. */
public class Poses {
    private static void ir(ModelRenderer m, float quanto, float x, float y, float z) {
        m.rotateAngleX = MathHelper.lerp(quanto, m.rotateAngleX, x);
        m.rotateAngleY = MathHelper.lerp(quanto, m.rotateAngleY, y);
        m.rotateAngleZ = MathHelper.lerp(quanto, m.rotateAngleZ, z);
    }

    private static void bracos(BipedModel<?> m, float q, float x, float y, float z) {
        ir(m.bipedRightArm, q, x, y, z);
        ir(m.bipedLeftArm, q, x, -y, -z);
    }

    private static void pernas(BipedModel<?> m, float q, float direita, float esquerda, float z) {
        ir(m.bipedRightLeg, q, direita, 0, z);
        ir(m.bipedLeftLeg, q, esquerda, 0, -z);
    }

    public static void aplicar(BipedModel<?> m, LivingEntity e, float idade, float pitch) {
        Anim a = Anim.olhar(e.getUniqueID());
        if (a == null || idade == 0) return; // idade 0 = braco em primeira pessoa
        float onda = MathHelper.sin(idade * 0.12f) * 0.06f;

        float voo = Anim.v(a.voo), rapido = Anim.v(a.rapido);
        if (voo > 0) {
            float f = Anim.v(a.frente);
            bracos(m, voo * 0.85f, 0.15f + f * 0.25f, 0, 0.28f + onda);
            pernas(m, voo, 0.35f + f * 0.25f + onda, 0.08f + f * 0.3f - onda, 0.04f);
            m.bipedBody.rotateAngleY *= 1 - voo;
        }
        if (rapido > 0) { // corpo deitado: bracos colados, cabeca erguida
            bracos(m, rapido, 0.2f + onda * 0.5f, 0, 0.14f);
            pernas(m, rapido, 0.08f + onda, 0.08f - onda, 0.03f);
            m.bipedHead.rotateAngleX = MathHelper.lerp(rapido, m.bipedHead.rotateAngleX, -1.25f);
            m.bipedHead.rotateAngleY *= 1 - rapido;
        }
        if (a.dash > 0) {
            float q = Math.min(1, a.dash / 4f);
            bracos(m, q, 0.9f, 0, 0.25f);
            pernas(m, q, -0.5f, 0.7f, 0);
        }

        float carga = Anim.v(a.carga);
        if (carga > 0) {
            float treme = MathHelper.sin(idade * 2.6f) * 0.03f;
            bracos(m, carga, -0.45f + treme, 0.25f, 0.55f + treme);
            pernas(m, carga * (1 - voo), 0, 0, 0.16f);
        }
        if (a.preparo >= 0) preparar(m, Tecnica.porOrdinal(a.preparo), idade);
        else if (a.disparo > 0) disparar(m, Tecnica.porOrdinal(a.ultimoPreparo), Math.min(1, a.disparo / 4f), pitch);

        if (a.golpeTicks > 0) golpe(m, a);
        float bloqueio = Anim.v(a.bloqueio);
        if (bloqueio > 0) bracos(m, bloqueio, -1.75f, -0.7f, 0);
        if (a.danca >= 0) danca(m, a);
        if (a.cena >= 0) cena(m, a, idade);
        m.bipedHeadwear.copyModelAngles(m.bipedHead);
    }

    private static void preparar(BipedModel<?> m, Tecnica t, float idade) {
        float treme = MathHelper.sin(idade * 2.2f) * 0.02f;
        switch (t) {
            case KAMEHAMEHA: case GALICK: // maos juntas ao lado da cintura
                ir(m.bipedRightArm, 1, 0.45f + treme, 0.2f, 0.25f);
                ir(m.bipedLeftArm, 1, -0.55f + treme, 0.95f, 0.35f);
                pernas(m, 0.7f, 0.25f, -0.35f, 0.08f);
                break;
            case FINAL_FLASH: bracos(m, 1, 0, 0, 1.5f + treme); break;
            case MASENKO: bracos(m, 1, -2.7f + treme, -0.4f, 0); break;
            case GENKI: case SUPERNOVA: case BOLA_VINGANCA: bracos(m, 1, -3.05f + treme, 0, 0.12f); break;
            case MAKANKO: ir(m.bipedRightArm, 1, -2.25f, -0.55f, treme); break;
            case KIENZAN: ir(m.bipedRightArm, 1, -3.0f, 0, 0.1f + treme); break;
            case KIKOHO: bracos(m, 1, -1.5f, -0.55f, treme); break;
            default: ir(m.bipedRightArm, 1, -1.5f + treme, -0.1f, 0);
        }
    }

    private static void disparar(BipedModel<?> m, Tecnica t, float q, float pitch) {
        float x = -1.55f + (float) Math.toRadians(pitch);
        switch (t) {
            case RAJADA: case DODONPA: case MAKANKO: case KIENZAN: case RAIO_MORTE: case RAIO_DOCE: case CHUVA: case GRANADA:
                ir(m.bipedRightArm, q, x, -0.05f, 0);
                break;
            default:
                bracos(m, q, x, -0.2f, 0);
                pernas(m, q * 0.6f, 0.3f, -0.4f, 0.05f);
        }
    }

    private static void golpe(BipedModel<?> m, Anim a) {
        float q = MathHelper.sin((a.golpeTicks - Anim.parcial() + 0.5f) / 8f * (float) Math.PI);
        q = MathHelper.clamp(q * 1.3f, 0, 1);
        switch (a.golpe) {
            case 1: ir(m.bipedRightArm, q, -1.6f, -0.15f, 0); ir(m.bipedLeftArm, q, 0.5f, 0, -0.2f); break;
            case 2: ir(m.bipedLeftArm, q, -1.6f, 0.15f, 0); ir(m.bipedRightArm, q, 0.5f, 0, 0.2f); break;
            case 3: ir(m.bipedRightLeg, q, -1.6f, -0.2f, 0.1f); bracos(m, q, 0.4f, 0, 0.5f); break; // chute
            default: bracos(m, q, -2.6f, 0.1f, 0.05f); // os dois punhos
        }
    }

    /** Dedos longe do parceiro, giro dos bracos por cima com o joelho erguido, e as pontas dos dedos juntas. */
    private static void danca(BipedModel<?> m, Anim a) {
        float t = (a.danca + Anim.parcial()) / a.dancaTotal;
        if (a.dancaTotal <= 40) { bracos(m, Math.min(1, t * 3), -0.3f, 0, 0.6f); return; } // Potara: os corpos se atraem
        boolean esq = a.dancaLado > 0;
        ModelRenderer perto = esq ? m.bipedLeftArm : m.bipedRightArm, longe = esq ? m.bipedRightArm : m.bipedLeftArm;
        ModelRenderer pPerto = esq ? m.bipedLeftLeg : m.bipedRightLeg, pLonge = esq ? m.bipedRightLeg : m.bipedLeftLeg;
        float s = esq ? 1 : -1; // sinal do lado de fora
        float q1 = MathHelper.clamp(t / 0.12f, 0, 1), q2 = MathHelper.clamp((t - 0.42f) / 0.14f, 0, 1), q3 = MathHelper.clamp((t - 0.7f) / 0.12f, 0, 1);
        ir(longe, q1, 0, 0, s * 1.5f);
        ir(perto, q1, -1.5f, s * 1.25f, 0);
        float anda = MathHelper.sin(t * 40) * 0.3f * q1 * (1 - q2);
        ir(pPerto, q1, 0, 0, -s * Math.abs(anda));
        ir(pLonge, q1, 0, 0, s * Math.abs(anda));
        ir(perto, q2, 0, 0, -s * 1.5f);
        ir(longe, q2, -1.5f, -s * 1.25f, 0);
        ir(pPerto, q2 * (1 - q3), -1.1f, 0, 0);
        ir(perto, q3, -0.2f, 0, -s * 1.9f);
        ir(longe, q3, -0.3f, 0, -s * 2.6f); // passa por cima da cabeca
        ir(pLonge, q3, 0, 0, s * 0.45f);
        ir(m.bipedHead, q2, 0, -s * 0.8f, 0);
    }

    private static void cena(BipedModel<?> m, Anim a, float idade) {
        float t = a.cenaTicks + Anim.parcial();
        float forca = MathHelper.clamp(t / Cenas.EXPLODE, 0, 1);
        float treme = MathHelper.sin(idade * 3.1f) * 0.05f * forca;
        if (t < 55) { // concentra, de cabeca baixa
            float q = MathHelper.clamp(t / 12f, 0, 1);
            bracos(m, q, -0.5f + treme, 0.3f, 0.35f + treme);
            pernas(m, q, 0, 0, 0.14f);
            ir(m.bipedHead, q, 0.45f, 0, treme);
        } else if (t < Cenas.EXPLODE + 12) { // grita para o alto
            float q = MathHelper.clamp((t - 55) / 14f, 0, 1);
            bracos(m, 1, MathHelper.lerp(q, -0.5f, 0.15f) + treme, 0.3f, MathHelper.lerp(q, 0.35f, 0.95f) + treme);
            pernas(m, 1, 0, 0, 0.2f);
            ir(m.bipedHead, 1, MathHelper.lerp(q, 0.45f, -0.75f), 0, treme);
        } else { // de pe, encarando a camera
            float q = 1 - MathHelper.clamp((t - Cenas.FIM + 12) / 12f, 0, 1);
            bracos(m, q, -0.1f, 0, 0.3f);
            pernas(m, q, 0, 0, 0.12f);
            ir(m.bipedHead, q, 0.08f, 0, 0);
        }
    }
}
