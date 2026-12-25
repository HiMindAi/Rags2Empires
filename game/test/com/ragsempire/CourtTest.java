package com.ragsempire;
import java.util.*;
public class CourtTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(8); g.gold=1000000; World.Poi p=g.world.poiOfRegion(0,0); g.claimByGold(p); Court c=g.court;
  chk(c.block(0)!=null&&!c.issue(0),"not emperor"); g.empire=true;
  Game.Own o=g.owned.get(p.id); int s0=o.stock(); int g0=g.gold; chk(c.issue(Court.LEVY)&&o.stock()>s0&&g.gold==g0-200*g.owned.size(),"levy"); chk(c.block(Court.LEVY)!=null,"levy cooldown");
  o.loy=50f; g.incomePerMin=100f; g0=g.gold; chk(c.issue(Court.TRIBUTE)&&g.gold==g0+300&&o.loy==40f,"tribute");
  int r=g.world.realmAt(p.x,p.z); g.justice.heat[r]=80f; chk(c.issue(Court.AMNESTY)&&g.justice.heat[r]==0f,"amnesty");
  g.active.hp=1f; chk(c.issue(Court.TRIUMPH)&&g.active.hp==g.active.maxhp&&g.blessT>=149f,"triumph");
  for(int i=0;i<4;i++) chk(c.cd[i]>0f,"cd set "+i); for(int i=0;i<20000;i++) c.tick(0.05f); chk(c.cd[0]==0&&c.cd[2]==0,"cd expires");
  c.cd[1]=77f; c.issued=5; Game l=Game.load(g.save()); chk(l!=null&&l.court.cd[1]>76f&&l.court.issued==5,"save/load");
  System.out.println("CourtTest FAILS="+f); } }
