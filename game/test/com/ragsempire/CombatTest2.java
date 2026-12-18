package com.ragsempire;
import java.util.*;
public class CombatTest2 { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game g;
 static Game.Unit foe(int type,int lv,float dx,float dz){ Game.Unit u=g.makeFoe(type,lv,g.active.x+dx,g.active.z+dz); g.units.add(u); return u; }
 public static void main(String[] a){ g=Game.newGame(31); g.update(0.05f); g.active.team.x=g.active.x; g.active.team.z=g.active.z;
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit h=g.active; h.x=h.team.x=500; h.z=h.team.z=500; h.maxhp=h.hp=100000; g.update(0.05f); h.x=h.team.x=500; h.z=h.team.z=500;
  // morale
  Game.Unit o=foe(Defs.ORC,5,4,0); o.maxhp=1000; o.hp=100; o.target=h; int fled=0; for(int i=0;i<40&&!o.routed;i++){ o.hp=100; g.hurt(h,o,1,0xffffff,false); } chk(o.routed&&o.fleeT>3.9f,"low-hp foe routs");
  float d0=(float)Math.hypot(o.x-h.x,o.z-h.z); for(int i=0;i<30;i++) g.update(0.05f); float d1=(float)Math.hypot(o.x-h.x,o.z-h.z); chk(d1>d0+1f,"fleeing foe runs away "+d0+"->"+d1);
  for(int i=0;i<200;i++) g.update(0.05f); chk(o.fleeT<=0,"flee ends");
  // bosses/undead never rout
  Game.Unit sk=foe(Defs.SKELETON,5,5,0); sk.maxhp=1000; sk.hp=50; for(int i=0;i<30;i++){ sk.hp=50; g.hurt(h,sk,1,0xffffff,false);} chk(!sk.routed,"undead hold");
  // warlord death routs followers
  Game.Unit wl=foe(Defs.WARLORD,8,6,6); wl.maxhp=wl.hp=50; Game.Unit f1=foe(Defs.BANDIT,3,10,6), f2=foe(Defs.GOBLIN,3,8,9), far=foe(Defs.BANDIT,3,60,60);
  g.hurt(h,wl,100000,0xffffff,false); chk(wl.dead,"warlord died"); chk(f1.routed&&f2.routed&&f1.fleeT>0,"followers rout"); chk(!far.routed,"distant foe unaffected");
  // search
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit s=foe(Defs.BANDIT,4,10,0); s.target=h; s.invT=0; s.home=null; float hx=h.x; h.x=h.team.x=h.x-35; h.z=h.team.z=h.z; // vanish
  boolean searched=false; for(int i=0;i<400&&!searched;i++){ g.update(0.05f); if(s.target==null&&s.invT>0) searched=true; } chk(searched,"foe searches last known position dead="+s.dead+" tgt="+(s.target==null?"null":"h")+" inv="+s.invT+" home="+s.home+" fl="+s.fleeT+" pac="+s.pacT);
  h.x=h.team.x=500; h.z=h.team.z=500;
  // crushing blow
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit c=foe(Defs.GOBLIN,5,2,0); c.maxhp=c.hp=100000; c.brokenT=0; c.stun=0; float b0=c.hp; double n0=0,n1=0; for(int i=0;i<30;i++){ c.hp=100000; c.brokenT=0; g.hurt(h,c,100,0xffffff,false); n0+=100000-c.hp; c.hp=100000; c.brokenT=2; g.hurt(h,c,100,0xffffff,false); n1+=100000-c.hp; }
  chk(n1>n0*1.3,"crushing blow on broken foe "+n0+" vs "+n1); chk(c.brokenT==0,"crush consumes break");
  // knockback
  c.x=h.x+2; c.z=h.z; float kx=c.x; g.knock(h,c,2.2f); chk(c.x>kx+1.5f,"knockback pushes"); c.boss=true; kx=c.x; g.knock(h,c,2.2f); chk(c.x==kx,"boss immune"); c.boss=false;
  // ally parry
  Game.Unit sd=g.makeSoldier(1,5,h.x+6,h.z); g.addToTeam(h.team,sd); g.addUnit(sd); Game.Unit at=foe(Defs.ORC,4,6+1.5f,0); at.maxhp=at.hp=100000; sd.maxhp=sd.hp=100000; sd.guard=1000; sd.face=(float)Math.atan2(at.x-sd.x,at.z-sd.z); int par=0; for(int i=0;i<200;i++){ at.staggerImm=0; at.stun=0; at.brokenT=0; g.hurt(at,sd,10,0xffffff,false); if(at.brokenT>0) par++; }
  chk(par>30&&par<110,"allies parry ~30% "+par);
  System.out.println("FAILS="+f); } }
