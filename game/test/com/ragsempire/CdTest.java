package com.ragsempire;
import java.util.*;
public class CdTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(9); g.arenaCd=77f; g.delveCd=55f; g.almsCd=33f; g.merchT=123f; g.rivalT=234f; g.raidT=45f;
  Game.Own o=new Game.Own(); o.depop=500f; g.owned.put("testpoi",o);
  Game l=Game.load(g.save()); chk(l!=null,"load");
  chk(Math.abs(l.arenaCd-77f)<0.5f&&Math.abs(l.delveCd-55f)<0.5f&&Math.abs(l.almsCd-33f)<0.5f,"cooldowns "+l.arenaCd+" "+l.delveCd+" "+l.almsCd);
  Game.Own lo=l.owned.get("testpoi"); chk(lo!=null&&Math.abs(lo.depop-500f)<0.5f,"depop");
  chk(Math.abs(l.merchT-123f)<0.5f&&Math.abs(l.rivalT-234f)<0.5f&&Math.abs(l.raidT-45f)<0.5f,"event timers "+l.merchT+" "+l.rivalT+" "+l.raidT);
  Game fresh=Game.load(Game.newGame(3).save()); chk(fresh!=null&&fresh.arenaCd==0f,"fresh zero");
  System.out.println("CdTest FAILS="+f); } }
