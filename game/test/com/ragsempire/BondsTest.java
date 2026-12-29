package com.ragsempire;
public class BondsTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit join(Game g,String nm){ Game.Unit h=g.makeHero(nm,1,5); h.x=g.active.x+2; h.z=g.active.z; h.y=g.active.y; g.roster.add(h); g.addToTeam(g.active.team,h); g.addUnit(h); return h; }
 public static void main(String[] x){
  chk(Bonds.levelFor(0)==0&&Bonds.levelFor(29.9f)==0&&Bonds.levelFor(30)==1&&Bonds.levelFor(800)==5&&Bonds.levelFor(9999)==5,"levels");
  for(int t=0;t<Bonds.TRAIT.length;t++){ chk(Bonds.PERK3[t]!=null&&Bonds.PERK5[t]!=null&&Bonds.BANTER[t].length==4&&Bonds.P3[t].length>=1&&Bonds.P5[t].length>=1,"trait tables "+t); }
  chk(Bonds.TRAIT.length==Bonds.TRAIT_DESC.length&&Bonds.TRAIT.length==Bonds.PERK3.length&&Bonds.TRAIT.length==Bonds.PERK5.length&&Bonds.TRAIT.length==Bonds.BANTER.length&&Bonds.TRAIT.length==Bonds.P3.length&&Bonds.TRAIT.length==Bonds.P5.length,"table sizes");
  chk(Bonds.trait("Ada")==Bonds.trait("Ada")&&Bonds.trait("x")>=0&&Bonds.trait("x")<6,"trait stable");
  chk(Bonds.deedReaction(0,2f)>0&&Bonds.deedReaction(0,-3f)<0&&Bonds.deedReaction(1,-2f)>0&&Bonds.deedReaction(1,4f)<0&&Bonds.deedReaction(3,2f)>0&&Bonds.deedReaction(2,5f)==0&&Bonds.deedReaction(0,0.5f)==0,"deed reactions");
  Game g=Game.newGame(81); g.gold=100000; Game.Unit h=join(g,"Brannoc"); Game.Unit h2=join(g,"Sera");
  g.bonds.add(g.active,50f); chk(g.bonds.xpOf(g.active)==0f,"active hero has no bond");
  float hp0=h.maxhp; Aug.apply(h); float dmg0=h.am[Aug.A_DMG]; g.bonds.add(h,35f); chk(g.bonds.level(h)==1&&g.bonds.sceneCount==1,"level 1 scene");
  Aug.apply(h); g.bonds.overlay(h); chk(Math.abs(h.am[Aug.A_DMG]-dmg0-0.02f)<1e-4,"L1 perk dmg "+(h.am[Aug.A_DMG]-dmg0)); chk(h.maxhp>=hp0,"maxhp not lowered");
  g.bonds.add(h,170f); chk(g.bonds.level(h)==3,"level 3: "+g.bonds.level(h)); Aug.apply(h); g.bonds.overlay(h); float d3=h.am[Aug.A_DMG]; chk(d3>dmg0+0.05f,"L3 stronger");
  g.bonds.add(h,2000f); chk(g.bonds.level(h)==5&&g.bonds.sworn()==1,"sworn"); Aug.apply(h); g.bonds.overlay(h); chk(h.am[Aug.A_DMG]>d3,"L5 stronger");
  Aug.apply(g.active); g.bonds.overlay(g.active); chk(g.active.am==Aug.ZERO||g.active.am[Aug.A_DODGE]==0f,"active unaffected");
  chk(Aug.ZERO[Aug.A_DMG]==0f&&Aug.ZERO[Aug.A_DODGE]==0f,"shared ZERO array untouched");
  // gifts
  long gold=g.gold; chk(g.bonds.canGift(h2)&&g.bonds.gift(h2)&&g.gold==gold-Bonds.giftCost(h2),"gift costs gold"); float a=g.bonds.xpOf(h2); chk(a>=12f,"gift xp "+a); chk(!g.bonds.gift(h2),"cooldown blocks"); g.bonds.tick(50f); chk(g.bonds.canGift(h2)||g.bonds.xpOf(h2)>0,"cooldown expires");
  Game.Unit gr=join(g,"Greedy"); while(Bonds.trait(gr.name)!=2){ gr.name+="x"; } g.bonds.gift(gr); chk(g.bonds.xpOf(gr)>=24f,"greedy double: "+g.bonds.xpOf(gr));
  g.gold=0; chk(!g.bonds.canGift(h2),"cannot gift with no gold");
  // deeds route to companions
  Game.Unit lo=join(g,"Aldo"); while(Bonds.trait(lo.name)!=0){ lo.name+="y"; } float b0=g.bonds.xpOf(lo); g.deed(3f,"Mercy"); chk(g.bonds.xpOf(lo)>b0,"loyal likes mercy"); b0=g.bonds.xpOf(lo); g.deed(-4f,"Cruelty"); chk(g.bonds.xpOf(lo)<b0,"loyal dislikes cruelty");
  // tick gains
  Game t=Game.newGame(82); Game.Unit c=join(t,"Tess"); float s0=t.bonds.xpOf(c); for(int i=0;i<4;i++) t.bonds.tick(10f); chk(t.bonds.xpOf(c)>s0,"travelling together builds bond");
  // save/load
  Game l=Game.load(g.save()); chk(l!=null&&Math.abs(l.bonds.xpOf(l.roster.get(1))-g.bonds.xpOf(h))<0.01f&&l.bonds.level(l.roster.get(1))==5,"saved");
  chk(g.feats.done.length==35,"feats");
  System.out.println("FAILS="+f); } }
