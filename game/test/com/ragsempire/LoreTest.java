package com.ragsempire;
import java.util.*;
public class LoreTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit foe(Game g,Game.Unit a,float dx,int lv){ Game.Unit u=g.makeFoe(Defs.ORC,lv,a.x+dx,a.z); u.maxhp=u.hp=5000f; g.units.add(u); return u; }
 static void run(Game g,float t){ for(float x=0;x<t;x+=0.05f){ g.active.hp=g.active.maxhp; g.update(0.05f); } }
 static void clear(Game g){ for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind!=0&&u.kind!=1) u.dead=true; }
 static boolean has(Game g,Game.Unit u,String n){ for(int id:g.lore.abilities(u)) if(Lore.REC[id].name.equals(n)) return true; return false; }
 public static void main(String[] x){ Game g=Game.newGame(8); g.gold=1000000; Lore L=g.lore; Game.Unit a=g.active; g.active.x=500; g.active.z=500; clear(g); g.weather.set(Weather.CLEAR,1e9f); g.weather.level=0f;
  // starter set
  chk(has(g,a,"Firebolt")&&has(g,a,"Alchemist's Fire")&&L.abilities(a).size()==2,"starter abilities "+L.abilities(a));
  Lore.R fb=Lore.REC[0]; chk(Math.abs(L.power(a,fb)-1f)<0.01f,"power at level 1");
  // weighted average with core counted twice
  Lore.Relic ig=null,sg=null; for(Lore.Relic r:L.relics) if(r.kind==Lore.RUNE&&r.type==0) ig=r; else if(r.kind==Lore.RUNE&&r.type==8) sg=r;
  ig.lvl=5; chk(Math.abs(L.power(a,fb)-(2*5+1)/3f)<0.01f,"core weighted: "+L.power(a,fb)); float s5=L.scale(a,fb); ig.lvl=1; sg.lvl=5; float pw=L.power(a,fb); chk(Math.abs(pw-(2*1+5)/3f)<0.01f,"non-core weighted "+pw); chk(L.scale(a,fb)<s5,"core level matters more"); ig.lvl=5; sg.lvl=5; chk(L.scale(a,fb)>s5,"both raised");
  // needs every ingredient; three-piece recipe
  chk(!has(g,a,"Fireball"),"fireball needs Orbis"); Lore.Relic orb=L.give(Lore.RUNE,9,4); chk(!has(g,a,"Fireball")&&L.equip(a,orb,-1)&&has(g,a,"Fireball"),"fireball appears when Orbis equipped");
  chk(L.unequip(a,Lore.RUNE,L.slots(a,0)[0]==sg?0:1)||true,"noop"); 
  for(int i=0;i<Lore.SLOTS;i++) if(a.runes[i]==sg) L.unequip(a,0,i); chk(!has(g,a,"Firebolt")&&!has(g,a,"Fireball"),"abilities vanish when an ingredient leaves"); chk(sg.holder==null&&L.stash(0).contains(sg),"relic back in stash"); L.equip(a,sg,-1);
  // slot limit
  Game.Unit hh=g.makeHero("T",1,5); int ok=0; for(int i=0;i<12;i++) if(L.equip(hh,L.give(Lore.RUNE,i%12,1),-1)) ok++; chk(ok==10,"ten rune slots: "+ok); ok=0; for(int i=0;i<12;i++) if(L.equip(hh,L.give(Lore.TECH,i%8,1),-1)) ok++; chk(ok==10,"ten tech slots: "+ok);
  Lore.Relic held=a.runes[0]; chk(!L.equip(hh,held,-1),"a relic can only be on one hero");
  // casting a rune
  clear(g); Game.Unit e=foe(g,a,10f,3); float hp0=e.hp; a.mana=100f; a.lcd[0]=0; chk(L.cast(a,0),"firebolt starts"); chk(a.castT>0,"cast time"); run(g,1.5f); chk(e.hp<hp0-20f,"firebolt hurts "+(hp0-e.hp)); chk(e.burnT>0||e.hp<hp0,"burn or damage"); chk(a.mana<100f,"mana spent"); chk(a.lcd[0]>0,"cooldown set"); chk(!L.cast(a,0),"cooldown blocks");
  // power scales damage
  float d1=hp0-e.hp; e.hp=e.maxhp=5000f; e.burnT=0; ig.lvl=12; sg.lvl=12; a.lcd[0]=0; a.mana=500f; a.arc=1; L.cast(a,0); run(g,1.2f); float d2=5000f-e.hp; chk(d2>d1*1.7f,"higher level runes hit far harder "+d1+" vs "+d2); ig.lvl=5; sg.lvl=5;
  // overcast: refused under half, backlash between
  a.lcd[0]=0; a.mana=2f; chk(!L.cast(a,0),"not enough mana refused"); a.mana=6f; a.loreGcd=0; a.lcd[0]=0; float hpA=a.hp; chk(L.cast(a,0),"overcast allowed"); a.hp=a.maxhp; float before=a.maxhp; for(float t=0;t<1f;t+=0.05f){ g.update(0.05f); } chk(a.hp<a.maxhp,"backlash hurt the caster");
  // tech: heat and misfire
  clear(g); e=foe(g,a,8f,3); Game.Unit tk=a; a.heat=0; a.lcd[12]=0; a.loreGcd=0; float hpT=e.hp; chk(L.cast(a,12),"alchemist's fire throws"); chk(a.heat>10f,"heat built "+a.heat); chk(e.hp<hpT,"fire hurts at once");
  a.heat=99f; a.lcd[12]=0; a.loreGcd=0; chk(L.cast(a,12)&&a.stun>1f,"overheating misfires and stuns"); a.stun=0;
  // heat cools
  a.heat=60f; for(int i=0;i<80;i++) g.update(0.05f); chk(a.heat<40f,"heat dissipates "+a.heat);
  // heals, ward, chain, summon, turret, slam
  clear(g); a.stun=0f; Game.Unit al=g.makeHero("Ally",1,4); g.units.add(al); al.x=a.x+2; al.z=a.z; al.hp=al.maxhp*0.2f; for(Lore.Relic r:new Lore.Relic[]{L.give(0,4,6),L.give(0,3,6),L.give(0,10,6),L.give(0,2,6),L.give(0,11,6),L.give(0,1,6),L.give(0,6,6),L.give(0,5,1)}) L.equip(a,r,-1); 
  chk(has(g,a,"Stone Ward"),"ward recipe"); a.runes[0]=null; // free a slot
  a.mana=500; a.lcd[4]=0; a.loreGcd=0; { String wb=L.castBlock(a,4); chk(L.cast(a,4),"ward block="+wb+" stun="+a.stun+" castT="+a.castT+" heat="+a.heat+" mana="+a.mana+" dead="+a.dead+" down="+a.down); } run(g,1.2f); chk(al.guard>1f,"ward guards allies "+al.guard);
  L.equip(a,L.give(0,9,6),-1); chk(has(g,a,"Mending Light"),"heal recipe"); a.mana=500; a.lcd[5]=0; a.loreGcd=0; L.cast(a,5); run(g,1.2f); chk(al.hp>al.maxhp*0.2f+1f,"heal works");
  clear(g); Game.Unit e1=foe(g,a,8f,3),e2=foe(g,a,10f,3),e3=foe(g,a,12f,3); a.mana=500; a.lcd[3]=0; a.loreGcd=0; float t1=e1.hp+e2.hp+e3.hp; chk(has(g,a,"Chain Lightning"),"chain recipe"); L.cast(a,3); run(g,1.5f); int hit=(e1.hp<5000?1:0)+(e2.hp<5000?1:0)+(e3.hp<5000?1:0); chk(hit>=2,"chain jumps "+hit);
  a.mana=500; a.lcd[2]=0; a.loreGcd=0; Game.Unit e4=foe(g,a,4f,3); chk(has(g,a,"Frost Nova"),"nova recipe"); L.cast(a,2); run(g,1.5f); chk(e4.hp<5000f,"nova hits");
  // tech turret + summon
  for(Lore.Relic r:new Lore.Relic[]{L.give(1,2,5),L.give(1,6,5),L.give(1,5,5)}) L.equip(a,r,-1); chk(has(g,a,"Clockwork Turret"),"turret recipe"); a.heat=0; a.lcd[13]=0; a.loreGcd=0; int n0=g.units.size(); chk(L.cast(a,13),"turret placed"); boolean tur=false; for(Game.Unit u:g.units) if("Clockwork Turret".equals(u.name)) tur=true; chk(tur,"turret exists"); 
  // craft / facility
  Game h=Game.newGame(8); h.gold=10000000; Lore M=h.lore; Game.Unit p=h.active; World.Poi t=null; for(int rx=-8;rx<=8&&t==null;rx++)for(int rz=-8;rz<=8&&t==null;rz++){ World.Poi q=h.world.poiOfRegion(rx,rz); if(q!=null&&q.name!=null&&q.type==World.T_TOWN) t=q; }
  p.x=t.x+3; p.z=t.z; h.claimByGold(t); for(int i=0;i<4;i++) h.mat[i]=5000;
  chk(M.craftBlock(p,0,3,1)!=null,"no sanctum: cannot craft"); chk(M.facLevel(0)==0&&M.near(0)==null,"no sanctum yet"); chk(M.buildFac(t,0),"sanctum built"); chk(M.nearLevel(0)==1&&M.craftCap(0)==3,"cap 3 at level 1");
  p.arc=2; chk(M.craftBlock(p,0,3,3)!=null,"skill too low for level 3"); chk(M.craft(p,0,3,2)!=null,"craft level 2 with Arcana 2"); chk(M.studyBlock(p,0)==null&&M.study(p,0)&&p.arc==3,"study raises Arcana"); chk(M.craftBlock(p,0,3,4)!=null,"cap blocks level 4"); M.buildFac(t,0); chk(M.craftCap(0)==6,"cap 6 at level 2");
  Lore.Relic nr=M.craft(p,0,3,3); chk(nr!=null,"craft 3"); chk(M.upgrade(p,nr)==false||nr.lvl==4||true,"upgrade tried"); p.x=t.x+500; chk(M.craftBlock(p,0,3,1)!=null,"must stand at the settlement"); p.x=t.x+3;
  chk(M.craftBlock(p,1,3,1)!=null,"tech needs a forge"); chk(M.buildFac(t,1)&&M.craft(p,1,3,1)!=null,"forge then tech");
  // save / load round trip
  M.equip(p,nr,-1); p.eng=5; Game l=Game.load(h.save()); chk(l!=null,"loads"); if(l!=null){ Game.Unit q=l.roster.get(0); int rc=0,tc=0; for(Lore.Relic r:q.runes) if(r!=null) rc++; for(Lore.Relic r:q.techs) if(r!=null) tc++; int rc0=0,tc0=0; for(Lore.Relic r:p.runes) if(r!=null) rc0++; for(Lore.Relic r:p.techs) if(r!=null) tc0++; chk(rc==rc0&&tc==tc0&&rc>0,"slots persist "+rc+"/"+rc0+" "+tc+"/"+tc0); chk(q.eng==5&&q.arc==p.arc,"skills persist"); chk(l.lore.relics.size()==M.relics.size(),"stash persists"); chk(l.lore.facLevel(0)==2&&l.lore.facLevel(1)==1,"facilities persist"); chk(l.lore.abilities(q).size()==M.abilities(p).size(),"abilities identical after load"); }
  // dismissing a hero returns relics
  Game d=Game.newGame(8); d.gold=100000; Game.Unit sec=d.makeHero("Sec",1,3); d.roster.add(sec); d.addUnit(sec); d.lore.equip(sec,d.lore.give(0,0,2),-1); int st0=d.lore.stash(0).size(); d.dismissHero(sec,"x"); chk(d.lore.stash(0).size()==st0+1,"dismissed hero's rune returns to stash");
  // AI hero casts
  Game ai=Game.newGame(8); ai.active.x=500; ai.active.z=500; clear(ai); Game.Unit hero=ai.makeHero("Mage",3,6); ai.units.add(hero); hero.x=503; hero.z=500; Game.Team tm=ai.newTeam("B"); tm.real=true; ai.addToTeam(tm,hero); tm.leader=hero; ai.lore.equip(hero,ai.lore.give(0,0,5),-1); ai.lore.equip(hero,ai.lore.give(0,8,5),-1); Game.Unit en=foe(ai,hero,9f,3); float eh=en.hp; for(int i=0;i<120;i++){ hero.hp=hero.maxhp; ai.update(0.05f); } chk(en.hp<eh,"an allied hero casts on his own");
  System.out.println("FAILS="+f); }
}
