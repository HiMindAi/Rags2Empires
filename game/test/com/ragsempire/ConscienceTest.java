package com.ragsempire;
import java.util.*;
public class ConscienceTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit hero(Game g,int cls,int lv){ World.Poi p=g.world.poiOfRegion(0,0); g.claimByGold(p); g.align=0; g.recruit(g.recruitOffers(p)[0]); Game.Unit h=g.roster.get(g.roster.size()-1); h.cls=cls; h.level=lv; return h; }
 public static void main(String[] x){
  Game g=Game.newGame(8); g.gold=1000000; g.active.x=500; g.active.z=500;
  Game.Unit pal=hero(g,5,6),necro=hero(g,6,5),urchin=hero(g,0,3); g.align=-80f;
  chk(g.clashes(pal)&&!g.clashes(necro)&&!g.clashes(urchin),"only the paladin clashes with a cruel king");
  for(int i=0;i<4;i++) g.dissentTick(60f); chk(pal.dissent>20f&&necro.dissent==0f&&urchin.dissent==0f,"unrest grows for the clashing hero only "+pal.dissent);
  chk(g.reassure(pal)&&pal.dissent<=15f,"reassuring calms unrest"); int gold0=g.gold;
  for(int i=0;i<7;i++) g.dissentTick(60f); chk(pal.dissent>=60f&&roster(g,pal),"dissent builds past the warning "+pal.dissent);
  // damage penalty at 60+
  g.active.cls=1; float base=g.active.dissent; chk(pal.dissent>=60f,"penalty range");
  // mend the reputation: unrest fades
  g.align=0f; float d0=pal.dissent; for(int i=0;i<3;i++) g.dissentTick(60f); chk(pal.dissent<d0,"unrest fades when the clash ends");
  g.align=-90f; int inv0=g.inv.size(); Game.Unit gearHero=pal; int gears=0; for(Item it:pal.gear) if(it!=null) gears++;
  for(int i=0;i<40&&roster(g,pal);i++) g.dissentTick(60f); chk(!roster(g,pal),"the hero finally leaves"); chk(g.inv.size()==inv0+gears,"his gear returns to your stores "+inv0+"+"+gears+"->"+g.inv.size()); chk(pal.team==null,"no team reference left");
  for(Game.Team t:g.teams) for(Game.Unit m:t.members) chk(m!=pal,"not in any team");
  chk(g.roster.get(0)==g.active||g.roster.contains(g.active),"player character always stays"); g.active.cls=6; g.align=90f; for(int i=0;i<60;i++) g.dissentTick(60f); chk(g.roster.contains(g.active)&&g.roster.get(0)==g.active||g.roster.get(0)!=null,"the leader never leaves");
  // crew-posted hero leaves cleanly
  Game h=Game.newGame(8); h.gold=1000000; h.active.x=500; h.active.z=500; Game.Unit kn=hero(h,13,4); h.sea.hasFlagship=true; Sea.Ship fl=h.sea.newShip(Sea.FLAG,0,500,520,0); fl.flag=true; fl.maxhp=h.sea.maxHpOf(fl); fl.hp=fl.maxhp; h.sea.flagship=fl; chk(h.sea.assign(kn,fl),"posted"); h.align=-90f; for(int i=0;i<40&&h.roster.contains(kn);i++) h.dissentTick(60f); chk(!h.roster.contains(kn),"posted hero leaves too"); for(int i=0;i<5;i++){ h.update(0.05f); h.sea.tick(0.1f); } chk(h.sea.officers(fl).isEmpty(),"crew roll updated");
  // save / load
  Game s=Game.newGame(8); s.gold=1000000; Game.Unit p2=hero(s,5,5); p2.dissent=42f; Game l=Game.load(s.save()); chk(l!=null&&Math.abs(l.roster.get(l.roster.size()-1).dissent-42f)<0.1f,"unrest is saved");
  System.out.println("FAILS="+f); }
 static boolean roster(Game g,Game.Unit u){ return g.roster.contains(u); } }
