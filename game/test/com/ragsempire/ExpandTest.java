package com.ragsempire;
public class ExpandTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  int n=Trials.N; chk(n==26&&Trials.DESC.length==n&&Trials.NEED.length==n&&Trials.TIER.length==n&&Trials.TITLE.length==n&&Trials.TP_ATOM.length==n&&Trials.TP_VAL.length==n,"trial tables aligned: "+n);
  Game g=Game.newGame(271); g.live.dDay=g.live.day(); g.live.dMask=7; g.active.level=12; Trials t=g.trials;
  g.arenaWins=5; g.bestRound=8; g.exped.done=15; g.fished=50; g.hunted=50; g.treasure.dug=10; g.delves=5; for(int i=0;i<5;i++) g.roster.add(g.makeHero("H"+i,1,3)); g.bestiary.tier[0]=3; g.bestiary.tier[1]=3; g.bestiary.tier[2]=3; g.bestiary.tier[3]=3; g.bestiary.tier[4]=3; g.bestiary.tier[5]=3; g.bestiary.tier[6]=3; g.live.testNow=60L*Season.LEN; g.season.sync(); g.season.xp=Season.total(20);
  t.tick(0.1f); for(int i=16;i<26;i++) chk(t.done[i],"trial "+i+" "+Trials.NAME[i]+" done, prog="+t.prog[i]);
  chk(Math.abs(t.might()-0.015f*t.count())<1e-5,"might below 16, count "+t.count()); for(int i=0;i<16;i++) t.done[i]=true; chk(Math.abs(t.might()-(0.015f*16+0.008f*10))<1e-5,"might above 16: "+t.might()); chk(t.perkText(25).length()>2,"perk text");
  Game l=Game.load(g.save()); chk(l!=null&&l.trials.done[25]&&l.trials.done[16],"saved");
  // delve curses
  World.Poi dp=null; Game d0=Game.newGame(272); for(int rx=-8;rx<=8&&dp==null;rx++) for(int rz=-8;rz<=8&&dp==null;rz++){ World.Poi q=d0.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.name!=null&&q.type==World.T_RUIN) dp=q; }
  chk(dp!=null,"ruin found"); if(dp!=null){ int[] size=new int[4]; int[] champs=new int[4]; long[] gold=new long[4];
    for(int c=0;c<4;c++){ Game d=Game.newGame(273); d.live.dDay=d.live.day(); d.live.dMask=7; d.active.level=10; d.active.x=dp.x+3; d.active.z=dp.z; for(Game.Unit u:new java.util.ArrayList<>(d.units)) if(u.kind==2) u.dead=true; chk(d.startDelve(dp),"start delve"); d.delveCurse=c; d.delveFloor=1; d.delveFoes.clear(); d.delveSpawn(); size[c]=d.delveFoes.size(); for(Game.Unit u:d.delveFoes) if(u.champ>0) champs[c]++; d.delveFoes.clear(); long g1=d.gold; d.delveFloor=2; d.delveReward(); gold[c]=d.gold-g1; }
    chk(size[0]==4&&size[1]==6&&size[2]==4&&size[3]==4,"infested adds two foes: "+size[0]+","+size[1]+","+size[2]+","+size[3]); chk(champs[3]==1&&champs[0]==0,"haunted champion "+champs[3]); chk(gold[2]>=gold[0]*14/10&&gold[2]<=gold[0]*17/10,"laden pays ~1.5x: "+gold[2]+" vs "+gold[0]); }
  for(int c=0;c<4;c++) chk(Game.CURSE[c].length()>0&&Game.CURSE_DESC[c].length()>5,"curse text "+c);
  chk(Dilemmas.COUNT==55,"dilemmas expanded");
  System.out.println("FAILS="+f); } }
