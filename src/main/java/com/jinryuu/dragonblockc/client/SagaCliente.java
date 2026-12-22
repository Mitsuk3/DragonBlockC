package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.saga.Capitulo;

import java.util.List;

/** Progresso da saga recebido do servidor. */
public class SagaCliente {
    static int trilha, principal, raca, progresso, meta;
    static boolean ativo;

    public static void atualizar(int trilha, int principal, int raca, int progresso, int meta, boolean ativo) {
        SagaCliente.trilha = trilha; SagaCliente.principal = principal; SagaCliente.raca = raca;
        SagaCliente.progresso = progresso; SagaCliente.meta = meta; SagaCliente.ativo = ativo;
    }

    static List<Capitulo> lista(int trilha) { return trilha == 1 ? Capitulo.daRaca(ClienteEstado.raca) : Capitulo.PRINCIPAL; }
    static int indice(int trilha) { return trilha == 1 ? raca : principal; }

    static Capitulo atual() {
        if (!ativo) return null;
        List<Capitulo> l = lista(trilha);
        return indice(trilha) < l.size() ? l.get(indice(trilha)) : null;
    }
}
