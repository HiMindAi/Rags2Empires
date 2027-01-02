package com.ragsempire;
import java.lang.reflect.*; import java.util.*; import android.graphics.*; import javax.imageio.ImageIO; import java.io.File;
/** Dev tool: draws real HUD screens to PNG. args: W H density outDir screen... (0 = in-game HUD) */
public class Shots { public static void main(String[] a) throws Exception { System.setProperty("java.awt.headless","true"); Art.src=pp->new java.io.FileInputStream("/home/claude/rpg/art_out/"+pp.substring(4));
  int W=Integer.parseInt(a[0]),H=Integer.parseInt(a[1]); float den=Float.parseFloat(a[2]); String out=a[3]; new File(out).mkdirs();
  android.content.Context ctx=new android.content.Context(); ctx.getResources().getDisplayMetrics().density=den;
  HudView.Host host=new HudView.Host(){ public void newGame(){} public void continueGame(){} public boolean hasSave(){ return true; } public void saveNow(){} public void toTitle(){} public void launchAtlas(){} };
  Renderer rend=new Renderer(); HudView hv=new HudView(ctx,rend,host); Method mOnDraw=HudView.class.getDeclaredMethod("onDraw",Canvas.class); mOnDraw.setAccessible(true); Method mOpen=HudView.class.getDeclaredMethod("open",int.class); mOpen.setAccessible(true);
  for(int i=4;i<a.length;i++){ int scr=Integer.parseInt(a[i]); Game g=UiFuzz.richGame(31); hv.game=g; rend.game=g; rend.titleMode=false; hv.w=W; hv.h=H;
    synchronized(g){ g.sea.qStage=3; } Field fh=HudView.class.getDeclaredField("hubPoi"); fh.setAccessible(true); fh.set(hv,g.world.poiOfRegion(0,0)); mOpen.invoke(hv,scr);
    Renderer.HudData hd=new Renderer.HudData(); hd.mini=new int[1600]; for(int k=0;k<1600;k++) hd.mini[k]=0xff000000|(60+(k*7)%50)<<16|(110+(k*3)%60)<<8|60; hd.mw=40;hd.mh=40; hd.mScale=6; hd.miniCx=g.active.x; hd.miniCz=g.active.z; rend.hud=hd;
    Canvas cv=new Canvas(W,H); java.awt.Graphics2D gg=cv.img.createGraphics(); gg.setPaint(new java.awt.GradientPaint(0,0,new java.awt.Color(0x7fb8e8),0,H,new java.awt.Color(0xc9a25c))); gg.fillRect(0,0,W,H); gg.dispose();
    mOnDraw.invoke(hv,new Canvas()); cv=new Canvas(W,H); gg=cv.img.createGraphics(); gg.setPaint(new java.awt.GradientPaint(0,0,new java.awt.Color(0x7fb8e8),0,H,new java.awt.Color(0xc9a25c))); gg.fillRect(0,0,W,H); gg.dispose(); mOnDraw.invoke(hv,cv);
    File f=new File(out,"s"+scr+"_"+W+"x"+H+".png"); ImageIO.write(cv.img,"png",f); System.out.println(f); } } }
