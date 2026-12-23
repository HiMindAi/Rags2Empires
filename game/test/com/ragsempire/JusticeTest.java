package com.ragsempire;
import java.util.*;
public class JusticeTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.level=10; g.gold=5000; Justice j=g.justice; World.Poi tp=null; for(int rx=-4;rx<=4&&tp==null;rx++) for(int rz=-4;rz<=4&&tp==null;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.type==World.T_TOWN&&!g.folk.town.residentsAt(q).isEmpty()) tp=q; }
  g.active.x=tp.x+5; g.active.z=tp.z; int r=g.world.realmAt(tp.x,tp.z); j.tick(0.1f); chk(j.tag().isEmpty()&&j.priceAdd()==0f,"clean start");
  Folk.Npc n=g.folk.town.residentsAt(tp).get(0); float pc=j.pickChance(g.active); chk(pc>=0.12f&&pc<=0.92f,"chance in range "+pc); int succ=0,fail=0; g.align=0f; for(int i=0;i<200;i++){ Game g2=Game.newGame(8); World.Poi p2=g2.world.poiOfRegion(g.world.poiOfRegion(0,0)==null?0:0,0); } 
  // statistics over many tries using fresh cooldowns
  float gold0=g.gold; for(int i=0;i<300;i++){ j.cool.clear(); float h0=j.heat[r]; boolean ok=j.pickpocket(n,tp); if(ok) succ++; else fail++; j.heat[r]=Math.min(j.heat[r],40f); g.align=0f; } float rate=succ/300f; chk(Math.abs(rate-pc)<0.12f,"success rate near chance "+rate+" vs "+pc); chk(g.gold>gold0,"stolen gold gained");
  j.cool.clear(); j.heat[r]=0f; chk(j.pickBlock(n)==null,"can pick when clean"); boolean ok=j.pickpocket(n,tp); chk(j.pickBlock(n)!=null,"cooldown after an attempt"); chk(j.heat[r]>=3f,"any attempt leaves heat "+j.heat[r]);
  // levels and effects
  j.heat[r]=0f; j.crime(r,35f,"test"); j.tick(0.1f); chk(Justice.level(j.heat[r]).equals("Suspect")&&j.priceAdd()>0.09f&&j.tag().contains("SUSPECT"),"suspect raises prices");
  float price1=g.renownDisc(); j.heat[r]=0f; j.tick(0.1f); chk(g.renownDisc()<price1*0.95f,"prices return to normal "+price1+" -> "+g.renownDisc());
  // hunters
  j.heat[r]=70f; j.tick(0.1f); for(int i=0;i<4;i++) j.tick(30f); int hunters=0; for(Game.Unit u:g.units) if(!u.dead&&"Bounty Hunter".equals(u.name)) hunters++; chk(hunters>=2&&hunters<=5,"bounty hunters arrive "+hunters); for(int i=0;i<40;i++) j.tick(75f); int h2=0; for(Game.Unit u:g.units) if(!u.dead&&"Bounty Hunter".equals(u.name)) h2++; chk(h2<=7,"hunters are capped "+h2);
  // decay
  Game g3=Game.newGame(8); g3.active.level=10; Justice j3=g3.justice; j3.heat[3]=20f; for(int i=0;i<20;i++) j3.tick(30f); float afterNormal=j3.heat[3]; Game g4=Game.newGame(8); g4.active.level=10; g4.gold=100000; g4.creed.enact(7); g4.justice.heat[3]=20f; for(int i=0;i<20;i++) g4.justice.tick(30f); chk(afterNormal>g4.justice.heat[3]+3f&&afterNormal<20f,"amnesty speeds forgiveness "+afterNormal+" vs "+g4.justice.heat[3]);
  // fines and bribes
  Game g5=Game.newGame(8); g5.active.level=10; g5.gold=100000; Justice j5=g5.justice; j5.heat[2]=50f; int fc=j5.fineCost(2),bc=j5.bribeCost(2); chk(fc>bc&&bc>0,"bribe is cheaper than a fine"); int gb=g5.gold; chk(j5.bribe(2)&&g5.gold==gb-bc&&j5.heat[2]<25f,"bribe reduces heat"); gb=g5.gold; int fc2=j5.fineCost(2); chk(j5.payFine(2)&&j5.heat[2]==0f&&g5.gold==gb-fc2,"fine clears heat"); g5.gold=0; j5.heat[1]=40f; chk(!j5.payFine(1)&&!j5.bribe(1),"no gold, no pardon");
  // crime costs conscience, companions react
  Game g6=Game.newGame(8); g6.active.level=10; Game.Unit sis=g6.makeHero("Sister Ada",8,4); g6.roster.add(sis); g6.align=0f; g6.justice.crime(0,30f,"theft"); chk(g6.align<-2f&&sis.appr<-2f,"crimes shame you and your idealists "+g6.align+" "+sis.appr);
  // conquest sack
  // save/load
  Game g7=Game.newGame(8); g7.justice.heat[4]=55f; g7.justice.heat[1]=12f; Game ld=Game.load(g7.save()); chk(ld!=null&&Math.abs(ld.justice.heat[4]-55f)<0.01f&&Math.abs(ld.justice.heat[1]-12f)<0.01f,"heat persists");
  System.out.println("FAILS="+f); } }
