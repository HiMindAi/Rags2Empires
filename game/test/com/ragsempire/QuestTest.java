package com.ragsempire;
import java.util.*;
public class QuestTest { public static void main(String[] a){
  int fails=0; Game g=Game.newGame(11); g.gold=100000; g.update(0.05f);
  Game.Offer[] offers=g.recruitOffers(g.world.poiOfRegion(0,0)); g.recruitSeed+=0;
  for(int i=0;i<3&&i<offers.length;i++) if(!g.recruit(offers[i])) System.out.println("recruit failed "+i);
  System.out.println("roster="+g.roster.size()); Game.Unit h=g.roster.get(1);
  System.out.println("protagonist quest line='"+g.questLine(g.roster.get(0))+"'"); if(g.questLine(g.roster.get(0)).length()>0) fails++;
  System.out.println(h.name+": "+g.questLine(h));
  // --- kill-hook test: force SLAY wolves
  h.qType=0; h.qTarget=""+Defs.WOLF; h.qNeed=5; h.qProg=0; h.inWorld=true; Game.Unit act=g.active; g.units.removeIf(o->o.kind==2);
  for(int i=0;i<5;i++){ Game.Unit w=g.makeFoe(Defs.WOLF,1,h.x+2,h.z+2); g.units.add(w); g.hurt(act,w,99999,0xffffff,false); }
  System.out.println("after 5 wolf kills: stage="+h.qStage+" -> "+g.questLine(h)); if(h.qStage!=1) fails++;
  // --- advance through remaining stages via each event type
  float hp0=h.maxhp; for(int step=0;step<3&&h.qStage<3;step++){ int st=h.qStage; int guard=0; while(h.qStage==st&&guard++<80){ switch(h.qType){ case 0: { Game.Unit w=g.makeFoe(Integer.parseInt(h.qTarget),1,h.x+2,h.z+2); g.units.add(w); g.hurt(act,w,99999,0xffffff,false); break; } case 1: g.questConquer(false); break; case 2: for(int b=0;b<14;b++){ g.active.team=g.active.team; g.questTerrain(b); } break; case 3: g.questConquer(true); break; default: { Game.Unit w=g.makeFoe(Defs.WOLF,1,h.x+2,h.z+2); w.boss=true; g.units.add(w); g.hurt(act,w,99999999,0xffffff,false); } } } if(h.qStage==st){ System.out.println("stuck at stage "+st+" type "+h.qType); fails++; break; } System.out.println("stage "+st+" done -> "+g.questLine(h)); }
  System.out.println("final stage="+h.qStage+" maxhp x"+(h.maxhp/hp0)+" weapon="+(h.gear[0]==null?"none":h.gear[0].name)); if(h.qStage!=3||h.gear[0]==null||!h.gear[0].name.endsWith("Oath")) fails++;
  // --- persistence
  Game g2=Game.load(g.save()); Game.Unit h2=g2.roster.get(1); System.out.println("loaded: "+h2.name+" stage="+h2.qStage+" "+g2.questLine(h2)); if(h2.qStage!=3||Math.abs(h2.maxhp-h.maxhp)>1) fails++;
  Game.Unit h3=g2.roster.get(2); System.out.println("loaded other: "+g2.questLine(h3)); if(g2.questLine(h3).length()==0) fails++;
  System.out.println("FAILS="+fails); } }
