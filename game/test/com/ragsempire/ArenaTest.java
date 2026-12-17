package com.ragsempire;
import java.util.*;
public class ArenaTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static void keepAlive(Game g){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } }
 public static void main(String[] x){ Game g=Game.newGame(55); g.gold=100000; World.Poi t=null; for(int rx=-8;rx<=8&&t==null;rx++)for(int rz=-8;rz<=8&&t==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_TOWN) t=p; }
  chk(t!=null,"town"); if(t==null){ System.out.println("FAILS="+f); return; }
  g.active.x=t.x+5; g.active.z=t.z; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  chk(g.arenaBlock(t)==null,"arena open: "+g.arenaBlock(t)); int g0=g.gold; chk(g.startArena(t)&&g.gold==g0-g.arenaCost(t),"start charges entry"); chk(!g.startArena(t)&&g.arenaBlock(t)!=null,"no double start");
  int rounds=0; int lastWave=1; boolean sawFoes=false; for(int i=0;i<6000&&g.arenaWave>0;i++){ keepAlive(g); g.update(0.05f); if(!g.arenaFoes.isEmpty()) sawFoes=true; for(Game.Unit u:g.arenaFoes) u.dead=true; if(g.arenaWave!=lastWave){ lastWave=g.arenaWave; rounds++; } }
  chk(sawFoes,"foes spawned"); chk(g.arenaWave==0&&g.arenaWins==1,"won tournament wave="+g.arenaWave+" wins="+g.arenaWins); chk(rounds>=2,"progressed through rounds "+rounds); chk(g.gold>g0,"prize exceeds entry "+g0+"->"+g.gold); chk(g.arenaBlock(t)!=null&&g.arenaCd>200f,"cooldown after win");
  // failure path: hero walks away
  Game h=Game.newGame(56); h.gold=100000; h.arenaCd=0; World.Poi tt=null; for(int rx=-8;rx<=8&&tt==null;rx++)for(int rz=-8;rz<=8&&tt==null;rz++){ World.Poi p=h.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_TOWN) tt=p; }
  h.active.x=tt.x+5; h.active.z=tt.z; for(Game.Unit u:new ArrayList<>(h.units)) if(u.kind==2) u.dead=true; h.startArena(tt); for(int i=0;i<80;i++){ keepAlive(h); h.update(0.05f); } chk(h.arenaWave>=1,"round running"); h.active.x=tt.x+400; for(int i=0;i<10;i++){ keepAlive(h); h.update(0.05f); } chk(h.arenaWave==0&&h.arenaFoes.isEmpty(),"fleeing ends it"); chk(h.arenaBlock(tt)!=null,"cooldown after flee");
  Game l=Game.load(g.save()); chk(l.arenaWins==1,"wins saved");
  System.out.println("FAILS="+f); } }
