package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.util.NonNullList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Pagina de receitas da ajuda original: quatro mesas por pagina e as categorias do lado esquerdo. */
class TelaReceitas extends TelaDbc {
    private static final String R = "dragonblockc.receitas.";
    private static final String[] CATEGORIAS = {"itens", "roupas", "armas", "blocos"};
    private static int categoria, pagina;
    private final List<List<IRecipe<?>>> todas = new ArrayList<>();
    private ItemStack sobre = ItemStack.EMPTY;

    TelaReceitas() {
        super(AJUDA);
        for (int i = 0; i < CATEGORIAS.length; i++) todas.add(new ArrayList<>());
        if (Minecraft.getInstance().world == null) return;
        for (IRecipe<?> r : Minecraft.getInstance().world.getRecipeManager().getRecipes())
            if (r.getId().getNamespace().equals(DragonBlockC.MODID) && r.getType() == IRecipeType.CRAFTING && r instanceof ICraftingRecipe && !r.getRecipeOutput().isEmpty() && r.getIngredients().size() <= 9) todas.get(qual(r.getRecipeOutput().getItem())).add(r);
        for (List<IRecipe<?>> l : todas) l.sort(Comparator.comparing(r -> r.getId().getPath()));
    }

    private static int qual(Item i) { return i instanceof ArmorItem ? 1 : i instanceof SwordItem || i instanceof ToolItem ? 2 : i instanceof BlockItem ? 3 : 0; }
    private List<IRecipe<?>> lista() { return todas.get(categoria); }
    private int paginas() { return Math.max(1, (lista().size() + 3) / 4); }

    @Override
    protected void montar() {
        pagina = Math.max(0, Math.min(paginas() - 1, pagina));
        int w = 0;
        for (String c : CATEGORIAS) w = Math.max(w, font.getStringWidth(t(R + c)) + 8);
        w = Math.min(w, Math.max(30, gl - 4));
        for (int i = 0; i < CATEGORIAS.length; i++) {
            int c = i;
            Botao b = addButton(new Botao(gl - w - 2, gt + 20 + i * 22, w, 20, t(R + CATEGORIAS[i]), x -> { categoria = c; pagina = 0; refazer(); }));
            b.ligado = c == categoria;
        }
        addButton(new Botao(gl + 6, gt + 142, 50, 15, t("dragonblockc.ajuda.menu"), b -> TelaTexto.inicio()).cor(0xC8C8C8));
        addButton(Botao.sinal(gl + 180, gt + 142, '<', true, b -> passar(-1)));
        addButton(Botao.sinal(gl + 232, gt + 142, '>', true, b -> passar(1)));
    }
    private void passar(int d) { pagina = Math.floorMod(pagina + d, paginas()); refazer(); }
    @Override public boolean mouseScrolled(double x, double y, double d) { passar(d > 0 ? -1 : 1); return true; }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        escrever("\u00a71" + t(R + "titulo") + ": " + t(R + CATEGORIAS[categoria]), gl + 8, gt + 4);
        meio(pagina + 1 + "/" + paginas(), gl + 214, gt + 146);
        sobre = ItemStack.EMPTY;
        List<IRecipe<?>> l = lista();
        for (int i = 0; i < 4; i++) {
            int k = pagina * 4 + i, x = gl + 6 + 122 * (i % 2), y = gt + 6 + 65 * (i / 2);
            Gui.usar(k < l.size() ? "ajuda_receita" : "ajuda_vazia"); Gui.normal();
            Gui.parte(x, y, 0, 0, 122, 69);
        }
        for (int i = 0; i < 4 && pagina * 4 + i < l.size(); i++) {
            IRecipe<?> r = l.get(pagina * 4 + i);
            int x = gl + 6 + 122 * (i % 2), y = gt + 6 + 65 * (i / 2), larg = r instanceof ShapedRecipe ? ((ShapedRecipe) r).getRecipeWidth() : 3;
            item(r.getRecipeOutput(), x + 98, y + 32, mx, my);
            NonNullList<Ingredient> in = r.getIngredients();
            for (int k = 0; k < in.size(); k++) {
                ItemStack[] op = in.get(k).getMatchingStacks();
                if (op.length > 0) item(op[minecraft.player.ticksExisted / 25 % op.length], x + 4 + k % larg * 18, y + 14 + k / larg * 18, mx, my);
            }
        }
        if (!sobre.isEmpty()) dica = sobre.getDisplayName().getFormattedText();
    }

    private void item(ItemStack s, int x, int y, int mx, int my) {
        itemRenderer.renderItemAndEffectIntoGUI(s, x, y);
        itemRenderer.renderItemOverlays(font, s, x, y);
        com.mojang.blaze3d.systems.RenderSystem.disableLighting();
        if (em(mx, my, x, y, 16, 16)) sobre = s;
    }
}
