package com.ragsempire;
import java.util.*;
public class BountyTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] x){
    Game g=Game.newGame(61); Game.Unit h=g.active; h.maxhp=h.hp=1e7f; World.Poi P=null; for(int i=-3;i<=3&&P==null;i++)for(int j=-3;j<=3;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.id!=null&&p.name!=null&&!World.isLair(p)){ P=p; break; } }
    ArrayList<Game.Bounty> bd=g.boardFor(P); chk(bd.size()==3,"board size"); ArrayList<Game.Bounty> bd2=g.boardFor(P); chk(bd.get(0).key.equals(bd2.get(0).key)&&bd.get(0).title.equals(bd2.get(0).title),"board not deterministic");
    Game.Bounty sl=null,wt=null; for(Game.Bounty b:bd){ if(b.type==0) sl=b; else wt=b; } chk(sl!=null&&wt!=null,"need both kinds");
    chk(g.acceptBounty(sl)&&g.acceptBounty(wt),"accept"); chk(!g.acceptBounty(sl),"double accept"); chk(g.boardFor(P).size()==1,"accepted still offered"); chk(g.acceptBounty(g.boardFor(P).get(0)),"third"); 
    // fill to cap: 4th refused
    g.playTime+=700; ArrayList<Game.Bounty> nb=g.boardFor(P); chk(!nb.isEmpty()&&!g.acceptBounty(nb.get(0)),"cap 3");
    // slay progress
    for(int i=0;i<sl.need;i++){ Game.Unit f=g.makeFoe(sl.cls,2,h.x+3,h.z); g.units.add(f); g.hurt(h,f,1e6f,1,false); } chk(sl.done&&sl.prog>=sl.need,"slay not done "+sl.prog+"/"+sl.need);
    // siege/march foes do not count
    // wanted spawns near, killing completes
    chk(wt.boss==null,"boss early"); h.x=wt.wx-40; h.z=wt.wz; h.y=g.world.height(h.x,h.z); g.update(0.05f); chk(wt.boss!=null&&wt.boss.boss&&!wt.boss.dead,"boss not spawned"); chk(wt.boss.name!=null&&!wt.boss.name.startsWith("WANTED"),"boss name");
    Game.Unit bs=wt.boss; g.hurt(h,bs,1e9f,1,false); if(!bs.dead){ bs.hp=1; g.hurt(h,bs,1e9f,1,false); } chk(wt.done,"wanted not done");
    int g0=g.gold; chk(g.claimBounty(sl)&&g.gold==g0+sl.reward,"claim"); chk(!g.claimBounty(sl),"double claim");
    // far away boss despawns for open bounty
    Game.Bounty third=null; for(Game.Bounty b:g.bounties) if(!b.done) third=b; if(third!=null&&third.type==1){ h.x=third.wx; h.z=third.wz; g.update(0.05f); Game.Unit tb=third.boss; h.x+=2000; g.update(0.05f); chk(third.boss==null&&(tb==null||tb.dead),"far boss stays"); }
    // abandon
    int n=g.bounties.size(); if(n>0){ g.abandonBounty(g.bounties.get(0)); chk(g.bounties.size()==n-1,"abandon"); }
    { Game g3=Game.newGame(62); chk(g3.renownTier()==0&&g3.bountyCap()==3&&g3.boardFor(P).size()==3,"base tier"); g3.renown=8; chk(g3.renownTier()==2&&g3.boardFor(P).size()==4,"tier2 slot"); g3.renown=16; chk(g3.renownTier()==3&&g3.bountyCap()==4,"tier3 cap"); g3.renown=30; chk(g3.renownTier()==4&&Math.abs(g3.bountyBonus()-1.4f)<1e-4f,"tier4 bonus");
      g3.renown=0; Game.Bounty q=g3.boardFor(P).get(0); g3.acceptBounty(q); q.done=true; int gg=g3.gold; g3.claimBounty(q); chk(g3.renown>=1&&g3.gold==gg+q.reward,"renown on claim"); g3.renown=8; Game.Bounty q2=g3.boardFor(P).get(1); g3.acceptBounty(q2); q2.done=true; gg=g3.gold; g3.claimBounty(q2); chk(g3.gold==gg+(int)(q2.reward*1.2f),"bonus pay"); Game g4=Game.load(g3.save()); chk(g4.renown==g3.renown,"renown not saved"); }
    { Game g5=Game.newGame(63); int h0=g5.hireCost(g5.active),p0=g5.potionCost(),c0=g5.claimCost(P); Item it=Item.gen(new java.util.Random(3),20,1,3); int b0=g5.buyPrice(it); g5.renown=30; chk(g5.hireCost(g5.active)<h0&&g5.potionCost()<p0&&g5.claimCost(P)<c0&&g5.buyPrice(it)<b0,"renown discounts"); chk(Math.abs(g5.renownDisc()-0.88f)<1e-4f,"disc value"); }
    // save/load
    String js=g.save(); Game g2=Game.load(js); chk(g2.bounties.size()==g.bounties.size(),"bounties not saved"); chk(g2.bountyKeys.equals(g.bountyKeys),"keys not saved"); chk(g2.boardFor(P).size()==g.boardFor(P).size(),"board differs after load");
    System.out.println("FAILS="+fails); }
}
