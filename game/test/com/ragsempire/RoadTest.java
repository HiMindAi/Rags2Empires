package com.ragsempire;
public class RoadTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  chk(Dilemmas.COUNT==55,"55 dilemmas: "+Dilemmas.COUNT);
  Game g=Game.newGame(101); g.gold=5000; g.active.level=3;
  for(int id=39;id<=54;id++){ chk(Dilemmas.cond(id)==6&&Dilemmas.random(id),"cond "+id); g.active.level=1; g.lastDilemma=-1; chk(!g.eligible(id),"locked at level 1 "+id); g.active.level=3; chk(g.eligible(id),"eligible "+id);
    for(int o=0;o<3;o++){ Game h=Game.newGame(102+id*3+o); h.gold=5000; h.active.level=3; h.dilemma=id; h.dRealm=0; String fx=Dilemmas.fx(id,o); chk(fx!=null&&!h.describeFx(fx).isEmpty(),"describe "+id+"/"+o); boolean ok=h.resolveDilemma(o); chk(ok&&h.dilemma==-1,"resolves "+id+"/"+o+" "+fx); } }
  // ops: relic and wager
  int relics=0,wins=0,losses=0; for(int i=0;i<200;i++){ Game h=Game.newGame(300+i); h.gold=1000; h.active.level=8; int g0=h.gold; int r0=h.relics.size(); h.applyFx("relic:100","t"); if(h.relics.size()==r0+1) relics++; h.applyFx("wager:50","t"); if(h.gold>g0) wins++; else if(h.gold<g0) losses++; }
  chk(relics==200,"relic:100 always grants (until pool empties): "+relics); chk(wins>60&&losses>60&&wins+losses==200,"wager is a coin flip: "+wins+"/"+losses);
  Game z=Game.newGame(500); z.active.level=8; int r0=z.relics.size(); z.applyFx("relic:0","t"); chk(z.relics.size()==r0,"relic:0 never grants");
  Game b=Game.newGame(501); b.gold=30; b.applyFx("wager:0","t"); chk(b.gold>=0,"wager cannot make gold negative: "+b.gold);
  chk(g.describeFx("relic:40").contains("40%")&&g.describeFx("wager:55").contains("55%"),"describe ops");
  System.out.println("FAILS="+f); } }
