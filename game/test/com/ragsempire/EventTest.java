package com.ragsempire;
import java.util.*;
public class EventTest { public static void main(String[] a){
  int fails=0; Game g=Game.newGame(21); g.gold=0; int[] seen=new int[8]; 
  // run a long peaceful sim, killing hostile foes instantly near hero to keep him alive, and walking onto events
  Random r=new Random(1); int ambush=0; long ticks=0;
  for(int run=0;run<40;run++){ g.units.removeIf(o->o.kind==2); g.events.clear();
    g.active.x=2000+run*300; g.active.z=-1500+run*77; g.active.y=g.world.height(g.active.x,g.active.z); g.active.hp=g.active.maxhp;
    for(int t=0;t<3000;t++){ g.update(0.05f); ticks++; if(g.active.hp<g.active.maxhp*0.5f) g.active.hp=g.active.maxhp; 
      for(Game.Ev e:new ArrayList<>(g.events)){ seen[e.type]++; if(e.type==Game.EV_CARAVAN){ for(Game.Unit u:e.guards) if(!u.dead) g.hurt(g.active,u,99999,0xffffff,false); } else { g.active.x=e.x; g.active.z=e.z; } }
      if(t%97==0) for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&u.home==null&&Math.abs(u.x-g.active.x)<30) g.hurt(g.active,u,99999,0xffffff,false); } }
  System.out.println("ticks="+ticks+" events seen (ambush counted via log) caravan="+seen[1]+" cache="+seen[2]+" shrine="+seen[3]+" knight="+seen[4]+" gold="+g.gold+" roster="+g.roster.size()+" potions="+g.potions);
  boolean amb=false; for(String s:g.log) if(s.contains("AMBUSH")) amb=true;
  if(seen[1]==0||seen[2]==0||seen[3]==0) fails++; if(g.gold<=0) fails++;
  // resolve each type directly for message/effect verification
  Game g2=Game.newGame(3); g2.gold=0; g2.roster.get(0).hp=1; for(int t:new int[]{Game.EV_CACHE,Game.EV_SHRINE,Game.EV_CARAVAN,Game.EV_KNIGHT}){ Game.Ev e=new Game.Ev(); e.type=t; e.x=g2.active.x; e.z=g2.active.z; e.y=g2.active.y; g2.resolveEvent(e); }
  System.out.println("direct: gold="+g2.gold+" bless="+g2.blessT+" roster="+g2.roster.size()+" invsize="+g2.inv.size()); if(g2.blessT<=0||g2.roster.size()<2||g2.gold<=0) fails++;
  float d1=g2.atkDamage(g2.active); g2.blessT=0; float d0=g2.atkDamage(g2.active); System.out.println("bless dmg x"+(d1/d0)); if(Math.abs(d1/d0-1.25f)>0.01f) fails++;
  Game g3=Game.load(g2.save()); System.out.println("save/load with events ok="+(g3!=null));
  if(g3==null) fails++; System.out.println("FAILS="+fails); } }
