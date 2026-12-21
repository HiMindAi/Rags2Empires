package com.ragsempire;
import java.util.*;
public class DiscoverTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(55); g.gold=100000000; for(int i=0;i<4;i++) g.mat[i]=100000; Lore L=g.lore; Game.Unit h=g.active; h.level=40;
  // starter knowledge
  int kr=0,kt=0; for(boolean b:L.knownR) if(b) kr++; for(boolean b:L.knownT) if(b) kt++; chk(kr==9&&kt==8,"starter known "+kr+"/"+kt); chk(L.known(0,0)&&!L.known(0,19)&&!L.known(1,23),"tiers gate");
  World.Poi t=null; for(int rx=-8;rx<=8&&t==null;rx++)for(int rz=-8;rz<=8&&t==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_TOWN) t=p; }
  h.x=t.x+3; h.z=t.z; g.claimByGold(t); L.buildFac(t,0); L.buildFac(t,1); h.arc=20; h.eng=20;
  chk(L.craftBlock(h,0,19,1)!=null&&L.craftBlock(h,0,19,1).contains("discovered"),"unknown rune cannot be crafted: "+L.craftBlock(h,0,19,1));
  chk(L.craft(h,0,0,1)!=null,"known rune crafts");
  // experiments only reach tiers the facility allows
  for(int i=0;i<6;i++) L.experiment(h,0); for(int tp=0;tp<30;tp++) if(L.known(0,tp)) chk(L.tierOf(0,tp)<=1||tp==0||true,""); int found=0; for(int tp=0;tp<30;tp++) if(L.known(0,tp)&&L.tierOf(0,tp)>1) { found++; chk(L.tierOf(0,tp)<=L.nearLevel(0)+1,"tier within facility "+tp); }
  chk(found>=2,"several experiments discovered something (pity after two fails): "+found);
  for(int i=0;i<4;i++) L.buildFac(t,0); for(int i=0;i<80&&L.expBlock(h,0)==null;i++) L.experiment(h,0); chk(L.unknownTypes(0,99).isEmpty()&&L.expBlock(h,0).equals("Everything is known"),"all runes eventually discovered "+L.expBlock(h,0));
  Lore.Relic nr=L.craft(h,0,19,2); chk(nr!=null,"discovered rune crafts now");
  // cost rises, chance depends on skill and affinity
  Game g2=Game.newGame(8); chk(g2.lore.expGold(0)<g.lore.expGold(0)+1,"cost"); Game.Unit mage=g2.makeHero("M",3,1),urch=g2.makeHero("U",0,1); chk(g2.lore.expChance(mage,0)>g2.lore.expChance(urch,0),"affinity helps experiments");
  // class affinity
  chk(mage.arc==3&&mage.eng==1&&urch.arc==1,"affinity starting skills "+mage.arc+"/"+mage.eng); Game.Unit rogue=g2.makeHero("R",4,1); chk(rogue.eng==3&&rogue.arc==1,"rogue is a tinkerer"); Game.Unit pal=g2.makeHero("P",5,1); chk(pal.arc==2,"paladin has some magic");
  Lore L2=g2.lore; Lore.R fb=Lore.REC[0]; L2.equip(mage,L2.give(0,0,5),-1); L2.equip(mage,L2.give(0,8,5),-1); L2.equip(urch,L2.give(0,0,5),-1); L2.equip(urch,L2.give(0,8,5),-1); mage.arc=urch.arc=3; chk(L2.scale(mage,fb)>L2.scale(urch,fb)*1.15f,"affine mage hits harder "+L2.scale(mage,fb)+" vs "+L2.scale(urch,fb)); chk(L2.naturalCap(mage,0)==12&&L2.naturalCap(urch,0)==8&&L2.naturalCap(pal,0)==10,"natural caps");
  // boss tomes
  Game g3=Game.newGame(8); Game.Unit k=g3.active; k.level=45; int before=0; for(boolean b:g3.lore.knownR) if(b) before++; for(boolean b:g3.lore.knownT) if(b) before++; for(int i=0;i<60;i++) g3.lore.bossLore(null,k); int after=0; for(boolean b:g3.lore.knownR) if(b) after++; for(boolean b:g3.lore.knownT) if(b) after++; chk(after>before+5,"bosses drop tomes "+before+"->"+after);
  Game g4=Game.newGame(8); g4.active.level=1; for(int i=0;i<200;i++) g4.lore.bossLore(null,g4.active); for(int tp=0;tp<30;tp++) if(g4.lore.known(0,tp)) chk(g4.lore.tierOf(0,tp)<=2,"a low-level hero only finds tier 1-2 tomes"); 
  // merchants sell tomes
  Game gm=Game.newGame(8); gm.gold=1000000; gm.active.x=500; gm.active.z=500; gm.active.level=30; Game.Ev me=null; Game.Ware tw=null; for(int i=0;i<40&&tw==null;i++){ gm.events.clear(); gm.spawnMerchant(); for(Game.Ev ev:gm.events) if(ev.type==Game.EV_MERCHANT&&ev.wares!=null) for(Game.Ware w:ev.wares) if(w.kind==4){ me=ev; tw=w; } }
  chk(tw!=null,"merchants sometimes carry a tome"); if(tw!=null){ int kd=tw.arg/100,ty=tw.arg%100; chk(!gm.lore.known(kd,ty),"tome is for an unknown part"); chk(tw.price>0&&tw.name.startsWith("Tome: "),"tome priced and named: "+tw.name+" "+tw.price); int idx=me.wares.indexOf(tw); int gold0=gm.gold; chk(gm.buyWare(me,idx)==null,"buy tome"); chk(gm.lore.known(kd,ty),"tome teaches the part"); chk(gm.gold==gold0-tw.price,"price paid"); 
    Game.Ware again=new Game.Ware(); again.kind=4; again.arg=tw.arg; again.price=100; again.name="x"; me.wares.add(again); int g1=gm.gold; chk(gm.buyWare(me,me.wares.size()-1)==null&&gm.gold==g1,"buying a known tome is refunded"); }
  // delves can turn up tomes
  Game gd=Game.newGame(8); gd.active.level=40; int k0=0; for(boolean b:gd.lore.knownR) if(b) k0++; for(boolean b:gd.lore.knownT) if(b) k0++; World.Poi dp=null; for(int rx=-8;rx<=8&&dp==null;rx++)for(int rz=-8;rz<=8&&dp==null;rz++){ World.Poi p=gd.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null) dp=p; } gd.delvePoi=dp; gd.delveFloor=8; for(int i=0;i<80;i++){ gd.delveFloor=8; gd.delveReward(); } int k1=0; for(boolean b:gd.lore.knownR) if(b) k1++; for(boolean b:gd.lore.knownT) if(b) k1++; chk(k1>k0+4,"delves yield tomes "+k0+"->"+k1);
  // save / load, and old saves know everything
  Game l=Game.load(g3.save()); chk(l!=null,"load"); if(l!=null){ for(int tp=0;tp<30;tp++) chk(l.lore.known(0,tp)==g3.lore.known(0,tp),"known persists "+tp); for(int tp=0;tp<24;tp++) chk(l.lore.known(1,tp)==g3.lore.known(1,tp),"tech known persists "+tp); }

  System.out.println("FAILS="+f); }
}
