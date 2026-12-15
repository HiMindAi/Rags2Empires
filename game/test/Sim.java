import com.ragsempire.*; import java.util.*;
public class Sim {
  public static void main(String[] a){
    Game g=Game.newGame(12345L); Game.Unit h=g.active;
    System.out.println("start y="+h.y+" hp="+h.maxhp+" title="+g.title());
    // world sanity
    int pois=0; Map<Integer,Integer> types=new TreeMap<>(); for(int i=-10;i<10;i++)for(int j=-10;j<10;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.name!=null){pois++; types.merge(p.type,1,Integer::sum);} }
    System.out.println("pois in 400 regions: "+pois+" "+types);
    // auto-fight: give player a found dagger, run AI-controlled combat using command mode off and attackHeld
    Random r=new Random(1); g.inv.add(Item.gen(r,1,0,0)); g.equip(h,g.inv.get(0));
    float t=0; int ticks=0;
    while(t<400){ // simple bot: walk to nearest enemy and attack; skills when ready
      Game.Unit tgt=null; float bd=1e9f; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead){ float d=(u.x-h.x)*(u.x-h.x)+(u.z-h.z)*(u.z-h.z); if(d<bd){bd=d;tgt=u;} }
      if(tgt!=null&&bd<30*30){ float dx=tgt.x-h.x,dz=tgt.z-h.z; float L=(float)Math.sqrt(dx*dx+dz*dz); // camYaw=0: forward=(0,-1), right=(1,0)
        g.inX=dx/L; g.inZ=-dz/L; g.attackHeld=bd<9; g.castSkill(h,0); g.castSkill(h,1); }
      else { g.inX=0.6f; g.inZ=-0.6f; g.attackHeld=false; }
      g.camYaw=0; g.update(0.033f); t+=0.033f;
      if(g.active.down&&!g.roster.get(0).down){}
      if(ticks++%3000==0) System.out.printf("t=%.0f lvl=%d hp=%.0f/%.0f gold=%d kills=%d units=%d pos=(%.0f,%.0f)%n",t,h.level,h.hp,h.maxhp,g.gold,g.kills,g.units.size(),h.x,h.z);
      if(h.down){ h.down=false; h.hp=h.maxhp; }
    }
    System.out.printf("END lvl=%d xp=%d gold=%d kills=%d inv=%d title=%s%n",h.level,h.xp,g.gold,g.kills,g.inv.size(),g.title());
    // claim + recruit + squad
    g.gold=100000; World.Poi m=g.world.poiOfRegion(0,0); System.out.println("claim "+m.name+" cost="+g.claimCost(m)+" ok="+g.claimByGold(m));
    System.out.println("recruit "+g.recruit(g.recruitOffers(m)[0])+" roster="+g.roster.size()+" squad hire="+g.hireSoldier(h)+" upg="+g.upgrade(m,0));
    for(int i=0;i<6;i++){ World.Poi p=g.world.poiOfRegion(1+i,0); if(p!=null&&p.name!=null) g.capture(p,true); }
    System.out.println("owned="+g.ownedCount()+" title="+g.title()+" hint="+g.hint());
    String s=g.save(); System.out.println("save bytes="+s.length()); Game g2=Game.load(s); System.out.println("load ok="+(g2!=null)+" roster="+g2.roster.size()+" owned="+g2.ownedCount()+" gold="+g2.gold+" lvl="+g2.active.level);
    // party AI: roster fights alongside
    for(int i=0;i<2000;i++){ g.inX=0.7f; g.inZ=0.7f; g.update(0.033f);} System.out.println("party sim ok, units="+g.units.size()+" raids/log="+g.log);
  }
}
