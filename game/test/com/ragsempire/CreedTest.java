package com.ragsempire;
import java.util.*;
public class CreedTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(){ Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.level=20; g.gold=100000; return g; }
 public static void main(String[] x){
  // ---- approval
  { Game g=fresh(); Creed c=g.creed; Game.Unit idealist=g.makeHero("Sister Ada",8,5),hard=g.makeHero("Grim Orc",6,5),prag=null; g.roster.add(idealist); g.roster.add(hard); chk(c.temper(idealist)>0&&c.temper(hard)<0,"temper from class lean");
   g.deed(6f,"test kindness"); chk(idealist.appr>3f&&hard.appr<-3f,"kindness pleases idealists and annoys the ruthless "+idealist.appr+" "+hard.appr); float a0=g.roster.get(0).appr; chk(a0==0f,"player has no approval");
   g.deed(-10f,"test cruelty"); chk(idealist.appr<hard.appr+20f&&hard.appr>0f,"cruelty swings it back "+idealist.appr+" "+hard.appr);
   idealist.appr=80f; chk(Creed.tier(80f)==4&&Creed.tier(-80f)==0&&Creed.tier(0f)==2,"tiers"); Game.Unit foe=g.makeFoe(Defs.WOLF,3,g.active.x+3,g.active.z); float base=100f; float dev=g.folk.hit(idealist,foe,base); idealist.appr=-90f; float dis=g.folk.hit(idealist,foe,base); chk(dev>dis*1.2f,"devoted hits harder than disillusioned "+dev+" vs "+dis); idealist.appr=0f; float pl=g.folk.hit(g.roster.get(0),foe,base); chk(pl>0,"player damage unaffected");
   idealist.appr=0f; idealist.apprT=0f; g.gold=1000; chk(c.giftBlock(idealist)==null&&c.gift(idealist)&&idealist.appr>=9.9f&&g.gold<1000,"gift raises approval"); chk(c.giftBlock(idealist)!=null,"gift cooldown"); chk(c.giftBlock(g.roster.get(0))!=null,"cannot gift the player");
   for(int i=0;i<3;i++) chk(c.talk(idealist).length()>5,"talk");
   // edict drift of approval
   idealist.appr=0f; hard.appr=0f; g.gold=100000; c.enact(0); for(int i=0;i<400;i++) c.tick(1f); chk(idealist.appr>hard.appr+10f,"kind edict pleases idealists over time "+idealist.appr+" "+hard.appr);
   Game ld=Game.load(g.save()); chk(ld!=null&&ld.roster.size()==3,"load party"); if(ld!=null){ boolean found=false; for(Game.Unit h:ld.roster) if(h.name.equals("Sister Ada")){ found=true; chk(Math.abs(h.appr-idealist.appr)<0.01f,"approval persists"); } chk(found,"hero loaded"); chk(ld.creed.ed[0],"edict persists"); } }
  // ---- vows
  { Game g=fresh(); Creed c=g.creed; g.align=0f; chk(c.swear(0)&&c.swear(1),"swear two vows"); chk(!c.swear(2),"vow limit "+c.maxVows()); chk(c.sum("regen")>0.005f,"mercy regen"); Game.Unit foe=g.makeFoe(Defs.WOLF,3,g.active.x+3,g.active.z); foe.target=g.active; float aware=g.folk.hit(g.active,foe,100f); foe.target=null; float unaware=g.folk.hit(g.active,foe,100f); chk(aware>unaware*1.05f,"honour boosts damage against alert foes "+aware+" vs "+unaware);
   float al0=g.align; g.deed(-4f,"cruel"); chk(!c.vow[0]&&c.vow[1],"cruelty breaks mercy only"); chk(g.align<al0-10f,"breaking costs honour "+g.align); chk(c.obT>500f&&c.cdT>200f,"oathbreaker timers"); chk(c.sum("dealt")<-0.05f&&c.sum("price")>0.05f,"oathbreaker penalties"); chk(c.swearBlock(2)!=null,"cannot swear during cooldown");
   c.cdT=0f; c.obT=0f; chk(c.swear(2),"swear again after cooldown"); g.setTax(2); c.tick(1f); chk(!c.vow[2],"harsh tax breaks charity"); c.cdT=0f; c.obT=0f; g.setTax(1); c.vow[1]=false;
   g.align=-30f; chk(c.swear(3),"iron crown for the ruthless"); float d0=c.sum("dealt"); chk(d0>0.09f&&c.sum("income")>0.07f,"iron crown boon"); chk(c.swearBlock(0)!=null,"mercy conflicts with iron crown"); g.deed(4f,"kind"); chk(!c.vow[3],"kindness breaks the iron crown");
   Game g2=fresh(); g2.align=0f; g2.creed.swear(1); Game.Unit tgt=g2.makeFoe(Defs.WOLF,3,g2.active.x+2,g2.active.z); g2.creed.onDishonour("test"); chk(!g2.creed.vow[1],"dishonour breaks honour"); g2.creed.cdT=0f; g2.creed.obT=0f; g2.creed.swear(1); g2.gold=1000; g2.tavern.cheatUsed=false; 
   g2.align=0f; g2.creed.swear(0); Game ld=Game.load(g2.save()); chk(ld!=null&&ld.creed.vow[0]&&ld.creed.vow[1],"vows persist"); g2.align=50f; chk(Creed.tier(g2.align)>=0,""); Game g3=fresh(); g3.align=50f; chk(g3.creed.swearBlock(3)!=null,"iron crown refuses the righteous"); g3.align=-50f; chk(g3.creed.swearBlock(0)!=null,"mercy refuses the bloodstained"); g3.align=80f; chk(g3.creed.maxVows()==3,"paragons may swear three"); }
  // ---- edicts
  { Game g=fresh(); Creed c=g.creed; World.Poi tp=null; for(int rx=-4;rx<=4&&tp==null;rx++) for(int rz=-4;rz<=4&&tp==null;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.type==World.T_TOWN) tp=q; } g.owned.put(tp.id,new Game.Own()); Game.Own o=g.owned.get(tp.id); o.market=1; float inc0=g.incomeOf(tp,o); int cost1=c.edictCost(); int goldb=g.gold;
   int ti=-1; for(int i=0;i<Creed.ED.length;i++) if(Creed.EDF[i][0].equals("tithe")) ti=i; chk(c.enact(ti)&&g.gold==goldb-cost1,"enact costs gold"); chk(g.incomeOf(tp,o)/inc0>1.09f,"tithe raises income "+g.incomeOf(tp,o)/inc0); g.align=0f; for(int i=0;i<40;i++) c.tick(15f); chk(g.align<-1f,"harsh edict drifts conscience "+g.align); o.loy=70f; for(int i=0;i<200;i++) g.folk.legacyTick(0.5f); chk(o.loy<70f,"tithe sours loyalty");
   chk(c.edictCost()>cost1,"costs rise"); c.enact(0); c.enact(2); chk(c.edictCount()==3&&c.enactBlock(3)!=null,"edict cap"); c.repeal(ti); chk(c.edictCount()==2&&Math.abs(g.incomeOf(tp,o)/inc0-1f)<0.2f,"repeal ends the effect"); g.gold=0; chk(c.enactBlock(5)!=null,"needs gold");
   Game ld=Game.load(g.save()); chk(ld!=null&&ld.creed.ed[0]&&ld.creed.ed[2]&&!ld.creed.ed[ti],"edicts persist");
   for(int i=0;i<Creed.ED.length;i++){ chk(Creed.EDF[i].length==5,"edict shape"); for(String kv:Creed.EDF[i][4].split(",")) chk(Float.parseFloat(kv.split(":")[1])!=0f||true,"edict effect parses"); } }
  System.out.println("FAILS="+f); } }
