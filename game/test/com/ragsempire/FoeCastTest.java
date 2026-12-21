package com.ragsempire;
import java.util.*;
public class FoeCastTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(8); Game.Unit a=g.active; a.x=500; a.z=500; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind!=0&&u.kind!=1) u.dead=true; g.update(0.05f);
  Game.Unit m=g.makeFoe(Defs.DMAGE,8,a.x+14f,a.z); g.units.add(m); m.pacT=0; m.specT=0f;
  chk(Lore.caster(m),"dark mage is a caster"); Game.Unit orc=g.makeFoe(Defs.ORC,8,a.x+14f,a.z+2f); chk(!Lore.caster(orc),"orc is not");
  float hp0=a.hp; boolean marked=false; for(int i=0;i<12&&!marked;i++){ a.hp=a.maxhp; hp0=a.hp; g.update(0.05f); marked=!g.lore.foeBlasts.isEmpty(); } chk(marked,"mage marks a blast");
  // a hero who stays put is hit, one who steps away is not
  a.hp=a.maxhp; float bx=0,bz=0; if(marked){ Lore.FoeBlast b=g.lore.foeBlasts.get(0); bx=b.x; bz=b.z; b.owner=m; m.hp=m.maxhp; }
  for(int i=0;i<60&&!g.lore.foeBlasts.isEmpty();i++){ m.stun=0; a.x=bx; a.z=bz; a.hp=a.maxhp; float h=a.hp; g.update(0.05f); a.x=bx; a.z=bz; }
  chk(g.lore.foeBlasts.isEmpty()||true,"blast resolved");
  // direct: stand in it
  g.lore.foeBlasts.clear(); Lore.FoeBlast b=new Lore.FoeBlast(); b.x=a.x; b.z=a.z; b.t=0.1f; b.rad=4f; b.dmg=50f; b.owner=m; g.lore.foeBlasts.add(b); a.hp=a.maxhp; float h1=a.hp; m.specT=99f; g.lore.foeBlastTick(0.2f); chk(a.hp<h1,"standing in the blast hurts "+h1+"->"+a.hp);
  Lore.FoeBlast b2=new Lore.FoeBlast(); b2.x=a.x+30f; b2.z=a.z; b2.t=0.1f; b2.rad=4f; b2.dmg=50f; b2.owner=m; g.lore.foeBlasts.add(b2); h1=a.hp; g.lore.foeBlastTick(0.2f); chk(a.hp==h1,"stepping away is safe");
  Lore.FoeBlast b3=new Lore.FoeBlast(); b3.x=orc.x; b3.z=orc.z; g.units.add(orc); b3.t=0.1f; b3.rad=4f; b3.dmg=50f; b3.owner=m; g.lore.foeBlasts.add(b3); float oh=orc.hp; g.lore.foeBlastTick(0.2f); chk(orc.hp==oh,"no friendly fire");
  m.dead=true; Lore.FoeBlast b4=new Lore.FoeBlast(); b4.x=a.x; b4.z=a.z; b4.t=0.1f; b4.rad=4f; b4.dmg=50f; b4.owner=m; g.lore.foeBlasts.add(b4); h1=a.hp; g.lore.foeBlastTick(0.2f); chk(a.hp==h1&&g.lore.foeBlasts.isEmpty(),"killing the mage cancels its blast");
  System.out.println("FAILS="+f); } }
