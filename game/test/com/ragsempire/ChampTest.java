package com.ragsempire;
public class ChampTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit champ(Game g,int af){ Game.Unit u=g.makeFoe(Defs.ORC,10,g.active.x+6,g.active.z); float base=u.maxhp; g.champs.promote(u,af); g.units.add(u); chk(u.boss&&u.champ==af&&u.level==12&&u.maxhp>base*2f&&u.name.contains(Champions.affixName(af)),"promote "+af+" "+u.name); return u; }
 public static void main(String[] x){
  chk(Champions.AFFIX.length==Champions.DESC.length&&Champions.AFFIX.length==Champions.COL.length&&Champions.AFFIX.length==11,"tables");
  Game g=Game.newGame(121); g.active.level=10; Game.Unit a=g.active; Champions c=g.champs;
  Game.Unit arm=champ(g,Champions.AF_ARMOR); chk(Math.abs(c.adjust(a,arm,100f)-60f)<1e-3,"armored takes 60%");
  Game.Unit fr=champ(g,Champions.AF_FRENZY); chk(Math.abs(c.adjust(fr,a,100f)-130f)<1e-3,"frenzied hits 130%");
  Game.Unit va=champ(g,Champions.AF_VAMP); va.hp=va.maxhp*0.5f; float h0=va.hp; c.adjust(va,a,100f); chk(Math.abs(va.hp-h0-40f)<1e-2,"vampiric heals 40%: "+(va.hp-h0));
  Game.Unit th=champ(g,Champions.AF_THORN); a.hp=a.maxhp; float ah=a.hp; c.adjust(a,th,100f); chk(Math.abs(ah-a.hp-15f)<1e-2,"thorns reflect 15%"); a.hp=1.5f; c.adjust(a,th,10000f); chk(a.hp>=1f,"thorns never kill");
  Game.Unit re=champ(g,Champions.AF_REGEN); re.hp=re.maxhp*0.5f; float r0=re.hp; c.tick(1f); chk(re.hp>r0,"regen");
  Game.Unit sw=champ(g,Champions.AF_SWIFT); Game.Unit plain=g.makeFoe(Defs.ORC,10,0,0); chk(sw.speed>plain.speed*1.3f,"swift");
  Game.Unit gi=champ(g,Champions.AF_GIANT); Game.Unit nm=g.makeFoe(Defs.ORC,12,0,0); chk(gi.maxhp>nm.maxhp*3f,"giant hp "+gi.maxhp+" vs "+nm.maxhp);
  chk(c.adjust(a,plain,50f)==50f,"non-champions unchanged"); chk(c.adjust(a,arm,0f)==0f,"zero damage untouched");
  // kill reward
  int gold0=g.gold,inv0=g.inv.size(),sl=c.slain; Game.Unit k=champ(g,Champions.AF_FRENZY); k.dead=false; g.hurt(a,k,k.maxhp*50f,0xffffff,false);
  chk(k.dead&&c.slain==sl+1&&g.gold>gold0&&g.inv.size()>inv0,"champion kill pays: slain="+c.slain+" gold+="+(g.gold-gold0)+" inv+="+(g.inv.size()-inv0));
  g.trials.prog[13]=4f; g.champs.onKill(a,champ(g,Champions.AF_SWIFT)); chk(g.trials.done[13],"champion slayer trial");
  // spawning: few at a time, never prey, needs level 3
  Game s=Game.newGame(122); s.active.level=2; int made=0; for(int i=0;i<400;i++){ Game.Unit u=s.makeFoe(Defs.WOLF,3,50,50); if(s.champs.maybe(u)) made++; } chk(made==0,"no champions under level 3");
  s.active.level=8; made=0; for(int i=0;i<400;i++){ Game.Unit u=s.makeFoe(Defs.ORC,3,500,500); if(s.champs.maybe(u)){ made++; s.units.add(u); } } chk(made==2,"at most 2 alive at once: "+made);
  Game p=Game.newGame(123); p.active.level=8; made=0; for(int i=0;i<300;i++){ Game.Unit u=p.makeFoe(Defs.RAT,3,500,500); if(u.prey()&&p.champs.maybe(u)) made++; } chk(made==0,"prey never promoted");
  // statistical rate
  Game q=Game.newGame(124); q.active.level=8; int n=0; for(int i=0;i<3000;i++){ Game.Unit u=q.makeFoe(Defs.ORC,3,500,500); if(q.champs.maybe(u)){ n++; q.units.clear(); } } chk(n>120&&n<320,"about 7% rate: "+n+"/3000");
  System.out.println("FAILS="+f); } }
