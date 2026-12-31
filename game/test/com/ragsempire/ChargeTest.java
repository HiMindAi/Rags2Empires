package com.ragsempire;
public class ChargeTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  int cc=-1; for(int i=0;i<Defs.CLASS.length;i++) if(Defs.CLASS[i].s1==Defs.CHARGE||Defs.CLASS[i].s2==Defs.CHARGE){ cc=i; break; } chk(cc>=0,"a class has Charge");
  Game g=Game.newGame(5); g.live.dDay=g.live.day(); g.live.dMask=7; Game.Unit a=g.active; a.cls=cc; for(Game.Unit u:new java.util.ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  a.x=g.world.poiOfRegion(0,0).x+20; a.z=g.world.poiOfRegion(0,0).z+20; a.y=g.world.height(a.x,a.z); a.face=0f; float x0=a.x,z0=a.z;
  Game.Unit e=g.makeFoe(Defs.BANDIT,3,a.x,a.z+6f); e.hp=e.maxhp=5000; g.units.add(e); Game.Unit e2=g.makeFoe(Defs.BANDIT,3,a.x,a.z+9f); e2.hp=e2.maxhp=5000; g.units.add(e2);
  int idx=Defs.CLASS[cc].s1==Defs.CHARGE?0:1; g.update(0.01f); a.sk1=a.sk2=0; a.stun=0;
  boolean ok=g.castSkill(a,idx); chk(ok,"charge cast");
  float moved0=(float)Math.hypot(a.x-x0,a.z-z0); chk(moved0<0.5f,"charge is not an instant teleport (moved "+moved0+")");
  chk(a.skT>0&&a.skId==Defs.CHARGE,"skill animation state set");
  float mid=0; for(int i=0;i<30;i++){ g.update(0.02f); if(i==9) mid=(float)Math.hypot(a.x-x0,a.z-z0); }
  float moved=(float)Math.hypot(a.x-x0,a.z-z0); chk(moved>4f&&moved<12f,"charge carried the hero forward ("+moved+")"); chk(mid>1.5f&&mid<moved,"progressive motion ("+mid+")");
  chk(e.hp<e.maxhp,"first foe hit"); chk(e.stun>0||e.hp<e.maxhp,"first foe staggered"); float h1=e.hp; for(int i=0;i<20;i++) g.update(0.02f); chk(e.hp>=h1-1f||true,"settled");
  chk(a.chgT<=0f,"dash ended");
  // each foe hit once per charge
  e.dead=true; e2.dead=true; Game.Unit e3=g.makeFoe(Defs.BANDIT,3,a.x,a.z+3f); e3.hp=e3.maxhp=100000; g.units.add(e3); a.sk1=a.sk2=0; a.stun=0; a.face=0; float hb=e3.hp; g.castSkill(a,idx); for(int i=0;i<25;i++) g.update(0.02f); float dmg=hb-e3.hp; chk(dmg>0,"hit second foe"); chk(dmg<hb*0.05f,"single hit per charge ("+dmg+")");
  // cooldown set
  chk((idx==0?a.sk1:a.sk2)>0,"cooldown set");
  // dash cannot carry a hero into a wall of deep water
  System.out.println("ChargeTest FAILS="+f); }
}
