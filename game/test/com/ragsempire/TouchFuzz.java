package com.ragsempire;
import java.lang.reflect.*; import java.util.*; import android.graphics.*; import android.view.MotionEvent;
/** random multi-touch gesture storms (down/move/up/cancel, pinch, stray ids) through onTouchEvent on every screen and size */
public class TouchFuzz { static int errors=0;
  public static void main(String[] a) throws Exception {
    HudView.Host host=new HudView.Host(){ public void newGame(){} public void continueGame(){} public boolean hasSave(){ return true; } public void saveNow(){} public void toTitle(){} public void launchAtlas(){} };
    Renderer rend=new Renderer(); HudView hv=new HudView(new android.content.Context(),rend,host);
    Method mOnDraw=HudView.class.getDeclaredMethod("onDraw",Canvas.class); mOnDraw.setAccessible(true); Method mOpen=HudView.class.getDeclaredMethod("open",int.class); mOpen.setAccessible(true);
    Canvas cv=new Canvas(); Random r=new Random(99); int events=0; int[][] sizes={{1280,640},{1080,2400},{1600,2560},{720,1600}};
    for(int round=0;round<8;round++){ Game g=UiFuzz.richGame(40+round); hv.game=g; rend.game=g; rend.titleMode=false; hv.w=sizes[round%4][0]; hv.h=sizes[round%4][1];
      Renderer.HudData hd=new Renderer.HudData(); hd.mini=new int[1600]; hd.mw=40;hd.mh=40; hd.mScale=6; rend.hud=hd;
      int[] screens={0,0,0,HudView.S_PAUSE,HudView.S_INV,HudView.S_ATLAS,HudView.S_JOURNAL,HudView.S_HUB,HudView.S_PARTY,HudView.S_KING};
      for(int step=0;step<1500;step++){
        if(step%150==0){ int sc=screens[r.nextInt(screens.length)]; try{ java.lang.reflect.Field fh=HudView.class.getDeclaredField("hubPoi"); fh.setAccessible(true); fh.set(hv,g.world.poiOfRegion(0,0)); synchronized(g){ g.command=r.nextInt(4)==0; mOpen.invoke(hv,sc); } }catch(Exception e){ err("open",e); } }
        MotionEvent e=new MotionEvent(); int kind=r.nextInt(10); int np=1+r.nextInt(3); e.n=np; for(int i=0;i<np;i++){ e.ids[i]=r.nextInt(4)==0?r.nextInt(9):i; e.xs[i]=r.nextFloat()*hv.w*1.1f-hv.w*0.05f; e.ys[i]=r.nextFloat()*hv.h*1.1f-hv.h*0.05f; } e.idx=r.nextInt(np);
        e.act= kind<2?MotionEvent.ACTION_DOWN: kind<3?MotionEvent.ACTION_POINTER_DOWN: kind<7?MotionEvent.ACTION_MOVE: kind<8?MotionEvent.ACTION_POINTER_UP: kind<9?MotionEvent.ACTION_UP: MotionEvent.ACTION_CANCEL;
        try{ hv.onTouchEvent(e); events++; if(step%3==0) mOnDraw.invoke(hv,cv); if(step%7==0) synchronized(g){ g.update(0.05f); } }catch(InvocationTargetException ex){ err("step "+step+" screen "+hv.screen,ex.getCause()); }catch(Throwable ex){ err("step "+step,ex); }
        if(Float.isNaN(g.active.x)||Float.isNaN(g.inX)||Float.isNaN(g.camYaw)||Float.isNaN(rend.camDist)||rend.camDist<4.4f||rend.camDist>20.1f){ errors++; System.out.println("BAD STATE inX="+g.inX+" cam="+rend.camDist+" yaw="+g.camYaw); break; } } }
    System.out.println("TouchFuzz events="+events+" FAILS="+errors); }
  static void err(String c,Throwable t){ errors++; if(errors<6){ System.out.println("ERR "+c+": "+t); StackTraceElement[] st=t.getStackTrace(); for(int i=0;i<Math.min(4,st.length);i++) System.out.println("   "+st[i]); } }
}
