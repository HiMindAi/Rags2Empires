package com.ragsempire;
import java.util.*;
public class SpecTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(55); g.gold=10000000; for(int i=0;i<4;i++) g.mat[i]=100000; Lore L=g.lore; Game.Unit h=g.active;
  World.Poi t=null; for(int rx=-8;rx<=8&&t==null;rx++)for(int rz=-8;rz<=8&&t==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_TOWN) t=p; }
  h.x=t.x+3; h.z=t.z; g.claimByGold(t); Game.Own o=g.owned.get(t.id); h.level=20;
  chk(L.specBlock(h,1)!=null,"no sanctum yet"); L.buildFac(t,0); chk(L.specBlock(h,1)!=null,"no barracks yet: "+L.specBlock(h,1)); o.barracks=1; chk(L.specBlock(h,1)==null,"battle-mage allowed with sanctum 1 and barracks"); chk(L.specBlock(h,3)!=null,"rune knight needs sanctum 3");
  int cap=g.squadCap(h); chk(cap>=3,"cap "+cap); int c0=g.soldierCount(h); Game.Unit bm=L.train(h,1); chk(bm!=null&&bm.spec==1&&bm.name.equals("Battle-Mage")&&bm.specLv==1,"battle-mage trained"); chk(g.soldierCount(h)==c0+1,"counts in squad");
  // fights with a real firebolt
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; bm.x=h.x+2; bm.z=h.z; Game.Unit e=g.makeFoe(Defs.ORC,3,h.x+12,h.z); e.maxhp=e.hp=100000f; e.pacT=100f; g.units.add(e); float h0=e.hp; for(int i=0;i<200;i++){ h.hp=h.maxhp; bm.hp=bm.maxhp; g.update(0.05f); } chk(e.hp<h0-20f,"battle-mage casts firebolts "+(h0-e.hp));
  // higher facility, higher power
  Game.Unit g1=L.train(h,6); chk(g1==null,"grenadier needs a forge"); L.buildFac(t,1); g1=L.train(h,6); chk(g1!=null&&g1.specLv==1,"grenadier: "+L.specBlock(h,6)+" forge="+L.nearLevel(1)+" gold="+g.gold); for(int i=0;i<3;i++){ L.buildFac(t,0); L.buildFac(t,1); } chk(L.nearLevel(0)==4&&L.nearLevel(1)==4,"levels "+L.nearLevel(0)+"/"+L.nearLevel(1)); Game.Unit ck=L.train(h,9); chk(ck!=null&&ck.maxhp>g1.maxhp,"clockwork knight is tough");
  // squad cap respected
  int n=0; while(L.train(h,1)!=null&&n<60) n++; chk(g.soldierCount(h)<=g.squadCap(h),"cap respected"); chk(L.specBlock(h,1).equals("Squad is full"),"full: "+L.specBlock(h,1));
  // save/load keeps spec
  Game l=Game.load(g.save()); int sc=0; for(Game.Team tm:l.teams) for(Game.Unit m:tm.members) if(m.spec>0){ sc++; chk(m.specLv>=1&&m.name.equals(Lore.SPEC[m.spec].name),"spec restored"); } int sc0=0; for(Game.Team tm:g.teams) for(Game.Unit m:tm.members) if(m.spec>0) sc0++; chk(sc==sc0&&sc>0,"specials persist "+sc+"/"+sc0);
  // perks: ley-well and cooling, income, siege defenders
  h.x=t.x+3; h.z=t.z; chk(L.facAt(h,0)==4,"facAt"); float rg=L.manaRegen(h); h.x=t.x+900; chk(L.manaRegen(h)<rg-2f,"ley-well regen only near the settlement"); h.x=t.x+3;
  float inc=g.incomeOf(t,o); o.sanctum=0; o.forge=0; chk(g.incomeOf(t,o)<inc,"facilities raise income"); o.sanctum=4; o.forge=4;
  Game.Team st=g.newTeam("S"); ArrayList<Game.Unit> defs=new ArrayList<>(); L.siegeDefenders(st,defs,o,t,5); chk(defs.size()==8,"siege defenders "+defs.size()); boolean mage=false,gren=false; for(Game.Unit d:defs){ if(d.spec>=1&&d.spec<=5) mage=true; if(d.spec>=6) gren=true; } chk(mage&&gren,"both schools defend");
  System.out.println("FAILS="+f); }
}
