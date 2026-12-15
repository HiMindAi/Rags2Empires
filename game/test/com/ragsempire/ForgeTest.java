package com.ragsempire;
import java.util.*;
public class ForgeTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] a){
    Game g=Game.newGame(3); g.gold=100000; for(int i=0;i<4;i++) g.mat[i]=0; Random r=new Random(5);
    Item w=Item.gen(r,10,0,2), ar=Item.gen(r,10,2,2); ar.res=0; ar.name="Plain Mail"; g.inv.add(w); g.inv.add(ar);
    float p0=w.power; chk(!g.reforge(w)&&w.plus==0,"reforge without mats");
    for(int i=0;i<4;i++) g.mat[i]=1000; int gold=g.gold; chk(g.reforge(w)&&w.plus==1,"reforge failed"); chk(w.power>p0*1.07f&&w.power<p0*1.09f,"power not +8%"); chk(g.gold<gold&&g.mat[3]<1000,"no charge"); chk(w.name.endsWith("[+1]"),"tag "+w.name);
    for(int i=0;i<12;i++){ g.mat[0]=g.mat[1]=g.mat[2]=g.mat[3]=1e6f; g.reforge(w);} chk(w.plus==Item.MAX_PLUS,"max plus "+w.plus); chk(w.name.indexOf("[+")==w.name.lastIndexOf("[+"),"double tag "+w.name);
    chk(g.forgeMat(w)[3]>g.forgeMat(ar)[3],"cost not scaling with plus");
    // imbue
    g.mat[2]=g.mat[3]=100; chk(g.canImbue(ar),"cannot imbue"); chk(g.imbue(ar,1)&&ar.res==1&&ar.resv>0.15f&&ar.resv<=0.35f,"imbue"); chk(!g.imbue(ar,2),"re-imbue allowed"); chk(!g.canImbue(w),"weapon imbue");
    Game.Unit h=g.active; h.gear[2]=ar; chk(g.resist(h,1)>=ar.resv-0.001f,"resist not applied");
    // salvage
    float[] y=g.salvageYield(ar); for(int i=0;i<4;i++) g.mat[i]=0; chk(g.salvage(w)&&!g.inv.contains(w),"salvage"); chk(g.mat[1]>0&&g.mat[3]>0,"salvage gave nothing: "+Arrays.toString(g.mat)); chk(!g.salvage(ar),"salvaged equipped item");
    // save/load keeps plus
    Item q=Item.gen(r,20,1,3); q.plus=4; q.tag(); g.inv.add(q); Game g2=Game.load(g.save()); boolean f=false; for(Item it:g2.inv) if(it.plus==4&&it.name.endsWith("[+4]")) f=true; chk(f,"plus lost on save");
    System.out.println("FAILS="+fails);
  } }
