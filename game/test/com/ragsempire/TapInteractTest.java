package com.ragsempire;
import java.lang.reflect.*; import android.graphics.*; import android.view.MotionEvent;
public class TapInteractTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static void tap(HudView hv,float x,float y){ MotionEvent e=new MotionEvent(); e.n=1; e.ids[0]=0; e.xs[0]=x; e.ys[0]=y; e.idx=0; e.act=MotionEvent.ACTION_DOWN; hv.onTouchEvent(e); e=new MotionEvent(); e.n=1; e.ids[0]=0; e.xs[0]=x; e.ys[0]=y; e.idx=0; e.act=MotionEvent.ACTION_UP; hv.onTouchEvent(e); }
 static String regInfo(Object r){ try{ Field f=r.getClass().getDeclaredField("r"); f.setAccessible(true); android.graphics.RectF q=(android.graphics.RectF)f.get(r); Field c=r.getClass().getDeclaredField("click"); c.setAccessible(true); return q.left+","+q.top+","+q.right+","+q.bottom+" click="+(c.get(r)!=null); }catch(Exception e){ return e.toString(); } }
 public static void main(String[] x) throws Exception {
  // ---- game logic: resource node ----
  Game g=Game.newGame(5); for(Game.Unit u:new java.util.ArrayList<>(g.units)) if(u.kind==2) u.dead=true; Game.Unit a=g.active;
  World.Feature node=null; int cx=(int)Math.floor(a.x/World.CH),cz=(int)Math.floor(a.z/World.CH);
  for(int i=-1;i<=1&&node==null;i++) for(int j=-1;j<=1&&node==null;j++){ World.Feature[] fs=g.world.features(cx+i,cz+j); if(fs==null) continue; for(World.Feature q:fs) if(q!=null&&Game.harvestable(q.kind)&&g.world.walkable(q.x,q.z)&&!g.world.inBasin(q.x,q.z,8f)&&Math.hypot(q.x-a.x,q.z-a.z)>6&&Math.hypot(q.x-a.x,q.z-a.z)<30){ node=q; break; } }
  chk(node!=null,"found a node"); if(node!=null){
   Object[] pk=g.pickTap(node.x,node.z,node.x,node.z); chk(pk!=null&&((Integer)pk[0])>=1,"pickTap hits something at node ("+(pk==null?null:pk[0])+")");
   final boolean[] done={false}; g.walkTo(node.x,node.z,null,1.7f,()->done[0]=true); chk(g.walkT>0,"walking started");
   float d0=(float)Math.hypot(node.x-a.x,node.z-a.z); for(int i=0;i<600&&g.walkDone==null&&g.walkT>0;i++) g.update(0.05f);
   chk(g.walkDone!=null,"arrived and queued the action (dist "+Math.hypot(node.x-a.x,node.z-a.z)+" from "+d0+")"); if(g.walkDone!=null){ g.walkDone.run(); chk(done[0],"action ran"); }
   // joystick input cancels
   g.walkDone=null; a.x=node.x-15; a.z=node.z; g.walkTo(node.x,node.z,null,1.7f,()->{}); g.update(0.05f); chk(g.walkT>0,"still walking"); g.inX=1f; g.update(0.05f); chk(g.walkT<=0,"joystick cancels walk"); g.inX=0f; }
  // already in range runs immediately
  g.walkDone=null; g.walkTo(a.x,a.z,null,2f,()->{}); chk(g.walkDone!=null,"in-range tap acts at once"); g.walkDone=null;
  // ---- towns and townsfolk ----
  { Game g3=UiFuzz.richGame(9); for(Game.Unit u:new java.util.ArrayList<>(g3.units)) if(u.kind==2) u.dead=true; World.Poi home=g3.world.poiOfRegion(0,0); g3.active.x=home.x+6; g3.active.z=home.z+6; g3.update(0.05f);
    java.util.ArrayList<Game.Unit> figs=g3.folk.figures(g3.active.x,g3.active.z,45f); chk(figs.size()>0,"townsfolk figures exist near a home town ("+figs.size()+")");
    if(figs.size()>0){ Game.Unit fu=figs.get(0); Object[] pk=g3.pickTap(fu.x,fu.z,fu.x,fu.z); chk(pk!=null&&((Integer)pk[0])==1,"tapping a townsperson picks the NPC ("+(pk==null?null:pk[0])+")"); chk(g3.folk.homeOf(g3.folk.npcOf(fu))!=null||g3.world.nearestPoi(fu.x,fu.z,60f)!=null,"NPC resolves to a town"); }
    Object[] pp=g3.pickTap(home.x,home.z,home.x,home.z); chk(pp!=null,"tapping a town picks something"); }
  // ---- full HUD path: tap a foe on screen ----
  HudView.Host host=new HudView.Host(){ public void newGame(){} public void continueGame(){} public boolean hasSave(){ return true; } public void saveNow(){} public void toTitle(){} public void launchAtlas(){} };
  Renderer rend=new Renderer(); rend.onSurfaceCreated(null,null); rend.onSurfaceChanged(null,1280,640); HudView hv=new HudView(new android.content.Context(),rend,host); hv.w=1280; hv.h=640;
  Method mOnDraw=HudView.class.getDeclaredMethod("onDraw",Canvas.class); mOnDraw.setAccessible(true); Canvas cv=new Canvas();
  Game g2=UiFuzz.richGame(7); for(Game.Unit u:new java.util.ArrayList<>(g2.units)) if(u.kind==2) u.dead=true; hv.game=g2; rend.game=g2; rend.titleMode=false; hv.screen=HudView.S_NONE;
  Renderer.HudData hd=new Renderer.HudData(); hd.mini=new int[1600]; hd.mw=40;hd.mh=40; hd.mScale=6; rend.hud=hd;
  for(int i=0;i<5;i++){ synchronized(g2){ g2.update(0.05f); } rend.onDrawFrame(null); mOnDraw.invoke(hv,cv); }
  float[] gp=rend.screenToGround(800,380,g2.active.y); chk(gp!=null,"screenToGround works");
  Game.Unit foe=g2.makeFoe(Defs.BANDIT,3,gp[0],gp[1]); foe.hp=foe.maxhp=9999; g2.units.add(foe);
  System.out.println("screen="+hv.screen+" cmd="+g2.command+" foe at "+foe.x+","+foe.z+" me "+g2.active.x+","+g2.active.z+" reg="+regInfo(hv.hit(800,380))); tap(hv,800,380); chk(g2.walkT>0||g2.walkDone!=null,"tap on foe starts walking ("+g2.walkT+")");
  float d0=(float)Math.hypot(foe.x-g2.active.x,foe.z-g2.active.z); for(int i=0;i<300&&g2.walkT>0;i++){ synchronized(g2){ foe.stun=5f; g2.update(0.05f); } if(i%5==0) mOnDraw.invoke(hv,cv); }
  chk((float)Math.hypot(foe.x-g2.active.x,foe.z-g2.active.z)<d0||d0<3,"hero closed distance");
  for(int i=0;i<4;i++){ synchronized(g2){ g2.update(0.05f); } mOnDraw.invoke(hv,cv); }
  // tapping empty ground does nothing bad
  foe.dead=true; tap(hv,300,500); tap(hv,1200,60); g2.update(0.05f);
  System.out.println("TapInteractTest FAILS="+f); }
}
