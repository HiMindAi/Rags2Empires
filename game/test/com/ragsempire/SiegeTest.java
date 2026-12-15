package com.ragsempire;
import java.util.*;
public class SiegeTest {
  static int trial(long seed,float ratio,boolean hero,int[] stats){
    Game g=Game.newGame(seed); g.gold=100000; World.Poi q=null; for(int rx=-4;rx<=4&&q==null;rx++)for(int rz=-4;rz<=4&&q==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_VILLAGE) q=p; }
    g.capture(q,false); Game.Own o=g.owned.get(q.id); o.walls=1; o.barracks=1; o.troops[1]=5; o.troops[2]=3; o.troops[3]=1;
    g.units.removeIf(u->u.kind==2); float def=g.defenseOf(q,o);
    Game.Ev e=new Game.Ev(); e.type=Game.EV_RAID; e.poiId=q.id; e.realm=-1; e.strength=def*ratio; e.x=q.x; e.z=q.z; e.y=q.y; e.ttl=0.01f; g.events.add(e);
    g.active.x=hero?q.x+4:q.x+90; g.active.z=q.z; g.active.y=g.world.height(g.active.x,g.active.z); g.active.hp=g.active.maxhp; g.attackHeld=hero;
    boolean started=false; int result=-1; int ownedBefore=g.ownedCount();
    for(int t=0;t<20*300;t++){ g.update(0.05f); if(g.active.down||g.active.dead){ g.active.down=false; g.active.dead=false; g.active.hp=g.active.maxhp; } if(!g.sieges.isEmpty()) started=true;
      if(hero&&!g.sieges.isEmpty()){ for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&Math.hypot(u.x-g.active.x,u.z-g.active.z)<12){ g.active.face=(float)Math.atan2(u.x-g.active.x,u.z-g.active.z); break; } }
      if(started&&g.sieges.isEmpty()){ result=g.owned.containsKey(q.id)?1:0; break; } if(!started&&g.events.isEmpty()){ result=g.owned.containsKey(q.id)?1:0; break; } }
    if(hero&&!started) stats[0]++; return result; }
  public static void main(String[] a){
    float[] ratios={0.4f,0.8f,1.2f,2.0f,3.5f}; int bad=0;
    for(boolean hero:new boolean[]{true,false}){ System.out.println(hero?"-- hero present (real siege) --":"-- hero away (abstract) --");
      for(float r:ratios){ int win=0,n=8,unres=0; int[] st=new int[1]; for(int s=0;s<n;s++){ int res=trial(100+s,r,hero,st); if(res==1) win++; else if(res<0) unres++; } System.out.printf("strength %.1fx defense: held %d/%d%s%n",r,win,n,unres>0?" (unresolved "+unres+")":""); if(unres>0) bad++; if(hero&&st[0]>0) { System.out.println("  siege did not start "+st[0]); bad++; } } }
    System.out.println("PROBLEMS="+bad); } }
