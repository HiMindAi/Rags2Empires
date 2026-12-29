package com.ragsempire;
public class ChainTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Route rt(Game g,String a,String b){ Game.Route r=new Game.Route(); r.a=a; r.b=b; r.dist=300f; g.routes.add(r); return r; }
 public static void main(String[] x){
  Game g=Game.newGame(71);
  Game.Route r1=rt(g,"A","B"); chk(g.networkSize("A")==2&&g.chainMul(r1)==1f,"pair is size 2 x1");
  Game.Route r2=rt(g,"B","C"); chk(g.networkSize("A")==3&&g.networkSize("C")==3&&Math.abs(g.chainMul(r1)-1.15f)<1e-4,"chain of 3 x1.15");
  rt(g,"C","D"); rt(g,"E","F"); chk(g.networkSize("A")==4&&g.networkSize("E")==2&&g.chainMul(r1)>g.chainMul(g.routes.get(3)),"separate network not boosted");
  rt(g,"D","A"); chk(g.networkSize("B")==4,"cycle does not double count");
  for(String p:new String[]{"G","H","I","J","K","L","M"}) rt(g,"D",p); chk(g.chainMul(r1)<=1.9001f&&g.chainMul(r1)>=1.89f,"cap +90%: "+g.chainMul(r1));
  chk(g.networkSize("nowhere")==1,"unknown poi alone");
  // real route economics: second route boosts the first one's income
  Game h=Game.newGame(72); h.gold=100000; World.Poi[] pr=RouteTest.pair(h); h.capture(pr[0],false); h.capture(pr[1],false); h.openRoute(pr[0],pr[1]); Game.Route a=h.routes.get(0); float base=h.routeGoldPerMin(a); h.active.maxhp=h.active.hp=1e7f;
  Game.Route extra=new Game.Route(); extra.a=pr[1].id; extra.b="ghost"; extra.dist=100f; h.routes.add(extra); float chained=h.routeGoldPerMin(a); chk(Math.abs(chained-base*1.15f)<1e-3f,"income x1.15 "+base+" -> "+chained);
  float bonus2=h.routeBonus(pr[0].id); chk(bonus2>0&&bonus2<=0.55f,"bonus "+bonus2);
  { Game k=Game.newGame(73); chk(Feats.NAME.length==35&&Feats.NAME[31].equals("Merchant League"),"feats added");
    for(String p:new String[]{"B","C","D","E"}) rt(k,"A",p); k.feats.tick(5f); chk(k.feats.done[31]&&!k.feats.done[32],"league at 5 towns (6th feat needs 6 routes)"); rt(k,"A","F"); rt(k,"A","G"); k.feats.tick(5f); chk(k.feats.done[32],"open roads at 6 routes"); }
  System.out.println("FAILS="+f); } }
