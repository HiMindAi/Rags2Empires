package com.ragsempire;
public class SeasonTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(251); g.live.testNow=30L*Season.LEN+5; g.live.dDay=g.live.day(); g.live.dMask=7; Season s=g.season; g.active.level=10; s.sync(); chk(s.season==30&&s.xp==0&&s.level()==0,"opens");
  chk(Season.need(1)==125&&Season.total(2)==125+150,"curve"); s.add(124); chk(s.level()==0,"just short"); s.add(1); chk(s.level()==1&&s.claimable()==1,"level 1");
  int g0=g.gold; chk(s.claimAll()==1&&g.gold>g0&&s.claimable()==0&&s.claimAll()==0,"claim once");
  s.add(1000000); chk(s.level()==Season.LEVELS&&s.frac()==1f,"max level"); int p0=g.potions,r0=g.relics.size(); chk(s.claimAll()==Season.LEVELS-1,"claim the rest"); chk(g.relics.size()>=r0+1||g.gold>g0,"relic or gold at 10s"); chk(g.potions>=p0+3*4,"potions at 5s: "+(g.potions-p0));
  for(int l=1;l<=Season.LEVELS;l++) chk(s.rewardText(l).length()>3,"reward text "+l);
  // hooks
  Game h=Game.newGame(252); h.live.testNow=31L*Season.LEN+5; h.live.dDay=h.live.day(); h.live.dMask=7; h.season.sync(); h.live.onJob(); chk(h.season.xp==15,"job 15: "+h.season.xp); h.live.onTreasure(); chk(h.season.xp==45,"treasure 30"); Game.Unit w=h.makeFoe(Defs.WOLF,1,h.active.x,h.active.z); h.live.onKill(w); chk(h.season.xp==46,"kill 1"); w.champ=1; h.live.onKill(w); chk(h.season.xp==56,"champion 10");
  // rollover grants unclaimed
  Game r=Game.newGame(253); r.live.testNow=40L*Season.LEN+5; r.live.dDay=r.live.day(); r.live.dMask=7; r.active.level=6; r.season.sync(); r.season.add(500); int lvl=r.season.level(); chk(lvl>=2,"level"); int gb=r.gold; r.live.testNow=41L*Season.LEN+5; r.season.sync(); chk(r.season.season==41&&r.season.xp==0&&r.season.claimed==0&&r.gold>gb,"rollover grants and resets");
  // save/load
  Game q=Game.newGame(254); q.live.testNow=50L*Season.LEN+5; q.season.sync(); q.season.add(700); q.season.claimAll(); q.season.add(300); Game l=Game.load(q.save()); chk(l!=null&&l.season.xp==q.season.xp&&l.season.claimed==q.season.claimed&&l.season.season==q.season.season,"saved");
  System.out.println("FAILS="+f); } }
