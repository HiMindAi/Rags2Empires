package com.ragsempire;
public class BestiaryTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit foe(Game g,int id){ return g.makeFoe(id,3,g.active.x+5,g.active.z); }
 public static void main(String[] x){
  Game g=Game.newGame(221); g.live.dDay=g.live.day(); g.live.dMask=7; g.active.level=10; Bestiary b=g.bestiary; int gold=g.gold;
  for(int i=0;i<9;i++) b.onKill(foe(g,Defs.WOLF)); chk(b.tier[Defs.WOLF]==0&&g.gold==gold,"no reward before 10");
  b.onKill(foe(g,Defs.WOLF)); chk(b.tier[Defs.WOLF]==1&&g.gold==gold+10*50+100,"novice reward"); chk(b.tiers()==1&&b.nextAt(Defs.WOLF)==50,"next at 50");
  for(int i=0;i<40;i++) b.onKill(foe(g,Defs.WOLF)); chk(b.tier[Defs.WOLF]==2,"veteran"); int p0=g.potions; for(int i=0;i<149;i++) b.onKill(foe(g,Defs.WOLF)); chk(b.tier[Defs.WOLF]==2,"not master at 199"); b.onKill(foe(g,Defs.WOLF)); chk(b.tier[Defs.WOLF]==3&&b.nextAt(Defs.WOLF)==-1,"master at 200"); int tt=b.tiers(); b.onKill(foe(g,Defs.WOLF)); chk(b.tiers()==tt,"no extra tiers");
  chk(b.tier[Defs.BANDIT]==0,"other foes untouched");
  Aug.apply(g.active); float d0=g.active.am[Aug.A_DMG]; b.overlay(g.active); chk(Math.abs(g.active.am[Aug.A_DMG]-d0-0.003f*b.tiers())<1e-4,"overlay"); chk(Aug.ZERO[Aug.A_DMG]==0f,"ZERO untouched");
  Game.Unit pal=g.makeHero("Pal",1,5); g.roster.add(pal); Aug.apply(pal); float pd=pal.am[Aug.A_DMG]; b.overlay(pal); chk(pal.am[Aug.A_DMG]==pd,"companions unaffected");
  for(int i=0;i<Bestiary.N;i++) chk(Bestiary.name(i).length()>1,"name "+i);
  Game k=Game.newGame(222); k.live.dDay=k.live.day(); k.live.dMask=7; Game.Unit w=k.makeFoe(Defs.WOLF,1,k.active.x+2,k.active.z); k.units.add(w); k.hurt(k.active,w,99999f,0xffffff,false); chk(w.dead&&k.bestiary.kills[Defs.WOLF]==1,"hook via hurt()");
  Game s=Game.newGame(223); s.bestiary.kills[3]=60; s.bestiary.tier[3]=2; Game l=Game.load(s.save()); chk(l!=null&&l.bestiary.kills[3]==60&&l.bestiary.tier[3]==2,"saved");
  System.out.println("FAILS="+f); } }
