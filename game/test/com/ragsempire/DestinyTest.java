package com.ragsempire;
public class DestinyTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  chk(Destiny.NAME.length==Destiny.N&&Destiny.DESC.length==Destiny.N&&Destiny.MAX.length==Destiny.N&&Destiny.COST.length==Destiny.N&&Destiny.N==Destiny.BRANCH.length*Destiny.PER,"tables");
  Game g=Game.newGame(161); Destiny d=g.destiny; Game.Unit a=g.active; a.level=1; chk(d.earned()==0&&d.free()==0&&!d.canBuy(0),"no points at level 1");
  a.level=10; chk(d.earned()==5&&d.free()==5,"level/2 points: "+d.earned());
  chk(!d.canBuy(1)&&!d.buy(1),"prereq: Thick Skin locked until Scrapper"); chk(d.buy(0)&&d.r(0)==1&&d.free()==4,"buy scrapper"); chk(d.buy(1)&&d.buy(0)&&d.buy(0)&&!d.buy(0),"max rank 3 on scrapper: "+d.r(0));
  chk(d.free()==1,"free "+d.free()); chk(!d.canBuy(2)||d.r(1)>0,"second wind needs thick skin"); chk(d.buy(2)&&d.free()==0,"second wind bought");
  // perks apply
  Aug.apply(a); float d0=a.am[Aug.A_DMG],h0=a.am[Aug.A_HP]; d.overlay(a); chk(Math.abs(a.am[Aug.A_DMG]-d0-0.15f)<1e-4&&Math.abs(a.am[Aug.A_HP]-h0-0.06f)<1e-4,"scrapper x3 +15% dmg, thick skin +6% hp"); chk(Aug.ZERO[Aug.A_DMG]==0f,"ZERO untouched");
  // companions never get destiny perks
  Game.Unit c=g.makeHero("Pal",1,5); g.roster.add(c); Aug.apply(c); float cd=c.am[Aug.A_DMG]; d.overlay(c); chk(c.am[Aug.A_DMG]==cd,"companions unaffected");
  // Second Wind
  a.maxhp=100f; a.hp=40f; float dm=d.onHit(a,20f); chk(dm==20f&&a.hp>=69f,"second wind heals 30%: hp="+a.hp); a.hp=40f; d.onHit(a,20f); chk(a.hp==40f,"second wind on cooldown"); d.tick(100f); a.hp=100f; d.onHit(a,10f); chk(a.hp==100f,"not triggered when staying above 25%"); a.hp=30f; d.onHit(a,40f); chk(a.hp==30f,"not triggered by a lethal blow");
  // Unbroken
  Game u=Game.newGame(162); u.active.level=40; for(int i=0;i<5;i++) u.destiny.buy(i); chk(u.destiny.r(4)==1,"unbroken bought"); Game.Unit ua=u.active; ua.hp=0f; chk(u.destiny.unbroken(ua)&&ua.hp==1f,"unbroken saves"); ua.hp=0f; chk(!u.destiny.unbroken(ua),"unbroken cooldown"); u.destiny.tick(250f); chk(u.destiny.unbroken(ua),"unbroken ready again");
  // full integration through hurt()
  Game h=Game.newGame(163); h.active.level=40; for(int i=0;i<5;i++) h.destiny.buy(i); Game.Unit ha=h.active; Game.Unit foe=h.makeFoe(Defs.ORC,5,ha.x+3,ha.z); h.units.add(foe); ha.hp=ha.maxhp; h.hurt(foe,ha,ha.maxhp*10f,0xffffff,false); chk(!ha.dead&&!ha.down&&ha.hp>0f,"survives a killing blow through hurt(): hp="+ha.hp+" down="+ha.down);
  // economy and bonds
  Game e=Game.newGame(164); e.active.level=80; chk(e.destiny.incomeMul()==1f&&e.destiny.mapCap()==3&&e.destiny.mapPrice()==Game.MAP_PRICE&&e.destiny.bondMul()==1f,"defaults");
  for(int pass=0;pass<4;pass++) for(int i=0;i<15;i++) e.destiny.buy(i); chk(e.destiny.free()>=0,"never overspends"); chk(e.destiny.mapCap()==4&&e.destiny.mapPrice()==Game.MAP_PRICE/2,"cartographer"); chk(e.destiny.incomeMul()>1.2f&&e.destiny.bondMul()>1.4f,"sovereign: income "+e.destiny.incomeMul()+" bond "+e.destiny.bondMul());
  // respec
  Game r=Game.newGame(165); r.active.level=10; r.destiny.buy(0); r.gold=0; chk(!r.destiny.respec()&&r.destiny.r(0)==1,"respec needs gold"); r.gold=5000; chk(r.destiny.respec()&&r.destiny.spent()==0&&r.gold==5000-1000,"respec refunds points for gold");
  // trials grant points; save/load
  Game s=Game.newGame(166); s.active.level=2; s.trials.done[0]=true; s.trials.done[1]=true; chk(s.destiny.earned()==3,"trials add points"); s.destiny.buy(0); s.destiny.buy(1); Game l=Game.load(s.save()); chk(l!=null&&l.destiny.r(0)==1&&l.destiny.r(1)==1,"saved");
  System.out.println("FAILS="+f); } }
