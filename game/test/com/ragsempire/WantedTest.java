package com.ragsempire;
import java.util.*;
public class WantedTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(8); World.Poi p=null; for(int rx=-3;rx<=3&&p==null;rx++) for(int rz=-3;rz<=3&&p==null;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&(q.type==World.T_TOWN||q.type==World.T_VILLAGE)) p=q; }
  chk(p!=null,"town found"); if(p==null){ System.out.println("WantedTest FAILS="+f); return; }
  g.active.x=p.x; g.active.z=p.z; int r=g.world.realmAt(p.x,p.z); g.owned.remove(p.id);
  for(int i=0;i<200;i++) g.justice.tick(0.1f); int n0=0; for(Game.Unit u:g.units) if("Town Guard".equals(u.name)) n0++; chk(n0==0,"clean: no guards");
  g.justice.heat[r]=70f; for(int i=0;i<500;i++) g.justice.tick(0.1f); int n=0; for(Game.Unit u:g.units) if("Town Guard".equals(u.name)&&!u.dead) n++; chk(n>=2&&n<=4,"guards come "+n);
  g.owned.put(p.id,new Game.Own()); for(Game.Unit u:new ArrayList<>(g.units)) if("Town Guard".equals(u.name)) u.dead=true; g.justice.heat[r]=70f; for(int i=0;i<500;i++) g.justice.tick(0.1f); n=0; for(Game.Unit u:g.units) if("Town Guard".equals(u.name)&&!u.dead) n++; chk(n==0,"own town: no guards");
  System.out.println("WantedTest FAILS="+f); } }
