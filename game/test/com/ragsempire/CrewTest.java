package com.ragsempire;
import java.util.*;
public class CrewTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit hero(Game g,int cls,int lv){ World.Poi p=g.world.poiOfRegion(0,0); g.claimByGold(p); chk(g.recruit(g.recruitOffers(p)[0]),"recruit"); Game.Unit h=g.roster.get(g.roster.size()-1); h.cls=cls; h.level=lv; return h; }
 public static void main(String[] x){
  Game g=Game.newGame(8); g.gold=1000000; g.active.x=500; g.active.z=500; Sea sea=g.sea; sea.hasFlagship=true;
  Game.Unit gun=hero(g,3,10),doc=hero(g,8,6),nav=hero(g,4,4),mar=hero(g,13,8);
  Sea.Ship fl=sea.newShip(Sea.FLAG,0,500,520,0); fl.flag=true; fl.maxhp=sea.maxHpOf(fl); fl.hp=fl.maxhp; sea.flagship=fl;
  Sea.Ship brig=sea.newShip(Sea.BRIG,0,540,520,0); sea.fleet.add(brig); Sea.Ship slp=sea.newShip(Sea.SLOOP,0,560,520,0); sea.fleet.add(slp);
  float dBase=sea.dmgOf(fl); float hpBase=fl.maxhp;
  chk(sea.crewBlock(g.active,fl)!=null,"cannot post the active hero"); chk(sea.slotsOf(fl)==4&&sea.slotsOf(slp)==1&&sea.slotsOf(brig)==2,"slots");
  chk(sea.assign(gun,fl),"gunner posted"); chk(gun.team!=null&&gun.team.crew&&!gun.inWorld,"gunner is off the field"); sea.refreshCrew(fl); chk(sea.dmgOf(fl)>dBase*1.05f,"gunner adds firepower "+dBase+"->"+sea.dmgOf(fl)); chk(fl.cCd<1f,"gunner speeds reload");
  chk(sea.assign(mar,fl),"marine posted"); sea.refreshCrew(fl); chk(fl.maxhp>hpBase*1.03f,"marine toughens the hull "+hpBase+"->"+fl.maxhp);
  chk(sea.assign(doc,brig),"surgeon posted to brig"); sea.refreshCrew(brig); chk(brig.cRegen>0f,"surgeon repairs hull"); brig.hp=brig.maxhp*0.5f; float h0=brig.hp; for(int i=0;i<60;i++) sea.tick(0.1f); chk(brig.hp>h0,"hull repairs over time");
  chk(sea.assign(nav,slp),"navigator posted to sloop"); sea.refreshCrew(slp); chk(slp.cSpd>1f&&slp.cTurn>1f,"navigator adds speed and turn"); Game.Unit extra=hero(g,2,3); chk(sea.crewBlock(extra,slp)!=null,"sloop berth is full"); chk(sea.crewBlock(gun,fl)!=null,"already aboard");
  chk(sea.captainOf(fl)==gun,"best level is captain"); chk(!g.commandTeams().contains(gun.team),"crew teams hidden from the command list");
  Game.Unit before=g.active; g.setActive(gun); chk(g.active==before,"cannot take control of a posted hero"); for(int i=0;i<3;i++){ g.switchHero(1); chk(g.active.team==null||!g.active.team.crew,"cycling skips posted heroes"); }
  for(int i=0;i<400;i++){ g.update(0.05f); } chk(gun.team!=null&&gun.team.crew&&doc.team.crew&&nav.team.crew&&mar.team.crew,"crews survive the world ticking"); chk(!gun.inWorld&&!doc.inWorld,"posted heroes stay off the field"); chk(Math.abs(gun.team.x-fl.x)<1f,"crew rides with the ship");
  // save / load
  Game l=Game.load(g.save()); chk(l!=null,"load"); if(l!=null){ for(int i=0;i<40;i++) l.update(0.05f); int posted=0; for(Game.Unit h:l.roster) if(h.team!=null&&h.team.crew) posted++; chk(posted==4,"all four still posted after load: "+posted); Sea.Ship lf=l.sea.flagship; chk(lf!=null&&l.sea.officers(lf).size()==2,"flagship crew restored"); int fo=0; for(Sea.Ship s:l.sea.fleet) fo+=l.sea.officers(s).size(); chk(fo==2,"fleet crews restored "+fo); l.sea.refreshCrew(lf); chk(Math.abs(lf.maxhp-fl.maxhp)<1f,"hull bonus not doubled by reload "+lf.maxhp+" vs "+fl.maxhp); }
  // boarding: officers fight, then return to their posts
  { sea.sailing=true; fl.x=500; fl.z=520; Sea.Ship foe=sea.newShip(Sea.BRIG,1,506,520,0); foe.hp=foe.maxhp*0.3f; foe.lvl=2; chk(sea.canBoard(foe),"can board"); chk(sea.startBoarding(),"boarding starts"); chk(sea.boarding!=null&&sea.boarding.officers.size()>=2,"officers join the boarding "+(sea.boarding==null?-1:sea.boarding.officers.size()));
    for(Game.Unit o:sea.boarding.officers) chk(o.inWorld&&o.team==g.active.team,"officer on deck"); for(int i=0;i<20;i++) g.update(0.05f); chk(gun.team!=null,"crew team kept while boarding"); sea.cutLoose(); chk(sea.boarding==null,"boarding over"); chk(gun.team!=null&&gun.team.crew&&!gun.inWorld&&mar.team.crew,"officers back at their posts"); sea.ships.remove(foe); sea.sailing=false; }
  // recall
  chk(sea.unassign(gun)&&gun.team==g.active.team&&gun.inWorld,"recalled hero rejoins the company"); sea.refreshCrew(fl); chk(fl.cDmg<1.001f||sea.officers(fl).size()==1,"bonus drops after recall");
  // a fleet ship lost: officers rescued, hurt
  doc.hp=doc.maxhp; brig.hp=0; for(int i=0;i<80;i++){ sea.tick(0.1f); g.update(0.05f); } chk(doc.team!=null&&!doc.team.crew,"officers pulled from a lost ship"); chk(doc.hp<=doc.maxhp*0.31f,"rescued officers are hurt");
  { Game.Unit w=nav; float[] z=g.lore.shipBonus(w); chk(z[0]==0f&&z[3]==0f,"no gear, no bonus"); Sea.Ship tgt=slp; sea.assign(w,tgt); sea.refreshCrew(tgt); float d0=tgt.cDmg,s0=tgt.cSpd,hp0=tgt.maxhp; for(Lore.Relic r:new Lore.Relic[]{g.lore.give(1,7,10),g.lore.give(1,1,10),g.lore.give(0,0,10),g.lore.give(0,8,10)}) g.lore.equip(w,r,-1); sea.refreshCrew(tgt); chk(tgt.cDmg>d0+0.05f,"tech arms the ship guns "+d0+"->"+tgt.cDmg); chk(tgt.cSpd>s0&&tgt.maxhp>hp0,"runes drive and ward the hull"); chk(sea.crewSummary(tgt).contains("guns"),"summary shows it"); }
  // flagship lost: crew stays for the raised ship
  mar.hp=mar.maxhp; fl.hp=0; for(int i=0;i<80;i++){ sea.tick(0.1f); g.update(0.05f); } chk(mar.team!=null&&mar.team.crew,"flagship crew kept through a sinking"); chk(mar.hp<=mar.maxhp*0.41f,"flagship officers hurt");
  System.out.println("FAILS="+f); } }
