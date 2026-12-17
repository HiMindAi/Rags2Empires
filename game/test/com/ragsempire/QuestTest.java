package com.ragsempire;
import java.util.*;
public class QuestTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit hero(Game g,String n,int cls){ Game.Unit h=g.makeHero(n,cls,3); h.x=g.active.x+1; h.z=g.active.z+1; h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp; g.roster.add(h); g.addToTeam(g.active.team,h); g.addUnit(h); g.newQuest(h); return h; }
 public static void main(String[] x){ Game g=Game.newGame(77); g.gold=1000;
  Game.Unit h=hero(g,"Bran",3);
  int[] seen=new int[12];
  for(int t=5;t<=10;t++){ for(int st=0;st<3;st++){ h.qStage=st; h.qType=t; h.qNeed=3; h.qProg=0; h.qMask=g.questStat(t); h.qTarget="";
    String ql=g.questLine(h); chk(ql.length()>10&&!ql.contains("boss"),"line type "+t+": "+ql); } }
  // each stat type advances
  h.qStage=0; h.qType=5; h.qNeed=2; h.qProg=0; h.qMask=g.hunted; g.hunted+=1; g.questPoll(); chk(h.qProg==1,"hunt progress "+h.qProg); g.hunted+=1; g.questPoll(); chk(h.qStage==1,"hunt completes stage "+h.qStage);
  h.qStage=0; h.qType=7; h.qNeed=3; h.qProg=0; h.qMask=g.fished; g.fished+=3; int g0=g.gold; g.questPoll(); chk(h.qStage==1&&g.gold>g0,"fish completes + pays");
  h.qStage=1; h.qType=8; h.qNeed=2; h.qProg=0; h.qMask=g.boughtFromMerchants; g.boughtFromMerchants+=2; int p0=g.potions; g.questPoll(); chk(h.qStage==2&&g.potions>=p0+3,"merchant completes");
  h.qStage=1; h.qType=9; h.qNeed=1; h.qProg=0; h.qMask=g.arenaWins; g.arenaWins++; g.questPoll(); chk(h.qStage==2,"arena completes");
  h.qStage=2; h.qType=6; h.qNeed=1; h.qProg=0; h.qMask=0; if(g.owned.isEmpty()) g.gold=0; else g.questPoll(); 
  chk(g.owned.isEmpty()?h.qStage==2:h.qStage==3,"hold settlement stage "+h.qStage);
  // player (roster 0) never gets quests
  chk(g.questLine(g.roster.get(0)).isEmpty(),"player has no quest");
  // random distribution over names/stages is valid
  for(int i=0;i<300;i++){ Game.Unit u=hero(g,"Hero"+i,i%20); chk(u.qType>=0&&u.qType<=10&&u.qNeed>0&&u.qStage==0,"new quest valid "+u.qType); seen[u.qType]++; String l=g.questLine(u); chk(l.length()>0,"line"); h=u; for(int s=1;s<3;s++){ u.qStage=s; g.newQuest(u); chk(u.qType<=10&&u.qNeed>0,"stage quest"); g.questLine(u);} }
  chk(seen[5]>0&&seen[7]>0,"new types appear "+Arrays.toString(seen));
  Game l=Game.load(g.save()); boolean ok=true; for(int i=0;i<l.roster.size()&&i<g.roster.size();i++){ ok&=l.roster.get(i).qType==g.roster.get(i).qType&&l.roster.get(i).qMask==g.roster.get(i).qMask&&l.roster.get(i).qStage==g.roster.get(i).qStage; } chk(ok,"quest state saved");
  for(int i=0;i<200;i++) g.update(0.05f);
  System.out.println("FAILS="+f+" seen="+Arrays.toString(seen)); } }
