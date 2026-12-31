package com.ragsempire;
import java.lang.reflect.*; import java.util.*; import android.graphics.*;
/** v183: HUD buttons must stay on screen and never overlap in any orientation / device size. */
public class HudLayoutTest {
  static String f(RectF r){ return "["+(int)r.left+","+(int)r.top+" "+(int)r.right+","+(int)r.bottom+"]"; }
  static int[] allScreens(){ int[] r=new int[44]; int n=0; r[n++]=0; for(int i=2;i<=46;i++){ if(i==HudView.S_HELP||i==HudView.S_DILEMMA||i==HudView.S_MERCHANT) continue; r[n++]=i; } return java.util.Arrays.copyOf(r,n); }
  static boolean in(RectF o,RectF i){ return i.left>=o.left-1&&i.right<=o.right+1&&i.top>=o.top-1&&i.bottom<=o.bottom+1; }
  public static void main(String[] a) throws Exception {
    HudView.Host host=new HudView.Host(){ public void newGame(){} public void continueGame(){} public boolean hasSave(){ return true; } public void saveNow(){} public void toTitle(){} public void launchAtlas(){} };
    Renderer rend=new Renderer(); android.content.Context ctx=new android.content.Context(); HudView hv=new HudView(ctx,rend,host);
    Field fRegs=HudView.class.getDeclaredField("regs"); fRegs.setAccessible(true); Class<?> regC=Class.forName("com.ragsempire.HudView$Reg"); Field fr=regC.getDeclaredField("r"); fr.setAccessible(true);
    Method mOnDraw=HudView.class.getDeclaredMethod("onDraw",Canvas.class); mOnDraw.setAccessible(true); Method mOpen=HudView.class.getDeclaredMethod("open",int.class); mOpen.setAccessible(true);
    Canvas cv=new Canvas(); int fails=0,checked=0;
    int[][] sizes={{1280,720},{2400,1080},{1600,720},{1080,2400},{720,1600},{1600,2560},{2560,1600},{1080,1920}};
    for(int scr: allScreens()) for(int variant=0;variant<(scr==0?4:1);variant++) for(int[] sz:sizes){
      Game g=UiFuzz.richGame(30+variant); hv.game=g; rend.game=g; rend.titleMode=false; hv.w=sz[0]; hv.h=sz[1];
      synchronized(g){ g.sea.qStage=3; g.sea.hasFlagship=true; if(variant>=1){ g.active.mount=1; g.active.sneak=variant==2; } if(variant==3){ g.command=false; } }
      { Field fh=HudView.class.getDeclaredField("hubPoi"); fh.setAccessible(true); fh.set(hv,g.world.poiOfRegion(0,0)); } mOpen.invoke(hv,scr); if(hv.screen!=scr) System.out.println("NOTE screen "+scr+" bounced to "+hv.screen);
      Renderer.HudData hd=new Renderer.HudData(); hd.mini=new int[1600]; hd.mw=40;hd.mh=40; hd.mScale=6; hd.miniCx=g.active.x; hd.miniCz=g.active.z; rend.hud=hd;
      hv.offscreen=0; mOnDraw.invoke(hv,cv); hv.offscreen=0; mOnDraw.invoke(hv,cv); if(hv.offscreen>0){ fails++; System.out.println("CLIPPED scr"+scr+" "+sz[0]+"x"+sz[1]+" v"+variant+" n="+hv.offscreen+" e.g. "+hv.offWhat); }
      ArrayList<?> regs=new ArrayList<>((ArrayList<?>)fRegs.get(hv)); ArrayList<RectF> rs=new ArrayList<>();
      for(Object o:regs) rs.add((RectF)fr.get(o));
      for(int i=0;i<rs.size();i++){ RectF x=rs.get(i); checked++;
        if(x.left<-1||x.top<-1||x.right>sz[0]+1||x.bottom>sz[1]+1){ fails++; System.out.println("OFFSCREEN scr"+scr+" "+sz[0]+"x"+sz[1]+" v"+variant+" "+f(x)); }
        for(int j=i+1;j<rs.size();j++){ RectF y=rs.get(j); float ox=Math.min(x.right,y.right)-Math.max(x.left,y.left), oy=Math.min(x.bottom,y.bottom)-Math.max(x.top,y.top);
          boolean rx=Math.abs(x.width()-x.height())<2&&Math.abs(y.width()-y.height())<2; boolean bad; if(rx){ float dxx=x.centerX()-y.centerX(),dyy=x.centerY()-y.centerY(); bad=Math.sqrt(dxx*dxx+dyy*dyy)<(x.width()+y.width())/2-3; } else bad=ox>6&&oy>6&&!(in(x,y)||in(y,x)); if(bad){ fails++; System.out.println("OVERLAP scr"+scr+" "+sz[0]+"x"+sz[1]+" v"+variant+" "+f(x)+" vs "+f(y)); } } }
    }
    for(int tab=1;tab<=2;tab++) for(int[] sz:sizes){ Game g=UiFuzz.richGame(50+tab); hv.game=g; rend.game=g; hv.w=sz[0]; hv.h=sz[1]; Field ft=HudView.class.getDeclaredField("shopTab"); ft.setAccessible(true); Field fh=HudView.class.getDeclaredField("hubPoi"); fh.setAccessible(true); fh.set(hv,g.world.poiOfRegion(0,0)); mOpen.invoke(hv,HudView.S_SHOP); ft.set(hv,tab);
      Renderer.HudData hd=new Renderer.HudData(); hd.mini=new int[1600]; hd.mw=40;hd.mh=40; hd.mScale=6; rend.hud=hd; hv.offscreen=0; mOnDraw.invoke(hv,cv); hv.offscreen=0; mOnDraw.invoke(hv,cv); checked++; if(hv.offscreen>0){ fails++; System.out.println("CLIPPED shop tab"+tab+" "+sz[0]+"x"+sz[1]+" e.g. "+hv.offWhat); } }
    System.out.println("HudLayoutTest checked="+checked+" FAILS="+fails);
  }
}
