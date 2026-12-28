package com.ragsempire;
import java.util.*;
public class LookTest {
    static int fails=0; static void ck(boolean b,String m){ if(!b){ fails++; System.out.println("FAIL "+m); } }
    public static void main(String[] a){
        ck(Relics.RL.length==Relics.N,"RL covers every relic");
        ck(Relics.LL.length==Defs.LEG_ITEM.length,"LL covers every legendary");
        Set<String> seen=new HashSet<>(); int models=0,missing=0;
        for(int i=0;i<Relics.N;i++){ Relics.Look l=Relics.look(Relics.FIRST+i); ck(l!=null,"look "+i); int slot=Relics.slot(i);
            ck((slot==0)==(l.m!=null),"weapon model only for weapons "+i);
            String key=slot+"|"+l.m+"|"+l.c; ck(seen.add(key),"distinct "+Relics.name(i));
            ck(l.k>=0&&l.k<=1&&l.g>=1&&l.s>0,"sane "+i); if(slot==4) ck(l.aura!=0,"ring has aura "+i); if(l.m!=null){ models++; if(Models.get(l.m)==null) missing++; } }
        for(int k=0;k<6;k++){ Relics.Look l=Relics.look(k+1); ck(l!=null,"leg look "+k); int slot=Defs.LEG_SLOT[k]; ck((slot==0)==(l.m!=null),"leg weapon "+k); ck(seen.add(slot+"|"+l.m+"|"+l.c),"leg distinct "+k); if(l.m!=null&&Models.get(l.m)==null) missing++; }
        ck(Relics.look(0)==null&&Relics.look(Relics.FIRST+Relics.N)==null&&Relics.look(99)==null,"no look for plain");
        Item[] g=new Item[5]; ck(Relics.auraOf(g)==0,"no aura bare");
        Item it=Relics.make(new Random(3),17,20); g[2]=it; ck(Relics.auraOf(g)==0xff7020,"phoenix aura "+Integer.toHexString(Relics.auraOf(g)));
        ck(Relics.make(new Random(1),0,20).color()==0xffe9a0&&Item.gen(new Random(1),5,0,2).color()==Defs.RARITY_COLOR[2],"name colour"); System.out.println("models="+models+" missingInHeadless="+missing+" FAILS="+fails); }
}
