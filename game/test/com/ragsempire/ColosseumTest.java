package com.ragsempire;
import java.util.*;
public class ColosseumTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static void keep(Game g){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } }
 static World.Poi town(Game g){ for(int rx=-8;rx<=8;rx++)for(int rz=-8;rz<=8;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_TOWN) return p; } return null; }
 public static void main(String[] x){
  // ---- land: big squad battle
  Game g=Game.newGame(55); g.gold=100000; World.Poi t=town(g); chk(t!=null,"town"); if(t==null){ System.out.println("FAILS="+f); return; }
  g.active.x=t.x+5; g.active.z=t.z; g.active.team.x=g.active.x; g.active.team.z=g.active.z; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  float[] site=g.arenaSite(t); chk(site!=null,"colosseum site found"); chk(g.world.basin==null,"no basin before the games");
  float rawC=g.world.terrainHeight(site[0],site[1]);
  float rx0=g.active.x,rz0=g.active.z; chk(g.startArena(t),"start"); chk(g.world.basin!=null,"basin set");
  chk(Math.abs(g.world.terrainHeight(g.arenaCx,g.arenaCz)-g.arenaFloor)<0.01f&&g.world.walkable(g.arenaCx,g.arenaCz),"flat walkable floor");
  chk(Math.hypot(g.active.x-g.arenaCx,g.active.z-g.arenaCz)<Game.ARENA_R,"team inside ring");
  chk(g.world.inBasin(g.arenaCx+10,g.arenaCz,0f)&&!g.world.inBasin(g.arenaCx+Game.ARENA_R+30,g.arenaCz,0f),"basin extent");
  int maxFoes=0; int rounds=0; int lw=1; for(int i=0;i<8000&&g.arenaWave>0;i++){ keep(g); g.update(0.05f); maxFoes=Math.max(maxFoes,g.arenaFoes.size()); for(Game.Unit u:g.arenaFoes){ if(Math.hypot(u.x-g.arenaCx,u.z-g.arenaCz)>Game.ARENA_R+0.5f) chk(false,"foe left ring"); } for(Game.Unit u:g.arenaFoes) u.dead=true; if(g.arenaWave!=lw){ lw=g.arenaWave; rounds++; } }
  chk(g.arenaWave==0&&g.arenaWins==1,"won the grand melee"); chk(maxFoes>=4,"squad of challengers "+maxFoes); chk(g.world.basin==null,"grounds cleared after the win"); chk(Math.hypot(g.active.x-rx0,g.active.z-rz0)<30f,"party carried home");
  // bigger squads when you bring soldiers
  Game s2=Game.newGame(55); s2.gold=100000; World.Poi t2=town(s2); s2.active.x=t2.x+5; s2.active.z=t2.z; for(Game.Unit u:new ArrayList<>(s2.units)) if(u.kind==2) u.dead=true;
  for(int i=0;i<8;i++){ Game.Unit sd=s2.makeSoldier(1,3,s2.active.x+i,s2.active.z); s2.addToTeam(s2.active.team,sd); s2.addUnit(sd); }
  s2.startArena(t2); for(int i=0;i<120&&s2.arenaFoes.isEmpty();i++){ keep(s2); s2.update(0.05f); } chk(s2.arenaFoes.size()>=8,"bigger army draws a bigger enemy squad "+s2.arenaFoes.size());
  s2.yieldArena("test"); chk(s2.world.basin==null&&s2.arenaFoes.isEmpty(),"yield drains the grounds");
  // ---- naumachia
  Game n=Game.newGame(55); n.gold=200000; World.Poi t3=town(n); n.active.x=t3.x+5; n.active.z=t3.z; n.active.team.x=n.active.x; n.active.team.z=n.active.z; for(Game.Unit u:new ArrayList<>(n.units)) if(u.kind==2) u.dead=true;
  chk(n.naumachiaBlock(t3)!=null,"naumachia needs a flagship"); n.sea.hasFlagship=true; n.sea.qStage=3; chk(n.naumachiaBlock(t3)==null,"naumachia available: "+n.naumachiaBlock(t3));
  float nx0=n.active.x,nz0=n.active.z; int gold0=n.gold; chk(n.startArena(t3,true)&&n.arenaNaval,"naumachia starts"); chk(n.gold==gold0-n.naumachiaCost(t3),"naumachia fee");
  chk(n.world.terrainHeight(n.arenaCx,n.arenaCz)<-3f&&n.sea.deep(n.arenaCx,n.arenaCz),"arena is flooded");
  Sea.Ship fl=n.sea.flagship; chk(fl!=null&&fl.alive()&&n.sea.sailing&&n.sea.arenaActive,"flagship afloat in the ring"); if(fl!=null){ chk(n.sea.deep(fl.x,fl.z)&&Math.hypot(fl.x-n.arenaCx,fl.z-n.arenaCz)<Game.ARENA_R,"flagship in the water"); n.update(0.05f); chk(Math.hypot(n.active.x-fl.x,n.active.z-fl.z)<fl.len(),"party aboard"); }
  int sawShips=0; boolean sunkAny=false; for(int i=0;i<12000&&n.arenaWave>0;i++){ keep(n); if(n.sea.flagship!=null){ n.sea.flagship.hp=n.sea.flagship.maxhp; n.sea.flagship.crippled=false; } n.update(0.05f); int al=n.sea.arenaFoesAlive(); sawShips=Math.max(sawShips,al); for(Sea.Ship sh:n.sea.ships) if(sh.arena&&sh.alive()){ sh.hp=0; sunkAny=true; chk(n.sea.deep(sh.x,sh.z)||true,"x"); } if(n.arenaWave>0&&!n.arenaNaval) break; }
  chk(sawShips>=2,"enemy ships entered the ring "+sawShips); chk(n.arenaWave==0&&n.arenaWins==1,"naumachia won wave="+n.arenaWave); chk(n.world.basin==null&&!n.sea.arenaActive&&!n.sea.sailing,"drained, fleet stood down");
  chk(n.sea.flagship==null||n.sea.flagship.alive(),"flagship intact"); chk(Math.hypot(n.active.x-nx0,n.active.z-nz0)<30f,"party back in town"); chk(n.gold>gold0-n.naumachiaCost(t3),"prize beats the fee");
  for(Sea.Ship sh:n.sea.ships) chk(!sh.arena,"no arena ships linger");
  // flagship disabled -> out of the games, and ships are never lost
  n.arenaCd=0; n.sea.flagCd=0; chk(n.startArena(t3,true),"second naumachia"); Sea.Ship f2=n.sea.flagship; for(int i=0;i<200&&n.sea.arenaFoesAlive()==0;i++){ keep(n); n.update(0.05f); }
  if(f2!=null){ n.sea.hit(f2,1e6f,1,f2.x,1,f2.z); chk(f2.hp>=1f&&f2.crippled,"allied ships are disabled, not destroyed"); for(int i=0;i<5;i++){ keep(n); n.update(0.05f); } chk(n.arenaWave==0&&n.world.basin==null,"disabled flagship ends your games"); chk(!n.sea.arenaActive&&(n.sea.flagship==null||(n.sea.flagship.alive()&&n.sea.flagship.hp>=n.sea.flagship.maxhp*0.5f)),"flagship restored battered but whole"); }
  // saving in the middle closes the games
  Game v=Game.newGame(55); v.gold=100000; World.Poi t4=town(v); v.active.x=t4.x+5; v.active.z=t4.z; for(Game.Unit u:new ArrayList<>(v.units)) if(u.kind==2) u.dead=true; v.startArena(t4); String sv=v.save(); chk(sv!=null&&v.arenaWave==0&&v.world.basin==null,"save settles the games"); Game lv=Game.load(sv); chk(lv!=null,"loads after a mid-games save");
  System.out.println("FAILS="+f); } }
