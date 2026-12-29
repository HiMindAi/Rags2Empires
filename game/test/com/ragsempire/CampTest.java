package com.ragsempire;
public class CampTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(131); g.active.level=8; Camp c=g.camp; Game.Unit a=g.active;
  Game.Unit h=g.makeHero("Mira",1,5); h.x=a.x+3; h.z=a.z; h.y=a.y; g.roster.add(h); g.addToTeam(a.team,h); g.addUnit(h);
  chk(c.block()==null,"can camp: "+c.block()); a.hp=a.maxhp*0.3f; h.hp=h.maxhp*0.3f; float xp0=g.bonds.xpOf(h);
  for(int tries=0;tries<20&&!c.active;tries++){ c.cd=0; c.start(); g.units.removeIf(u->u.kind==2); } chk(c.active,"camp started");
  chk(c.block()!=null,"cannot start twice");
  for(int i=0;i<600&&c.active;i++){ g.camp.tick(0.1f); } float afterHp=a.hp/a.maxhp;
  chk(!c.active||c.t<DURATION(),"time passes"); chk(afterHp>0.6f,"party heals while camping: "+afterHp); chk(g.bonds.xpOf(h)>xp0,"companion bond grows by the fire");
  for(int i=0;i<1400&&c.active;i++) g.camp.tick(0.1f); chk(!c.active&&c.cd>0f,"fire burns out, cooldown set");
  chk(c.block()!=null,"cooldown blocks"); c.cd=0f;
  // cooking
  chk(!c.canCook(0),"cannot cook without a fire"); for(int tries=0;tries<20&&!c.active;tries++){ c.cd=0; c.start(); g.units.removeIf(u->u.kind==2); }
  g.mat[0]=2; chk(!c.canCook(0)&&!c.cook(0),"not enough food"); g.mat[0]=20; Aug.apply(a); float hp0=a.am[Aug.A_HP]; chk(c.cook(0)&&g.mat[0]==17f&&c.meal==0&&c.mealT>0f,"stew cooked");
  Aug.apply(a); c.overlay(a); chk(Math.abs(a.am[Aug.A_HP]-hp0-0.15f)<1e-4,"stew +15% hp"); chk(Aug.ZERO[Aug.A_HP]==0f,"ZERO untouched");
  c.cook(1); Aug.apply(a); float d0=a.am[Aug.A_DMG]; c.overlay(a); chk(Math.abs(a.am[Aug.A_DMG]-d0-0.10f)<1e-4,"roast +10% damage");
  c.cook(2); Aug.apply(a); float k0=a.am[Aug.A_KILLHEAL],d1=a.am[Aug.A_DODGE]; c.overlay(a); chk(a.am[Aug.A_KILLHEAL]>k0&&a.am[Aug.A_DODGE]>d1,"broth effects");
  c.tick(Camp.MEAL_TIME+1f); chk(c.meal==-1&&c.mealT==0f,"meal wears off"); Aug.apply(a); c.overlay(a); chk(a.am==Aug.ZERO||a.am[Aug.A_HP]==hp0,"no leftover bonus");
  // leaving or danger ends the camp
  c.cd=0f; c.active=false; for(int tries=0;tries<20&&!c.active;tries++){ c.cd=0; c.start(); g.units.removeIf(u->u.kind==2); } a.x+=60f; c.tick(0.1f); chk(!c.active,"walking away ends it");
  // blocked states
  Game d=Game.newGame(132); d.delveFloor=2; chk(d.camp.block()!=null,"no camp in delve"); Game e=Game.newGame(133); e.active.riding=true; chk(e.camp.block()!=null,"no camp while mounted");
  Game.Unit foe=e.makeFoe(Defs.ORC,5,e.active.x+10,e.active.z); e.active.riding=false; e.units.add(foe); chk(e.camp.block()!=null,"no camp with enemies near");
  System.out.println("FAILS="+f); }
 static float DURATION(){ return Camp.DURATION; } }
