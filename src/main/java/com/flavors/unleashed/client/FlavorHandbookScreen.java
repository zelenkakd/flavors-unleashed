package com.flavors.unleashed.client;

import com.flavors.unleashed.flavor.FlavorCombo;
import com.flavors.unleashed.flavor.FlavorData;
import com.flavors.unleashed.handbook.HandbookClientData;
import com.flavors.unleashed.handbook.HandbookMechanics;
import com.flavors.unleashed.tag.TasteFamily;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public final class FlavorHandbookScreen extends Screen {
    private static final ResourceLocation BOOK = ResourceLocation.fromNamespaceAndPath("flavors_unleashed", "textures/gui/flavorsunleashedbook.png");
    private static final int INK=0x3B2428, MUTED=0x6E4B42, ACCENT=0x68387A, BADGE=0x543B3E, EDGE=0x361D24;
    private static final int BODY_W=112, BODY_H=140, X=17, Y=13;
    private enum Tab { FLAVORS, COMBOS, COLLECTION }
    private record Row(FormattedCharSequence text, List<TasteFamily> icons, List<ResourceLocation> items,
                       TasteFamily target, int color, int height) {}
    private Tab tab=Tab.FLAVORS;
    private TasteFamily detail;
    private int page;
    private List<List<Row>> pages=List.of();
    private Object lastProfiles, lastDiscovered, lastCombos, lastMechanics;

    public FlavorHandbookScreen() { super(Component.translatable("handbook.title")); }
    @Override protected void init() { rebuild(); }
    @Override public boolean isPauseScreen() { return false; }
    private Component tr(String key, Object... args) { return Component.translatable("handbook."+key, args); }
    private Component name(TasteFamily f) { return Component.translatable("tooltip.flavors_unleashed."+f.id()); }
    private String number(double n) { return BigDecimal.valueOf(n).stripTrailingZeros().toPlainString(); }
    private void sound() { minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F)); }

    private void add(List<Row> rows, Component text, List<TasteFamily> icons, TasteFamily target, int color) {
        int indent=icons.isEmpty()?0:Math.min(icons.size(), 7)*13;
        var lines=font.split(text, Math.max(21, BODY_W-indent));
        for (int i=0;i<lines.size();i++)
            rows.add(new Row(lines.get(i),i==0?icons:List.of(),List.of(),target,color,11));
    }
    private void text(List<Row> rows, Component text, int color) { add(rows,text,List.of(),null,color); }
    private void gap(List<Row> rows) { rows.add(new Row(null,List.of(),List.of(),null,INK,4)); }
    private void block(List<List<Row>> result, List<Row> rows) {
        if (rows.isEmpty()) return;
        int height=rows.stream().mapToInt(Row::height).sum();
        if (result.isEmpty() || (height<=BODY_H && used(result.getLast())+height>BODY_H)) result.add(new ArrayList<>());
        for (Row row:rows) {
            if (used(result.getLast())+row.height()>BODY_H) result.add(new ArrayList<>());
            result.getLast().add(row);
        }
    }
    private int used(List<Row> rows) { return rows.stream().mapToInt(Row::height).sum(); }

    private Component line(HandbookMechanics.Line l) {
        return switch(l.kind()) {
            case EFFECT -> effect(l.effect(),l.amplifier(),l.ticks());
            case DAMAGE -> tr(l.amplifier()==1?"damage_nonlethal":"damage",number(l.amount()));
            case CLEANSE -> tr("cleanse",(int)l.amount());
            case EXTINGUISH -> tr("extinguish");
        };
    }
    private Component effect(ResourceLocation id,int amp,int ticks) {
        Component name=BuiltInRegistries.MOB_EFFECT.getHolder(id)
                .map(h->h.value().getDisplayName()).orElse(Component.literal(id.toString()));
        return tr("effect",name,amp+1,number(ticks/20.0));
    }
    private Component join(List<Component> values,String key) {
        if (values.isEmpty()) return Component.empty();
        Component result=values.getFirst();
        for (int i=1;i<values.size();i++) result=tr(key,result,values.get(i));
        return result;
    }
    private Component requirements(java.util.Map<TasteFamily,Integer> req) {
        return join(req.entrySet().stream().sorted(java.util.Map.Entry.comparingByKey())
                .map(e->tr("requirement",name(e.getKey()),e.getValue())).toList(),"and");
    }
    private List<ResourceLocation> eligible(TasteFamily family) {
        return FlavorData.clientSnapshot().entrySet().stream().filter(e->e.getValue().level(family)>0)
                .map(java.util.Map.Entry::getKey).filter(id->BuiltInRegistries.ITEM.getOptional(id)
                    .map(item->{ ItemStack s=item.getDefaultInstance(); return s.has(DataComponents.FOOD) && !FlavorData.isPotion(s); }).orElse(false))
                .toList();
    }
    private void rebuild() {
        List<List<Row>> result=new ArrayList<>();
        if (tab==Tab.FLAVORS && detail==null) {
            List<Row> rows=new ArrayList<>();
            text(rows,tr("tabs.flavors"),ACCENT); gap(rows);
            for (TasteFamily f:TasteFamily.values()) add(rows,name(f),List.of(f),f,INK);
            block(result,rows);
        } else if (tab==Tab.FLAVORS) {
            List<Row> rows=new ArrayList<>();
            add(rows,name(detail),List.of(detail),null,ACCENT); gap(rows);
            text(rows,Component.translatable("handbook.flavor."+detail.id()+".description"),INK);
            var tiers=HandbookClientData.mechanics().get(detail);
            if (tiers!=null) for (int i=0;i<tiers.size();i++) {
                gap(rows); text(rows,tr("level",i+1),ACCENT);
                for (var l:tiers.get(i)) text(rows,line(l),INK);
            }
            block(result,rows);
        } else if (tab==Tab.COMBOS) {
            List<Row> intro=new ArrayList<>();
            text(intro,tr("tabs.combos"),ACCENT); text(intro,tr("combos.intro"),MUTED); gap(intro); block(result,intro);
            if (HandbookClientData.combos().isEmpty()) {
                List<Row> empty=new ArrayList<>(); text(empty,tr("combos.empty"),MUTED); block(result,empty);
            }
            for (FlavorCombo c:HandbookClientData.combos()) {
                List<Row> rows=new ArrayList<>();
                var icons=new java.util.LinkedHashSet<TasteFamily>(c.requires().keySet());
                c.anyOf().forEach(g->icons.addAll(g.keySet()));
                if (!icons.isEmpty()) rows.add(new Row(null,icons.stream().limit(8).toList(),List.of(),null,INK,13));
                String base="handbook.combo."+c.id().getNamespace()+"."+c.id().getPath();
                text(rows,Component.translatableWithFallback(base+".name",c.id().toString()),ACCENT);
                Component desc=Component.translatableWithFallback(base+".description","");
                if (!desc.getString().isEmpty()) text(rows,desc,MUTED);
                List<Component> conditions=new ArrayList<>();
                if (!c.requires().isEmpty()) conditions.add(requirements(c.requires()));
                if (!c.anyOf().isEmpty()) conditions.add(join(c.anyOf().stream().map(this::requirements).toList(),"or"));
                if (c.minDistinct()>0) conditions.add(tr("distinct",c.minDistinct()));
                if (!c.forbidden().isEmpty()) conditions.add(tr("forbidden",join(c.forbidden().stream().sorted().map(this::name).toList(),"or")));
                text(rows,tr("trigger",join(conditions,"and")),MUTED);
                for (var e:c.effects()) text(rows,effect(BuiltInRegistries.MOB_EFFECT.getKey(e.effect().value()),e.amplifier(),e.ticks()),INK);
                for (var r:c.cancels()) {
                    Component what=r.flavor()!=null?name(r.flavor()):BuiltInRegistries.MOB_EFFECT.getHolder(r.effect())
                            .map(h->h.value().getDisplayName()).orElse(Component.literal(r.effect().toString()));
                    text(rows,tr("reduce",what,number(r.multiplier()*100)),MUTED);
                }
                gap(rows); block(result,rows);
            }
        } else if (detail==null) {
            List<Row> rows=new ArrayList<>();
            text(rows,tr("tabs.collection"),ACCENT); gap(rows);
            for (TasteFamily f:TasteFamily.values()) {
                var all=eligible(f);
                long found=all.stream().filter(HandbookClientData.discovered()::contains).count();
                add(rows,Component.empty().append(name(f)).append(Component.literal(" ")).append(tr("progress",found,all.size())),
                        List.of(f),f,INK);
            }
            block(result,rows);
        } else {
            var all=eligible(detail);
            var found=all.stream().filter(HandbookClientData.discovered()::contains)
                    .sorted(Comparator.comparing(id->new ItemStack(BuiltInRegistries.ITEM.get(id)).getHoverName().getString())).toList();
            List<Row> rows=new ArrayList<>();
            add(rows,name(detail),List.of(detail),null,ACCENT);
            text(rows,tr("progress",found.size(),all.size()),MUTED); gap(rows);
            if (found.isEmpty()) text(rows,tr("collection.empty"),MUTED);
            for (int i=0;i<found.size();i+=5)
                rows.add(new Row(null,List.of(),found.subList(i,Math.min(i+5,found.size())),null,INK,22));
            block(result,rows);
        }
        pages=result.isEmpty()?List.of(List.of()):result;
        page=Math.min(page,pages.size()-1);
        lastProfiles=FlavorData.clientSnapshot(); lastDiscovered=HandbookClientData.discovered();
        lastCombos=HandbookClientData.combos(); lastMechanics=HandbookClientData.mechanics();
    }
    private int left() { return (width-146)/2; }
    private int top() { return (height-180)/2+6; }
    private void icon(GuiGraphics g,TasteFamily f,int x,int y) {
        int size=FlavorIcons.size(f);
        g.fill(x-1,y-1,x+size+1,y+size+1,0xFF000000|EDGE);
        g.fill(x,y,x+size,y+size,0xFF000000|BADGE);
        g.blit(FlavorIcons.texture(f),x,y,0f,0f,size,size,size,size);
    }
    private Component tabName(Tab t) { return tr("tabs."+t.name().toLowerCase(java.util.Locale.ROOT)); }
    private int tabWidth(Tab t) { return font.width(tabName(t))+8; }
    private int tabsLeft() {
        int total=0; for (Tab t:Tab.values()) total+=tabWidth(t);
        return left()+(146-total)/2;
    }
    private void button(GuiGraphics g,int x,int y,int w,Component label,boolean active) {
        g.fill(x,y,x+w,y+12,active?0xFF68387A:0xFF916F72);
        g.fill(x+1,y+1,x+w-1,y+11,active?0xFFE3C99F:0xFFB89A83);
        g.drawString(font,label,x+(w-font.width(label))/2,y+2,INK,false);
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial) {
        renderTransparentBackground(g);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        super.render(g,mx,my,partial);
        if (pages.isEmpty() || lastProfiles!=FlavorData.clientSnapshot() || lastDiscovered!=HandbookClientData.discovered() || lastCombos!=HandbookClientData.combos()
                || lastMechanics!=HandbookClientData.mechanics()) rebuild();
        int l=left(), t=top();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(BOOK,l,t,20f,1f,146,180,256,256);
        int x=tabsLeft();
        for (Tab v:Tab.values()) {
            int w=tabWidth(v);
            button(g,x,t-(v==tab?15:12),w,tabName(v),v==tab);
            x+=w;
        }
        int y=t+Y;
        ItemStack hovered=ItemStack.EMPTY;
        for (Row row:pages.get(page)) {
            int ix=l+X;
            for (TasteFamily f:row.icons()) { icon(g,f,ix,y); ix+=13; }
            if (row.text()!=null) g.drawString(font,row.text(),ix,y+1,row.color(),false);
            for (ResourceLocation id:row.items()) {
                g.fill(ix,y,ix+20,y+20,0xFFA67C5E);
                g.fill(ix+1,y+1,ix+19,y+19,0xFFE3C99F);
                ItemStack stack=new ItemStack(BuiltInRegistries.ITEM.get(id));
                g.renderItem(stack,ix+2,y+2);
                if (mx>=ix && mx<ix+20 && my>=y && my<y+20) hovered=stack;
                ix+=22;
            }
            y+=row.height();
        }
        if (page>0) button(g,l+17,t+157,18,Component.literal("<"),true);
        if (page+1<pages.size()) button(g,l+108,t+157,18,Component.literal(">"),true);
        Component footer=detail==null?tr("page",page+1,pages.size()):tr("back");
        int fw=font.width(footer)+6;
        if (detail!=null) button(g,l+71-fw/2,t+157,fw,footer,true);
        else g.drawString(font,footer,l+71-font.width(footer)/2,t+159,MUTED,false);
        if (!hovered.isEmpty()) {
            List<Component> tips=new ArrayList<>(); tips.add(hovered.getHoverName());
            var profile=FlavorData.clientProfile(hovered);
            for (TasteFamily f:TasteFamily.values()) if (profile.level(f)>0)
                tips.add(tr("requirement",name(f),profile.level(f)));
            g.renderTooltip(font,tips,Optional.empty(),mx,my);
        }
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if (button!=0) return super.mouseClicked(mx,my,button);
        int l=left(),t=top(),x=tabsLeft();
        for (Tab v:Tab.values()) {
            int w=tabWidth(v);
            if (mx>=x && mx<x+w && my>=t-16 && my<t) {
                if (tab!=v || detail!=null) { tab=v; detail=null; page=0; rebuild(); sound(); }
                return true;
            }
            x+=w;
        }
        if (my>=t+155 && my<t+172) {
            if (mx>=l+15 && mx<l+37 && page>0) { page--; sound(); return true; }
            if (mx>=l+106 && mx<l+128 && page+1<pages.size()) { page++; sound(); return true; }
            if (detail!=null && mx>=l+37 && mx<l+106) { detail=null; page=0; rebuild(); sound(); return true; }
        }
        int y=t+Y;
        for (Row row:pages.get(page)) {
            if (row.target()!=null && mx>=l+X && mx<l+X+BODY_W && my>=y && my<y+row.height()) {
                detail=row.target(); page=0; rebuild(); sound(); return true;
            }
            y+=row.height();
        }
        return super.mouseClicked(mx,my,button);
    }
}