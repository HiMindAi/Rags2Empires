package com.ragsempire;
import java.util.*;
public class AutoFightTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(long seed){ Game g=Game.newGame(seed); g.live.dDay=g.live.day(); g.live.dMask=7; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; return g; }
 public static void main(String[] x){
  // 1. group fight: chases, kills all, stops by itself, uses all three combo steps
  Game g=fresh(5); Game.Unit a=g.active; a.maxhp=a.hp=1e6f; World.Poi p=g.world.poiOfRegion(0,0); a.x=p.x+20; a.z=p.z+20; a.y=g.world.height(a.x,a.z);
  ArrayList<Game.Unit> foes=new ArrayList<>(); for(int i=0;i<4;i++){ Game.Unit e=g.makeFoe(Defs.BANDIT,2,a.x+9+i*1.5f,a.z+(i%2)*3f); e.hp=e.maxhp=70; g.units.add(e); foes.add(e); }
  chk(a.style()==0,"starting hero is melee");
  g.startAutoFight(foes.get(0)); chk(g.af,"auto-fight starts"); boolean[] steps=new boolean[3]; boolean sawFin=false; float t=0;
  for(int i=0;i<2400&&g.af;i++){ g.update(0.05f); t+=0.05f; if(a.attackAnim>0.3f) steps[a.cstep]=true; for(Game.Fx q:g.fxs) if(q.type==21) sawFin=true; }
  for(Game.Unit q:foes) System.out.println("foe dead="+q.dead+" hp="+q.hp+" d="+Math.hypot(q.x-a.x,q.z-a.z)+" stun="+q.stun+" afT="+(g.afT==q)); System.out.println("hero hp="+a.hp+" atkCd="+a.atkCd+" down="+a.down+" pos="+a.x+","+a.z);
  int dead=0; for(Game.Unit e:foes) if(e.dead) dead++;
  chk(dead==4,"all four foes killed ("+dead+") in "+t+"s"); chk(!g.af,"auto-fight ended on its own when clear"); chk(steps[0]&&steps[1]&&steps[2],"all three combo steps used "+Arrays.toString(steps)); chk(sawFin,"finisher effect drawn");
  // 2. joystick cancels
  g=fresh(6); a=g.active; a.maxhp=a.hp=1e6f; Game.Unit e=g.makeFoe(Defs.BANDIT,2,a.x+12,a.z); e.hp=e.maxhp=9999; g.units.add(e); g.startAutoFight(e); for(int i=0;i<10;i++) g.update(0.05f); chk(g.af,"still fighting"); float d1=(float)Math.hypot(e.x-a.x,e.z-a.z); g.inX=1f; g.update(0.05f); chk(!g.af,"joystick cancels"); g.inX=0f;
  chk(d1<12f,"hero advanced toward foe ("+d1+")");
  // 3. potion when low, and breaks off when hopeless
  g=fresh(7); a=g.active; a.maxhp=1000; a.hp=200; g.potions=2; e=g.makeFoe(Defs.BANDIT,2,a.x+3,a.z); e.hp=e.maxhp=99999; e.stun=99f; g.units.add(e); g.startAutoFight(e); for(int i=0;i<10;i++){ e.stun=99f; g.update(0.05f); } chk(g.potions<2||a.hp>200,"drank a potion at low HP");
  g=fresh(8); a=g.active; a.maxhp=1000; a.hp=100; g.potions=0; e=g.makeFoe(Defs.BANDIT,2,a.x+3,a.z); e.hp=e.maxhp=99999; e.stun=99f; g.units.add(e); g.startAutoFight(e); for(int i=0;i<5;i++){ e.stun=99f; g.update(0.05f); } chk(!g.af,"breaks off when too hurt");
  // 4. ranged hero keeps distance
  g=fresh(9); a=g.active; int rc=-1; for(int i=0;i<Defs.CLASS.length;i++) if(Defs.CLASS[i].style==1){ rc=i; break; } if(rc>=0){ a.cls=rc; a.maxhp=a.hp=1e6f; e=g.makeFoe(Defs.BANDIT,2,a.x+10,a.z); e.hp=e.maxhp=50000; e.stun=99f; g.units.add(e); g.startAutoFight(e); for(int i=0;i<80;i++){ e.stun=99f; g.update(0.05f); } float d=(float)Math.hypot(e.x-a.x,e.z-a.z); chk(d>3.5f&&d<a.range()+3f,"archer holds range ("+d+")"); chk(e.hp<e.maxhp,"archer shot the foe"); }
  System.out.println("AutoFightTest FAILS="+f); }
}
