package com.ragsempire;
public class ExpandTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  int n=Trials.N; chk(n==26&&Trials.DESC.length==n&&Trials.NEED.length==n&&Trials.TIER.length==n&&Trials.TITLE.length==n&&Trials.TP_ATOM.length==n&&Trials.TP_VAL.length==n,"trial tables aligned: "+n);
  Game g=Game.newGame(271); g.live.dDay=g.live.day(); g.live.dMask=7; g.active.level=12; Trials t=g.trials;
  g.arenaWins=5; g.bestRound=8; g.exped.done=15; g.fished=50; g.hunted=50; g.treasure.dug=10; g.delves=5; for(int i=0;i<5;i++) g.roster.add(g.makeHero("H"+i,1,3)); g.bestiary.tier[0]=3; g.bestiary.tier[1]=3; g.bestiary.tier[2]=3; g.bestiary.tier[3]=3; g.bestiary.tier[4]=3; g.bestiary.tier[5]=3; g.bestiary.tier[6]=3; g.live.testNow=60L*Season.LEN; g.season.sync(); g.season.xp=Season.total(20);
  t.tick(0.1f); for(int i=16;i<26;i++) chk(t.done[i],"trial "+i+" "+Trials.NAME[i]+" done, prog="+t.prog[i]);
  chk(Math.abs(t.might()-0.015f*t.count())<1e-5,"might below 16, count "+t.count()); for(int i=0;i<16;i++) t.done[i]=true; chk(Math.abs(t.might()-(0.015f*16+0.008f*10))<1e-5,"might above 16: "+t.might()); chk(t.perkText(25).length()>2,"perk text");
  Game l=Game.load(g.save()); chk(l!=null&&l.trials.done[25]&&l.trials.done[16],"saved");
  // delve curses
  World.Poi dp=null; Game d0=Game.newGame(272); for(int rx=-8;rx<=8&&dp==null;rx++) for(int rz=-8;rz<=8&&dp==null;rz++){ World.Poi q=d0.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.name!=null&&q.type==World.T_RUIN) dp=q; }
  chk(dp!=null,"ruin found"); if(dp!=null){ int[] size=new int[4]; int[] champs=new int[4]; long[] gold=new long[4];
    for(int c=0;c<4;c++){ Game d=Game.newGame(273); d.live.dDay=d.live.day(); d.live.dMask=7; d.active.level=10; d.active.x=dp.x+3; d.active.z=dp.z; for(Game.Unit u:new java.util.ArrayList<>(d.units)) if(u.kind==2) u.dead=true; chk(d.startDelve(dp),"start delve"); d.delveCurse=c; d.delveFloor=1; d.delveFoes.clear(); d.delveSpawn(); size[c]=d.delveFoes.size(); for(Game.Unit u:d.delveFoes) if(u.champ>0) champs[c]++; d.delveFoes.clear(); long g1=d.gold; d.delveFloor=2; d.delveReward(); gold[c]=d.gold-g1; }
    chk(size[0]==4&&size[1]==6&&size[2]==4&&size[3]==4,"infested adds two foes: "+size[0]+","+size[1]+","+size[2]+","+size[3]); chk(champs[3]==1&&champs[0]==0,"haunted champion "+champs[3]); chk(gold[2]>=gold[0]*14/10&&gold[2]<=gold[0]*17/10,"laden pays ~1.5x: "+gold[2]+" vs "+gold[0]); }
  for(int c=0;c<4;c++) chk(Game.CURSE[c].length()>0&&Game.CURSE_DESC[c].length()>5,"curse text "+c);
  chk(Dilemmas.COUNT==55,"dilemmas expanded");
  // ---- round 2: champions ----
  { Game c=Game.newGame(281); c.live.dDay=c.live.day(); c.live.dMask=7; c.active.level=10; Game.Unit a=c.active;
    Game.Unit v=c.makeFoe(Defs.ORC,8,a.x+4,a.z); c.champs.promote(v,Champions.AF_VOLATILE); c.units.add(v); a.maxhp=1000f; a.hp=1000f; c.champs.onKill(a,v); chk(a.hp<=860f&&a.hp>=840f,"volatile hurts nearby heroes 15%: "+a.hp);
    Game.Unit gl=c.makeFoe(Defs.ORC,8,a.x+40,a.z); c.champs.promote(gl,Champions.AF_GILDED); int g0=c.gold,i0=c.inv.size(); c.champs.onKill(a,gl); chk(c.gold>=g0+60*gl.level*3&&c.inv.size()>=i0+2,"gilded pays triple and extra loot: +"+(c.gold-g0)+" items+"+(c.inv.size()-i0));
    Game.Unit w=c.makeFoe(Defs.ORC,8,a.x+30,a.z); c.champs.promote(w,Champions.AF_WARLORD); w.target=a; c.units.add(w); int n0=c.units.size(); c.champs.tick(13f); chk(c.units.size()==n0+2,"warlord calls 2 minions: "+(c.units.size()-n0)); c.champs.tick(13f); c.champs.tick(13f); chk(c.units.size()<=n0+4,"minion cap 4: "+(c.units.size()-n0));
    Game.Unit bl=c.makeFoe(Defs.ORC,8,a.x+40,a.z); c.champs.promote(bl,Champions.AF_BLINK); bl.target=a; c.units.add(bl); float bd0=(float)Math.hypot(bl.x-a.x,bl.z-a.z); c.champs.tick(7f); float bd1=(float)Math.hypot(bl.x-a.x,bl.z-a.z); chk(bd1<6f&&bd0>30f,"blink closes the gap: "+bd0+" -> "+bd1);
    for(int i=0;i<4;i++) chk(Champions.AFFIX[7+i].length()>3&&Champions.DESC[7+i].length()>8,"affix text "+i); }
  // ---- camp ----
  { Game c=Game.newGame(282); c.live.dDay=c.live.day(); c.live.dMask=7; Camp cp=c.camp; chk(Camp.MEAL.length==6&&Camp.MEAL_DESC.length==6&&Camp.COOK_FOOD.length==6,"six meals"); chk(cp.start(),"camp"); c.mat[0]=100f; c.mat[3]=10f;
    for(int m=0;m<6;m++){ chk(cp.cook(m),"cook "+m); Aug.apply(c.active); float d=c.active.am[Aug.A_DMG],hh=c.active.am[Aug.A_HP],xp=c.active.am[Aug.A_XP],sp=c.active.am[Aug.A_SPEED]; cp.overlay(c.active); float d2=c.active.am[Aug.A_DMG]-d,h2=c.active.am[Aug.A_HP]-hh,x2=c.active.am[Aug.A_XP]-xp,s2=c.active.am[Aug.A_SPEED]-sp;
      if(m==3) chk(Math.abs(s2-0.08f)<1e-4&&Math.abs(x2-0.05f)<1e-4,"bread buffs"); if(m==4) chk(Math.abs(x2-0.14f)<1e-4&&Math.abs(h2-0.06f)<1e-4,"fisherman's buffs"); if(m==5) chk(Math.abs(d2-0.10f)<1e-4&&Math.abs(h2-0.10f)<1e-4,"feast buffs"); }
    chk(cp.sharpen()&&!cp.sharpen()&&c.mat[3]==7f,"sharpen once, costs 3 iron"); Aug.apply(c.active); cp.mealT=0f; float e0=c.active.am[Aug.A_DMG]; cp.overlay(c.active); chk(Math.abs(c.active.am[Aug.A_DMG]-e0-0.05f)<1e-4,"edge +5%"); cp.tick(301f); Aug.apply(c.active); e0=c.active.am[Aug.A_DMG]; cp.overlay(c.active); chk(c.active.am[Aug.A_DMG]==e0,"edge expires");
    Game.Unit pal=c.makeHero("Pal",1,4); c.roster.add(pal); cp.cd=0f; chk(cp.start(),"camp again"); float bx0=c.bonds.xpOf(pal); chk(cp.story()&&!cp.story()&&c.bonds.xpOf(pal)>=bx0+5.9f,"story once, bonds"); chk(cp.spar()&&!cp.spar(),"spar once"); }
  // ---- bonds: sworn circle ----
  { Game c=Game.newGame(283); c.live.dDay=c.live.day(); c.live.dMask=7; java.util.ArrayList<Game.Unit> ps=new java.util.ArrayList<>(); for(int i=0;i<3;i++){ Game.Unit p=c.makeHero("Sworn"+i,1,3+i); c.roster.add(p); ps.add(p); } chk(c.bonds.circle()==0,"no circle yet"); Aug.apply(c.active); float e0=c.active.am[Aug.A_DMG],f0=c.active.am[Aug.A_HP]; c.bonds.overlay(c.active); chk(c.active.am[Aug.A_DMG]==e0,"no bonus without circle");
    for(Game.Unit p:ps) c.bonds.xp.put(p.name,900f); chk(c.bonds.circle()==3,"circle of 3: "+c.bonds.circle()); Aug.apply(c.active); e0=c.active.am[Aug.A_DMG]; f0=c.active.am[Aug.A_HP]; c.bonds.overlay(c.active); chk(Math.abs(c.active.am[Aug.A_DMG]-e0-0.03f)<1e-4&&Math.abs(c.active.am[Aug.A_HP]-f0-0.03f)<1e-4,"+3% for the active hero"); chk(Aug.ZERO[Aug.A_DMG]==0f,"ZERO untouched"); }
  System.out.println("FAILS="+f); } }
