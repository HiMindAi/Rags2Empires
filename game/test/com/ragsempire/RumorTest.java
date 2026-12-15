package com.ragsempire;
public class RumorTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] x){ Game g=Game.newGame(81); g.gold=0; chk(!g.buyRumor(),"bought broke"); g.gold=100000; int c=g.rumorCost(); int gold0=g.gold; boolean any=false; for(int i=0;i<12;i++){ if(g.buyRumor()) any=true; }
    chk(any,"no rumours available"); chk(g.rumors.size()>=1&&g.rumors.size()<=6,"rumor count "+g.rumors.size()); chk(g.gold<gold0&&(gold0-g.gold)%c==0,"cost charged"); for(Game.Rumor r:g.rumors) chk(r.text!=null&&r.text.length()>10&&r.kind>=0&&r.kind<=2,"bad rumor");
    int n=g.rumors.size(); Game.Rumor r0=g.rumors.get(0); g.active.x=r0.x; g.active.z=r0.z; g.rumorTick(); chk(g.rumors.size()==n-1&&!g.rumors.contains(r0),"not cleared on arrival");
    Game g2=Game.load(g.save()); chk(g2.rumors.size()==g.rumors.size(),"not saved"); if(!g2.rumors.isEmpty()) chk(g2.rumors.get(0).text.equals(g.rumors.get(0).text)&&Math.abs(g2.rumors.get(0).x-g.rumors.get(0).x)<0.01f,"rumor corrupted");
    System.out.println("FAILS="+fails); }
}
