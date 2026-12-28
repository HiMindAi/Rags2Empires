package com.ragsempire;
import java.util.*;
public class IntrigueTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(12); g.gold=100000; Intrigue in=g.intrigue; g.initRelations();
  int r=0; for(int i=0;i<g.stance.length;i++) if(g.stance[i]==Game.ST_NEUTRAL){ r=i; break; } g.stance[r]=Game.ST_NEUTRAL;
  chk(in.opBlock(r,Intrigue.INTEL)!=null,"intel blocked without net");
  int g0=g.gold; chk(in.recruit(r)&&in.net[r]==15f&&g.gold<g0,"recruit");
  chk(in.opBlock(r,Intrigue.INTEL)==null,"intel unlocked"); float m0=in.strengthMul(r); chk(in.run(r,Intrigue.INTEL),"run intel"); chk(in.strengthMul(r)<m0&&in.intel[r]>299f,"intel buff");
  chk(in.opBlock(r,Intrigue.INTEL)!=null&&in.opBlock(r,Intrigue.INTEL).startsWith("Agents"),"cooldown");
  for(int i=0;i<8;i++) in.recruit(r); chk(in.net[r]==100f&&in.recruitBlock(r)!=null,"cap 100");
  in.opCd[r]=0f; float lp=g.lordPower[r]; int wins=0,fails=0; for(int i=0;i<40;i++){ in.net[r]=100f; in.opCd[r]=0f; float l0=g.lordPower[r]; int gd=g.gold; in.run(r,Intrigue.POISON); if(g.lordPower[r]<l0) wins++; else fails++; g.lordPower[r]=lp; }
  chk(wins>20,"poison mostly works at 100 net ("+wins+")");
  in.net[r]=0f; in.net[r]=40f; in.opCd[r]=0f; int fl=0; for(int i=0;i<60;i++){ in.net[r]=40f; in.opCd[r]=0f; float n0=in.net[r]; in.run(r,Intrigue.STEAL); if(in.net[r]<n0) fl++; }
  chk(fl>10&&fl<55,"steal fails sometimes at 40 net ("+fl+")");
  g.stance[r]=Game.ST_ALLY; in.opCd[r]=0f; in.net[r]=100f; chk(in.opBlock(r,Intrigue.INTEL)!=null,"no spying on allies"); g.stance[r]=Game.ST_NEUTRAL;
  in.net[r]=64f; in.intel[r]=120f; in.opCd[r]=77f; in.ops=5; in.caught=2; Game l=Game.load(g.save()); chk(l!=null&&Math.abs(l.intrigue.net[r]-64f)<0.1f&&Math.abs(l.intrigue.intel[r]-120f)<0.5f&&Math.abs(l.intrigue.opCd[r]-77f)<0.5f&&l.intrigue.caught==2,"save/load");
  // enemy spies
  Game h=Game.newGame(13); h.gold=0; World.Poi p=h.world.nearestPoi(h.active.x,h.active.z,400f); h.owned.put(p.id,new Game.Own()); h.stance[2]=Game.ST_WAR; int loyDrops=0,catches=0;
  for(int i=0;i<300;i++){ Game.Own o=h.owned.get(p.id); o.loy=80f; int c0=h.intrigue.caught; h.intrigue.spyT=0f; h.intrigue.tick(0.1f); if(h.intrigue.caught>c0) catches++; else if(o.loy<80f) loyDrops++; }
  chk(catches>30&&loyDrops>30&&catches+loyDrops==300,"enemy spies caught "+catches+" / succeed "+loyDrops);
  Game q=Game.newGame(14); q.intrigue.ops=10; q.intrigue.caught=5; q.feats.t=5f; q.feats.tick(0.1f); chk(q.feats.done[28]&&q.feats.done[29],"spy feats");
  Game d=Game.newGame(15); d.gold=5000; d.initRelations(); chk(!d.eligible(36)&&!d.eligible(38)&&d.eligible(35),"spy dilemma eligibility without net");
  d.intrigue.net[3]=40f; chk(d.eligible(36),"eligible with net"); d.dRealm=3; d.dilemma=36; chk(d.resolveDilemma(2)&&d.intrigue.net[3]==60f,"pay double adds net "+d.intrigue.net[3]);
  d.dilemma=36; d.dRealm=3; chk(d.resolveDilemma(0)&&d.intrigue.net[3]==40f,"execute cuts net"); d.dilemma=35; d.dRealm=3; chk(d.resolveDilemma(2)&&d.intrigue.intel[3]>=299f&&d.intrigue.net[3]==50f,"defector secrets");
  chk(d.describeFx(Dilemmas.fx(35,0)).contains("informants"),"describe net: "+d.describeFx(Dilemmas.fx(35,0)));
  System.out.println("IntrigueTest FAILS="+f); } }
