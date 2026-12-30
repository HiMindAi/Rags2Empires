package com.ragsempire;
public class TrialsTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit foe(Game g,int cls,int lv,boolean boss){ Game.Unit t=g.makeFoe(cls,lv,g.active.x+5,g.active.z); t.boss=boss; return t; }
 public static void main(String[] x){
  chk(Trials.NAME.length==Trials.DESC.length&&Trials.NAME.length==Trials.NEED.length&&Trials.NAME.length==Trials.TIER.length,"tables");
  Game g=Game.newGame(91); Trials t=g.trials; Game.Unit a=g.active; a.level=10; a.hp=a.maxhp;
  chk(t.count()==0&&t.might()==0f,"fresh");
  for(int i=0;i<25;i++) t.onKill(a,foe(g,Defs.BANDIT,10,false)); chk(t.done[0],"lone wolf after 25 solo kills");
  chk(t.done[1]==false||t.prog[1]>=10,"streak tracked "+t.prog[1]);
  long gold=g.gold; Game.Unit comp=g.makeHero("Buddy",1,5); comp.x=a.x+3; comp.z=a.z; comp.y=a.y; g.roster.add(comp); g.addToTeam(a.team,comp); g.addUnit(comp);
  Game h=Game.newGame(92); Trials t2=h.trials; Game.Unit b=h.active; b.level=10;
  Game.Unit c2=h.makeHero("Buddy",1,5); c2.x=b.x+3; c2.z=b.z; c2.y=b.y; h.roster.add(c2); h.addToTeam(b.team,c2); h.addUnit(c2); t2.onKill(b,foe(h,Defs.BANDIT,10,false)); chk(t2.prog[0]==0f,"ally nearby blocks lone wolf");
  t2.onKill(null,foe(h,Defs.BANDIT,10,false)); t2.onKill(c2,foe(h,Defs.BANDIT,10,false)); chk(t2.prog[1]==1f,"only the hero's own kills count: "+t2.prog[1]);
  for(int i=0;i<3;i++) t2.onKill(b,foe(h,Defs.TROLL,10,true)); chk(t2.done[2],"giant slayer");
  for(int i=0;i<3;i++) t2.onKill(b,foe(h,Defs.WYVERN,10,false)); chk(t2.done[7],"dragonbane");
  for(int i=0;i<20;i++) t2.onKill(b,foe(h,i%2==0?Defs.WOLF:Defs.BEAR,10,false)); chk(t2.done[6],"beast bane");
  for(int i=0;i<20;i++) t2.onKill(b,foe(h,i%2==0?Defs.SKELETON:Defs.WRAITH,10,false)); chk(t2.done[8],"grave hunter");
  b.level=3; for(int i=0;i<5;i++) t2.onKill(b,foe(h,Defs.ORC,15,false)); chk(t2.done[9],"underdog");
  b.hp=b.maxhp*0.2f; for(int i=0;i<10;i++) t2.onKill(b,foe(h,Defs.GOBLIN,5,false)); chk(t2.done[10],"last stand");
  chk(t2.done[5],"executioner (5 kills inside 10s, all instant)");
  // streak resets on damage
  Game s=Game.newGame(93); Game.Unit sa=s.active; for(int i=0;i<5;i++) s.trials.onKill(sa,foe(s,Defs.RAT,1,false)); s.trials.tick(0.1f); sa.hp-=3f; s.trials.tick(0.1f); for(int i=0;i<5;i++) s.trials.onKill(sa,foe(s,Defs.RAT,1,false)); chk(s.trials.prog[1]==5f&&!s.trials.done[1],"streak broken by damage: "+s.trials.prog[1]);
  // walking
  Game w=Game.newGame(94); Game.Unit wa=w.active; w.trials.tick(0.1f); for(int i=0;i<300;i++){ wa.x+=5f; w.trials.tick(0.1f); } chk(Math.abs(w.trials.prog[4]-1500f)<1f,"walked 1500: "+w.trials.prog[4]);
  wa.x+=500f; w.trials.tick(0.1f); chk(Math.abs(w.trials.prog[4]-1500f)<1f,"teleports do not count");
  // rewards & perk
  gold=h.gold; int n=t2.count(); chk(n>=7&&h.gold>0&&Math.abs(t2.might()-0.015f*n)<1e-5,"rewards: "+n);
  Aug.apply(b); t2.overlay(b); float d1=b.am[Aug.A_DMG]; chk(d1>=t2.might()-1e-5,"might applied "+d1); chk(Aug.ZERO[Aug.A_DMG]==0f,"ZERO untouched");
  Game l=Game.load(h.save()); chk(l!=null&&l.trials.count()==n&&Math.abs(l.trials.prog[0]-t2.prog[0])<1e-3,"saved");
  { Game tg=Game.newGame(95); Trials q=tg.trials; chk(Trials.TITLE.length==Trials.N&&Trials.TP_ATOM.length==Trials.N&&Trials.TP_VAL.length==Trials.N,"title tables");
    for(int i=0;i<Trials.N;i++) chk(q.perkText(i).length()>0,"perk text "+i);
    chk(!q.wear(0)&&q.titleSel==-1&&q.titleText()==null,"cannot wear an unearned title"); String mor=tg.epithet();
    q.done[0]=true; chk(q.wear(0)&&"the Lone Wolf".equals(q.titleText())&&"the Lone Wolf".equals(tg.epithet()),"worn title becomes the epithet");
    Aug.apply(tg.active); float e0=tg.active.am[Aug.A_DMG]; q.overlay(tg.active); float e1=tg.active.am[Aug.A_DMG]; chk(Math.abs(e1-e0-(q.might()+0.04f))<1e-4,"title perk applies "+(e1-e0));
    Game ld=Game.load(tg.save()); chk(ld!=null&&ld.trials.titleSel==0&&"the Lone Wolf".equals(ld.epithet()),"title saved");
    chk(q.wear(-1)&&q.titleText()==null&&tg.epithet().equals(mor),"removing restores the old epithet"); }
  System.out.println("FAILS="+f); } }
