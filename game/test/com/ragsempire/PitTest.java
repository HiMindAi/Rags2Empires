package com.ragsempire;
import java.util.*;
public class PitTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static void keepAlive(Game g){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } }
 static World.Poi town(Game g){ World.Poi t=null; for(int rx=-8;rx<=8&&t==null;rx++)for(int rz=-8;rz<=8&&t==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_TOWN) t=p; } return t; }
 static Game fresh(long seed){ Game g=Game.newGame(seed); g.gold=1000000; g.live.dDay=g.live.day(); g.live.dMask=7; World.Poi t=town(g); g.active.x=t.x+5; g.active.z=t.z; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; return g; }
 public static void main(String[] x){
  chk(Game.RANK.length==Game.FAME_AT.length&&Game.MUT_NAME.length==4&&Game.MUT_DESC.length==4,"tables");
  Game g=fresh(260); World.Poi t=town(g); chk(g.arenaRank()==0,"rank 0"); g.fame=50; chk(g.arenaRank()==1,"rank 1"); g.fame=1200; chk(g.arenaRank()==5,"rank 5"); g.fame=0;
  chk(g.mutBits(0)==0&&g.mutBits(15)==4&&g.mutMul(0)==1f&&g.mutMul(15)==2f,"mutator math");
  chk(g.arenaFee(t,true)==2*g.arenaFee(t,false),"gauntlet fee double");
  // normal tournament with no mutators still works and awards fame
  int g0=g.gold; chk(g.startPit(t,false)&&g.gold==g0-g.arenaFee(t,false)&&g.arenaMax==3&&!g.arenaGauntlet&&g.arenaMut==0,"start tournament");
  for(int i=0;i<6000&&g.arenaWave>0;i++){ keepAlive(g); g.update(0.05f); for(Game.Unit u:g.arenaFoes) u.dead=true; } chk(g.arenaWave==0&&g.arenaWins==1&&g.fame==10,"won, fame 10: "+g.fame+" wins="+g.arenaWins); chk(g.gold>g0,"profit");
  // gauntlet with all mutators: 8 rounds, bosses, mutations applied
  Game h=fresh(261); World.Poi th=town(h); h.arenaMutSel=15; int gb=h.gold; chk(h.startPit(th,true)&&h.arenaMax==8&&h.arenaGauntlet&&h.arenaMut==15&&h.gold==gb-h.arenaFee(th,true),"start gauntlet");
  boolean sawChamp=false,sawBoss=false; int maxFoes=0,rounds=0,lw=1; float hpMul=0; boolean fast=false;
  for(int i=0;i<20000&&h.arenaWave>0;i++){ keepAlive(h); h.update(0.05f); if(h.arenaFoes.size()>maxFoes) maxFoes=h.arenaFoes.size(); for(Game.Unit u:h.arenaFoes){ if(u.champ>0) sawChamp=true; if(u.boss) sawBoss=true; if(u.maxhp>h.computeMaxHp(u)*1.5f&&u.champ==0) hpMul=1f; if(u.speed>Defs.FOE[u.cls].speed*1.2f) fast=true; } for(Game.Unit u:h.arenaFoes) u.dead=true; if(h.arenaWave!=lw){ lw=h.arenaWave; rounds++; } }
  chk(h.arenaWins==1&&h.arenaWave==0,"gauntlet won: wins="+h.arenaWins); chk(rounds>=7,"went through 8 rounds: "+rounds); chk(sawChamp&&sawBoss&&hpMul>0&&fast,"mutators visible champ="+sawChamp+" boss="+sawBoss+" hp="+hpMul+" fast="+fast); chk(maxFoes>=6,"swarm: "+maxFoes);
  chk(h.fame==40*5&&h.bestRound==8,"gauntlet fame 40*(1+4)=200: "+h.fame+" best="+h.bestRound); chk(h.gold>gb+th.level*100,"gauntlet prize: "+(h.gold-gb));
  // quitting a gauntlet mid-way pays consolation
  Game q=fresh(262); World.Poi tq=town(q); chk(q.startPit(tq,true),"q start"); q.arenaWave=4; int g1=q.gold,f1=q.fame; q.yieldArena("You flee."); chk(q.gold>g1&&q.fame==f1+9,"consolation: gold +"+(q.gold-g1)+" fame +"+(q.fame-f1)); q.arenaWave=1; 
  Game q2=fresh(263); World.Poi t2=town(q2); q2.startPit(t2,true); int g2=q2.gold; q2.yieldArena("x"); chk(q2.gold==g2,"nothing for losing round 1");
  // block conditions
  Game b=fresh(55); World.Poi tb=town(b); b.gold=10; chk(b.pitBlock(tb,false)!=null&&!b.startPit(tb,false),"too poor"); b.gold=b.arenaCost(tb)+1; chk(b.pitBlock(tb,false)==null&&b.pitBlock(tb,true)!=null,"can afford tournament only: "+b.pitBlock(tb,false)+" | "+b.pitBlock(tb,true));
  // naval ignores gauntlet/mutators
  // save/load
  Game s=fresh(265); s.fame=321; s.bestRound=6; s.arenaMutSel=5; Game l=Game.load(s.save()); chk(l!=null&&l.fame==321&&l.bestRound==6&&l.arenaMutSel==5,"saved");
  System.out.println("FAILS="+f); } }
