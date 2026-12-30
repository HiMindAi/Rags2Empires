package com.ragsempire;
public class DeepTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(111); g.active.level=10; World.Poi p=g.world.poiOfRegion(0,0); chk(p!=null,"poi");
  chk(!g.startDelve(p,true)&&!g.delveDeep&&g.delveFloor==0,"deep locked until a delve is conquered");
  g.delves=1; chk(g.startDelve(p,true)&&g.delveDeep&&g.delveFloor==1,"deep starts once unlocked"); g.delveCurse=0;
  // jump to floor 6 and run floors 6..12 by killing everything each time
  g.delveFoes.clear(); g.delveFloor=6; g.delveGap=0.01f; int gold0=g.gold; int bestSeen=0; boolean bossAt10=false,boss9=false;
  for(int step=0;step<4000&&g.delveFloor>0&&g.delveFloor<=12;step++){ for(Game.Unit u:g.delveFoes){ if(g.delveFloor==10&&u.boss) bossAt10=true; if(g.delveFloor==9&&u.boss) boss9=true; u.dead=true; } g.update(0.05f); g.active.hp=g.active.maxhp; g.active.x=p.x; g.active.z=p.z; bestSeen=Math.max(bestSeen,g.delveFloor); }
  System.out.println("bestSeen="+bestSeen+" deepBest="+g.deepBest+" gold+="+(g.gold-gold0)+" trial="+g.trials.done[12]); chk(bestSeen>=12,"descended to 12: "+bestSeen); chk(bossAt10&&!boss9,"guardian on every 5th floor only"); chk(g.deepBest>=11,"record kept "+g.deepBest); chk(g.gold>gold0,"gold paid");
  chk(g.trials.prog[12]>=0,"trial tracks"); g.trials.tick(0.1f); chk(g.trials.done[12]==(g.deepBest>=10),"deep delver trial follows record "+g.deepBest);
  // foe count grows but is capped
  g.delveFoes.clear(); g.delveFloor=40; g.delveSpawn(); chk(g.delveFoes.size()==9,"cap 9: "+g.delveFoes.size());
  // fleeing ends the descent
  g.active.x=p.x+500f; g.update(0.05f); chk(g.delveFloor==0&&!g.delveDeep&&g.delveCd>0,"flee resets");
  Game l=Game.load(g.save()); chk(l!=null&&l.deepBest==g.deepBest,"record saved");
  System.out.println("FAILS="+f); } }
