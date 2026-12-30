package com.ragsempire;
public class ExpedTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(241); g.live.dDay=g.live.day(); g.live.dMask=7; g.live.testNow=1000000000L; Expeditions e=g.exped; g.gold=100000; g.active.level=10;
  chk(e.eligible().isEmpty()||!e.eligible().contains(g.active),"active hero never eligible");
  Game.Unit a=g.makeHero("Aldo",1,6); g.roster.add(a); Game.Unit b=g.makeHero("Bera",2,4); g.roster.add(b); Game.Unit c=g.makeHero("Cyr",3,3); g.roster.add(c);
  chk(e.eligible().size()==3,"three eligible: "+e.eligible().size()); chk(e.block(0,g.active)!=null,"active hero cannot lead"); chk(e.block(0,null)!=null,"needs a leader");
  for(int d=0;d<5;d++){ float p=e.chance(d,a); chk(p>=0.25f&&p<=0.95f,"chance range "+d); } chk(e.chance(0,a)>e.chance(4,a),"harder is riskier"); chk(e.chance(4,a)>e.chance(4,c),"higher level leader helps");
  int g0=g.gold; chk(e.send(0,a)&&g.gold==g0-Expeditions.COST[0]&&e.list.size()==1,"send pays cost"); chk(!e.send(1,a),"leader busy"); chk(e.eligible().size()==2,"leader removed from eligible"); chk(e.send(1,b)&&e.send(2,c)&&e.list.size()==3,"three out"); chk(e.block(0,a)!=null,"max parties");
  chk(!e.collect(0)&&e.readyCount()==0,"not ready yet"); g.live.testNow+=6*60000L; chk(e.readyCount()==1&&!e.collect(1),"only the 5-minute party is back");
  // food run payout
  g.exped.list.get(0).win=true; float f0=g.mat[0]; chk(e.collect(0)&&e.list.size()==2&&e.done==1,"collect success"); chk(g.mat[0]>f0,"food gained");
  // failure refunds 30%
  g.live.testNow+=200*60000L; chk(e.readyCount()==2,"others back"); e.list.get(0).win=false; int g1=g.gold; chk(e.collect(0)&&e.failed==1&&g.gold==g1+Expeditions.COST[1]*3/10,"failure refunds 30%");
  // every destination wins cleanly many times
  for(int d=0;d<5;d++) for(int k=0;k<40;k++){ g.gold=100000; Game.Unit lead=a; e.list.clear(); e.send(d,lead); e.list.get(0).win=true; g.live.testNow+=200*60000L; int gb=g.gold,ib=g.inv.size(); chk(e.collect(0),"collect "+d); if(d>=2) chk(g.gold>gb,"gold payout dest "+d); }

  // outcome odds
  int wins=0; for(int i=0;i<400;i++){ g.gold=100000; e.list.clear(); e.send(3,a); if(e.list.get(0).win) wins++; } float p=e.chance(3,a); chk(Math.abs(wins/400f-p)<0.1f,"win rate ~"+p+" got "+wins/400f);
  // persistence
  e.list.clear(); g.gold=100000; e.send(4,b); e.done=7; Game l=Game.load(g.save()); chk(l!=null&&l.exped.list.size()==1&&l.exped.list.get(0).dest==4&&l.exped.list.get(0).leader.equals("Bera")&&l.exped.done==7&&l.exped.list.get(0).start==e.list.get(0).start,"saved");
  System.out.println("FAILS="+f); } }
