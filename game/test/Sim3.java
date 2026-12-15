import com.ragsempire.*; import java.util.*;
public class Sim3 { public static void main(String[] a){
  Game g=Game.newGame(4242L); g.gold=99999; g.command=true; World.Poi home=g.world.poiOfRegion(0,0); g.claimByGold(home); for(int q=0;q<4;q++) g.mat[q]=1e6f; g.owned.get(home.id).keep=0; for(int i=0;i<3;i++) g.upgrade(home,1);
  for(int i=0;i<30;i++) g.recruitTroop(home,1+i%3);
  World.Poi tgt=null; for(int i=-4;i<=4&&tgt==null;i++)for(int j=-4;j<=4;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.name!=null&&p.type==World.T_CAMP&&p.level>=1&&p.dist(26,26)>100){ tgt=p; break; } }
  Game.Team army=g.formArmy(home); g.recruit(g.recruitOffers(home)[1]); Game.Unit hero=g.roster.get(1); g.heroOwnTeam(hero); g.mergeTeams(army,hero.team);
  // put the player's own hero 55m from the camp so the garrison spawns and fighting is real
  Game.Unit me=g.roster.get(0); me.x=tgt.x-55; me.z=tgt.z; g.playerTeam().x=me.x; g.playerTeam().z=me.z; me.y=g.world.height(me.x,me.z);
  g.orderAttack(hero.team,tgt); boolean sawReal=false,sawGarrison=false; float t=0; boolean took=false;
  while(t<900&&!g.isOwned(tgt)){ for(int i=0;i<20;i++){ g.update(0.05f); t+=0.05f; }
    if(hero.team.real) sawReal=true; if(((int)t)%100==0) System.out.println("t="+(int)t+" team=("+(int)hero.team.x+","+(int)hero.team.z+") real="+hero.team.real+" tgt=("+(int)tgt.x+","+(int)tgt.z+") active=("+(int)g.active.x+","+(int)g.active.z+")"); if(g.garrisons.get(tgt.id)!=null) sawGarrison=true;
    if(!took&&g.garrisons.get(tgt.id)!=null&&hero.team.real&&dist(hero.team.x,hero.team.z,tgt.x,tgt.z)<25){ g.takeControl(hero.team); took=true; { float dx=tgt.x-g.active.x,dz=tgt.z-g.active.z,dd=(float)Math.sqrt(dx*dx+dz*dz); if(dd>12f){ g.active.x+=dx/dd*(dd-12f); g.active.z+=dz/dd*(dd-12f); g.active.y=g.world.height(g.active.x,g.active.z); } } System.out.println("intercept: controlling "+g.active.name+" t="+(int)t); g.command=true; } }
  System.out.println("captured="+g.isOwned(tgt)+" t="+(int)t+" sawReal="+sawReal+" sawGarrison="+sawGarrison+" troopsLeft="+hero.team.soldiers()+" heroHp="+(int)hero.hp+"/"+(int)hero.maxhp+" kills="+g.kills+" order="+Game.ORDER_NAME[hero.team.order]);
}
static float dist(float a,float b,float c,float d){ return (float)Math.hypot(a-c,b-d);} }
