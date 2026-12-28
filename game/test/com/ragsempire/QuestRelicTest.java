package com.ragsempire;
import java.util.*;
public class QuestRelicTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  int n=0; for(Folk.Q q:Folk.QBY.values()) for(String t:q.reward.split(" ")) if(t.charAt(0)=='r'){ n++; int i=Integer.parseInt(t.substring(1)); chk(i>=0&&i<Relics.N,"valid relic "+q.id); chk(Folk.NBY.get(q.npc)!=null,"npc "+q.id); }
  chk(n==15,"15 relic rewards, got "+n);
  Game g=Game.newGame(41); g.active.level=15; int inv0=g.inv.size(); Item it=g.giveRelic(9,15); chk(it!=null&&it.legend==Relics.FIRST+9&&g.relics.contains(9)&&g.inv.size()==inv0+1,"relic granted");
  long gold=g.gold; chk(g.giveRelic(9,15)==null&&g.gold>gold&&g.inv.size()==inv0+1,"duplicate pays gold");
  chk(g.giveRelic(-1,5)==null&&g.giveRelic(99,5)==null,"bad index ignored");
  Folk fk=g.folk; Folk.Q q=Folk.QBY.get("hob3"); chk(fk.rewardText(q).contains("Hearthwarden"),"reward text names relic: "+fk.rewardText(q));
  { Game g2=SagaTest.fresh(51); chk(SagaTest.finish(g2,"hakon2",0),"hakon2 done"); chk(g2.relics.contains(7),"turn-in awards Emberfall"); boolean has=false; for(Item q2:g2.inv) if(q2.legend==Relics.FIRST+7) has=true; chk(has,"Emberfall in inventory"); }
  Game h=Game.load(g.save()); chk(h!=null&&h.relics.contains(9),"saved");
  System.out.println("FAILS="+f); }
}
