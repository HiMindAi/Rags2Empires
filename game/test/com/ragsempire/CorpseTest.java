package com.ragsempire;
public class CorpseTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] x){ Game g=Game.newGame(91); Game.Unit h=g.active; g.corpses.clear();
    Game.Unit f=g.makeFoe(Defs.ORC,2,h.x+3,h.z); f.inWorld=true; g.units.add(f); g.die(h,f); f.hp=0; g.update(0.05f);
    chk(g.corpses.size()==1&&g.corpses.get(0).u==f,"no corpse "+g.corpses.size()); chk(!g.units.contains(f),"foe still in units");
    for(int i=0;i<40;i++) g.update(0.05f); chk(g.corpses.size()==1&&g.corpses.get(0).age>1.5f,"age");
    for(int i=0;i<100;i++) g.update(0.05f); chk(g.corpses.isEmpty(),"corpse never expired");
    for(int k=0;k<60;k++){ Game.Unit q=g.makeFoe(Defs.WOLF,1,h.x+3,h.z); q.inWorld=true; g.units.add(q); q.hp=0; g.die(h,q); } g.update(0.05f); chk(g.corpses.size()<=40,"cap");
    System.out.println("FAILS="+fails); } }
