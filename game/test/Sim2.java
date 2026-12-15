import com.ragsempire.*; import java.util.*;
public class Sim2 {
  static void run(Game g,float secs){ for(float t=0;t<secs;t+=0.05f){ g.inX=0;g.inZ=0; g.update(0.05f);} }
  public static void main(String[] a){
    Game g=Game.newGame(4242L); Game.Unit h=g.active; g.gold=50000; g.command=true; // Atlas-style: AI executes orders
    World.Poi home=g.world.poiOfRegion(0,0); g.claimByGold(home); g.upgrade(home,1); g.upgrade(home,1);
    for(int i=0;i<12;i++){ g.recruitTroop(home,1+i%3); } System.out.println("stock="+g.owned.get(home.id).stock()+" gold="+g.gold);
    // find nearest uncleared camp/fort/ruin
    World.Poi tgt=null; float bd=1e9f; for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p==null||p.name==null||p.type<2) continue; float d=p.dist(home.x,home.z); if(d>120&&d<bd){bd=d;tgt=p;} }
    System.out.println("target "+tgt.name+" "+World.TYPE_NAME[tgt.type]+" lvl "+tgt.level+" dist "+(int)bd+" garrisonPower="+(long)g.garrisonPower(tgt));
    Game.Team army=g.formArmy(home); System.out.println("army "+army.name+" members="+army.members.size()+" power="+(long)g.teamPower(army));
    // give the army hero leader: recruit a hero & make him lead own team, then merge troops
    g.recruit(g.recruitOffers(home)[0]); Game.Unit h2=g.roster.get(1); System.out.println("hero2 team="+h2.team.name+" same as player team="+(h2.team==g.playerTeam()));
    g.heroOwnTeam(h2); System.out.println("hero2 own team="+h2.team.name+" teams="+g.teams.size());
    g.mergeTeams(army,h2.team); System.out.println("h2 team troops="+h2.team.soldiers()+" real="+h2.team.real);
    g.orderAttack(h2.team,tgt); run(g,5); System.out.println("after 5s order="+Game.ORDER_NAME[h2.team.order]+" pos=("+(int)h2.team.x+","+(int)h2.team.z+")");
    // player (active) stays at home; run until order resolves
    float t=0; while(t<600&&h2.team.order==Game.O_ATTACK){ run(g,1); t++; }
    System.out.println("t="+t+"s order="+Game.ORDER_NAME[h2.team.order]+" owned="+g.ownedCount()+" owned target="+g.isOwned(tgt)+" troops left="+h2.team.soldiers()+" real="+h2.team.real+" log="+g.log);
    // intercept: take control
    g.takeControl(h2.team); System.out.println("active now "+g.active.name+" at ("+(int)g.active.x+","+(int)g.active.z+") home team real="+g.roster.get(0).team.real+" units="+g.units.size());
    g.assignHero(g.roster.get(0),g.active.team); run(g,2); System.out.println("hero0 assigned: order="+Game.ORDER_NAME[g.roster.get(0).team.order]);
    // march JOIN back
    g.command=true; run(g,1);
    String s=g.save(); Game g2=Game.load(s); System.out.println("save="+s.length()+"B load="+(g2!=null)+" teams="+g2.teams.size()+" explored="+g2.explored.size()+" owned="+g2.ownedCount());
    for(int i=0;i<400;i++){ g2.inX=0.5f; g2.inZ=0.5f; g2.update(0.05f);} System.out.println("loaded game runs; units="+g2.units.size());
    // direct-control sanity: joystick cancels order
    g2.command=false; Game.Team pt=g2.playerTeam(); g2.orderMove(pt,g2.active.x+50,g2.active.z); g2.inX=1; for(int i=0;i<10;i++) g2.update(0.05f); System.out.println("joystick cancels order -> "+Game.ORDER_NAME[pt.order]);
    // lost-battle path
    Game g3=Game.newGame(1L); Game.Team t3=g3.playerTeam(); World.Poi hard=null; for(int i=-8;i<=8&&hard==null;i++)for(int j=-8;j<=8;j++){ World.Poi p=g3.world.poiOfRegion(i,j); if(p!=null&&p.name!=null&&p.type==World.T_FORT&&p.level>=6){hard=p;break;} }
    g3.resolveAbstractBattle(t3,hard); System.out.println("lost battle: hero down="+g3.active.down+" log="+g3.log);
  }
}
