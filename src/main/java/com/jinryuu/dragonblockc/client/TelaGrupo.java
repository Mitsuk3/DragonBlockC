package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteComando.Tipo;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;

/** Pagina do grupo: convidar, aceitar, sair e ver como estao os outros. */
class TelaGrupo extends TelaDbc {
    private TextFieldWidget nome;
    private int antes = -1;

    TelaGrupo() { super(GRUPO); }

    private static CompoundNBT g() { return ficha().getCompound("grupo"); }
    private static ListNBT membros() { return g().getList("membros", 10); }

    @Override
    protected void montar() {
        String escrito = nome == null ? "" : nome.getText();
        nome = new TextFieldWidget(font, gl + 8, gt + 128, 120, 14, "");
        nome.setMaxStringLength(16);
        nome.setText(escrito);
        children.add(nome);
        addButton(new Botao(gl + 134, gt + 125, 56, 20, t("dragonblockc.grupo.botao_convidar"), b -> { PacoteComando.enviar(Tipo.GRUPO_CONVIDAR, nome.getText()); nome.setText(""); }));
        addButton(new Botao(gl + 193, gt + 125, 56, 20, t("dragonblockc.grupo.botao_sair"), b -> PacoteComando.enviar(Tipo.GRUPO_SAIR, ""))).active = !membros().isEmpty();
        if (g().contains("convite")) addButton(new Botao(gl + 150, gt + 100, 99, 20, t("dragonblockc.grupo.botao_aceitar"), b -> PacoteComando.enviar(Tipo.GRUPO_ACEITAR, "")));
        for (int i = 1; i < membros().size(); i++) { String n = membros().getCompound(i).getString("nome"); addButton(Botao.sinal(gl + 240, gt + 21 + i * 10, '-', false, b -> PacoteComando.enviar(Tipo.GRUPO_TIRAR, n)).dica(t("dragonblockc.grupo.tirar"))); }
        antes = g().hashCode();
    }

    @Override public void tick() { nome.tick(); if (antes != g().hashCode() && !nome.isFocused()) refazer(); }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        escrever("\u00a71" + t(M + GRUPO), gl + 8, gt + 6);
        ListNBT l = membros();
        if (l.isEmpty()) paragrafo(t("dragonblockc.grupo.vazio"), gl + 8, gt + 24, 238);
        for (int i = 0; i < l.size(); i++) {
            CompoundNBT m = l.getCompound(i);
            escrever((i == 0 ? "\u00a71* " : "  ") + m.getString("nome") + " \u00a78" + t("dragonblockc.ficha.nivel") + " " + m.getLong("nivel") + "  " + m.getInt("vida") + "%  \u00a79" + font.trimStringToWidth(t(m.getString("missao")), 90), gl + 8, gt + 22 + i * 10);
        }
        if (g().contains("convite")) escrever("\u00a74" + t("dragonblockc.grupo.convite", g().getString("convite")), gl + 8, gt + 92);
        escrever(t("dragonblockc.grupo.nome"), gl + 8, gt + 116);
        Gui.normal();
        nome.render(mx, my, parcial);
    }
}
