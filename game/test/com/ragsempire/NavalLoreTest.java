package com.ragsempire;
import java.util.*;
public class NavalLoreTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game g; static Sea s;
 static void tick(int n){ for(int i=0;i<n;i++){ g.active.hp=g.active.maxhp; g.update(0.05f);} }
 static int id(String n){ for(int i=0;i<Lore.REC.length;i++) if(Lore.REC[i].name.equals(n)) return i; return -1; }
 static void give(Game.Unit a,Lore.R r){ for(int k=0;k<r.ing.length;k++){ int t=r.ing[k]; boolean has=false; Lore.Relic[] sl=r.kind==Lore.RUNE?a.runes:a.techs; for(Lore.Relic x:sl) if(x!=null&&x.type==t) has=true; if(!has) g.lore.equip(a,g.lore.give(r.kind,t,6),-1); } }
 public static void main(String[] x){ g=Game.newGame(31); s=g.sea; g.update(0.05f); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; Game.Unit h=g.active;
  float[] c=SeaTest.coast(g.world,s); if(c==null){ System.out.println("no coast"); System.out.println("FAILS=1"); return; }
  World.Poi p=g.world.nearestPoi(26,26,400); g.owned.put(p.id,new Game.Own()); s.yards.put(p.id,1); s.onCityOwned(p); s.questItem(0,9,"t"); s.questItem(1,9,"t"); s.questItem(2,9,"t"); g.gold=50000; g.mat[1]=2000; g.mat[3]=2000; s.layKeel(p);
  h.x=h.team.x=c[0]; h.z=h.team.z=c[1]; g.update(0.05f); h.x=h.team.x=c[0]; h.z=h.team.z=c[1]; s.summon(); Sea.Ship fl=s.flagship; fl.x=c[2]; fl.z=c[3]; h.x=fl.x+3; h.z=fl.z; s.takeHelm(); tick(2); chk(s.sailing,"sailing");
  String[] names={"Firebolt","Fireball","Chain Lightning","Frost Nova"}; 
  for(int i=0;i<Lore.REC.length;i++){ Lore.R r=Lore.REC[i]; if(!r.needsTarget()&&r.fx!=Lore.FX_SLAM) continue; if(r.fx==Lore.FX_SUMMON||r.fx==Lore.FX_TURRET||r.fx==Lore.FX_HEAL||r.fx==Lore.FX_REVIVE||r.fx==Lore.FX_BUFF||r.fx==Lore.FX_WARD) continue;
   for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
   for(Sea.Ship o:new ArrayList<>(s.ships)) if(o!=fl&&o.team!=0) s.ships.remove(o);
   fl.hp=fl.maxhp; fl.sp=0; Sea.Ship e=s.newShip(Sea.SLOOP,1,fl.x+Math.min(14f,r.rng*0.5f),fl.z,0f); e.maxhp=e.hp=5000f; e.sp=0;
   // clean slots
   for(int k=0;k<10;k++){ if(h.runes[k]!=null) g.lore.unequip(h,0,k); if(h.techs[k]!=null) g.lore.unequip(h,1,k); }
   give(h,r); h.mana=999f; h.heat=0; h.stun=0; h.loreGcd=0; for(int k=0;k<h.lcd.length;k++) h.lcd[k]=0; h.hp=h.maxhp;
   String why=g.lore.castBlock(h,i); if(why!=null){ if(why.startsWith("No target")) chk(false,r.name+" blocked: "+why); continue; }
   float hp0=e.hp; boolean ok=g.lore.cast(h,i); for(int t=0;t<40;t++){ h.mana=999f; h.stun=0; g.active.hp=g.active.maxhp; g.update(0.05f); e.sp=0; fl.sp=0; if(e.hp<hp0) break; }
   if(r.fx==Lore.FX_SLAM||r.fx==Lore.FX_PULL||r.fx==Lore.FX_ZONE||r.fx==Lore.FX_MINE||r.fx==Lore.FX_FOCUS||r.fx==Lore.FX_STUN||r.fx==Lore.FX_FEAR||r.fx==Lore.FX_BLINK||r.fx==Lore.FX_IMBUE||r.fx==Lore.FX_SMOKE) continue;
   chk(ok&&e.hp<hp0,r.name+" (fx "+r.fx+") ok="+ok+" castT="+h.castT+" cid="+h.castId+" id="+i+" pow="+g.lore.power(h,r)+" why="+why+" mana="+h.mana+" dist="+Math.hypot(e.x-h.x,e.z-h.z)+" rng="+r.rng+" "+hp0+"->"+e.hp); e.hp=0; }
  // not at sea: no ship targeting
  s.sailing=false; Sea.Ship far=s.newShip(Sea.SLOOP,1,fl.x+10,fl.z,0f); chk(g.lore.shipTargetFor(h,Lore.REC[0])==null,"no ship targeting ashore"); s.sailing=true;
  // friendly fleet ships never targeted
  far.team=0; chk(g.lore.shipTargetFor(h,Lore.REC[0])!=far,"allies not targeted"); far.hp=0;
  tick(60);
  System.out.println("FAILS="+f); } }
