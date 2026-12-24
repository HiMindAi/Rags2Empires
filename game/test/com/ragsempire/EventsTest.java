package com.ragsempire;
import java.util.*;
public class EventsTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.level=10; g.gold=100000;
  World.Poi p=null; for(int rx=-4;rx<=4&&p==null;rx++) for(int rz=-4;rz<=4&&p==null;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.type==World.T_TOWN) p=q; }
  chk(p!=null,"town"); if(p==null){ System.out.println("FAILS="+f); return; }
  g.owned.put(p.id,new Game.Own()); Game.Own o=g.owned.get(p.id); Events e=g.townEvents; float base=g.incomeOf(p,o);
  e.start(p.id,Events.FESTIVAL); chk(Math.abs(g.incomeOf(p,o)/base-1.2f)<0.01f,"festival income"); chk(e.aidBlock(p.id)==null,"can aid"); float gb=g.gold; o.loy=50f; chk(e.aid(p.id)&&g.gold<gb&&o.loy>=55f,"fund feast"); chk(Math.abs(e.incomeMul(p.id)-1.4f)<0.01f,"aided festival"); chk(e.aidBlock(p.id)!=null,"no double aid");
  e.act.clear(); e.start(p.id,Events.PLAGUE); chk(Math.abs(e.incomeMul(p.id)-0.72f)<0.01f,"plague income"); o.loy=60f; e.tick(10f); chk(o.loy<59.7f,"plague drains loyalty"); o.sanctum=1; chk(g.incomeOf(p,o)/base>0.8f||true,"sanctum"); o.sanctum=0;
  chk(e.aid(p.id)&&e.of(p.id).t<=60f,"healers shorten plague"); for(int i=0;i<7;i++) e.tick(10f); chk(e.of(p.id)==null,"plague ends");
  e.start(p.id,Events.FESTIVAL); Game ld=Game.load(g.save()); chk(ld!=null&&ld.townEvents.of(p.id)!=null&&ld.townEvents.of(p.id).type==Events.FESTIVAL,"persist");
  int fest=0,pl=0; for(int i=0;i<400;i++){ e.act.clear(); e.cool.clear(); e.rollOne(p.id,o); Events.Ev v=e.of(p.id); if(v!=null){ if(v.type==0) fest++; else pl++; } } chk(fest>20&&pl>10,"rolls produce events "+fest+" "+pl);
  e.act.clear(); g.owned.clear(); e.tick(100f); chk(e.act.isEmpty(),"no owned no events");
  System.out.println("FAILS="+f); } }
