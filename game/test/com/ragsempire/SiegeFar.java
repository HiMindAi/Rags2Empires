package com.ragsempire;
public class SiegeFar { public static void main(String[] a){ int fails=0;
  Game g=Game.newGame(7); g.gold=100000; World.Poi q=null; for(int rx=-4;rx<=4&&q==null;rx++)for(int rz=-4;rz<=4&&q==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_VILLAGE) q=p; }
  g.capture(q,false); Game.Own o=g.owned.get(q.id); o.walls=2; o.troops[1]=8; g.units.removeIf(u->u.kind==2);
  Game.Ev e=new Game.Ev(); e.type=Game.EV_RAID; e.poiId=q.id; e.realm=2; e.strength=g.defenseOf(q,o)*0.5f; e.x=q.x; e.z=q.z; e.ttl=0.01f; g.events.add(e);
  g.active.x=q.x+60; g.active.z=q.z; g.active.y=g.world.height(g.active.x,g.active.z);
  for(int t=0;t<60;t++) g.update(0.05f); System.out.println("siege running="+!g.sieges.isEmpty()+" units="+g.units.size()+" teams="+g.teams.size()); if(g.sieges.isEmpty()) fails++;
  g.active.x=q.x+400; for(int t=0;t<20;t++) g.update(0.05f);
  System.out.println("after leaving: sieges="+g.sieges.size()+" events raid="+g.events.size()+" owned="+g.owned.containsKey(q.id)+" troops="+o.stock()+" stray raiders="+g.units.stream().filter(u->u.kind==2&&!u.dead&&u.home!=null&&u.home.startsWith("siege")).count()+" garrison teams="+g.teams.stream().filter(t->t.name.startsWith("Garrison of")).count());
  if(!g.sieges.isEmpty()||!g.events.isEmpty()) fails++; if(g.teams.stream().anyMatch(t->t.name.startsWith("Garrison of"))) fails++;
  Game l=Game.load(g.save()); System.out.println("load ok="+(l!=null)); System.out.println("FAILS="+fails); } }
