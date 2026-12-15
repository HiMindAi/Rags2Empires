package com.ragsempire;
import java.util.*;
public class DiploTest { public static void main(String[] a){
  int fails=0; Game g=Game.newGame(31); g.gold=1000000; g.initRelations();
  // find 6 towns/villages of one realm
  World w=g.world; Map<Integer,List<World.Poi>> byRealm=new TreeMap<>();
  for(int rx=-30;rx<=30;rx++)for(int rz=-30;rz<=30;rz++){ World.Poi p=w.poiOfRegion(rx,rz); if(p!=null&&p.id!=null&&p.name!=null) byRealm.computeIfAbsent(p.realm,k->new ArrayList<>()).add(p); }
  int R=-1; for(Map.Entry<Integer,List<World.Poi>> e:byRealm.entrySet()) if(e.getValue().size()>=7){ R=e.getKey(); break; }
  List<World.Poi> L=byRealm.get(R); System.out.println("realm "+Defs.REALM[R]+" lord="+g.lordName(R)+" pois="+L.size()+" rel0="+g.rel[R]);
  // gifts raise relations; alliance
  int before=g.rel[R]; for(int i=0;i<3;i++) g.giveGift(R); System.out.println("after 3 gifts rel "+before+"->"+g.rel[R]); if(g.rel[R]<=before) fails++;
  while(g.rel[R]<50) g.giveGift(R); boolean al=g.proposeAlliance(R); System.out.println("alliance="+al+" stance="+Game.ST_NAME[g.stance[R]]+" allies="+g.allies()); if(!al||g.stance[R]!=Game.ST_ALLY) fails++;
  // alliance pays trade
  float tpm=g.tributePerMin(); System.out.println("tribute/min="+tpm); if(tpm<=0) fails++;
  // betrayal
  g.capture(L.get(0),true); System.out.println("after attacking ally: stance="+Game.ST_NAME[g.stance[R]]+" rel="+g.rel[R]+" taken="+g.taken[R]); if(g.stance[R]!=Game.ST_WAR||g.rel[R]>0) fails++;
  // truce
  boolean tr=g.buyTruce(R); System.out.println("truce="+tr+" stance="+Game.ST_NAME[g.stance[R]]); if(!tr) fails++;
  for(int i=1;i<5;i++) g.capture(L.get(i),true); System.out.println("after 5 conquests: stance="+Game.ST_NAME[g.stance[R]]+" taken="+g.taken[R]+" tribute/min="+g.tributePerMin()); if(g.stance[R]!=Game.ST_VASSAL) fails++;
  // raid scheduling and resolution
  for(int t=0;t<20;t++){ g.scheduleRaid(); } int raids=0; for(Game.Ev e:g.events) if(e.type==Game.EV_RAID) raids++; System.out.println("raid events scheduled="+raids); if(raids==0) fails++;
  int ownedBefore=g.ownedCount(); g.active.x=1e5f; g.active.z=1e5f; g.active.y=0; // far away: no presence bonus
  for(Game.Ev e:g.events) if(e.type==Game.EV_RAID){ e.strength=1e9f; } for(int t=0;t<900;t++){ g.update(0.05f); } int rem=0; for(Game.Ev e:g.events) if(e.type==Game.EV_RAID) rem++;
  System.out.println("after 45s: raids pending="+rem+" owned "+ownedBefore+"->"+g.ownedCount()); if(rem!=0||g.ownedCount()>=ownedBefore) fails++;
  // presence bonus: strength just above base defense
  Game g2=Game.newGame(32); g2.gold=100000; World.Poi q=null; for(int rx=-3;rx<=3&&q==null;rx++)for(int rz=-3;rz<=3&&q==null;rz++){ World.Poi p=g2.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_VILLAGE) q=p; } g2.capture(q,false);
  float def=g2.defenseOf(q,g2.owned.get(q.id)); Game.Ev e=new Game.Ev(); e.type=Game.EV_RAID; e.poiId=q.id; e.realm=-1; e.strength=def*1.3f; e.x=q.x; e.z=q.z; e.ttl=0.01f; g2.active.x=q.x+5; g2.active.z=q.z; g2.events.add(e); g2.update(0.05f);
  System.out.println("raid 1.3x defense with hero present -> settlement kept="+g2.owned.containsKey(q.id)); if(!g2.owned.containsKey(q.id)) fails++;
  Game gl=Game.load(g.save()); System.out.println("save/load: stance="+Game.ST_NAME[gl.stance[R]]+" taken="+gl.taken[R]+" rel="+gl.rel[R]); if(gl.stance[R]!=Game.ST_VASSAL||gl.taken[R]!=g.taken[R]) fails++;
  System.out.println("FAILS="+fails); } }
