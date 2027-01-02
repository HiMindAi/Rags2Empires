package com.ragsempire;
import android.app.Activity;
import android.content.Intent;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.*;

/** Entry point of "Rags to Empire": the 3D open world. The bundled Unciv strategy game is reachable as the Kingdom Atlas. */
public class RagsActivity extends Activity implements HudView.Host {
    static final String UNCIV_ACTIVITY="com.unciv.app.AndroidLauncher";
    private GLSurfaceView gl; private Renderer rend; private HudView hud; private volatile Game game;
    private float autoSave; private boolean pendingImport;
    static final class AssetTpl implements Bridge.Tpl { final android.content.res.AssetManager am; AssetTpl(android.content.res.AssetManager a){ am=a; }
        public String read(int k) throws IOException { InputStream in=am.open("rags/t"+k+".txt"); ByteArrayOutputStream bo=new ByteArrayOutputStream(); byte[] b=new byte[8192]; int n; while((n=in.read(b))>0) bo.write(b,0,n); in.close(); return bo.toString("UTF-8"); } }
    static final class ToastJob implements Runnable { final Activity a; final String m; ToastJob(Activity a,String m){ this.a=a; this.m=m; } public void run(){ Toast.makeText(a,m,Toast.LENGTH_LONG).show(); } }
    private File[] saveDirs(){ return new File[]{ getFilesDir(), getExternalFilesDir(null) }; }
    private void syncFromAtlas(){ Game g=game; if(g==null) return; String m; synchronized(g){ m=Bridge.importResults(g,saveDirs()); if(m!=null) g.say("Atlas: "+m); } if(m!=null){ runOnUiThread(new ToastJob(this,"Atlas: "+m)); saveNow(); } }

    @Override protected void onCreate(Bundle b){
        super.onCreate(b); Art.src=p->getAssets().open(p);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_FULLSCREEN);
        gl=new GLSurfaceView(this); gl.setEGLContextClientVersion(2); gl.setEGLConfigChooser(8,8,8,0,16,0);
        rend=new Renderer(); gl.setRenderer(rend); gl.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        hud=new HudView(this,rend,this);
        FrameLayout root=new FrameLayout(this); root.addView(gl); root.addView(hud); setContentView(root);
        immersive();
    }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
    @Override public void onWindowFocusChanged(boolean f){ super.onWindowFocusChanged(f); if(f) immersive(); }
    @Override protected void onResume(){ super.onResume(); gl.onResume(); immersive(); Sfx.start(); if(pendingImport){ pendingImport=false; syncFromAtlas(); } }
    @Override protected void onPause(){ Sfx.stop(); gl.onPause(); super.onPause(); }
    /** save when the app is really hidden (onPause also fires for the notification shade and dialogs, and saving settles arena fights and sieges) */
    @Override protected void onStop(){ saveNow(); super.onStop(); }

    private File saveFile(){ return new File(getFilesDir(),"rags_save.json"); }
    @Override public boolean hasSave(){ return saveFile().exists()||new File(getFilesDir(),"rags_save.bak").exists(); }
    @Override public void saveNow(){
        Game g=game; if(g==null) return; String s; synchronized(g){ s=g.save(); } if(s==null) return;
        try{ File t=new File(getFilesDir(),"rags_save.tmp"); FileOutputStream o=new FileOutputStream(t); o.write(s.getBytes("UTF-8")); o.close();
            File cur=saveFile(); File bak=new File(getFilesDir(),"rags_save.bak"); if(cur.exists()){ bak.delete(); cur.renameTo(bak); }
            if(!t.renameTo(cur)){ if(bak.exists()) bak.renameTo(cur); android.util.Log.w("Rags","save rename failed"); }
        }catch(IOException e){ android.util.Log.w("Rags","save failed: "+e); }
    }
    private Game readSave(File f){ try{ if(!f.exists()) return null; FileInputStream in=new FileInputStream(f); ByteArrayOutputStream bo=new ByteArrayOutputStream(); byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0) bo.write(buf,0,n); in.close(); return Game.load(bo.toString("UTF-8")); }catch(Exception e){ return null; } }
    @Override public void newGame(){ Game g=Game.newGame(System.nanoTime()&0xffffff); start(g); }
    @Override public void continueGame(){
        Game g=readSave(saveFile());
        if(g==null){ File bak=new File(getFilesDir(),"rags_save.bak"); g=readSave(bak);
            if(g!=null) Toast.makeText(this,"Latest save was unreadable - restored the previous one",Toast.LENGTH_LONG).show(); }
        if(g==null){ File cur=saveFile(); if(cur.exists()) cur.renameTo(new File(getFilesDir(),"rags_save.bad")); Toast.makeText(this,"Save could not be read - starting new game",Toast.LENGTH_LONG).show(); newGame(); return; }
        start(g);
    }
    private void start(Game g){ game=g; syncFromAtlas(); hud.game=g; rend.game=g; rend.titleMode=false; rend.commandView=false; hud.open(HudView.S_NONE); }
    @Override public void toTitle(){ game=null; rend.titleMode=true; rend.game=null; Game old=hud.game; hud.game=null; hud.open(HudView.S_TITLE); if(old!=null) old.paused=false; }
    @Override public void launchAtlas(){
        Game g=game; String st=null; if(g!=null){ synchronized(g){ st=Bridge.export(g,new AssetTpl(getAssets()),getFilesDir()); g.say(st); } saveNow(); pendingImport=true; if(st!=null) Toast.makeText(this,st+" Tap Resume.",Toast.LENGTH_LONG).show(); }
        try{ Intent i=new Intent(); i.setClassName(getPackageName(),UNCIV_ACTIVITY); startActivity(i); }
        catch(Exception e){ Toast.makeText(this,"Kingdom Atlas is unavailable in this build",Toast.LENGTH_LONG).show(); }
    }
    @Override public void onBackPressed(){
        Game g=game;
        if(g==null){ if(hud.screen==HudView.S_HELP) hud.open(HudView.S_TITLE); else finish(); return; }
        if(hud.screen==HudView.S_NONE) hud.open(HudView.S_PAUSE); else if(hud.screen==HudView.S_PAUSE||hud.screen==HudView.S_ATLAS) hud.open(HudView.S_NONE);
        else if(hud.screen==HudView.S_RECRUIT||hud.screen==HudView.S_SHOP||hud.screen==HudView.S_CLASS) hud.open(HudView.S_HUB); else hud.open(HudView.S_PAUSE);
    }
}
