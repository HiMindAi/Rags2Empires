package com.ragsempire;
import java.util.*;
public class MatTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] a){
    // yields: every land biome produces something; scale by type
    for(int b=1;b<=13;b++){ float s=0; for(int i=0;i<4;i++) s+=Game.YF[b][i]; chk(s>0,"biome "+b+" yields nothing"); }
    Game g=Game.newGame(7); g.gold=100000; World.Poi home=g.world.poiOfRegion(0,0); g.claimByGold(home); Game.Own o=g.owned.get(home.id);
    float[] y=g.yieldOf(home,o); float tot=y[0]+y[1]+y[2]+y[3]; chk(tot>0,"home yield zero"); System.out.println("home "+home.name+" biome="+Terrain.name(home.biome)+" yield/min F"+y[0]+" T"+y[1]+" S"+y[2]+" I"+y[3]);
    // production
    float before=g.mat[1]+g.mat[2]+g.mat[3]+g.mat[0]; g.active.hp=g.active.maxhp; for(int i=0;i<1200;i++){ g.update(0.05f); g.active.hp=g.active.maxhp; } // 60s
    float after=g.mat[1]+g.mat[2]+g.mat[3]+g.mat[0]; chk(after>before,"no production in 60s"); System.out.println("mat total "+before+" -> "+after+" rate="+Arrays.toString(g.matRate));
    // workshop boosts
    float y0=g.yieldOf(home,o)[0]+g.yieldOf(home,o)[1]+g.yieldOf(home,o)[2]+g.yieldOf(home,o)[3]; for(int i=0;i<4;i++) g.mat[i]=500; chk(g.upgrade(home,4),"workshop upgrade failed with mats"); float y1=0; for(float v:g.yieldOf(home,o)) y1+=v; chk(y1>y0*1.25f,"workshop no boost");
    // upgrade blocked without mats
    for(int i=0;i<4;i++) g.mat[i]=0; int w=o.walls; chk(!g.upgrade(home,0)&&o.walls==w,"upgrade succeeded without mats");
    int gold=g.gold; g.mat[1]=100; g.mat[2]=100; chk(g.upgrade(home,0)&&o.walls==w+1,"walls upgrade failed"); chk(g.mat[2]<100&&g.gold<gold,"upgrade did not charge");
    // recruit troop needs mats
    for(int i=0;i<4;i++) g.mat[i]=0; chk(!g.recruitTroop(home,1),"recruit without mats"); g.mat[0]=50; g.mat[3]=50; chk(g.recruitTroop(home,1),"recruit with mats failed");
    // trade
    for(int i=0;i<4;i++) g.mat[i]=100; int g0=g.gold; chk(g.sellMat(3,10)&&g.gold>g0&&g.mat[3]==90,"sell"); int g1=g.gold; chk(g.buyMat(3,10)&&g.gold<g1,"buy"); chk(g.sellPrice(3,10)<g.buyPrice(3,10),"no trade spread");
    g.gold=0; chk(!g.buyMat(0,10),"bought with no gold"); g.mat[0]=g.matCap(); g.gold=99999; chk(!g.buyMat(0,10),"bought over cap");
    // cap
    g.mat[0]=g.matCap()-1; g.giveMat(new float[]{500,0,0,0}); chk(g.mat[0]<=g.matCap()+0.01f,"cap exceeded"); 
    // famine: army with no food
    Game g2=Game.newGame(8); g2.gold=100000; g2.claimByGold(g2.world.poiOfRegion(0,0)); g2.recruit(g2.recruitOffers(g2.world.poiOfRegion(0,0))[0]); for(int i=0;i<4;i++) g2.mat[i]=60; for(int i=0;i<g2.squadCap(g2.active);i++){ chk(g2.hireSoldier(g2.active),"hire "+i); } 
    int sol=g2.active.team.soldiers(); chk(sol>0,"no soldiers"); g2.mat[0]=0; for(Game.Own q:g2.owned.values()) q.troops[1]=3; int stock0=0; for(Game.Own q:g2.owned.values()) stock0+=q.stock();
    float hp0=0; for(Game.Unit m:g2.active.team.members) if(m.kind==1) hp0+=m.hp/m.maxhp;
    for(int i=0;i<20*400;i++){ g2.update(0.05f); g2.active.hp=g2.active.maxhp; if(i%20==0) g2.units.removeIf(o2->o2.kind==2); }
    float hp1=0; int n1=0; for(Game.Unit m:g2.active.team.members) if(m.kind==1&&!m.dead){ hp1+=m.hp/m.maxhp; n1++; }
    int stock1=0; for(Game.Own q:g2.owned.values()) stock1+=q.stock();
    System.out.println("famine: starving="+g2.starving+" food="+g2.mat[0]+" hpSum "+hp0+"->"+hp1+" stock "+stock0+"->"+stock1);
    chk(n1>0&&hp1<hp0,"soldiers not weakened by famine (n1="+n1+")"); chk(g2.starving||g2.mat[0]>0,"no famine state"); chk(stock1<stock0||g2.mat[0]>0,"no desertion"); 
    // feeding recovers
    g2.mat[0]=500; g2.update(0.05f); g2.update(0.05f); chk(!g2.starving,"famine did not clear");
    // save/load roundtrip
    Game g3=Game.newGame(9); g3.gold=50000; World.Poi h3=g3.world.poiOfRegion(0,0); g3.claimByGold(h3); g3.mat[0]=123; g3.mat[1]=45; g3.mat[2]=67; g3.mat[3]=89; g3.owned.get(h3.id).workshop=2; Game g4=Game.load(g3.save());
    chk(g4!=null&&Math.abs(g4.mat[0]-123)<1&&Math.abs(g4.mat[3]-89)<1&&g4.owned.get(h3.id).workshop==2,"save/load mats");
    // costs scale
    chk(g.matCost(3,2)[2]>g.matCost(3,0)[2],"cost not scaling");
    // crown needs mats
    Game g5=Game.newGame(10); g5.gold=10000000; for(int r=-3;r<=3&&g5.ownedCount()<7;r++) for(int q=-3;q<=3&&g5.ownedCount()<7;q++){ World.Poi p=g5.world.poiOfRegion(r,q); if(p!=null&&p.name!=null&&(p.type==World.T_TOWN||p.type==World.T_VILLAGE)) g5.claimByGold(p); }
    for(Game.Own q:g5.owned.values()){ q.keep=1; break; } for(int i=0;i<4;i++) g5.mat[i]=0; chk(!g5.canCrown(),"crown w/o mats"); for(int i=0;i<4;i++) g5.mat[i]=g5.matCap(); chk(g5.ownedCount()<6||g5.canCrown(),"crown blocked with mats owned="+g5.ownedCount());
    System.out.println("FAILS="+fails);
  } }
