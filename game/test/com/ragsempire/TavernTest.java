package com.ragsempire;
import java.util.*;
public class TavernTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(8); Tavern t=g.tavern; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.x=500; g.active.z=500; g.update(0.05f);
  World.Poi p=g.world.poiOfRegion(0,0); chk(p!=null,"poi"); g.gold=100000;
  chk(t.purse(p)==t.purseMax(p),"full purse at first"); chk(t.betBlock(p,100000)!=null,"house cannot cover a huge bet"); g.gold=5; chk(t.betBlock(p,10)!=null,"cannot bet what you lack"); g.gold=100000;
  // dice: many games, gold bookkeeping exact
  int wins=0,loss=0,push=0,bust=0; long delta=0; for(int i=0;i<4000;i++){ t.purses.clear(); t.reset(); long g0=g.gold; chk(t.diceStart(p,50),"start"); chk(g.gold==g0-50,"stake taken"); int guard=0; while(t.stage==1&&guard++<30){ if(t.mine<19) t.diceRoll(p); else t.diceHold(p); } chk(t.stage==2,"game ends"); long d=g.gold-g0; delta+=d; if(d>0) wins++; else if(d==0) push++; else loss++; chk(d==50||d==0||d==-50,"payout exact "+d); }
  chk(wins>1200&&loss>1200,"both outcomes happen "+wins+"/"+loss+"/"+push); chk(Math.abs(delta)<4000*50*0.35,"strategy is not a money machine "+delta);
  // purse drains on wins and blocks
  t.reset(); t.purses.clear(); float pm=t.purseMax(p); t.purse(p); t.purses.get(p.id)[0]=40f; chk(t.betBlock(p,50)!=null&&t.betBlock(p,10)==null,"purse limits stakes");
  // purse refills
  float before=t.purse(p); g.playTime+=600f; chk(t.purse(p)>=pm-0.01f,"purse refills over time");
  // cheating: eventually caught -> brawl + honour loss
  int caught=0,ok=0; float al0=g.align; for(int i=0;i<300;i++){ t.purses.clear(); t.reset(); t.diceStart(p,10); if(t.cheatBlock()!=null) continue; int n0=g.units.size(); t.diceCheat(p); if(t.stage==2&&t.msg.contains("loaded")){ caught++; chk(g.units.size()>n0,"brawl spawns"); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.units.removeIf(u->u.dead); } else { ok++; chk(t.mine<=21,"cheat never busts you"); if(t.stage==1) t.diceHold(p); } }
  chk(caught>20&&ok>50,"cheat sometimes caught "+caught+"/"+ok); chk(g.align<al0,"cheating costs honour"); chk(t.cheatBlock()!=null,"no cheat outside a game");
  // arm wrestling
  g.gold=100000; int aw=0,al=0; for(int i=0;i<1500;i++){ t.purses.clear(); t.reset(); long g0=g.gold; chk(t.armStart(p,50),"arm start"); int guard=0; while(t.stage==1&&guard++<10) t.armPush(p,guard%3); chk(t.stage==2,"arm ends"); long d=g.gold-g0; chk(d==50||d==-50,"arm payout "+d); if(d>0) aw++; else al++; }
  chk(aw>300&&al>300,"arm results mixed "+aw+"/"+al); chk(!t.armPush(p,1),"no push outside a game");
  // class might helps
  g.active.cls=7; float b1=t.armChance(); g.active.cls=4; float b2=t.armChance(); chk(b1>b2,"berserker out-wrestles a rogue");
  // hostile blocks
  Game.Unit e=g.makeFoe(Defs.BANDIT,3,g.active.x+5,g.active.z); g.units.add(e); t.reset(); chk(t.betBlock(p,10)!=null,"no gambling with enemies about");
  System.out.println("FAILS="+f); } }
