package com.ragsempire;
import java.util.*;
public class RouteTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static World.Poi[] pair(Game g){ ArrayList<World.Poi> L=new ArrayList<>(); for(int i=-6;i<=6;i++)for(int j=-6;j<=6;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.name!=null&&!World.isLair(p)) L.add(p); } for(World.Poi a:L) for(World.Poi b:L) if(a!=b){ float d=(float)Math.hypot(a.x-b.x,a.z-b.z); if(d>200&&d<700) return new World.Poi[]{a,b}; } return null; }
  static void tick(Game g,float sec){ for(int i=0;i<(int)(sec/0.05f);i++){ g.update(0.05f); g.active.hp=g.active.maxhp; g.active.down=false; g.active.dead=false; } }
  public static void main(String[] x){
    Game g=Game.newGame(66); g.gold=100000; g.active.maxhp=g.active.hp=1e7f; World.Poi[] pr=pair(g); chk(pr!=null,"no nearby pair"); World.Poi a=pr[0],b=pr[1]; g.capture(a,false); chk(!g.canRoute(a,b),"routed to unowned"); g.capture(b,false);
    chk(g.canRoute(a,b),"cannot route"); chk(g.routeCap()>=1,"cap"); int gold0=g.gold; chk(g.openRoute(a,b)&&g.routes.size()==1&&g.gold<gold0,"open route"); chk(!g.canRoute(a,b)&&!g.canRoute(b,a),"duplicate/over-cap route allowed"); chk(g.routeOf(b.id,a.id)!=null,"routeOf symmetric");
    float y0=0,y1=0; { Game g0=Game.newGame(66); g0.gold=100000; g0.capture(a,false); g0.capture(b,false); float[] y=g0.yieldOf(a,g0.owned.get(a.id)); for(float v:y) y0+=v; } { float[] y=g.yieldOf(a,g.owned.get(a.id)); for(float v:y) y1+=v; } chk(y1>y0*1.1f,"route yield bonus "+y0+" -> "+y1);
    chk(g.routesGoldPerMin()>5f,"route gold "+g.routesGoldPerMin()); int before=g.gold; g.active.x=(a.x+b.x)/2; g.active.z=(a.z+b.z)/2; for(Game.Route r:g.routes) r.ambT=1e9f; tick(g,60f); chk(g.gold>before+3,"no route income "+before+"->"+g.gold);
    { Game.Route r0=g.routes.get(0); float[] cq=new float[4]; int n=g.cartCount(r0); chk(n>=1&&n<=4,"cart count"); float mnx=Math.min(a.x,b.x)-1,mxx=Math.max(a.x,b.x)+1,mnz=Math.min(a.z,b.z)-1,mxz=Math.max(a.z,b.z)+1; float px=-1e9f,pz=-1e9f; boolean moved=false;
      for(int t=0;t<40;t++){ g.playTime+=1f; for(int i=0;i<n;i++){ chk(g.cartPos(r0,i,cq),"cartPos"); chk(cq[0]>=mnx&&cq[0]<=mxx&&cq[1]>=mnz&&cq[1]<=mxz,"cart off route"); chk(Math.abs(Math.hypot(cq[2],cq[3])-1)<0.01,"cart dir"); } if(g.cartPos(r0,0,cq)){ if(px>-1e8f&&(Math.abs(cq[0]-px)+Math.abs(cq[1]-pz))>0.5f) moved=true; px=cq[0]; pz=cq[1]; } } chk(moved,"carts static"); }
    // ambush with hero near: bandits spawn, killing them clears
    Game.Route rt=g.routes.get(0); rt.ambT=0; for(int tries=0;tries<30&&rt.ev==null;tries++){ rt.ambT=0; g.update(0.05f); } chk(rt.ev!=null&&rt.ev.guards.size()>=3,"no road ambush"); 
    if(rt.ev!=null){ ArrayList<Game.Unit> bs=new ArrayList<>(rt.ev.guards); chk(g.events.contains(rt.ev),"ev not registered"); float dm=1e9f; for(Game.Unit u:bs) dm=Math.min(dm,(float)Math.hypot(u.x-(a.x+b.x)/2,u.z-(a.z+b.z)/2)); for(Game.Unit u:bs) g.hurt(g.active,u,1e7f,1,false); tick(g,1f); chk(rt.ev==null&&rt.susp<=0&&!g.events.contains(null),"ambush cleared state"); chk(g.routes.size()==1,"route lost after clearing"); }
    // ambush ignored -> suspended, no orphan bandits
    rt.ambT=0; for(int tries=0;tries<30&&rt.ev==null;tries++){ rt.ambT=0; g.update(0.05f); } if(rt.ev!=null){ ArrayList<Game.Unit> bs=new ArrayList<>(rt.ev.guards); rt.ev.ttl=0.01f; for(Game.Unit u:bs){ u.hp=u.maxhp=1e9f; } g.active.x+=0; tick(g,1f); chk(rt.susp>100f&&rt.ev==null,"ignored ambush did not suspend susp="+rt.susp); int orph=0; for(Game.Unit u:bs) if(!u.dead&&u.home!=null&&u.home.startsWith("road:")) orph++; chk(orph==0,"road bandits left leashed "+orph); chk(g.routeBonus(a.id)==0f&&g.routeGoldPerMin(rt)==0f,"suspended route still pays"); }
    // far hero: abstract path doesn't spawn units
    { Game f=Game.newGame(67); f.gold=100000; World.Poi[] p2=pair(f); f.capture(p2[0],false); f.capture(p2[1],false); f.openRoute(p2[0],p2[1]); f.active.x=p2[0].x+3000; f.active.z=p2[0].z; Game.Route r2=f.routes.get(0); int cnt=0; for(int i=0;i<400;i++){ r2.ambT=0; f.update(0.05f); if(r2.ev!=null) cnt++; } chk(cnt==0,"far ambush spawned units"); }
    // save/load keeps routes and suspension
    rt.susp=77f; Game g2=Game.load(g.save()); chk(g2!=null&&g2.routes.size()==1&&g2.routes.get(0).susp>70f&&g2.routes.get(0).a.equals(rt.a),"routes not saved");
    // lose a terminus -> route collapses cleanly
    g.owned.remove(b.id); tick(g,1f); chk(g.routes.isEmpty(),"route survived losing terminus");
    // cap grows with markets
    { Game c=Game.newGame(68); c.gold=1000000; World.Poi[] p3=pair(c); c.capture(p3[0],false); c.capture(p3[1],false); int c0=c.routeCap(); c.owned.get(p3[0].id).market=3; chk(c.routeCap()==c0+3,"cap with markets"); }
    // close route
    { Game c=Game.newGame(69); c.gold=1000000; World.Poi[] p3=pair(c); c.capture(p3[0],false); c.capture(p3[1],false); c.openRoute(p3[0],p3[1]); c.closeRoute(c.routes.get(0)); chk(c.routes.isEmpty()&&c.canRoute(p3[0],p3[1]),"close route"); }
    System.out.println("FAILS="+fails);
  } }
