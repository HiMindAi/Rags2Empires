import com.ragsempire.*; import java.util.*;
public class Calib {
  static World.Poi findCamp(Game g,int type,int minLvl,int maxLvl){ for(int i=-12;i<=12;i++)for(int j=-12;j<=12;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.name!=null&&p.type==type&&p.level>=minLvl&&p.level<=maxLvl&&p.dist(0,0)>150) return p; } return null; }
  // returns {won(0/1), survivorsFrac}
  static float[] trial(long seed,World.Poi camp0,int n,int level,boolean real,int cls){
    Game g=Game.newGame(seed); g.gold=1e9>0?99999:0; World.Poi camp=g.world.poiOfRegion(camp0.rx,camp0.rz);
    Game.Team a=g.newTeam("A"); a.x=camp.x-40; a.z=camp.z; a.real=false; for(int i=0;i<n;i++){ Game.Unit s=g.makeSoldier(cls==0?1+i%3:cls,level,a.x,a.z); g.addToTeam(a,s); }
    Game.Unit me=g.active; Game.Team pt=me.team;
    if(real){ me.x=camp.x-70; me.z=camp.z; pt.x=me.x; pt.z=me.z; } else { me.x=camp.x-400; me.z=camp.z; pt.x=me.x; pt.z=me.z; }
    me.y=g.world.height(me.x,me.z); g.command=false; g.orderAttack(a,camp);
    int n0=a.members.size(); float t=0; while(t<600&&!g.isOwned(camp)){ g.update(0.05f); t+=0.05f; if(a.members.isEmpty()) break; }
    int alive=0; for(Game.Unit u:a.members) if(!u.dead) alive++; boolean fought=g.isOwned(camp)||alive<n0; return new float[]{g.isOwned(camp)?1:0,(float)alive/n0,fought?1:0};
  }
  public static void main(String[] x){
    Game g0=Game.newGame(7L);
    int[][] cfg={{1,1},{1,2},{3,4},{6,8}};
    for(int type:new int[]{World.T_CAMP,World.T_RUIN,World.T_FORT}){
      for(int lv=1;lv<=12;lv+=(lv<4?3:4)){ World.Poi c=findCamp(g0,type,lv,lv+2); if(c==null) continue; float gp=g0.garrisonPower(c);
        for(int n:new int[]{6,12,20}) for(int sl:new int[]{c.level,c.level+4}){
          float[] ab=new float[3],re=new float[3]; int R=3; for(int k=0;k<R;k++){ float[] q=trial(5+k,c,n,sl,false,0),w=trial(5+k,c,n,sl,true,0); for(int m=0;m<3;m++){ ab[m]+=q[m]/R; re[m]+=w[m]/R; } } if(ab[2]<0.5f&&re[2]<0.5f) continue; Game gg=Game.newGame(1L); Game.Team tt=gg.newTeam("t"); for(int i=0;i<n;i++) gg.addToTeam(tt,gg.makeSoldier(1+i%3,sl,0,0)); float ratio=gg.teamPower(tt)/gg.garrisonPower(c);
          System.out.printf("%-12s clvl=%2d n=%2d slvl=%2d ratio=%5.2f | abstract win=%.2f surv=%.2f | real win=%.2f surv=%.2f%n",World.TYPE_NAME[c.type],c.level,n,sl,ratio,ab[0],ab[1],re[0],re[1]); } } }
  }
}
