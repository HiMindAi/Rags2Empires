package com.ragsempire;
import java.util.*;
public class WeaponTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game g; static Game.Unit h;
 static Game.Unit foe(float dx,float dz){ Game.Unit u=g.makeFoe(Defs.ORC,3,h.x+dx,h.z+dz); u.maxhp=u.hp=100000; u.stun=1000; g.units.add(u); return u; }
 static void arm(int wt){ Item it=Item.gen(new Random(5),10,0,0); it.wtype=wt; h.gear[0]=it; h.artCd=0; h.face=(float)(Math.PI/2); h.atkCd=0; h.stun=0; }
 static void clear(){ for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; }
 public static void main(String[] a){ g=Game.newGame(31); g.update(0.05f); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  h=g.active; h.x=h.team.x=500; h.z=h.team.z=500; h.maxhp=h.hp=100000; g.update(0.05f); h.x=h.team.x=500; h.z=h.team.z=500;
  // face +x : sin(face)=1
  for(int wt=0;wt<7;wt++){ clear(); arm(wt); chk(!g.weaponArt(h),"no foes -> no art "+wt); chk(h.artCd<=0,"failed art costs nothing "+wt); }
  // sword dash
  clear(); arm(0); Game.Unit s=foe(5f,0); float x0=h.x; chk(g.weaponArt(h),"dash fires"); chk(h.x>x0+2.5f,"dash moves hero "+(h.x-x0)); chk(s.hp<100000&&s.bleedT>0,"dash hits+bleeds"); chk(h.artCd>3f,"cooldown set "+h.artCd); chk(!g.weaponArt(h),"cannot refire"); h.x=h.team.x=500;
  // axe cleave: front hits, behind not
  clear(); arm(1); Game.Unit f1=foe(2.5f,0),f2=foe(2.5f,1.2f),bh=foe(-2.5f,0); g.weaponArt(h); chk(f1.hp<100000&&f2.hp<100000,"cleave front"); chk(bh.hp==100000,"cleave ignores rear");
  // mace slam: radial incl. behind, knock, poise
  clear(); arm(2); Game.Unit m1=foe(3f,0),m2=foe(-3f,0),mf=foe(12f,0); float mx=m1.x; g.weaponArt(h); chk(m1.hp<100000&&m2.hp<100000&&mf.hp==100000,"slam radial"); chk(m1.x>mx+1f,"slam knocks");
  // spear line
  clear(); arm(3); Game.Unit p1=foe(3f,0),p2=foe(6.5f,0),p3=foe(4f,4f),p4=foe(9f,0); g.weaponArt(h); chk(p1.hp<100000&&p2.hp<100000,"impale line"); chk(p3.hp==100000&&p4.hp==100000,"impale excludes off-line/far");
  // dagger flurry + rear bonus
  clear(); arm(4); Game.Unit d1=foe(1.6f,0); d1.target=h; d1.face=(float)(-Math.PI/2); g.weaponArt(h); float front=100000-d1.hp; clear(); arm(4); Game.Unit d2=foe(1.6f,0); g.weaponArt(h); float unaware=100000-d2.hp; chk(front>0&&unaware>front*1.4f,"flurry bonus on unaware "+front+" vs "+unaware);
  // bow power shot
  clear(); arm(5); Game.Unit b1=foe(12f,0),b2=foe(18f,0); g.weaponArt(h); chk(b1.hp<100000&&b1.bleedT>0,"power shot hits first"); chk(b2.hp<100000,"power shot punches through");
  // staff nova
  clear(); arm(6); Game.Unit n1=foe(3f,0),n2=foe(-4f,3f),nf=foe(10f,0); g.weaponArt(h); chk(n1.hp<100000&&n2.hp<100000&&nf.hp==100000,"nova radial"); chk(n1.burnT>0||n1.slowT>0||n1.shockT>0,"nova applies status");
  // gates
  clear(); arm(0); foe(2f,0); h.stun=1; chk(!g.weaponArt(h),"stunned can't"); h.stun=0; h.gear[0]=null; chk(!g.weaponArt(h),"unarmed can't");
  // cooldown & mastery
  arm(2); float cd0=g.artCdOf(h); h.sk[Trees.C_MASTERY]=3; chk(g.artCdOf(h)<cd0*0.8f,"mastery shortens art cd"); h.sk[Trees.C_MASTERY]=0;
  // ally hero uses arts
  clear(); arm(1); Game.Unit hero2=g.makeHero("Mira",3,6); hero2.x=h.x+1; hero2.z=h.z; g.roster.add(hero2); g.addToTeam(h.team,hero2); g.addUnit(hero2); hero2.maxhp=hero2.hp=100000; Item it=Item.gen(new Random(7),10,0,0); it.wtype=1; hero2.gear[0]=it; hero2.artCd=0; h.hp=h.maxhp; Game.Unit e=foe(4f,0); e.stun=0; e.maxhp=e.hp=100000; boolean used=false; for(int i=0;i<400&&!used;i++){ e.x=hero2.x+2.5f; e.z=hero2.z; e.target=hero2; g.update(0.05f); if(hero2.artCd>0) used=true; } chk(used,"ally hero uses weapon art");
  System.out.println("FAILS="+f); } }
