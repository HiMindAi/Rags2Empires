package com.ragsempire;
import java.util.*;
public class AlliesTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(55); g.gold=1000000; World.Poi t=null; for(int rx=-8;rx<=8&&t==null;rx++)for(int rz=-8;rz<=8&&t==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_TOWN) t=p; }
  g.active.x=t.x+5; g.active.z=t.z; g.claimByGold(t); g.align=0; g.recruit(g.recruitOffers(t)[0]); Game.Unit h2=g.roster.get(g.roster.size()-1);
  Game.Team b=g.newTeam("Second Banner"); b.real=true; g.moveHero(h2,b); h2.inWorld=true; h2.x=t.x+60; h2.z=t.z+20; b.x=h2.x; b.z=h2.z; b.leader=h2;
  ArrayList<Game.Unit> sol=new ArrayList<>(); for(int i=0;i<5;i++){ Game.Unit s=g.makeSoldier(1,3,t.x+60+i,t.z+22); g.units.add(s); g.addToTeam(b,s); s.inWorld=true; sol.add(s); }
  float hx=h2.x,hz=h2.z; int ord=b.order=Game.O_MOVE; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  chk(g.startArena(t),"start"); chk(g.arenaAllies.containsKey(h2)&&g.arenaAllies.size()>=6,"banners called: "+g.arenaAllies.size());
  chk(Math.hypot(h2.x-g.arenaCx,h2.z-g.arenaCz)<Game.ARENA_R,"ally inside ring"); chk(b.order==Game.O_HOLD,"held in the ring");
  Game.Unit foe0=null; for(int i=0;i<200;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } g.update(0.05f); }
  chk(g.arenaWave>=1,"round running");
  g.yieldArena("test"); chk(g.arenaAllies.isEmpty(),"allies released"); chk(Math.hypot(h2.x-hx,h2.z-hz)<3f,"ally back home "+h2.x+","+h2.z+" vs "+hx+","+hz); chk(b.order==ord,"orders restored");
  for(Game.Unit s:sol) chk(Math.hypot(s.x-hx,s.z-hz)<12f,"soldier back");
  System.out.println("FAILS="+f); } }
