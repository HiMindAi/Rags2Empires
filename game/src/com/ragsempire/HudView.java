package com.ragsempire;
import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import java.util.*;

/** 2D overlay: HUD, touch controls and all menu screens. Game state access is always under synchronized(game). */
public final class HudView extends View {
    public interface Host { void newGame(); void continueGame(); boolean hasSave(); void saveNow(); void toTitle(); void launchAtlas(); }
    static final int S_NONE=0,S_TITLE=1,S_PAUSE=2,S_INV=3,S_PARTY=4,S_KING=5,S_HUB=6,S_SHOP=7,S_RECRUIT=8,S_CLASS=9,S_HELP=10,S_ATLAS=11,S_DIPLO=12,S_RES=13,S_AUG=14,S_TAL=15,S_BNT=16,S_MORAL=17,S_DILEMMA=18,S_MERCHANT=19,S_TREE=20,S_PORT=21,S_CAMP=22,S_CREW=23,S_LORE=24,S_GAMES=25,S_WONDER=26,S_FOLK=27,S_JOURNAL=28,S_POP=29,S_CREED=30,S_NEM=31,S_BEAST=32,S_NECRO=33,S_ALCH=34,S_COURT=35,S_FEATS=36,S_SPY=37,S_TRIALS=38,S_FIRE=39,S_DEST=40,S_JOBS=41,S_EVENTS=42,S_BEST=43,S_EXPED=44,S_SEASON=45,S_PIT=46; String pitPoi; int expLeader,expDest; String jobPoi;
    private final Renderer rend; private final Host host; public volatile Game game; public int screen=S_TITLE;
    private float d; private final float d0; private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); private final Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF rf=new RectF(); private final Path path=new Path();
    private float W,H; private Bitmap mini; private int[] lastMini;
    private static final class Reg { RectF r=new RectF(); Runnable click; Runnable down,up; }
    private ArrayList<Reg> regs=new ArrayList<>(), nextRegs=new ArrayList<>();
    private static final class Ptr { int panel; int kind; float sx,sy,lx,ly; boolean moved; Reg reg; } // kind: 0 joy,1 cam,2 reg,3 menu
    private final HashMap<Integer,Ptr> ptrs=new HashMap<>();
    private float joyCx,joyCy,joyR,thumbX,thumbY; private boolean joyOn;
    private float scroll,scrollMax; private RectF listRect=new RectF();
    private int selHero,shopTab,augConfirm=-1,selTree; private World.Poi hubPoi; private String toast=""; private float toastT;

    public HudView(Context c,Renderer r,Host h){ super(c); rend=r; host=h; d0=d=c.getResources().getDisplayMetrics().density; tp.setTypeface(Typeface.DEFAULT_BOLD); }

    void open(int s){ screen=s; scroll=0; if(game!=null) synchronized(game){ boolean wasAtlas=atlasOn; game.paused=(s!=S_NONE&&s!=S_TITLE&&s!=S_ATLAS);
            if(s==S_ATLAS&&!atlasOn){ atlasOn=true; prevCmd=game.command; game.command=true; game.inX=game.inZ=0; atlasCx=game.active.x; atlasCz=game.active.z; atlasMode=0; selPoi=null; Game.Team pt=game.playerTeam(); selTeam=pt!=null?pt.id:-1; }
            else if(s!=S_ATLAS&&atlasOn){ atlasOn=false; game.command=prevCmd; game.simSpeed=1; atlasMode=0; }
            rend.atlasOpen=(s==S_ATLAS); if(s==S_NONE) game.inX=game.inZ=0; }
        else { atlasOn=false; rend.atlasOpen=false; } }
    private boolean atlasOn,prevCmd; private float atlasCx,atlasCz,mpp=3f; private int selTeam=-1,atlasMode; private String selPoi; private float sL,sR,mL,mR;
    private final HashMap<Long,Bitmap> tiles=new HashMap<>(); private final HashMap<Long,long[]> tileInfo=new HashMap<>(); private int builtThisFrame;
    public void showToast(String s){ toast=s; toastT=2.5f; }

    // ---------------- drawing helpers ----------------
    float u(float v){ return v*d; }
    void txt(Canvas c,String s,float x,float y,float size,int col,Paint.Align al,boolean shadow){
        tp.setTextSize(size*d); tp.setTextAlign(al); if(shadow){ tp.setColor(0xaa000000); c.drawText(s,x+1.5f*d,y+1.5f*d,tp);} tp.setColor(col|0xff000000); c.drawText(s,x,y,tp); }
    void txt(Canvas c,String s,float x,float y,float size,int col){ txt(c,s,x,y,size,col,Paint.Align.LEFT,true); }
    float tw(String s,float size){ tp.setTextSize(size*d); return tp.measureText(s); }
    // ---- premium look helpers: cached vertical gradients drawn via translate ----
    private final HashMap<Long,LinearGradient> gcache=new HashMap<>(); private final HashMap<Long,RadialGradient> rcache=new HashMap<>();
    static int lit(int col,float f){ int a=col>>>24,r=(col>>16)&255,g=(col>>8)&255,b=col&255; r=Math.min(255,(int)(r+(255-r)*f)); g=Math.min(255,(int)(g+(255-g)*f)); b=Math.min(255,(int)(b+(255-b)*f)); return a<<24|r<<16|g<<8|b; }
    static int drk(int col,float f){ int a=col>>>24,r=(col>>16)&255,g=(col>>8)&255,b=col&255; return a<<24|(int)(r*(1-f))<<16|(int)(g*(1-f))<<8|(int)(b*(1-f)); }
    LinearGradient vgrad(float h,int c0,int c1){ int hh=Math.max(1,Math.round(h)); long k=((long)hh<<52)^((long)(c0&0xffffffffL)<<20)^((c1&0xffffffffL)*31L); LinearGradient g=gcache.get(k); if(g==null){ if(gcache.size()>400) gcache.clear(); g=new LinearGradient(0,0,0,hh,c0,c1,Shader.TileMode.CLAMP); gcache.put(k,g);} return g; }
    /** Rounded rect filled with a top-to-bottom gradient. */
    void gradRect(Canvas c,float x,float y,float w,float h,float rad,int c0,int c1){ if(w<=0||h<=0) return; c.save(); c.translate(x,y); rf.set(0,0,w,h); p.setStyle(Paint.Style.FILL); p.setShader(vgrad(h,c0,c1)); c.drawRoundRect(rf,rad,rad,p); p.setShader(null); c.restore(); }
    void rrect(Canvas c,float x,float y,float w,float h,int fill,int stroke){ float rad=u(8); if((fill>>>24)>=0x80&&h>u(14)&&w>u(14)) gradRect(c,x,y,w,h,rad,lit(fill,0.10f),drk(fill,0.18f)); else { rf.set(x,y,x+w,y+h); p.setStyle(Paint.Style.FILL); p.setColor(fill); c.drawRoundRect(rf,rad,rad,p); } if(stroke!=0){ rf.set(x,y,x+w,y+h); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1.5f)); p.setColor(stroke); c.drawRoundRect(rf,rad,rad,p); p.setStyle(Paint.Style.FILL);} }
    void serifTxt(Canvas c,String s,float x,float y,float size,int col,Paint.Align al){ tp.setTypeface(serif); txt(c,s,x,y,size,col,al,true); tp.setTypeface(Typeface.DEFAULT_BOLD); }
    private final Typeface serif=Typeface.create(Typeface.SERIF,Typeface.BOLD);
    /** Screen-space weather layers (rain streaks, snow, mist) drawn over the 3D view and under the HUD. */
    void weatherFx(Canvas c,Game g){
        if(screen!=S_NONE||g.weather==null) return; float v=g.weather.visual(); if(v<=0.05f) return; float t=(float)((System.nanoTime()/1000000L)%3600000L)/1000f; int ty=g.weather.type; boolean snow=g.weather.snow();
        if(ty==Weather.STORM||ty==Weather.RAIN){ p.setStyle(Paint.Style.FILL); p.setColor(((int)(v*(ty==Weather.STORM?70:36))<<24)|0x0a1020); c.drawRect(0,0,W,H,p);
            if(snow){ Art.drawTile(c,"wx_snow",0,0,W,H,u(230),(float)Math.sin(t*0.6f)*u(40),-t*u(70),(int)(v*230)); Art.drawTile(c,"wx_snow",0,0,W,H,u(150),(float)Math.sin(t*0.9f+1f)*u(26)+u(70),-t*u(120),(int)(v*190)); }
            else { Art.drawTile(c,"wx_rain",0,0,W,H,u(230),0,-t*u(900),(int)(v*170)); Art.drawTile(c,"wx_rain",0,0,W,H,u(150),u(60),-t*u(1250),(int)(v*120)); } }
        if(ty==Weather.FOG||ty==Weather.CLOUDY||ty==Weather.STORM) Art.drawTile(c,"wx_mist",0,0,W,H,u(520),t*u(14),t*u(4),(int)(v*(ty==Weather.FOG?150:45))); }
    /** Focus frame for the enemy being fought (auto-fight target, or the hero's current target). */
    void targetFrame(Canvas c,Game g,Game.Unit a){
        if(a==null) return; Game.Unit t=(g.af&&g.afT!=null&&!g.afT.dead)?g.afT:null;
        if(t==null&&a.target!=null&&a.target.kind==2&&!a.target.dead){ float dx=a.target.x-a.x,dz=a.target.z-a.z; if(dx*dx+dz*dz<18f*18f) t=a.target; }
        if(t==null||t.cls<0||t.cls>=Defs.FOE.length) return;
        float w=u(236),h=u(46),x=W/2f-w/2f,y=u(122); if(x<u(230)) x=u(230);
        rrect(c,x,y,w,h,0xcc141820,t.boss?0xffd040ff:0xaac9a04a); float is=h-u(10); float rad=u(7);
        if(!Art.drawRound(c,Art.foe(t.cls),x+u(5),y+u(5),is,is,rad,255)){ gradRect(c,x+u(5),y+u(5),is,is,rad,lit(0xff803030,0.1f),0xff3a1010); txt(c,Defs.FOE[t.cls].name.substring(0,1),x+u(5)+is/2,y+u(5)+is*0.66f,16,0xfff2e6c0,Paint.Align.CENTER,true); }
        rf.set(x+u(5),y+u(5),x+u(5)+is,y+u(5)+is); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1.6f)); p.setColor(0xffc9a04a); c.drawRoundRect(rf,rad,rad,p); p.setStyle(Paint.Style.FILL);
        float tx=x+is+u(12); String nm=(t.name!=null&&t.name.length()>0?t.name:Defs.FOE[t.cls].name)+"  Lv"+t.level; txt(c,fit(nm,w-is-u(20),13),tx,y+u(19),13,t.boss?0xffe0a0ff:0xffffff,Paint.Align.LEFT,true);
        bar(c,tx,y+u(26),w-is-u(22),u(9),t.maxhp>0?t.hp/t.maxhp:0,t.boss?0xd040ff:0xe03030); txt(c,(int)Math.max(0,t.hp)+" / "+(int)t.maxhp,tx+(w-is-u(22))/2,y+u(34.5f),8,0xffffff,Paint.Align.CENTER,true); }
    /** Townsfolk portrait from the NPC's trade; a tinted tile with their initial when the art is missing. */
    void npcPortrait(Canvas c,Folk.Npc n,float x,float y,float sz){
        float rad=u(9); rf.set(x-u(1),y+u(2),x+sz+u(1),y+sz+u(3)); p.setStyle(Paint.Style.FILL); p.setColor(0x66000000); c.drawRoundRect(rf,rad,rad,p);
        if(!Art.drawRound(c,"npc_"+n.arch,x,y,sz,sz,rad,255)){ gradRect(c,x,y,sz,sz,rad,0xff5a4a3a,0xff2a2018); txt(c,n.name.substring(0,1),x+sz/2,y+sz*0.66f,Math.max(14f,sz/d*0.5f),0xfff2e6c0,Paint.Align.CENTER,true); }
        rf.set(x,y,x+sz,y+sz); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2f)); p.setColor(0xffc9a04a); c.drawRoundRect(rf,rad,rad,p); p.setStyle(Paint.Style.FILL); }
    /** Class portrait: generated art when present, otherwise a coloured emblem with the class initial. */
    void portrait(Canvas c,int cls,float x,float y,float sz){
        Defs.Cls cl=Defs.CLASS[Math.max(0,Math.min(Defs.CLASS.length-1,cls))]; float rad=u(9);
        rf.set(x-u(1),y+u(2),x+sz+u(1),y+sz+u(3)); p.setStyle(Paint.Style.FILL); p.setColor(0x66000000); c.drawRoundRect(rf,rad,rad,p);
        if(!Art.drawRound(c,Art.cls(cl.name),x,y,sz,sz,rad,255)){ int col=cl.color|0xff000000; gradRect(c,x,y,sz,sz,rad,lit(col,0.25f),drk(col,0.45f)); txt(c,cl.name.substring(0,1),x+sz/2,y+sz*0.66f,Math.max(14f,sz/d*0.5f),0xfff2e6c0,Paint.Align.CENTER,true); }
        rf.set(x,y,x+sz,y+sz); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2f)); p.setColor(0xffc9a04a); c.drawRoundRect(rf,rad,rad,p); p.setStrokeWidth(u(1f)); p.setColor(0x66000000); rf.set(x+u(2),y+u(2),x+sz-u(2),y+sz-u(2)); c.drawRoundRect(rf,rad-u(2),rad-u(2),p); p.setStyle(Paint.Style.FILL); }
    private void gl(Canvas c,float x,float y,float sz,float x1,float y1,float x2,float y2,float w,int col){ p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(1f,w*sz)); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(col); c.drawLine(x+x1*sz,y+y1*sz,x+x2*sz,y+y2*sz,p); p.setStrokeCap(Paint.Cap.BUTT); p.setStyle(Paint.Style.FILL); }
    private void glPoly(Canvas c,float x,float y,float sz,int col,float... pts){ path.reset(); path.moveTo(x+pts[0]*sz,y+pts[1]*sz); for(int i=2;i<pts.length;i+=2) path.lineTo(x+pts[i]*sz,y+pts[i+1]*sz); path.close(); p.setStyle(Paint.Style.FILL); p.setColor(col); c.drawPath(path,p); }
    /** Hand-drawn vector weapon icon (index matches Defs.WTYPE: Sword Axe Mace Spear Dagger Bow Staff). */
    void weaponGlyph(Canvas c,int wt,float x,float y,float sz){
        final int steel=0xffd9e0ea,dark=0xff7d8796,gold=0xffe6c76a,wood=0xff9a6a35;
        switch(wt){
            case 0: gl(c,x,y,sz,0.26f,0.74f,0.80f,0.20f,0.13f,dark); gl(c,x,y,sz,0.26f,0.74f,0.78f,0.22f,0.08f,steel); gl(c,x,y,sz,0.20f,0.50f,0.50f,0.80f,0.08f,gold); gl(c,x,y,sz,0.22f,0.78f,0.14f,0.86f,0.08f,wood); p.setColor(gold); c.drawCircle(x+0.12f*sz,y+0.88f*sz,0.06f*sz,p); break;
            case 1: gl(c,x,y,sz,0.22f,0.82f,0.70f,0.26f,0.07f,wood); glPoly(c,x,y,sz,dark,0.50f,0.16f,0.88f,0.26f,0.82f,0.58f,0.62f,0.46f); glPoly(c,x,y,sz,steel,0.54f,0.20f,0.82f,0.28f,0.77f,0.52f,0.62f,0.42f); break;
            case 2: gl(c,x,y,sz,0.22f,0.82f,0.62f,0.42f,0.08f,wood); p.setColor(dark); c.drawCircle(x+0.70f*sz,y+0.33f*sz,0.17f*sz,p); p.setColor(steel); c.drawCircle(x+0.69f*sz,y+0.32f*sz,0.13f*sz,p);
                for(int k=0;k<6;k++){ double a=k*Math.PI/3; gl(c,x,y,sz,0.70f+(float)Math.cos(a)*0.15f,0.33f+(float)Math.sin(a)*0.15f,0.70f+(float)Math.cos(a)*0.24f,0.33f+(float)Math.sin(a)*0.24f,0.05f,steel); } break;
            case 3: gl(c,x,y,sz,0.16f,0.88f,0.70f,0.34f,0.06f,wood); glPoly(c,x,y,sz,steel,0.90f,0.10f,0.62f,0.30f,0.70f,0.38f); gl(c,x,y,sz,0.60f,0.40f,0.74f,0.26f,0.05f,gold); break;
            case 4: gl(c,x,y,sz,0.32f,0.68f,0.76f,0.24f,0.10f,dark); gl(c,x,y,sz,0.32f,0.68f,0.74f,0.26f,0.06f,steel); gl(c,x,y,sz,0.26f,0.54f,0.46f,0.74f,0.07f,gold); gl(c,x,y,sz,0.28f,0.72f,0.16f,0.84f,0.08f,wood); break;
            case 5: { float px=0,py=0; boolean first=true; for(int k=-6;k<=6;k++){ double a=k*Math.PI/14; float qx=0.30f+(float)Math.cos(a)*0.46f-0.08f,qy=0.50f+(float)Math.sin(a)*0.40f; if(!first) gl(c,x,y,sz,px,py,qx,qy,0.07f,wood); px=qx; py=qy; first=false; }
                float ax=0.30f+(float)Math.cos(-6*Math.PI/14)*0.46f-0.08f,ay=0.50f+(float)Math.sin(-6*Math.PI/14)*0.40f,bx=0.30f+(float)Math.cos(6*Math.PI/14)*0.46f-0.08f,by=0.50f+(float)Math.sin(6*Math.PI/14)*0.40f; gl(c,x,y,sz,ax,ay,bx,by,0.02f,steel); gl(c,x,y,sz,0.14f,0.50f,0.84f,0.50f,0.025f,steel); glPoly(c,x,y,sz,steel,0.88f,0.50f,0.78f,0.44f,0.78f,0.56f); break; }
            default: gl(c,x,y,sz,0.22f,0.84f,0.68f,0.32f,0.07f,wood); p.setColor(0x6690d8ff); c.drawCircle(x+0.74f*sz,y+0.25f*sz,0.20f*sz,p); p.setColor(0xffa8dcff); c.drawCircle(x+0.74f*sz,y+0.25f*sz,0.12f*sz,p); p.setColor(0xffffffff); c.drawCircle(x+0.71f*sz,y+0.22f*sz,0.04f*sz,p); break; }
    }
    /** Item icon with a rarity-coloured rim. Falls back to a tinted tile with the slot letter. */
    void itemIcon(Canvas c,Item it,float x,float y,float sz){
        float rad=u(7); int rc=it.color()|0xff000000;
        if(it.slot==0||!Art.drawRound(c,Art.item(it),x,y,sz,sz,rad,255)){ gradRect(c,x,y,sz,sz,rad,lit(drk(rc,0.55f),0.12f),drk(rc,0.85f)); if(it.slot==0) weaponGlyph(c,it.wtype,x,y,sz); else txt(c,Defs.SLOT[it.slot].substring(0,1),x+sz/2,y+sz*0.66f,Math.max(11f,sz/d*0.46f),0xfff2e6c0,Paint.Align.CENTER,true); }
        rf.set(x,y,x+sz,y+sz); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1.8f)); p.setColor(rc); c.drawRoundRect(rf,rad,rad,p); p.setStyle(Paint.Style.FILL); }
    /** Atlas marker drawn from generated art; false (nothing drawn) when the art is missing. */
    boolean poiArt(Canvas c,World.Poi q,boolean own,float x,float y,float r,int col){
        String n=q.type==World.T_TOWN?(own?"poi_keep":"poi_town"):q.type==World.T_VILLAGE?"poi_village":q.type==World.T_CAMP?"poi_camp":q.type==World.T_RUIN?"poi_ruin":"poi_fort";
        if(!Art.has(n)) return false;
        p.setStyle(Paint.Style.FILL); p.setColor(0x66000000); c.drawCircle(x,y+u(2),r+u(1),p);
        Art.drawRound(c,n,x-r,y-r,2*r,2*r,r,255);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2.2f)); p.setColor(0xff000000|col); c.drawCircle(x,y,r,p); p.setStyle(Paint.Style.FILL); return true; }
    /** Small gold diamond ornament. */
    void diamond(Canvas c,float cx,float cy,float r,int col){ path.reset(); path.moveTo(cx,cy-r); path.lineTo(cx+r,cy); path.lineTo(cx,cy+r); path.lineTo(cx-r,cy); path.close(); p.setStyle(Paint.Style.FILL); p.setColor(col); c.drawPath(path,p); }
    int offscreen; String offWhat=""; Reg reg(float x,float y,float w,float h,Runnable click){ if(!inList&&(x<-2||y<-2||x+w>W+2||y+h>H+2)){ offscreen++; offWhat=(int)x+","+(int)y+" "+(int)w+"x"+(int)h; } Reg g=new Reg(); g.r.set(x,y,x+w,y+h); g.click=click; if(g.r.intersect(listRect.isEmpty()?new RectF(0,0,W,H):(inList?listRect:new RectF(0,0,W,H)))) nextRegs.add(g); else return null; return g; }
    boolean inList;
    void button(Canvas c,float x,float y,float w,float h,String label,int bg,Runnable r){
        if(inList&&(y+h<listRect.top||y>listRect.bottom)) return; int base=bg|0xff000000; if((bg>>>24)!=0&&(bg>>>24)<0xff) base=(bg&0xffffff)|0xff000000;
        rf.set(x,y+u(2),x+w,y+h+u(2)); p.setStyle(Paint.Style.FILL); p.setColor(0x55000000); c.drawRoundRect(rf,u(8),u(8),p);
        gradRect(c,x,y,w,h,u(8),lit(base,0.22f),drk(base,0.30f)); if(h>u(16)) Art.drawRound(c,"btn_wood",x,y,w,h,u(8),46);
        rf.set(x+u(0.75f),y+u(0.75f),x+w-u(0.75f),y+h-u(0.75f)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1.2f)); p.setColor(0x88e6c76a); c.drawRoundRect(rf,u(8),u(8),p);
        p.setColor(0x33ffffff); c.drawLine(x+u(7),y+u(2.2f),x+w-u(7),y+u(2.2f),p); p.setStyle(Paint.Style.FILL);
        float fs=14; while(fs>10.5f&&tw(label,fs)>w-u(10)) fs-=1f; txt(c,fit(label,w-u(8),fs),x+w/2,y+h/2+fs*d*0.36f+u(0.5f),fs,0xffffff,Paint.Align.CENTER,true); reg(x,y,w,h,r); }
    void bar(Canvas c,float x,float y,float w,float h,float f,int col){ f=Math.max(0,Math.min(1,f)); float rad=Math.min(u(4),h/2); rf.set(x-u(1),y-u(1),x+w+u(1),y+h+u(1)); p.setStyle(Paint.Style.FILL); p.setColor(0xcc05070c); c.drawRoundRect(rf,rad+u(1),rad+u(1),p);
        float fw=(w-u(2))*f; if(fw>=u(1.5f)&&h>u(3)){ int b=col|0xff000000; gradRect(c,x+u(1),y+u(1),fw,h-u(2),rad,lit(b,0.35f),drk(b,0.22f)); p.setColor(0x44ffffff); rf.set(x+u(2),y+u(1.5f),x+u(1)+fw-u(1),y+u(1.5f)+Math.max(u(1),(h-u(2))*0.28f)); c.drawRoundRect(rf,u(1),u(1),p); }
        rf.set(x-u(1),y-u(1),x+w+u(1),y+h+u(1)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1)); p.setColor(0x88b08a3a); c.drawRoundRect(rf,rad+u(1),rad+u(1),p); p.setStyle(Paint.Style.FILL); }
    String btnIcon;
    void circleBtn(Canvas c,float cx,float cy,float r,String label,int col,float cdFrac,Runnable down,Runnable up,Runnable click){
        p.setStyle(Paint.Style.FILL); p.setColor(0x55000000); c.drawCircle(cx,cy+u(2),r,p);
        { int b=(col&0xffffff)|0xff000000; long k=((long)Math.round(r)<<40)^(b&0xffffffffL); RadialGradient rg=rcache.get(k); if(rg==null){ if(rcache.size()>200) rcache.clear(); rg=new RadialGradient(0,-r*0.35f,r*1.35f,(lit(b,0.30f)&0xffffff)|0xd8000000,(drk(b,0.55f)&0xffffff)|0xe6000000,Shader.TileMode.CLAMP); rcache.put(k,rg); }
          c.save(); c.translate(cx,cy); p.setShader(rg); c.drawCircle(0,0,r,p); p.setShader(null); c.restore(); }
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2.2f)); p.setColor(0xddd9b25a); c.drawCircle(cx,cy,r,p); p.setStrokeWidth(u(1f)); p.setColor(0x55000000); c.drawCircle(cx,cy,r-u(2.2f),p); p.setStyle(Paint.Style.FILL);
        boolean ico=false; if(btnIcon!=null&&Art.has(btnIcon)){ ico=Art.drawRound(c,btnIcon,cx-r+u(3),cy-r+u(3),2*r-u(6),2*r-u(6),r,255); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2.2f)); p.setColor(0xddd9b25a); c.drawCircle(cx,cy,r,p); p.setStyle(Paint.Style.FILL); }
        if(cdFrac>0){ p.setColor(0xaa000000); rf.set(cx-r,cy-r,cx+r,cy+r); c.drawArc(rf,-90,360*cdFrac,true,p); }
        if(ico&&label!=null&&label.length()>0){ float fs2=r/d>40?11:9; String l=fit(label,r*1.6f,fs2); float pw2=Math.min(r*1.8f,tw(l,fs2)+u(8)); rf.set(cx-pw2/2,cy+r*0.42f,cx+pw2/2,cy+r*0.42f+fs2*d*1.35f); p.setColor(0xaa000000); c.drawRoundRect(rf,u(6),u(6),p); txt(c,l,cx,cy+r*0.42f+fs2*d*1.0f,fs2,0xffffff,Paint.Align.CENTER,true); label=""; }
        if("\u2630".equals(label)||"\u21c4".equals(label)){ p.setColor(0xfff2e6c0); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2.6f)); p.setStrokeCap(Paint.Cap.ROUND);
            if("\u2630".equals(label)){ float hw=r*0.46f; for(int k=-1;k<=1;k++) c.drawLine(cx-hw,cy+k*r*0.3f,cx+hw,cy+k*r*0.3f,p); }
            else { float hw=r*0.5f,ah=r*0.2f,y1=cy-r*0.18f,y2=cy+r*0.24f; c.drawLine(cx-hw,y1,cx+hw,y1,p); c.drawLine(cx+hw,y1,cx+hw-ah,y1-ah,p); c.drawLine(cx+hw,y1,cx+hw-ah,y1+ah,p);
                   c.drawLine(cx+hw,y2,cx-hw,y2,p); c.drawLine(cx-hw,y2,cx-hw+ah,y2-ah,p); c.drawLine(cx-hw,y2,cx-hw+ah,y2+ah,p); }
            p.setStyle(Paint.Style.FILL); p.setStrokeCap(Paint.Cap.BUTT); label=""; }
        { float fs=r/d>40?15:11,maxW=r*1.72f; while(fs>8f&&tw(label,fs)>maxW) fs-=0.5f;
          if(tw(label,fs)>maxW){ int sp=label.indexOf(' '); if(sp>0){ String l1=label.substring(0,sp),l2=label.substring(sp+1); float f2=Math.min(fs,10f); while(f2>7.5f&&(tw(l1,f2)>maxW||tw(l2,f2)>maxW)) f2-=0.5f; txt(c,fit(l1,maxW,f2),cx,cy-u(1),f2,0xffffff,Paint.Align.CENTER,true); txt(c,fit(l2,maxW,f2),cx,cy+f2*d*0.95f,f2,0xffffff,Paint.Align.CENTER,true); label=null; } else label=fit(label,maxW,fs); }
          if(label!=null) txt(c,label,cx,cy+fs*d*0.36f,fs,0xffffff,Paint.Align.CENTER,true); }
        Reg g=new Reg(); g.r.set(cx-r,cy-r,cx+r,cy+r); g.click=click; g.down=down; g.up=up; nextRegs.add(g); }

    // ---------------- main draw ----------------
    @Override protected void onDraw(Canvas c){
        W=getWidth(); H=getHeight(); { float sc=Math.max(0.9f,Math.min(1.6f,Math.min(W,H)/(380f*d0))); d=d0*sc; } nextRegs=new ArrayList<>(); inList=false; listRect.setEmpty();
        Game g=game;
        if(screen==S_TITLE||g==null){ drawTitle(c); }
        else synchronized(g){
            if(g.dilemma>=0&&screen==S_NONE&&!g.command) open(S_DILEMMA); else if(screen==S_DILEMMA&&g.dilemma<0) open(S_NONE); else if(g.merchant!=null&&screen==S_NONE&&!g.command) open(S_MERCHANT); else if(screen==S_MERCHANT&&g.merchant==null) open(S_NONE);
            if(g.walkDone!=null){ Runnable wd=g.walkDone; g.walkDone=null; if(screen==S_NONE) wd.run(); }
            if(screen!=S_ATLAS&&(screen==S_NONE||screen>=S_PAUSE)){ drawHud(c,g); if(screen!=S_NONE) nextRegs.clear(); } /* HUD under a menu is scenery only: its buttons must not catch taps */
            if(screen!=S_NONE) drawMenu(c,g);
        }
        if(toastT>0){ toastT-=0.033f; txt(c,toast,W/2,H*0.3f,18,0xffe080,Paint.Align.CENTER,true); }
        regs=nextRegs; postInvalidateDelayed(33);
    }

    void drawTitle(Canvas c){
        p.setStyle(Paint.Style.FILL); boolean bgArt=Art.draw(c,"title_bg",0,0,W,H,255); p.setColor(bgArt?0x33000000:0x66000000); c.drawRect(0,0,W,H,p);
        { float rr=(float)Math.hypot(W,H)*0.62f; c.save(); c.translate(W/2f,H*0.45f); p.setShader(new RadialGradient(0,0,rr,0x00000000,0xcc000000,Shader.TileMode.CLAMP)); c.drawRect(-W,-H,W,H,p); p.setShader(null); c.restore(); }
        float ty=H*0.26f; float ts=Math.min(44f,(W/d-u(40)/d)/9.2f); ts=Math.max(26f,ts);
        tp.setTypeface(serif); tp.setTextSize(ts*d); tp.setTextAlign(Paint.Align.CENTER);
        tp.setColor(0xff1a0f02); c.drawText("RAGS TO EMPIRE",W/2+u(2.5f),ty+u(3),tp); tp.setColor(0xff8a5a14); c.drawText("RAGS TO EMPIRE",W/2,ty+u(1.2f),tp); tp.setColor(0xfff2c65a); c.drawText("RAGS TO EMPIRE",W/2,ty,tp);
        tp.setTypeface(Typeface.DEFAULT_BOLD);
        { float ly=ty+u(16),half=Math.min(W*0.32f,u(230)); p.setColor(0xaac9a04a); c.drawRect(W/2-half,ly,W/2-u(10),ly+u(1.5f),p); c.drawRect(W/2+u(10),ly,W/2+half,ly+u(1.5f),p); diamond(c,W/2,ly+u(0.75f),u(5),0xffe6c76a); }
        txt(c,"From homeless orphan to king to conquering emperor",W/2,ty+u(40),15,0xf0e6c0,Paint.Align.CENTER,true);
        float bw=u(250),bh=u(46),x=W/2-bw/2,y=H*0.40f; boolean save=host.hasSave();
        if(save){ button(c,x,y,bw,bh,"Continue",0xcc2a7a3a,()->{host.continueGame();}); y+=bh+u(10); }
        button(c,x,y,bw,bh,"New Game",0xcc3a5a9a,()->{host.newGame();}); y+=bh+u(10);
        button(c,x,y,bw,bh,"How to Play",0xcc6a5a2a,()->open(S_HELP)); y+=bh+u(10);
        button(c,x,y,bw,bh,"Unciv Empire (grand strategy)",0xcc7a3a3a,()->host.launchAtlas());
        if(screen==S_HELP) drawMenu(c,null);
    }

    // ---- v183 adaptive HUD: everything is laid out from the screen size, in landscape and portrait ----
    private float qBottomY,qRight,qStep; private int qPerRow,qN; private boolean landscape;
    String fit(String s,float maxW,float size){ if(s==null) return ""; if(tw(s,size)<=maxW) return s; int n=s.length(); while(n>1&&tw(s.substring(0,n)+"...",size)>maxW) n--; return s.substring(0,Math.max(1,n))+"..."; }
    /** a round button placed by the flow layout (right side, wrapping upward) so nothing ever overlaps */
    void quick(Canvas c,String label,int col,float cdFrac,Runnable down,Runnable up,Runnable click){
        float r=u(21); int i=qN++; int row=i/qPerRow,colI=i%qPerRow; float cx=qRight-r-colI*qStep, cy=qBottomY-r-row*qStep; circleBtn(c,cx,cy,r,label,col,cdFrac,down,up,click); }
    void drawHud(Canvas c,Game g){
        weatherFx(c,g); Game.Unit a=g.active; Renderer.HudData hd=rend.hud; landscape=W>H; float m=u(14);
        if(screen==S_NONE&&landscape) targetFrame(c,g,a);
        // enemy bars / floating text
        if(hd!=null&&screen==S_NONE){
            for(Renderer.Bar b:hd.bars){ float bw=u(b.boss?80:44); bar(c,b.x-bw/2,b.y,bw,u(b.boss?7:5),b.frac,b.ally?0x40d060:b.boss?0xd040ff:0xe03030); if(b.poise<0.999f) bar(c,b.x-bw/2,b.y+u(b.boss?8:6),bw,u(2),b.poise,0xe0c040); if(b.tag!=null) txt(c,b.tag,b.x,b.y+u(b.boss?20:17),9,0xffe0a0,Paint.Align.CENTER,true); if(b.name!=null) txt(c,b.name,b.x,b.y-u(3),b.boss?11:9,b.boss?0xffe0ff:0xffffff,Paint.Align.CENTER,true); }
            for(Renderer.TextP t:hd.texts) txt(c,t.s,t.x,t.y,15,t.color,Paint.Align.CENTER,true);
        }
        // ---- top-left: hero card + roster ----
        float cardW=Math.min(u(214),W*(W<H?0.40f:0.46f)); float x=m,y=m; rrect(c,x,y,cardW,u(60),0xaa101018,0x55ffffff); float px=cardW>=u(190)?u(46):0; if(px>0) portrait(c,a.cls,x+u(6),y+u(8),u(44));
        txt(c,fit(a.name,cardW-u(70)-px,14),x+u(10)+px,y+u(19),14,0xffffff); txt(c,"L"+a.level+" "+Defs.CLASS[a.cls].name,x+u(10)+px,y+u(35),11,0xffd24a); txt(c,(int)a.hp+"/"+(int)a.maxhp,x+cardW-u(10),y+u(19),11,0xffffff,Paint.Align.RIGHT,true); { int mt0=g.moralTier(); txt(c,fit("\u2696 "+Morality.TIER[mt0]+" "+String.format("%+d",Math.round(g.align)),cardW*0.5f-px,10),x+cardW-u(10),y+u(35),10,0xff000000|Morality.COLOR[mt0],Paint.Align.RIGHT,true); }
        bar(c,x+u(10)+px,y+u(40),cardW-u(20)-px,u(10),a.hp/a.maxhp,0xe04040); bar(c,x+u(10)+px,y+u(52),cardW-u(20)-px,u(4),(float)a.xp/Game.xpNeed(a.level),0x4090ff);
        reg(x,y,cardW,u(60),()->{ selHero=Math.max(0,g.roster.indexOf(g.active)); open(S_INV); });
        float rowH=u(24); int maxRows=Math.max(3,Math.min(8,(int)((H*(landscape?0.62f:0.4f)-u(76))/rowH))); float ry=y+u(64);
        for(int i=0;g.roster.size()>1&&i<g.roster.size()&&i<maxRows;i++){ final Game.Unit h=g.roster.get(i); boolean act=h==a; rrect(c,x,ry,cardW,rowH-u(2),act?0xcc304060:0x88101018,act?0xffffd24a:0x33ffffff);
            txt(c,fit(h.name.split(" ")[0],cardW*0.45f,11)+" L"+h.level+(h.down?" \u271d":"")+(h.team!=a.team?" \u2691":""),x+u(8),ry+u(15),11,h.down?0xff6060:0xffffff); bar(c,x+cardW*0.62f,ry+u(7),cardW*0.34f,u(7),h.hp/h.maxhp,0x40d060);
            reg(x,ry,cardW,rowH-u(2),()->{ if(!h.down&&!h.dead){ g.setActive(h); } }); ry+=rowH; }
        rosterBottom=ry; float leftEnd=x+cardW;
        // ---- top-right: minimap, then the system buttons ----
        float mr=u(landscape?46:42); float mcx=W-m-mr,mcy=m+mr; if(hd!=null&&hd.mini!=null) drawMini(c,hd,g,mcx,mcy,mr);
        float br=u(20),bstep=u(46); Runnable[] acts={()->open(S_PAUSE),()->{ g.command=!g.command; rend.commandView=g.command; rend.panX=rend.panZ=0; if(g.command){ g.inX=g.inZ=0; } showToast(g.command?"Command view: tap ground to move, tap an enemy to attack, tap a hero to take control":"Direct control"); },()->{ g.switchHero(1); },null,()->open(S_ATLAS)};
        Game.Team ptm=g.playerTeam(); int stn=ptm!=null?ptm.stance:0;
        String[] lab={"\u2630",g.command?"3D":"Map","\u21c4",new String[]{"Follow","Hold","Charge","Ambush","Wall"}[Math.max(0,Math.min(4,stn))],"Atlas"}; int[] cols={0x333355,g.command?0xaa6020:0x205080,0x205060,0x504020,0x6a4a1a};
        float rightEnd; if(landscape){ float bx0=mcx-mr-u(10)-br; for(int i=0;i<5;i++){ final int ii=i; float bcx=bx0-i*bstep; circleBtn(c,bcx,m+br+u(2),br,lab[i],cols[i],0,null,null,ii==3?()->{ if(ptm!=null){ ptm.stance=g.nextStance(ptm.stance); showToast("Team: "+Game.STANCE_NAME[ptm.stance]); } }:acts[i]); } rightEnd=bx0-4*bstep-br-u(8); }
        else { float by0=m+mr*2+u(10)+br; for(int i=0;i<5;i++){ final int ii=i; float bcy=by0+i*bstep; circleBtn(c,W-m-br,bcy,br,lab[i],cols[i],0,null,null,ii==3?()->{ if(ptm!=null){ ptm.stance=g.nextStance(ptm.stance); showToast("Team: "+Game.STANCE_NAME[ptm.stance]); } }:acts[i]); } rightEnd=W-m-br*2-u(10); }
        // ---- top-centre: status bar and one stack of notices ----
        float sx=leftEnd+u(10),ex=Math.max(sx+u(60),(landscape?rightEnd:Math.min(rightEnd,mcx-mr-u(6)))-u(4)); float sw=ex-sx; float ny=m;
        if(screen==S_NONE||screen>=S_PAUSE){ rrect(c,sx,ny,sw,u(26),0xaa101018,0x55ffffff); boolean prt=!landscape; String l1=prt?(g.gold>=10000?(g.gold/1000)+"k":g.gold+"g")+" \u2665"+g.potions+" "+g.title():g.title()+g.justice.tag()+"  \u00b7  "+g.gold+"g  \u00b7  \u2665"+g.potions; txt(c,fit(l1,sw-u(14),12),sx+u(8),ny+u(18),12,0xffffe080); ny+=u(30);
            rrect(c,sx,ny,sw,u(22),0x88101018,0x33ffffff); String l2=g.starving?"FAMINE":prt?"F"+(int)g.mat[0]+" T"+(int)g.mat[1]+" S"+(int)g.mat[2]+" I"+(int)g.mat[3]:"F"+(int)g.mat[0]+"  T"+(int)g.mat[1]+"  S"+(int)g.mat[2]+"  I"+(int)g.mat[3]; txt(c,fit(prt?l2:l2+"   "+Terrain.name(a.terr)+(g.blessT>0?"  BLESSED "+(int)g.blessT+"s":"")+(g.weather.type!=Weather.CLEAR?"  "+g.weather.label():""),sw-u(14),11),sx+u(8),ny+u(15),11,g.starving?0xffff6060:g.blessT>0?0xffc080ff:0xffe0e0e0); ny+=u(28); }
        if(screen==S_NONE){
            ArrayList<Object[]> notes=new ArrayList<>(); String hint=g.hint(); if(hint!=null&&hint.length()>0) notes.add(new Object[]{hint,0xffffffff});
            { String tl=g.folk.trackLine(); if(tl.length()>0) notes.add(new Object[]{"\u25b6 "+tl,0xffa8d8ff}); }
            if(a!=null){ Game.Ev ne=null; float nd=1e9f; for(Game.Ev e:g.events){ float dx=e.x-a.x,dz=e.z-a.z,d2=dx*dx+dz*dz; if(d2<nd){ nd=d2; ne=e; } } if(ne!=null){ float dx=ne.x-a.x,dz=ne.z-a.z; String[] dirs={"E","SE","S","SW","W","NW","N","NE"}; int di=((int)Math.round(Math.atan2(dz,dx)/(Math.PI/4))+8)%8; notes.add(new Object[]{"\u25c6 "+Game.EV_NAME[ne.type]+" \u00b7 "+(int)Math.sqrt(nd)+" m "+dirs[di]+(ne.type==Game.EV_RAID?(ne.sieging?"  SIEGE raiders "+ne.raidAlive+" / defenders "+ne.defAlive:(ne.march!=null?"  WARBAND: "+ne.raidAlive+" marching":"  ("+(int)ne.ttl+"s)")):""),0xff000000|Game.EV_COLOR[ne.type]}); } }
            { Game.Bounty tb=null; for(Game.Bounty b:g.bounties){ if(tb==null||(!b.done&&tb.done)) tb=b; } if(tb!=null){ notes.add(new Object[]{tb.done?"Bounty done: claim at a town board":(tb.type==0?tb.title+" "+tb.prog+"/"+tb.need:tb.title+" \u2014 "+dirText(g,tb.wx,tb.wz)),tb.done?0xffffd060:0xffc0ff90}); } }
            { String tl=g.treasure.hudLine(); if(tl!=null) notes.add(new Object[]{tl,0xffffe060}); } { String jl=g.jobs.hudLine(); if(jl!=null) notes.add(new Object[]{jl,0xff9ad0ff}); } { String wl=g.live.wbLine(); if(wl!=null) notes.add(new Object[]{wl,0xffff8060}); }
            if(g.delveFloor>0) notes.add(0,new Object[]{"DELVE \u00b7 "+(g.delveDeep?"Depth "+g.delveFloor+(g.delveFloor>Game.DELVE_FLOORS?" (best "+g.deepBest+")":"/endless"):"Floor "+g.delveFloor+"/"+Game.DELVE_FLOORS)+" \u00b7 "+g.delveFoes.size()+" foes left",0xff80c0ff});
            if(g.arenaWave>0) notes.add(0,new Object[]{"ARENA \u00b7 Round "+g.arenaWave+"/"+g.arenaMax+" \u00b7 "+g.arenaFoes.size()+" foes left",0xffff9060});
            int cap=notesOpen?6:2; int cnt=Math.min(cap,notes.size()); if(cnt>0){ float ph2=cnt*u(16)+u(8)+(notes.size()>cap||notesOpen&&notes.size()>2?u(14):0); rrect(c,sx,ny,sw,ph2,0x88101018,0x22ffffff); reg(sx,ny,sw,ph2,()->notesOpen=!notesOpen); ny+=u(4);
              for(int ni=0;ni<cnt;ni++){ Object[] n=notes.get(ni); txt(c,fit((String)n[0],sw-u(10),11),sx+sw/2,ny+u(12),11,(Integer)n[1],Paint.Align.CENTER,true); ny+=u(16); }
              if(notes.size()>cap) { txt(c,"\u25be "+(notes.size()-cap)+" more (tap)",sx+sw/2,ny+u(10),9,0xffc0c0c0,Paint.Align.CENTER,true); ny+=u(14); } else if(notesOpen&&notes.size()>2){ txt(c,"\u25b4 less",sx+sw/2,ny+u(10),9,0xffc0c0c0,Paint.Align.CENTER,true); ny+=u(14); } ny+=u(4); }
            if(g.arenaWave>0&&!g.command) circleBtn(c,sx+sw/2,ny+u(24),u(18),"Yield",0x7a3a2a,0,null,null,()->g.yieldArena("You yield the ring."));
        }
        if(g.sea.sailing||g.sea.boarding!=null) drawSeaPanel(c,g);
        // ---- bottom-right: action cluster ----
        final boolean helm=g.sea.sailing&&g.sea.boarding==null; float R=u(44); float acx=W-m-R,acy=H-m-R-u(4);
        circleBtn(c,acx,acy,R,helm?"FIRE":"ATK",0xb03030,helm?Math.max(0f,Math.min(g.sea.flagship!=null?g.sea.flagship.cdL:0,g.sea.flagship!=null?g.sea.flagship.cdR:0))/3f:0,()->{ g.attackHeld=true; g.atkBuf=0.3f; },()->g.attackHeld=false,null);
        float D1=u(78),D2=u(134); float r1=u(26),r2=u(23);
        if(!helm){ float[] an1={176f,132f,88f}; for(int i=0;i<2;i++){ double t=Math.toRadians(an1[i]); skillBtn(c,g,a,i,acx+(float)Math.cos(t)*D1,acy-(float)Math.sin(t)*D1,r1); }
            if(!g.command){ double t=Math.toRadians(an1[2]); circleBtn(c,acx+(float)Math.cos(t)*D1,acy-(float)Math.sin(t)*D1,r1,"Roll",0x2a5a6a,Math.max(0f,a.rollCd)/2.2f,()->{ g.roll(g.active); },null,null); }
            float[] an2={172f,142f,112f,82f}; int k2=0;
            if(!g.command){ double t=Math.toRadians(an2[k2++]); circleBtn(c,acx+(float)Math.cos(t)*D2,acy-(float)Math.sin(t)*D2,r2,"Block",a.blockHeld?0x4a7ab0:0x2a4a6a,0,()->g.blockHeldIn=true,()->g.blockHeldIn=false,null); }
            { double t=Math.toRadians(an2[k2++]); circleBtn(c,acx+(float)Math.cos(t)*D2,acy-(float)Math.sin(t)*D2,r2,"\u2665"+g.potions,0x802040,0,null,null,()->{ if(!g.usePotion()) showToast("No potion / full health"); }); }
            if(!g.command&&a.gear[0]!=null){ double t=Math.toRadians(an2[k2++]); circleBtn(c,acx+(float)Math.cos(t)*D2,acy-(float)Math.sin(t)*D2,r2,"Art",0x7a4a20,Math.max(0f,a.artCd)/Math.max(1f,g.artCdOf(a)),null,null,()->{ if(!g.weaponArt(g.active)) showToast(g.active.artCd>0?"Art recharging":"No foe in reach for "+Game.ART_NAME[Math.max(0,Math.min(6,g.active.gear[0].wtype))]); }); }
            if(!g.command){ double t=Math.toRadians(an2[Math.min(3,k2)]); circleBtn(c,acx+(float)Math.cos(t)*D2,acy-(float)Math.sin(t)*D2,r2,"Sneak",a.sneak?0x6a4a9a:0x3a2a5a,0,null,null,()->g.toggleSneak()); } }
        else { circleBtn(c,acx+(float)Math.cos(Math.toRadians(172))*D1,acy-(float)Math.sin(Math.toRadians(172))*D1,r1,"\u2665"+g.potions,0x802040,0,null,null,()->{ if(!g.usePotion()) showToast("No potion / full health"); }); }
        // ---- contextual quick buttons: a flow layout that wraps instead of overlapping ----
        qStep=u(46); qN=0;
        if(landscape){ qRight=acx-u(168); qBottomY=H-m; qPerRow=Math.max(2,Math.min(7,(int)((qRight-W*0.40f)/qStep))); } else { qRight=W-m; qBottomY=acy-D2-r2-u(10); qPerRow=Math.max(3,Math.min(7,(int)((W-2*m)/qStep))); }
        if(g.af&&!g.command) quick(c,"Stop",0x8a2a2a,0,null,null,()->g.stopAutoFight());
        World.Poi hub=g.hub(); if(hub!=null&&!g.command) quick(c,"Enter",0x2a7a3a,0,null,null,()->{ hubPoi=hub; open(S_HUB); });
        if((g.gatherTarget!=null||g.gathering)&&!g.command) quick(c,g.gathering?"...":g.gatherLabel(),0x7a6a2a,g.gathering?1f-g.gatherProg:0,null,null,()->g.startGather());
        if(a.mount>0&&!g.command) quick(c,a.riding?"Dismount":a.dismountT>0?(int)Math.ceil(a.dismountT)+"s":"Ride",a.riding?0x2a6a8a:0x6a4a2a,0,null,null,()->g.toggleRide(g.active));
        if(!g.command) seaButtons(c,g,a,helm);
        if(a.sneak&&!g.command&&!helm){ quick(c,"Toss",0x4a4a5a,Math.max(0f,g.tossCd)/3f,null,null,()->{ if(!g.tossStone()) showToast("Not ready"); });
            if(g.infilKind>=0) quick(c,"Stop",0x7a3030,g.infilT/Math.max(0.1f,g.infilNeed),null,null,()->g.infilCancel()); }
        if(!g.command&&!helm&&!(a.sneak&&g.infilKind>=0)&&g.infilSite()!=null){ World.Poi ip=g.infilSite(); String[] nm={"Poison","Loot","Slay"}; for(int k=0;k<3;k++){ final int kk=k; quick(c,nm[k],g.infilUsed(ip,k)?0x444444:0x5a3a7a,0,null,null,()->g.infilStart(kk)); } }
        if(!g.command&&!helm){ for(int ai=0;ai<Trees.NAB;ai++){ if(!g.abilityUnlocked(a,ai)) continue; final int aii=ai; quick(c,Trees.AB_NAME[ai],0x6a3a8a,Math.max(0f,a.abCd[ai])/Trees.AB_CD[ai],()->{ if(!g.useAbility(g.active,aii)) showToast(g.active.abCd[aii]>0?"Recharging":"Cannot use now"); },null,null); }
            final Game.Unit lu=a; java.util.ArrayList<Integer> la=g.lore.bar(a); if(!la.isEmpty()){ int ni=0; boolean anyR=false,anyT=false; for(int id:la){ if(ni>=12) break; final int fid=id; Lore.R r=Lore.REC[id]; if(r.kind==Lore.RUNE) anyR=true; else anyT=true; String nmv=r.name.split(" ")[0]; if(nmv.length()>9) nmv=nmv.substring(0,8)+"\u2026"; boolean dry=r.kind==Lore.RUNE?a.mana<r.cost*0.5f:a.heat+g.lore.heatCost(a,r)>100f;
                quick(c,nmv,r.kind==Lore.RUNE?(dry?0x40307a:0x6a3aba):(dry?0x704010:0xb06820),Math.max(0f,a.lcd[id])/Math.max(0.1f,g.lore.cooldownOf(a,r)),null,null,()->g.lore.cast(lu,fid)); ni++; }
                int rowsUsed=(qN+qPerRow-1)/qPerRow; float by=qBottomY-rowsUsed*qStep-u(8); float bw=Math.min(u(220),qPerRow*qStep); if(anyR) bar(c,qRight-bw,by,bw,u(6),Math.max(0f,a.mana)/g.lore.maxMana(a),0x5090ff); if(anyT) bar(c,qRight-bw,by-u(9),bw,u(6),Math.min(1f,a.heat/100f),a.heat>80?0xff3020:0xffa030); } }
        // ---- bottom-left: the floating joystick and the message log ----
        joyR=u(58); { String sl=g.statusLine(a); if(joyOn){ p.setColor(0x44ffffff); c.drawCircle(joyCx,joyCy,joyR,p); p.setColor(0x88ffffff); c.drawCircle(joyCx+thumbX,joyCy+thumbY,u(26),p); if(sl.length()>0) txt(c,sl,joyCx,joyCy-joyR-u(10),11,0xffffa0,Paint.Align.CENTER,true); }
            else if(!g.command){ float ix=Math.max(joyR+m,Math.min(W*0.5f-joyR,u(86)+m)),iy=H-joyR-u(20); p.setColor(0x22ffffff); c.drawCircle(ix,iy,joyR,p); p.setColor(0x33ffffff); c.drawCircle(ix,iy,u(22),p); if(sl.length()>0) txt(c,sl,ix,iy-joyR-u(10),11,0xffffa0,Paint.Align.CENTER,true); } }
        { long now=System.currentTimeMillis(); String lastMsg=g.log.isEmpty()?null:g.log.get(g.log.size()-1); if(g.log.size()!=logN||(lastMsg!=null&&!lastMsg.equals(logLast))){ logN=g.log.size(); logLast=lastMsg; logUntil=now+7000; }
          if(now<logUntil&&!g.log.isEmpty()){ int maxL=landscape?4:3; int cntL=Math.min(maxL,g.log.size()); float lw=landscape?W*0.36f:Math.min(W-2*m,rightEnd-m); float alpha=Math.min(1f,(logUntil-now)/1500f); float ly=H-joyR*2-u(34); if(landscape){ while(cntL>1&&ly-(cntL-1)*u(15)-u(13)<rosterBottom+u(4)) cntL--; } else ly=rosterBottom+u(10)+u(13)+(cntL-1)*u(15); float top=ly-(cntL-1)*u(15)-u(13);
            rrect(c,m-u(4),top,lw+u(8),cntL*u(15)+u(6),((int)(alpha*0x66)<<24)|0x101018,0);
            for(int i=g.log.size()-1,shown=0;i>=0&&shown<cntL;i--){ txt(c,fit(g.log.get(i),lw,11),m,ly,11,((int)(alpha*255)<<24)|0xffffff); ly-=u(15); shown++; } } }
        if(g.command){ txt(c,"COMMAND VIEW \u2014 tap ground to move party, tap enemy to focus, tap a hero to control it",W/2,H-u(8),11,0xffd070,Paint.Align.CENTER,true); }
    }
    void skillBtn(Canvas c,Game g,Game.Unit a,int i,float cx,float cy,float r){
        int s=g.skillId(a,i); float cd=g.skillCd(a,i); float f=cd>0?cd/Defs.SKILL_CD[s]:0; String n=Defs.SKILL_NAME[s]; String lab=n;
        btnIcon=Art.skill(s); circleBtn(c,cx,cy,r,lab,0x305090,f,()->{ g.castSkill(g.active,i); },null,null); btnIcon=null; }
    void drawMini(Canvas c,Renderer.HudData hd,Game g,float cx,float cy,float r){
        
        if(mini==null){ mini=Bitmap.createBitmap(40,40,Bitmap.Config.ARGB_8888); }
        if(hd.mini!=lastMini){ mini.setPixels(hd.mini,0,40,0,0,40,40); lastMini=hd.mini; }
        c.save(); path.reset(); path.addCircle(cx,cy,r,Path.Direction.CW); c.clipPath(path); rf.set(cx-r,cy-r,cx+r,cy+r);
        c.drawBitmap(mini,null,rf,null); float k=r/(20*hd.mScale);
        for(Renderer.Mark m:hd.marks){ float mx=cx+(m.x-hd.miniCx)*k,my=cy+(m.y-hd.miniCz)*k; if(m.kind==14){ p.setColor(0xff000000); c.drawCircle(mx+u(5),my-u(5),u(4.2f),p); p.setColor(0xff000000|m.color); c.drawCircle(mx+u(5),my-u(5),u(3.2f),p); } else if(m.kind==13){ p.setColor(0xffffffff); c.drawCircle(mx,my,u(4.6f),p); p.setColor(0xff000000|m.color); c.drawCircle(mx,my,u(3.4f),p); } else if(m.kind==12){ p.setColor(0xff000000|m.color); c.drawRect(mx-u(3),my-u(3),mx+u(3),my+u(3),p); } else if(m.kind<10){ p.setColor(0xff000000|m.color); c.drawRect(mx-u(4),my-u(4),mx+u(4),my+u(4),p); } else { p.setColor(0xff000000|m.color); c.drawCircle(mx,my,m.kind==11?u(2):u(2.6f),p); } }
        c.restore(); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2)); p.setColor(0xccffffff); c.drawCircle(cx,cy,r,p); p.setStyle(Paint.Style.FILL);
    }

    // ---------------- menus ----------------
    String panelBanner;
    void panel(Canvas c,String title,boolean showClose){
        p.setStyle(Paint.Style.FILL); p.setColor(0xcc04060a); c.drawRect(0,0,W,H,p); float x=u(14),y=u(10),w=W-u(28),h=H-u(20);
        rf.set(x,y+u(3),x+w,y+h+u(3)); p.setColor(0x66000000); c.drawRoundRect(rf,u(12),u(12),p);
        gradRect(c,x,y,w,h,u(12),0xf5232a3a,0xf50d1018); Art.drawRound(c,"panel_dark",x+u(2),y+u(2),w-u(4),h-u(4),u(10),70); if(panelBanner!=null&&Art.drawRound(c,panelBanner,x+u(3),y+u(3),w-u(6),u(60),u(9),210)) gradRect(c,x+u(3),y+u(3),w-u(6),u(60),u(9),0x00000000,0xc00d1018);
        gradRect(c,x+u(3),y+u(3),w-u(6),Math.min(u(52),h*0.3f),u(10),0x40e6c76a,0x00e6c76a);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2.2f)); p.setColor(0xffc9a04a); rf.set(x,y,x+w,y+h); c.drawRoundRect(rf,u(12),u(12),p);
        p.setStrokeWidth(u(1f)); p.setColor(0x88c9a04a); rf.set(x+u(5),y+u(5),x+w-u(5),y+h-u(5)); c.drawRoundRect(rf,u(8),u(8),p); p.setStyle(Paint.Style.FILL);
        diamond(c,x+u(5),y+u(5),u(4),0xffe6c76a); diamond(c,x+w-u(5),y+u(5),u(4),0xffe6c76a); diamond(c,x+u(5),y+h-u(5),u(4),0xffe6c76a); diamond(c,x+w-u(5),y+h-u(5),u(4),0xffe6c76a);
        { float tmax=w-u(28)-(showClose?u(96):0); float ts=21; while(ts>14&&tw(title,ts)>tmax) ts-=1f; serifTxt(c,fit(title,tmax,ts),x+u(16),y+u(31),ts,0xf0d27a,Paint.Align.LEFT);
          float ly=y+u(36); p.setColor(0x77c9a04a); c.drawRect(x+u(14),ly,x+w-u(14),ly+u(1),p); diamond(c,x+w/2,ly+u(0.5f),u(3),0xffe6c76a); }
        if(showClose) button(c,x+w-u(90),y+u(8),u(80),u(30),"Close",0xcc7a3a3a,()->open(g()!=null&&screen!=S_PAUSE&&screen!=S_HELP&&screen!=S_TITLE?(screen==S_RECRUIT||screen==S_SHOP||screen==S_CLASS?S_HUB:S_PAUSE):(game==null?S_TITLE:S_NONE)));
    }
    Game g(){ return game; }
    void listBegin(float top){ listRect.set(u(22),top,W-u(22),H-u(18)); inList=true; }
    void listEnd(float contentH){ inList=false; scrollMax=Math.max(0,contentH-listRect.height()); if(scroll>scrollMax) scroll=scrollMax; if(scroll<0) scroll=0; }

    void drawMenu(Canvas c,Game g){
        switch(screen){
        case S_HELP: panel(c,"How to Play",true);
            String[] t={"You begin as a homeless orphan. Fight wolves, bandits and beasts to level up and loot weapons & armor.",
              "Touch anywhere on the LEFT to place a floating stick and move; drag the right side to turn the camera, pinch with two fingers to zoom. Tap your hero card (top-left) for gear. ATK swings/shoots; two skill buttons depend on your class.",
              "Visit towns & villages (tap 'Enter' when near): rest, recruit heroes, buy gear, switch your fighting style, claim the town.",
              "Clear bandit camps, ruins and forts to conquer them. Owned settlements earn gold and can be upgraded (walls, barracks, market, keep).",
              "Recruit up to 8 heroes. Switch between them with ⇄ or the party list. Hire soldiers to build each hero's squad.",
              "Map button = command view: tap ground to move your party, tap an enemy to focus it. Fol/Hold/Chg sets party behavior.",
              "Own 6 settlements + a Keep and you can be crowned King; 25 settlements lets you proclaim an Empire. The world is endless — enemies scale with distance.",
              "Your deeds shape your Conscience (Menu): mercy, alms and justice raise it, sacking and betrayal lower it. Tyrants and paragons get different perks; set taxes and war conduct there.",
              "'Unciv Empire' (Menu) opens the full Unciv strategy game with your realm exported: settlements, gold and learning carry in; tap Resume. Results are paid out when you come back."};
            float hy=u(70); for(String s:t){ hy=wrap(c,s,u(30),hy,W-u(60),13)+u(8); } break;
        case S_PAUSE: panel(c,"Menu",true); {
            String[] names={"Resume","Inventory & Gear","Party & Squads","Quest Journal","Kingdom","Diplomacy","Conscience","Resources & Trade","Augments","Camp & Cook","Save Game","How to Play","Unciv Empire (grand strategy)","Main Menu"};
            int[] cols={0xcc2a7a3a,0xcc2a3a5a,0xcc2a3a5a,0xcc5a4a2a,0xcc3a4a6a,0xcc3a4a6a,0xcc3a4a6a,0xcc3a4a6a,0xcc3a4a6a,0xcc6a4a2a,0xcc2a5a4a,0xcc4a4a5a,0xcc7a3a3a,0xcc6a2a2a};
            int nc=Math.max(1,Math.min(3,(int)((W-u(44))/u(190)))); float gap=u(10),bw=(W-u(44)-gap*(nc-1))/nc,bh=u(46); listBegin(u(54)); c.save(); c.clipRect(listRect);
            float y0=listRect.top-scroll+u(4);
            for(int i=0;i<names.length;i++){ final int k=i; float x=u(22)+(i%nc)*(bw+gap),y=y0+(i/nc)*(bh+gap);
                button(c,x,y,bw,bh,fit(names[i],bw-u(12),14),cols[i],()->{ switch(k){ case 0: open(S_NONE); break; case 1: selHero=Math.max(0,g.roster.indexOf(g.active)); open(S_INV); break; case 2: open(S_PARTY); break; case 3: open(S_JOURNAL); break; case 4: open(S_KING); break; case 5: open(S_DIPLO); break; case 6: open(S_MORAL); break; case 7: open(S_RES); break; case 8: augConfirm=-1; open(S_AUG); break; case 9: open(S_FIRE); break; case 10: host.saveNow(); showToast("Game saved"); break; case 11: open(S_HELP); break; case 12: host.saveNow(); host.launchAtlas(); break; case 13: host.saveNow(); host.toTitle(); break; } }); }
            c.restore(); listEnd(((names.length+nc-1)/nc)*(bh+gap)+u(8)); } break;
        case S_INV: drawInv(c,g); break;
        case S_PARTY: drawParty(c,g); break;
        case S_KING: drawKing(c,g); break;
        case S_DIPLO: drawDiplo(c,g); break;
        case S_RES: drawRes(c,g); break;
        case S_AUG: drawAug(c,g); break;
        case S_TAL: drawTal(c,g); break;
        case S_BNT: drawBnt(c,g); break;
        case S_MORAL: drawMoral(c,g); break;
        case S_DILEMMA: drawDilemma(c,g); break;
        case S_MERCHANT: drawMerchant(c,g); break;
        case S_TREE: drawTree(c,g); break;
        case S_PORT: drawPort(c,g); break;
        case S_CAMP: drawCamp(c,g); break;
        case S_CREW: drawCrew(c,g); break;
        case S_LORE: drawLore(c,g); break;
        case S_GAMES: drawGames(c,g); break;
        case S_WONDER: drawWonders(c,g); break;
        case S_FOLK: drawFolk(c,g); break;
        case S_JOURNAL: drawJournal(c,g); break;
        case S_POP: drawPop(c,g); break;
        case S_CREED: drawCreed(c,g); break;
        case S_NEM: drawWar(c,g); break;
        case S_BEAST: drawBeasts(c,g); break;
        case S_NECRO: drawNecro(c,g); break;
        case S_ALCH: drawAlch(c,g); break;
        case S_COURT: drawCourt(c,g); break;
        case S_SPY: drawSpy(c,g); break;
        case S_TRIALS: drawTrials(c,g); break;
        case S_FIRE: drawFire(c,g); break;
        case S_DEST: drawDestiny(c,g); break;
        case S_JOBS: drawJobs(c,g); break;
        case S_EVENTS: drawEvents(c,g); break;
        case S_BEST: drawBest(c,g); break;
        case S_EXPED: drawExped(c,g); break;
        case S_SEASON: drawSeason(c,g); break;
        case S_PIT: drawPit(c,g); break;
        case S_FEATS: drawFeats(c,g); break;
        case S_HUB: drawHub(c,g); break;
        case S_SHOP: drawShop(c,g); break;
        case S_RECRUIT: drawRecruit(c,g); break;
        case S_CLASS: drawClass(c,g); break;
        case S_ATLAS: drawAtlas(c,g); break;
        }
    }
    float wrap(Canvas c,String s,float x,float y,float w,float size){ tp.setTextSize(size*d); String[] words=s.split(" "); StringBuilder line=new StringBuilder(); for(String wd:words){ String t=line.length()==0?wd:line+" "+wd; if(tp.measureText(t)>w&&line.length()>0){ txt(c,line.toString(),x,y,size,0xffffff,Paint.Align.LEFT,false); y+=u(size+4); line=new StringBuilder(wd);} else line=new StringBuilder(t); } txt(c,line.toString(),x,y,size,0xffffff,Paint.Align.LEFT,false); return y+u(size+2); }

    float dmgOf(Game g,Game.Unit h){ return g.atkDamage(h); }
    Item sellArm;
    void drawInv(Canvas c,Game g){
        panel(c,"Inventory & Gear",true); if(selHero>=g.roster.size()||selHero<0) selHero=0; final Game.Unit h=g.roster.get(selHero);
        final boolean port=W<H||W<u(560); final boolean cmp=!port&&H<u(470); if(port){ listBegin(u(54)); c.save(); c.clipRect(listRect); } float x=u(24),y=port?listRect.top-scroll+u(2):u(52),lw=port?W-u(48):W*0.42f;
        button(c,x,y,u(44),u(34),"<",0xcc3a4a6a,()->{ selHero=(selHero+g.roster.size()-1)%g.roster.size(); }); button(c,x+lw-u(44),y,u(44),u(34),">",0xcc3a4a6a,()->{ selHero=(selHero+1)%g.roster.size(); });
        txt(c,h.name,x+lw/2,y+u(20),15,0xffffff,Paint.Align.CENTER,true); y+=cmp?u(46):u(46);
        txt(c,"Level "+h.level+" "+Defs.CLASS[h.cls].name+(h==g.active?" (active)":""),x,y,13,0xffd24a); y+=cmp?u(15):u(18);
        txt(c,"HP "+(int)h.hp+"/"+(int)h.maxhp+"   Damage "+(int)g.atkDamage(h)+"   Armor "+(int)g.armor(h),x,y,12,0xffffff); y+=cmp?u(14):u(16);
        txt(c,"XP "+h.xp+"/"+Game.xpNeed(h.level)+"   Skills: "+Defs.SKILL_NAME[Defs.CLASS[h.cls].s1]+", "+Defs.SKILL_NAME[Defs.CLASS[h.cls].s2],x,y,11,0xaaddff); y+=cmp?u(15):u(18);
        if(h!=g.active){ int bl=g.bonds.level(h),bt=g.bonds.trait(h); txt(c,"Bond: "+Bonds.TRAIT[bt]+"  Lv "+bl+"/"+Bonds.MAXLV+(bl<Bonds.MAXLV?"  ("+(int)g.bonds.xpOf(h)+"/"+(int)Bonds.nextNeed(bl)+")":"  SWORN"),x,y,12,0xffff90b0); y+=u(15);
            if(!cmp) y=wrap(c,Bonds.TRAIT_DESC[bt]+(bl>=3?" "+Bonds.PERK3[bt]+".":" Perk at Lv3: "+Bonds.PERK3[bt]+".")+(bl>=5?" "+Bonds.PERK5[bt]+".":" Lv5: "+Bonds.PERK5[bt]+"."),x,y,lw,10)+u(3);
            if(bl<Bonds.MAXLV){ final boolean can=g.bonds.canGift(h); button(c,x,y,lw,u(26),"Give a gift ("+Bonds.giftCost(h)+" gold)",can?0xcc8a3a5a:0x88444455,()->{ g.bonds.gift(h); }); y+=cmp?u(28):u(30); } }
        else y+=u(4);
        for(int i=0;i<5;i++){ final int slot=i; Item it=h.gear[i]; float sh=cmp?u(24):u(34); rrect(c,x,y,lw,sh,0x88202a3a,it!=null?0xff000000|it.color():0x44ffffff);
            if(cmp){ txt(c,Defs.SLOT[i],x+u(6),y+u(17),10,0x99aabb); float nx=x+u(50); if(it!=null){ String st=it.stat(); float sw2=tw(st,11); txt(c,st,x+lw-u(6),y+u(17),11,0xffffff,Paint.Align.RIGHT,true); txt(c,fit(it.name,lw-u(62)-sw2,12),nx,y+u(17),12,it.color()); } else txt(c,"— empty —",nx,y+u(17),12,0x777788); }
            else { txt(c,Defs.SLOT[i],x+u(6),y+u(13),10,0x99aabb); if(it!=null){ txt(c,it.name,x+u(6),y+u(27),12,it.color()); txt(c,it.stat(),x+lw-u(6),y+u(27),11,0xffffff,Paint.Align.RIGHT,true); } else txt(c,"— empty —",x+u(6),y+u(27),12,0x777788); }
            reg(x,y,lw,sh,()->{ g.unequip(h,slot); }); y+=sh+(cmp?u(3):u(4)); }
        for(int ss=0;ss<Relics.SET_NAME.length;ss++) if(Relics.worn(h.gear,ss)>0) y=wrap(c,Relics.setStatus(h.gear,ss),x,y,lw,10)+u(3);
        if(Relics.legendsWorn(h.gear)>0) y=wrap(c,Relics.collectionLine(h.gear),x,y,lw,10)+u(3);
        button(c,x,y,lw/2-u(3),cmp?u(28):u(34),"Use Potion",0xcc802040,()->{ int sv=g.potions; Game.Unit sa=g.active; g.active=h; if(!g.usePotion()) showToast("Can't use"); g.active=sa; });
        button(c,x+lw/2+u(3),y,lw/2-u(3),cmp?u(28):u(34),"Make Active",0xcc2a6a4a,()->{ if(!h.down&&!h.dead) { g.setActive(h); } });
        // right: inventory list
        y+=u(40); float rx=port?x:x+lw+u(12),rw=port?lw:W-rx-u(24); float pty=port?y+u(12):u(66); txt(c,"Pack ("+g.inv.size()+"/60) — tap to equip on "+h.name.split(" ")[0],rx,pty,12,0xffffff);
        if(!port) listBegin(u(74)); ArrayList<Item> items=new ArrayList<>(g.inv); Collections.sort(items,(a,b)->a.slot!=b.slot?a.slot-b.slot:Float.compare(b.power,a.power));
        float ly=port?pty+u(14):listRect.top-scroll; float rowH=u(44); if(!port){ c.save(); c.clipRect(rx,listRect.top,rx+rw,listRect.bottom); }
        for(final Item it:items){ if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ boolean better=g.betterThanEquipped(h,it); rrect(c,rx,ly,rw,rowH-u(3),0x88202a3a,0x55000000|it.color());
            float is=rowH-u(9); itemIcon(c,it,rx+u(4),ly+u(3),is); float ix=rx+u(4)+is+u(6); txt(c,fit(it.name,rw-u(80)-(ix-rx)-u(4),12),ix,ly+u(15),12,it.color()); txt(c,fit(Defs.SLOT[it.slot]+" · ilvl "+it.ilvl+" · "+it.stat()+(better?"  ▲":""),rw-u(80)-(ix-rx)-u(4),10),ix,ly+u(30),10,better?0x80ff80:0xaaaaaa);
            rf.set(rx,ly,rx+rw-u(80),ly+rowH-u(3)); Reg r=reg(rx,ly,rw-u(80),rowH-u(3),()->g.equip(h,it)); final boolean armed=sellArm==it; button(c,rx+rw-u(76),ly+u(3),u(72),rowH-u(9),armed?"Sure? "+Math.max(1,it.value/2):"Sell "+Math.max(1,it.value/2),armed?0xccaa2a1a:0xcc6a4a1a,()->{ if(sellArm==it){ sellArm=null; g.sell(it); } else sellArm=it; }); }
            ly+=rowH; }
        c.restore(); if(port) listEnd(ly-(listRect.top-scroll)+u(10)); else listEnd(items.size()*rowH);
        if(items.isEmpty()) txt(c,"Your pack is empty. Defeat enemies to find loot!",rx+u(6),(port?pty:u(66))+u(34),12,0xaaaaaa);
    }
    void drawParty(Canvas c,Game g){
        panel(c,"Party & Squads",true); final boolean nar=W<u(720); float x=u(24),y=u(52);
        final Game.Team ptm=g.playerTeam(); float sg=u(4),sw=nar?(W-u(48)-sg*4)/5f:u(72);
        for(int i=0;i<5;i++){ final int k=i; boolean ok=g.stanceOk(i); button(c,x+i*(sw+sg),y,sw,u(32),Game.STANCE_NAME[i].replace("Shield Wall","Wall"),!ok?0x66333333:ptm!=null&&ptm.stance==i?0xcc2a8a4a:0xcc3a4a6a,()->{ if(ptm==null) return; if(!g.stanceOk(k)) showToast(k==3?"Learn Silent Company (Shadow tree) to unlock":"Learn Shield Wall (Warcraft tree) to unlock"); else ptm.stance=k; }); }
        float top2;
        if(!nar){ txt(c,"Roster "+g.roster.size()+"/8  ·  Gold "+g.gold,x+u(390),y+u(21),13,0xffe080); button(c,W-u(170),y,u(146),u(32),"Runes & Tech",0xcc5a3a8a,()->{ loreHero=null; open(S_LORE); }); button(c,W-u(170),y+u(36),u(146),u(32),"Quest Journal"+(g.folk.act.isEmpty()?"":" ("+g.folk.act.size()+")"),0xcc7a5a2a,()->open(S_JOURNAL)); top2=u(124); }
        else { float hw=(W-u(48)-u(6))/2f; float y2=y+u(38); button(c,x,y2,hw,u(30),"Runes & Tech",0xcc5a3a8a,()->{ loreHero=null; open(S_LORE); }); button(c,x+hw+u(6),y2,hw,u(30),"Journal"+(g.folk.act.isEmpty()?"":" ("+g.folk.act.size()+")"),0xcc7a5a2a,()->open(S_JOURNAL)); txt(c,"Roster "+g.roster.size()+"/8  ·  Gold "+g.gold,x,y2+u(48),12,0xffe080); top2=y2+u(56); }
        listBegin(top2); float ly=listRect.top-scroll,rowH=nar?u(236):u(124); c.save(); c.clipRect(listRect);
        for(int i=0;i<g.roster.size();i++){ final Game.Unit h=g.roster.get(i); final int idx=i; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){
            rrect(c,u(24),ly,W-u(48),rowH-u(5),0x88202a3a,h==g.active?0xffffd24a:0x44ffffff); Defs.Cls cl=Defs.CLASS[h.cls]; float pw=u(68),tx=u(34)+pw; portrait(c,h.cls,u(34),ly+u(12),u(60)); float tw0=(nar?W-u(68):W-u(68)-u(330))-pw;
            txt(c,fit(h.name+"  —  L"+h.level+" "+cl.name+(h.down?"  (DOWN)":"")+(i>0?"   ["+Creed.MOOD[Creed.tier(h.appr)]+"]":""),tw0,14),tx,ly+u(18),14,0xffffff); txt(c,fit(cl.desc,tw0,11),tx,ly+u(34),11,0xaaaaaa);
            txt(c,fit("Skills: "+Defs.SKILL_NAME[cl.s1]+" · "+Defs.SKILL_NAME[cl.s2]+"   HP "+(int)h.hp+"/"+(int)h.maxhp+"   Squad "+g.soldierCount(h)+"/"+g.squadCap(h),tw0,11),tx,ly+u(50),11,0xaaddff);
            bar(c,tx,ly+u(58),nar?W-u(68)-pw:u(160),u(7),h.hp/h.maxhp,0x40d060);
            txt(c,fit("Team: "+(h.team!=null?h.team.name+" ("+Game.ORDER_NAME[h.team.order]+")":"-"),tw0,11),tx,ly+u(80),11,0xffd070);
            float qy=ly+u(94); { String ql=g.questLine(h); if(ql.length()>0) txt(c,fit(ql,tw0,10),tx,qy,10,h.qStage>=3?0xffd24a:0xc8e8a0); }
            final Game.Team pt2=g.playerTeam(); boolean inMine=h.team==pt2; boolean alone=h.team!=null&&h.team.members.size()==1; final int rc2=g.reassureCost(h);
            if(h.dissent>=20f) txt(c,fit("Unrest "+(int)h.dissent+"%"+(g.clashes(h)?" - your reputation clashes with his creed":" - calming"),tw0,10),tx,qy+u(13),10,h.dissent>=60f?0xffff6060:0xffffc060);
            float gx,gy,cw,rh=u(30),gp=u(6); if(nar){ gx=u(34); gy=ly+u(118); cw=(W-u(68)-2*gp)/3f; } else { cw=u(98); gx=W-u(24)-3*cw-2*gp; gy=ly+u(8); }
            String tl="Talents"+(g.talentPoints(h)>0?" ("+g.talentPoints(h)+")":""),sl="Skills"+(g.skillPoints(h)>0?" ("+g.skillPoints(h)+")":"");
            button(c,gx,gy,cw,rh,"Control",0xcc2a6a4a,()->{ if(!h.down) g.setActive(h); });
            button(c,gx+cw+gp,gy,cw,rh,"Gear",0xcc3a4a6a,()->{ selHero=idx; open(S_INV); });
            button(c,gx+2*(cw+gp),gy,cw,rh,tl,g.talentPoints(h)>0?0xcc8a6a1a:0xcc3a4a6a,()->{ selHero=idx; open(S_TAL); });
            float r2=gy+rh+gp; boolean canHire=g.gold>=g.hireCost(h)&&g.soldierCount(h)<g.squadCap(h);
            button(c,gx,r2,2*cw+gp,rh,"Hire soldier "+g.hireCost(h)+"g",canHire?0xcc7a5a1a:0x884a4a4a,()->{ if(!g.hireSoldier(h)) showToast("Need gold or squad is full"); });
            button(c,gx+2*(cw+gp),r2,cw,rh,sl,g.skillPoints(h)>0?0xcc8a6a1a:0xcc3a4a6a,()->{ selHero=idx; open(S_TREE); });
            float r3=r2+rh+gp;
            button(c,gx,r3,cw,rh,inMine?"In your team":"To my team",inMine?0x88444444:0xcc2a6a6a,()->{ if(!inMine&&pt2!=null) g.assignHero(h,pt2); });
            button(c,gx+cw+gp,r3,cw,rh,alone?"Leads own":"Lead own team",alone?0x88444444:0xcc6a4a8a,()->{ if(!alone) g.heroOwnTeam(h); });
            if(h.dissent>=20f) button(c,gx+2*(cw+gp),r3,cw,rh,"Reassure "+rc2+"g",g.gold>=rc2?0xcc8a6a1a:0x88444444,()->{ if(!g.reassure(h)) showToast("Not enough gold"); }); }
            ly+=rowH; }
        c.restore(); listEnd(g.roster.size()*rowH);
    }
    void drawDiplo(Canvas c,final Game g){
        g.initRelations(); panel(c,"Diplomacy - Rival Lords",true); float x=u(24),y=u(52);
        txt(c,"Allies: "+g.allies()+"   Vassals: "+g.vassals()+"   Tribute & trade: ~"+(int)g.tributePerMin()+"g/min   Gold: "+g.gold,x,y+u(14),12,0xffe080);
        txt(c,"Conquering a realm's towns angers it; take 5 and its lord kneels as your vassal. Allies defend you and pay trade.",x,y+u(30),10,0xaaddff);
        listBegin(u(96)); float ly=listRect.top-scroll,rowH=u(74); c.save(); c.clipRect(listRect);
        for(int r=0;r<Defs.REALM.length;r++){ final int rr=r; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){
            int st=g.stance[r]; int sc=st==Game.ST_WAR?0xffff6060:st==Game.ST_ALLY?0xff60e080:st==Game.ST_VASSAL?0xffd080ff:0xffcccccc;
            rrect(c,u(24),ly,W-u(48),rowH-u(5),0x88202a3a,0x44ffffff);
            txt(c,Defs.REALM[r]+" - "+g.lordName(r)+"   ·   power "+String.format("%.1f",g.lordPower[r])+(g.heldNear(r)>0?"   ·   +"+g.heldNear(r)+" seized":""),u(34),ly+u(18),13,0xffffff); txt(c,Game.ST_NAME[st]+"   relations "+g.rel[r]+"   towns taken "+g.taken[r]+"/5",u(34),ly+u(34),11,sc);
            bar(c,u(34),ly+u(42),u(180),u(7),(g.rel[r]+100)/200f,g.rel[r]>=0?0x40d060:0xd05040);
            float bx=W-u(24)-u(330),bw=u(104);
            if(st==Game.ST_VASSAL) txt(c,"Pays tribute to you",bx,ly+u(30),12,0xffd080ff);
            else { int gc=g.giftCost(r); button(c,bx,ly+u(10),bw,u(28),"Gift "+gc+"g",g.gold>=gc?0xcc2a6a4a:0x88444444,()->{ if(!g.giveGift(rr)) showToast("Not enough gold"); });
                if(st==Game.ST_WAR){ int tc=g.truceCost(r); button(c,bx+bw+u(6),ly+u(10),bw+u(30),u(28),"Truce "+tc+"g",g.gold>=tc?0xcc8a4a2a:0x88444444,()->{ if(!g.buyTruce(rr)) showToast("Not enough gold"); }); }
                else if(st==Game.ST_NEUTRAL){ int ac=g.allianceCost(r); boolean ok=g.rel[r]>=50&&g.gold>=ac; button(c,bx+bw+u(6),ly+u(10),bw+u(30),u(28),g.rel[r]>=50?"Alliance "+ac+"g":"Alliance (rel 50+)",ok?0xcc2a4a8a:0x88444444,()->{ if(!g.proposeAlliance(rr)) showToast(g.rel[rr]<50?"Relations too low":"Not enough gold"); }); } } }
            if(ly+rowH>=listRect.top&&ly<=listRect.bottom&&g.stance[r]!=Game.ST_VASSAL){ float bx=W-u(24)-u(330),bw=u(104); int fc=g.fundCost(r),sc2=g.sabotageCost(r); button(c,bx,ly+u(42),bw,u(24),"Fund "+fc+"g",g.gold>=fc?0xcc2a5a6a:0x88444444,()->{ if(!g.fundLord(rr)) showToast("Not enough gold"); }); button(c,bx+bw+u(6),ly+u(42),bw+u(30),u(24),"Sabotage "+sc2+"g",g.gold>=sc2?0xcc7a2a5a:0x88444444,()->{ if(!g.sabotageLord(rr)) showToast("Not enough gold"); }); }
            ly+=rowH; }
        float extra=0; if(!g.lordLog.isEmpty()){ txt(c,"NEWS OF THE LORDS' WARS",u(30),ly+u(16),11,0xffffd060); ly+=u(24); extra+=u(24); for(String ln:g.lordLog){ if(ly+u(16)>=listRect.top&&ly<=listRect.bottom) txt(c,"• "+ln,u(34),ly+u(12),10,0xffbbc8dd); ly+=u(16); extra+=u(16); } }
        c.restore(); listEnd(Defs.REALM.length*rowH+extra);
    }
    String matLine(Game g){ StringBuilder b=new StringBuilder(); for(int i=0;i<4;i++){ b.append(Game.MAT_NAME[i]).append(' ').append((int)g.mat[i]).append(g.matRate[i]>=0?" (+":" (").append(String.format("%.0f",g.matRate[i])).append(")   "); } return b.toString()+"cap "+g.matCap(); }
    void drawRes(Canvas c,Game g){
        panel(c,"Resources & Trade",true); float x=u(24),y=u(52);
        txt(c,"Gold "+g.gold+"   ·   Army "+g.armyUpkeepMin()+" soldiers eat "+String.format("%.1f",g.armyUpkeepMin()*Game.EAT)+" food/min"+(g.starving?"   ·   FAMINE!":""),x,y+u(14),12,g.starving?0xffff6060:0xffe080);
        { StringBuilder rb=new StringBuilder(); for(int k=0;k<6;k++) if(g.rare[k]>0) rb.append(g.rare[k]).append(' ').append(Defs.RARE_NAME[k]).append("  "); txt(c,"Hunted "+g.hunted+" beasts · Fished "+g.fished+(g.fished==1?" catch":" catches")+" · Ambushes "+g.ambushes+(rb.length()>0?"  ·  Trophies: "+rb.toString().trim():""),x,y+u(46),10,0xffe0a0); }
        txt(c,"Settlements produce materials by terrain. Spend them on buildings, troops, and the crown. Storage cap "+g.matCap()+" (Keeps and settlements raise it).",x,y+u(32),10,0xffaaddff);
        listBegin(u(100)); float ly=listRect.top-scroll,rowH=u(74); c.save(); c.clipRect(listRect);
        for(int i=0;i<4;i++){ final int ri=i; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),rowH-u(6),0x88202a3a,0x55000000|Game.MAT_COLOR[i]);
            txt(c,Game.MAT_NAME[i]+": "+(int)g.mat[i]+" / "+g.matCap()+"   net "+String.format("%+.1f",g.matRate[i])+"/min",u(34),ly+u(20),14,Game.MAT_COLOR[i]|0xff000000);
            float bw=(W-u(110))/4f,bx=u(34),by=ly+u(30); int[] qs={10,50};
            for(int k=0;k<2;k++){ final int q=qs[k]; int bp=g.buyPrice(i,q),sp=g.sellPrice(i,q);
                button(c,bx+k*2*bw,by,bw-u(6),u(30),"Buy "+q+" · "+bp+"g",g.gold>=bp?0xcc2a6a4a:0x88444444,()->{ if(!g.buyMat(ri,q)) showToast(g.gold<g.buyPrice(ri,q)?"Not enough gold":"Storage full"); });
                button(c,bx+(k*2+1)*bw,by,bw-u(6),u(30),"Sell "+q+" · +"+sp+"g",g.mat[i]>=q?0xcc8a4a2a:0x88444444,()->{ if(!g.sellMat(ri,q)) showToast("Not enough "+Game.MAT_NAME[ri]); }); } }
            ly+=rowH; }
        // trade routes
        float extra=0; txt(c,"TRADE ROUTES ("+g.routes.size()+"/"+g.routeCap()+" - each Market level adds a slot)  ·  +"+String.format("%.0f",g.routesGoldPerMin())+" gold/min",u(30),ly+u(14),11,0xffffd060); ly+=u(22); extra+=u(22);
        for(final Game.Route rt:new ArrayList<>(g.routes)){ World.Poi pa=g.findPoi(rt.a),pb=g.findPoi(rt.b); if(pa==null||pb==null) continue; if(ly+u(40)>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),u(36),0x66202a3a,rt.susp>0?0x66ff6040:0x4440d060);
            txt(c,pa.name+" ⇄ "+pb.name+"  ("+(int)rt.dist+" m)",u(34),ly+u(15),12,0xffffff); txt(c,rt.susp>0?"SUSPENDED "+(int)rt.susp+"s"+(rt.ev!=null?" - bandits on the road!":""):"+"+String.format("%.1f",g.routeGoldPerMin(rt))+"g/min, +"+(int)(g.routeBonus(pa.id)*100)+"% yields"+(g.networkSize(rt.a)>=3?"  ·  chain of "+g.networkSize(rt.a)+" towns x"+String.format("%.2f",g.chainMul(rt)):""),u(34),ly+u(29),10,rt.susp>0?0xffff8060:0xffa0e0a0);
            button(c,W-u(24)-u(80),ly+u(6),u(74),u(24),"Close",0xcc7a3a3a,()->g.closeRoute(rt)); }
            ly+=u(40); extra+=u(40); }
        // candidate routes
        ArrayList<World.Poi[]> cands=new ArrayList<>(); ArrayList<String> own=new ArrayList<>(g.owned.keySet()); for(String ia:own){ World.Poi a=g.findPoi(ia); if(a==null) continue; World.Poi best=null; float bd=1e9f; for(String ib:own){ if(ib.equals(ia)) continue; World.Poi b=g.findPoi(ib); if(b==null||!g.canRoute(a,b)) continue; float d=g.routeDist(a,b); if(d<bd){ bd=d; best=b; } } if(best!=null){ boolean dup=false; for(World.Poi[] pr:cands) if(pr[0]==best&&pr[1]==a) dup=true; if(!dup) cands.add(new World.Poi[]{a,best}); } }
        if(!cands.isEmpty()){ txt(c,"OPEN A NEW ROUTE",u(30),ly+u(14),11,0xffffd060); ly+=u(22); extra+=u(22); }
        for(final World.Poi[] pr:cands){ if(ly+u(40)>=listRect.top&&ly<=listRect.bottom){ int rc=g.routeCost(pr[0],pr[1]); rrect(c,u(24),ly,W-u(48),u(36),0x44202a3a,0x33ffffff); txt(c,pr[0].name+" ⇄ "+pr[1].name+"  ("+(int)g.routeDist(pr[0],pr[1])+" m)",u(34),ly+u(22),12,0xffffffff);
            button(c,W-u(24)-u(130),ly+u(6),u(124),u(24),"Open "+rc+"g",g.gold>=rc?0xcc2a6a4a:0x88444444,()->{ if(!g.openRoute(pr[0],pr[1])) showToast("Not enough gold"); }); }
            ly+=u(40); extra+=u(40); }
        if(g.routes.size()>=g.routeCap()&&g.owned.size()>=2){ txt(c,"Route limit reached - upgrade Markets for more slots.",u(30),ly+u(14),10,0xffaaddff); extra+=u(24); }
        c.restore(); listEnd(4*rowH+extra);
    }
    void drawGames(Canvas c,Game g){
        final World.Poi p2=hubPoi; if(p2==null){ open(S_NONE); return; } final Tavern t=g.tavern; panel(c,"Tavern Games — "+p2.name,false); button(c,W-u(104),u(18),u(80),u(34),"Back",0xcc7a3a3a,()->{ if(t.stage==1) showToast("Finish the game first"); else { t.reset(); open(S_HUB); } });
        float x=u(28),y=u(66),w=W-u(56); txt(c,"Gold "+g.gold+"   ·   House purse "+(int)t.purse(p2)+"/"+(int)t.purseMax(p2)+"   ·   Played "+t.played+", won "+t.won+", net "+(t.net>=0?"+":"")+t.net+"g",x,y,12,0xffe080); y+=u(26);
        if(t.mode==0){ y=wrap(c,"Twenty-One Dice: roll as often as you dare, but go over 21 and you bust. The house draws to 18. Rogues, Duelists, Bards and Assassins cheat best.",x,y,w,10)+u(4);
            y=wrap(c,"Arm-Wrestling: best of three. Power beats Feint, Feint beats Patience, Patience beats Power. Your level and might decide the rest.",x,y,w,10)+u(14);
            float bw=(w-u(18))/4f; txt(c,"Dice stake",x,y,12,0xffffd24a); y+=u(8); for(int i=0;i<4;i++){ final int b=Tavern.BETS[i]; String bl=t.betBlock(p2,b); button(c,x+i*(bw+u(6)),y,bw,u(36),b+"g",bl==null?0xcc3a6a4a:0x88444444,()->{ String r=t.betBlock(p2,b); if(r!=null) showToast(r); else t.diceStart(p2,b); }); } y+=u(54);
            txt(c,"Arm-wrestling stake",x,y,12,0xffffd24a); y+=u(8); for(int i=0;i<4;i++){ final int b=Tavern.BETS[i]; String bl=t.betBlock(p2,b); button(c,x+i*(bw+u(6)),y,bw,u(36),b+"g",bl==null?0xcc6a4a2a:0x88444444,()->{ String r=t.betBlock(p2,b); if(r!=null) showToast(r); else t.armStart(p2,b); }); } return; }
        if(t.mode==1){ txt(c,"Twenty-One Dice   ·   stake "+t.bet+"g",x,y,14,0xffffd24a); y+=u(30); txt(c,"You: "+t.mine+(t.stage==2&&t.house>0?"      House: "+t.house:""),x,y,22,0xffffffff); y+=u(30); ly(c,t.msg,x,y,w); y+=u(40);
            if(t.stage==1){ float bw=(w-u(12))/3f; button(c,x,y,bw,u(44),"Roll",0xcc3a6a4a,()->t.diceRoll(p2)); button(c,x+bw+u(6),y,bw,u(44),"Hold",0xcc2a5a8a,()->t.diceHold(p2)); String cb=t.cheatBlock(); button(c,x+2*(bw+u(6)),y,bw,u(44),"Cheat ("+(int)(t.caughtChance()*100)+"% caught)",cb==null?0xcc8a3a3a:0x88444444,()->{ if(t.cheatBlock()==null) t.diceCheat(p2); }); }
            else endButtons(c,t,p2,x,y,w,true); return; }
        txt(c,"Arm-Wrestling   ·   stake "+t.bet+"g   ·   rounds "+t.myWins+" - "+t.oppWins+"   ·   your odds "+(int)(t.armChance()*100)+"%",x,y,14,0xffffd24a); y+=u(34); ly(c,t.msg,x,y,w); y+=u(40);
        if(t.stage==1){ float bw=(w-u(12))/3f; for(int i=0;i<3;i++){ final int s=i; button(c,x+i*(bw+u(6)),y,bw,u(44),Tavern.STANCE[i],0xcc6a4a2a,()->t.armPush(p2,s)); } } else endButtons(c,t,p2,x,y,w,false);
    }
    void ly(Canvas c,String s,float x,float y,float w){ wrap(c,s,x,y,w,12); }
    void endButtons(Canvas c,final Tavern t,final World.Poi p2,float x,float y,float w,final boolean dice){ float bw=(w-u(6))/2f; final int b=t.bet; String bl=t.betBlock(p2,b); button(c,x,y,bw,u(44),"Same stake again ("+b+"g)",bl==null?0xcc3a6a4a:0x88444444,()->{ String r=t.betBlock(p2,b); if(r!=null) showToast(r); else if(dice) t.diceStart(p2,b); else t.armStart(p2,b); }); button(c,x+bw+u(6),y,bw,u(44),"Leave the table",0xcc2a5a8a,()->{ t.reset(); }); }
    void drawWonders(Canvas c,Game g){
        final World.Poi p2=hubPoi; if(p2==null||!g.owned.containsKey(p2.id)){ open(S_NONE); return; } final Wonders wd=g.wonders; final Game.Own o=g.owned.get(p2.id); panel(c,"Great Towers — "+p2.name,false); button(c,W-u(104),u(18),u(80),u(34),"Back",0xcc7a3a3a,()->open(S_HUB));
        listBegin(u(66)); float x=u(28),w=W-u(56),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        txt(c,"Gold "+g.gold+"   ·   "+matLine(g),x,y+u(10),11,0xffe080); y+=u(26);
        // ---- HARP
        txt(c,"HARP Tower — rules the weather of this region (Science capstone)",x,y+u(12),14,0xff7fd8ff); y+=u(22);
        if(o.harp<=0){ y=wrap(c,"Needs: a hero with Engineering "+Lore.SKILL_MAX+", a level 5 Forge here, "+wd.cost(Wonders.HARP)+" gold and "+g.matText(wd.mats(Wonders.HARP))+". Once built you choose this region's weather for five minutes at a time, and storms you raise strike only your enemies.",x,y,w,10)+u(6); final String hb=wd.buildBlock(p2,Wonders.HARP); if(vis(y,u(40))) button(c,x,y,u(260),u(38),hb==null?"Build the HARP Tower":hb,hb==null?0xcc3a6a4a:0x88444444,()->{ String r=wd.buildBlock(p2,Wonders.HARP); if(r!=null) showToast(r); else wd.build(p2,Wonders.HARP); }); y+=u(48); }
        else { String k=Wonders.key(p2); int cur=g.weather.regionType(k); y=wrap(c,"Weather here now: "+(cur>=0?Weather.NAME[cur]+" (held "+(int)g.weather.regionLeft(k)+"s)":"natural")+"   ·   array "+(wd.cooldown(p2)>0f?"recharging "+(int)wd.cooldown(p2)+"s":"ready")+"   ·   storms raised here spare your own troops",x,y,w,10)+u(6);
            float bw=(w-u(24))/5f; for(int i=0;i<5;i++){ final int tp=Wonders.WEATHERS[i]; String bl=wd.harpBlock(p2,tp); if(vis(y,u(40))) button(c,x+i*(bw+u(6)),y,bw,u(38),Weather.NAME[tp]+" "+wd.harpCost(tp)+"g",bl==null?0xcc2a5a8a:0x88444444,()->{ String r=wd.harpBlock(p2,tp); if(r!=null) showToast(r); else wd.harpSet(p2,tp); }); } y+=u(46);
            if(vis(y,u(34))) button(c,x,y,u(200),u(32),"Release to nature",0xcc7a5a3a,()->wd.harpRelease(p2)); y+=u(44); }
        // ---- Terraform
        txt(c,"Terraform Tower — remakes the land of this region (Magic capstone)",x,y+u(12),14,0xffe0a0ff); y+=u(22);
        if(o.terra<=0){ y=wrap(c,"Needs: a hero with Arcana "+Lore.SKILL_MAX+", a level 5 Sanctum here, "+wd.cost(Wonders.TERRA)+" gold and "+g.matText(wd.mats(Wonders.TERRA))+". Once built you can turn the whole region into any biome; settlement yields, scenery and hazards follow.",x,y,w,10)+u(6); final String tb=wd.buildBlock(p2,Wonders.TERRA); if(vis(y,u(40))) button(c,x,y,u(260),u(38),tb==null?"Build the Terraform Tower":tb,tb==null?0xcc3a6a4a:0x88444444,()->{ String r=wd.buildBlock(p2,Wonders.TERRA); if(r!=null) showToast(r); else wd.build(p2,Wonders.TERRA); }); y+=u(48); }
        else { int cb=wd.current(p2); y=wrap(c,"This region is now "+Terrain.NAME[cb]+(g.world.terra.containsKey(World.rkey(Wonders.rx(p2),Wonders.rz(p2)))?" (terraformed)":" (natural)")+". Each change costs "+wd.terraCost(0)+" gold, 80 stone and 20 iron.",x,y,w,10)+u(6);
            int per=4; float bw=(w-u(6)*(per-1))/per; for(int i=0;i<Wonders.BIOMES.length;i++){ final int b=Wonders.BIOMES[i]; float bx=x+(i%per)*(bw+u(6)),by=y+(i/per)*u(40); String bl=wd.terraBlock(p2,b); if(vis(by,u(38))) button(c,bx,by,bw,u(36),Terrain.NAME[b],bl==null?0xcc6a3a8a:0x88444444,()->{ String r=wd.terraBlock(p2,b); if(r!=null) showToast(r); else wd.terraform(p2,b); }); } y+=u(40)*((Wonders.BIOMES.length+per-1)/per)+u(6);
            if(vis(y,u(34))) button(c,x,y,u(240),u(32),"Restore natural land (500g)",0xcc7a5a3a,()->{ String r=wd.terraBlock(p2,-1); if(r!=null) showToast(r); else wd.terraform(p2,-1); }); y+=u(44); }
        c.restore(); listEnd(y+scroll-listRect.top);
    }
    // ---- v108 people, quests and companions ----
    float questCard(Canvas c,final Game g,final Folk.Q q,float x,float y,float w,final boolean anywhere){
        final Folk f=g.folk; int st=f.state(q);
        if(st==2){ txt(c,"\u2713 "+q.title,x+u(8),y+u(12),11,0xff7a8a7a); return y+u(18); }
        final Folk.Active a=f.act.get(q.id); y+=u(4);
        txt(c,q.title+(q.who!=Folk.WHO_ANY?"   ["+f.whoText(q)+"]":"")+"   (Lv "+q.minLv+")",x+u(8),y+u(12),13,st==1?0xff9ad0ff:0xffffd24a); y+=u(30);
        if(st==0){ y=wrap(c,q.offer,x+u(8),y,w-u(16),10)+u(2); y=wrap(c,"Reward: "+f.rewardText(q),x+u(8),y,w-u(16),10)+u(4); final String bl=f.acceptBlock(q); if(vis(y,u(36))) button(c,x+u(8),y,u(150),u(32),bl==null?"Accept":bl.length()>22?bl.substring(0,22)+"..":bl,bl==null?0xcc3a6a4a:0x88444444,()->{ String r=f.acceptBlock(q); if(r!=null) showToast(r); else f.accept(q); }); y+=u(38); }
        else { for(int i=0;i<q.objs.length;i++){ boolean ok=f.progress(a,i)>=q.objs[i].n; txt(c,(ok?"\u2713 ":"\u2022 ")+f.objLine(a,i),x+u(14),y+u(11),10,ok?0xff90e090:0xffddddee); y+=u(15); }
            boolean ready=f.complete(a); final String[] chz=f.choiceOf(q.id); if(chz!=null&&ready){ y=wrap(c,"How will you settle this?",x+u(8),y,w-u(16),10)+u(2); if(vis(y,u(36))){ button(c,x+u(8),y,(w-u(24))/2,u(32),chz[1],0xcc3a6a4a,()->{ if(f.complete(a)) f.turnIn(q.id,0); }); button(c,x+u(16)+(w-u(24))/2,y,(w-u(24))/2,u(32),chz[4],0xcc6a4a3a,()->{ if(f.complete(a)) f.turnIn(q.id,1); }); } y+=u(38); } else if(vis(y,u(36))){ button(c,x+u(8),y,u(150),u(32),ready?"Turn in":"Not finished",ready?0xcc3a6a4a:0x88444444,()->{ if(!f.complete(a)) showToast("Not finished yet"); else f.turnIn(q.id); }); button(c,x+u(166),y,u(110),u(32),"Abandon",0xcc7a3a3a,()->f.abandon(q.id)); } y+=u(38); }
        return y+u(6); }
    void drawFolk(Canvas c,Game g){
        final World.Poi p2=hubPoi; if(p2==null){ open(S_NONE); return; } final Folk f=g.folk; panel(c,"People of "+p2.name,false); button(c,W-u(104),u(18),u(80),u(34),"Back",0xcc7a3a3a,()->open(S_HUB));
        listBegin(u(66)); float x=u(28),w=W-u(56),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        for(final Folk.Npc n:f.npcsAt(p2)){ float yy0=y; if(vis(y,u(52))) npcPortrait(c,n,x+w-u(56),y,u(52)); txt(c,fit(n.name+" — "+n.title,w-u(70),15),x,y+u(14),15,0xffffd24a); y+=u(36); y=wrap(c,"\""+n.greet+"\"",x+u(6),y,w-u(80),10)+u(2); if(y<yy0+u(56)) y=yy0+u(56); if(n.res) y=wrap(c,"\""+f.town.gossip(n)+"\"",x+u(6),y,w-u(12),9)+u(6); else y+=u(4);
            boolean any=false; for(Folk.Q q:f.questsOf(n)){ if(f.state(q)==0&&q.prev!=null&&!f.done.contains(q.prev)) continue; y=questCard(c,g,q,x,y,w,false); any=true; }
            if(n.hero==null&&vis(y,u(34))){ final String pb=g.justice.pickBlock(n); button(c,x+u(6),y,u(210),u(28),"Pick pocket ("+(int)(g.justice.pickChance(g.active)*100)+"%)",pb==null?0xcc5a3a3a:0x88444444,()->{ String r=g.justice.pickBlock(n); if(r!=null) showToast(r); else g.justice.pickpocket(n,p2); }); y+=u(34); }
            if(n.hero!=null){ final Folk.Hero hd=Folk.HBY.get(n.hero); if(f.canAsk(hd)){ y=wrap(c,hd.name+" is ready to join you. "+hd.blurb,x+u(6),y,w-u(12),10)+u(2); final String jb=f.joinBlock(hd); if(vis(y,u(36))) button(c,x+u(6),y,u(220),u(32),jb==null?"Invite "+hd.name.split(" ")[0]+" to join":jb,jb==null?0xcc3a6a4a:0x88444444,()->{ String r=f.joinBlock(hd); if(r!=null) showToast(r); else f.join(hd); }); y+=u(38); any=true; }
                else { y=wrap(c,"Finish "+n.name.split(" ")[0]+"'s tasks and "+hd.name.split(" ")[0]+" may walk with you.  "+Folk.PASSIVE[hd.passive],x+u(6),y,w-u(12),9)+u(4); } }
            if(!any) { txt(c,"Nothing more to ask of you for now.",x+u(6),y+u(10),10,0xff888888); y+=u(16); } y+=u(14); }
        c.restore(); listEnd(y+scroll-listRect.top); }
    static String godBoon(String keys){ StringBuilder b=new StringBuilder(); for(String kv:keys.split(",")){ String[] p=kv.split(":"); float v=Float.parseFloat(p[1]); String n=p[0].equals("regen")?"regen":p[0].equals("dealt")?"damage":p[0].equals("taken")?"damage taken":p[0].equals("undead")?"undead damage":p[0].equals("troop")?"troop cost":p[0].equals("detect")?"detection":p[0].equals("price")?"prices":p[0].equals("gpk")?"coin per kill":p[0].equals("income")?"income":p[0].equals("loy")?"contentment":p[0].equals("sea")?"ship speed":p[0].equals("chill")?"burn/chill":p[0]; if(b.length()>0) b.append(", "); b.append(n).append(' ').append(p[0].equals("regen")?String.format("+%.1f%%/s",v*100):p[0].equals("gpk")?"+"+v:String.format("%+.0f%%",v*100)); } return b.toString(); }
    float drawFaith(Canvas c,Game g,float x,float y,float w){
        final Faith fa=g.faith; txt(c,"Faith",x,y+u(12),13,0xffffd24a); y+=u(30);
        if(fa.god<0){
            for(int k=0;k<Faith.G.length;k++){ final int kk=k; String[] gd=Faith.G[k]; rrect(c,x,y,w,u(70),0x66202a3a,0x44ffffff); txt(c,gd[1]+" "+gd[2],x+u(8),y+u(16),12,0xffffe08a); wrap(c,gd[3],x+u(8),y+u(34),w-u(130),9); button(c,x+w-u(112),y+u(18),u(104),u(34),"Follow",0xcc2a8a4a,()->{ fa.follow(kk); }); y+=u(76); }
        } else {
            String[] gd=Faith.G[fa.god]; rrect(c,x,y,w,u(112),0x66303a20,0xffd0b060);
            txt(c,gd[1]+" "+gd[2]+"  -  "+Faith.TIER[fa.myTier()]+" ("+(int)fa.favor+")"+(fa.blessT>0f?"  -  BLESSED "+(int)fa.blessT+"s":""),x+u(8),y+u(16),13,0xffffe08a);
            bar(c,x+u(8),y+u(22),w-u(16),u(6),fa.favor/100f,0xffe0b040);
            float y2=wrap(c,gd[3],x+u(8),y+u(40),w-u(16),9); String[] bn={"Devout","Zealot","Champion"};
            for(int t=0;t<3;t++) y2=wrap(c,(fa.myTier()>t?"* ":"- ")+bn[t]+" ("+(t==0?20:t==1?50:80)+"): "+godBoon(gd[4+t]),x+u(12),y2,w-u(20),8);
            y+=u(118); float bw=(w-u(12))/3f;
            button(c,x,y,bw,u(32),"Pray "+fa.prayCost()+"g",fa.prayBlock()==null?0xcc8a6a1a:0x88444444,()->{ if(!fa.pray()) showToast(fa.prayBlock()==null?"Cannot pray":fa.prayBlock()); });
            button(c,x+bw+u(6),y,bw,u(32),"Donate "+fa.donateCost()+"g",g.gold>=fa.donateCost()?0xcc2a6a8a:0x88444444,()->{ if(!fa.donate()) showToast("Cannot donate"); });
            button(c,x+2*(bw+u(6)),y,bw,u(32),"Forsake",0xcc7a3a3a,()->fa.forsake()); y+=u(40);
            txt(c,"Switch patron (keeps 25% favor):",x,y+u(10),10,0xffaaaaaa); y+=u(14); float sw=(w-u(12))/4f; int n=0;
            for(int k=0;k<Faith.G.length;k++){ if(k==fa.god) continue; final int kk=k; button(c,x+n*(sw+u(4)),y,sw,u(30),Faith.G[k][1]+" "+fa.followCost()+"g",g.gold>=fa.followCost()?0xcc3a4a6a:0x88444444,()->{ if(!fa.follow(kk)) showToast(fa.followBlock(kk)); }); n++; }
            y+=u(36);
        }
        return y+u(6); }
    int[] beastPair=new int[2];
    void drawFeats(Canvas c,Game g){
        final Feats ft=g.feats; panel(c,"Feats",true); button(c,W-u(280),u(14),u(170),u(32),"Journal",0xcc3a4a6a,()->open(S_JOURNAL));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,ft.count()+" of "+Feats.NAME.length+" feats earned: permanent +"+ft.count()+"% income.",x,y+u(6),w,12)+u(6);
        for(int i=0;i<Feats.NAME.length;i++){ float hh=u(46); if(vis(y,hh)){ boolean d=ft.done[i]; rrect(c,x,y,w,hh,d?0x55406020:0x44303a40,d?0xffffd24a:0x44ffffff); txt(c,(d?"[x] ":"[ ] ")+Feats.NAME[i],x+u(10),y+u(18),13,d?0xffffe0a0:0xffd0d0d0); txt(c,Feats.DESC[i],x+u(10),y+u(36),10,0xffb0b0b0); if(!d) bar(c,x+w-u(190),y+u(14),u(170),u(10),ft.progress(i)/(float)ft.need(i),0xff6a9a4a); else txt(c,"done",x+w-u(60),y+u(24),11,0xffffe0a0); } y+=hh+u(4); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawTrials(Canvas c,Game g){
        final Trials tr=g.trials; panel(c,"Wanderer's Trials",true); button(c,W-u(280),u(14),u(170),u(32),"Journal",0xcc3a4a6a,()->open(S_JOURNAL));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,tr.count()+" of "+Trials.N+" trials passed. Each one pays gold and XP and permanently adds +1.5% damage and health to the hero you play. Hard trials may also grant a relic.",x,y+u(6),w,12)+u(6);
        for(int i=0;i<Trials.N;i++){ float hh=u(50); if(vis(y,hh)){ boolean d=tr.done[i]; rrect(c,x,y,w,hh,d?0x55406020:0x44303a40,d?0xffffd24a:0x44ffffff); txt(c,(d?"[x] ":"[ ] ")+Trials.NAME[i]+"  "+"*****".substring(0,Trials.TIER[i]),x+u(10),y+u(18),13,d?0xffffe0a0:0xffd0d0d0); txt(c,Trials.DESC[i],x+u(10),y+u(38),10,0xffb0b0b0); if(!d){ bar(c,x+w-u(190),y+u(14),u(170),u(10),tr.prog[i]/(float)Trials.NEED[i],0xff6a9a4a); txt(c,(int)tr.prog[i]+"/"+Trials.NEED[i],x+w-u(190),y+u(36),10,0xffb0b0b0); } else { final int ti=i; boolean worn=tr.titleSel==i; button(c,x+w-u(190),y+u(8),u(180),u(32),worn?"Title worn (tap: remove)":"Wear title: "+tr.perkText(i),worn?0xcc3a7a3a:0xcc4a4a2a,()->{ tr.wear(worn?-1:ti); }); } } y+=hh+u(4); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawDestiny(Canvas c,Game g){
        final Destiny d=g.destiny; panel(c,"Destiny of "+g.active.name.split(" ")[0],true); button(c,W-u(280),u(14),u(170),u(32),"Journal",0xcc3a4a6a,()->open(S_JOURNAL));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,"Your personal path, from nobody to emperor. You earn one point for every two levels and one for each trial passed. Each path must be walked in order. Points free: "+d.free()+" (of "+d.earned()+").",x,y+u(6),w,12)+u(4);
        { final boolean can=d.spent()>0&&g.gold>=d.respecCost(); button(c,x,y,w,u(30),"Reset all points - "+d.respecCost()+" gold",can?0xcc5a3a3a:0x88444444,()->{ d.respec(); }); y+=u(38); }
        for(int b=0;b<Destiny.BRANCH.length;b++){ if(vis(y,u(40))){ txt(c,Destiny.BRANCH[b]+" path",x,y+u(18),16,0xff000000|Destiny.COL[b]); txt(c,Destiny.BLURB[b],x,y+u(34),10,0xffb0b0b0); } y+=u(46);
            for(int k=0;k<Destiny.PER;k++){ final int i=b*Destiny.PER+k; float hh=u(52); if(vis(y,hh)){ boolean open=d.prereq(i),max=d.r(i)>=Destiny.MAX[i]; rrect(c,x,y,w,hh,max?0x55406020:(open?0x44303a40:0x22202020),max?0xffffd24a:0x44ffffff); txt(c,Destiny.NAME[i]+"   "+d.r(i)+"/"+Destiny.MAX[i]+(Destiny.COST[i]>1?"   (costs "+Destiny.COST[i]+")":""),x+u(10),y+u(20),13,open?0xffffffff:0xff808080); txt(c,Destiny.DESC[i],x+u(10),y+u(40),10,open?0xffb0b0b0:0xff707070);
                if(!max) button(c,x+w-u(110),y+u(10),u(100),u(32),open?"Learn":"Locked",d.canBuy(i)?0xcc3a6a3a:0x88444444,()->{ d.buy(i); }); } y+=hh+u(4); } y+=u(8); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawPit(Canvas c,Game g){
        final World.Poi p=pitPoi==null?null:g.findPoi(pitPoi); if(p==null){ open(S_ATLAS); return; } panel(c,"Arena Pit - "+p.name,true); button(c,W-u(280),u(14),u(170),u(32),"Back",0xcc3a4a6a,()->open(S_ATLAS));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        int rk=g.arenaRank(); txt(c,"Rank: "+Game.RANK[rk]+"   -   fame "+g.fame+(rk+1<Game.FAME_AT.length?" (next rank at "+Game.FAME_AT[rk+1]+")":" (the top)"),x,y+u(18),15,0xffffe0a0); y+=u(26);
        y=wrap(c,"Wins: "+g.arenaWins+"    Best gauntlet round: "+g.bestRound+"/8    Each rank adds +5% to arena prizes (now +"+(5*rk)+"%).",x,y,w,12)+u(10);
        txt(c,"Mutators  (each one adds +25% prize and fame)",x,y+u(16),14,0xff90e0ff); y+=u(24);
        for(int i=0;i<Game.MUT_NAME.length;i++){ final int ii=i; float hh=u(44); if(vis(y,hh)){ boolean on=(g.arenaMutSel&(1<<i))!=0; rrect(c,x,y,w,hh,on?0x55803a2a:0x44303a40,0x44ffffff); txt(c,Game.MUT_NAME[i],x+u(10),y+u(18),13,0xffffffff); txt(c,Game.MUT_DESC[i],x+u(10),y+u(36),10,0xffb0b0b0); button(c,x+w-u(110),y+u(7),u(100),u(30),on?"ON":"off",on?0xcc9a3a2a:0x88444466,()->{ g.arenaMutSel^=(1<<ii); }); } y+=hh+u(4); }
        y+=u(6); txt(c,"Prize multiplier from mutators: x"+String.format("%.2f",g.mutMul(g.arenaMutSel)),x,y+u(14),12,0xffffe0a0); y+=u(26);
        String b1=g.pitBlock(p,false),b2=g.pitBlock(p,true);
        button(c,x,y,w,u(40),"Tournament: 3 rounds, fee "+g.arenaFee(p,false)+"g, prize "+(int)(g.arenaCost(p)*3*g.mutMul(g.arenaMutSel)*(1f+0.05f*rk))+"g",b1==null?0xcc7a3a3a:0x88444444,()->{ String why=g.pitBlock(p,false); if(why!=null) showToast(why); else if(g.startPit(p,false)) open(S_NONE); }); y+=u(48);
        button(c,x,y,w,u(40),"Gauntlet: 8 rounds, bosses, fee "+g.arenaFee(p,true)+"g, prize "+(int)(g.arenaCost(p)*10*g.mutMul(g.arenaMutSel)*(1f+0.05f*rk))+"g",b2==null?0xcc8a2a5a:0x88444444,()->{ String why=g.pitBlock(p,true); if(why!=null) showToast(why); else if(g.startPit(p,true)) open(S_NONE); }); y+=u(48);
        y=wrap(c,"Fall in the gauntlet and you still keep half a round's prize for every round cleared, plus fame. Mutators apply to land tournaments only.",x,y,w,11)+u(10);
        c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawSeason(Canvas c,Game g){
        final Season se=g.season; se.sync(); panel(c,se.name()+" - Free Season Pass",true); listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        long m=se.msLeft()/60000L; txt(c,"Ends in "+(m/1440)+"d "+((m/60)%24)+"h   -   Premium track: none. Everything is free.",x,y+u(18),13,0xffff9060); y+=u(30);
        txt(c,"Level "+se.level()+" / "+Season.LEVELS+"   ("+se.xp+" season XP)",x,y+u(16),15,0xffffe0a0); y+=u(24); bar(c,x,y,w,u(14),se.frac(),0xffe0a040); y+=u(26);
        y=wrap(c,"Earn season XP from kills (champions pay 10, bosses 8), jobs (15), treasure (30), daily challenges (25) and world bosses (150). Unclaimed rewards are granted when the season ends.",x,y,w,11)+u(8);
        final int n=se.claimable(); button(c,x,y,w,u(36),n>0?"Claim "+n+" reward"+(n==1?"":"s"):"Nothing to claim yet",n>0?0xcc3a7a3a:0x88444444,()->{ se.claimAll(); }); y+=u(46);
        for(int l=1;l<=Season.LEVELS;l++){ float hh=u(30); if(vis(y,hh)){ boolean got=l<=se.claimed,reach=l<=se.level(); rrect(c,x,y,w,hh,got?0x33203020:reach?0x55406030:0x33303030,0x33ffffff); txt(c,"Level "+l+"   -   "+se.rewardText(l),x+u(10),y+u(20),12,got?0xff808080:reach?0xffa0ffa0:0xffffffff); if(got) txt(c,"claimed",x+w-u(80),y+u(20),11,0xff808080); } y+=hh+u(3); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawExped(Canvas c,Game g){
        final Expeditions ex=g.exped; panel(c,"Expeditions",true); listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,"Hire a party, name one of your heroes as its leader, and come back later. Parties run in real time (even while you are away from the game). A stronger leader improves the odds. Up to "+Expeditions.MAX+" at once.",x,y+u(8),w,12)+u(10);
        final java.util.ArrayList<Game.Unit> el=ex.eligible(); if(expLeader>=el.size()) expLeader=0; final Game.Unit ld=el.isEmpty()?null:el.get(expLeader);
        txt(c,"Leader: "+(ld==null?"no hero available (recruit one who is not your active hero)":ld.name+" (level "+ld.level+")"),x,y+u(16),13,0xffffe0a0); if(el.size()>1) button(c,x+w-u(150),y,u(150),u(28),"Next leader",0xcc3a4a6a,()->{ expLeader=(expLeader+1)%el.size(); }); y+=u(34);
        txt(c,"Out in the field ("+ex.list.size()+"/"+Expeditions.MAX+")",x,y+u(14),14,0xff90e0ff); y+=u(24); if(ex.list.isEmpty()){ txt(c,"No parties out.",x,y+u(12),11,0xffb0b0b0); y+=u(20); }
        for(int i=0;i<ex.list.size();i++){ final int ii=i; Expeditions.Exp e=ex.list.get(i); float hh=u(44); if(vis(y,hh)){ rrect(c,x,y,w,hh,0x44303a40,0x44ffffff); txt(c,Expeditions.NAME[e.dest]+"  (led by "+e.leader+")",x+u(10),y+u(18),12,0xffffffff); boolean rd=ex.ready(e); long m=ex.msLeft(e)/60000L,sec=(ex.msLeft(e)/1000L)%60; txt(c,rd?"Returned! Collect the haul.":"Back in "+m+"m "+sec+"s",x+u(10),y+u(35),10,rd?0xff90ff90:0xffb0b0b0); if(rd) button(c,x+w-u(130),y+u(7),u(120),u(30),"Collect",0xcc3a7a3a,()->{ ex.collect(ii); }); } y+=hh+u(4); }
        y+=u(10); txt(c,"Destinations",x,y+u(14),14,0xff90e0ff); y+=u(24);
        for(int d=0;d<Expeditions.N;d++){ final int dd=d; float hh=u(52); if(vis(y,hh)){ String bl=ex.block(d,ld); rrect(c,x,y,w,hh,0x44303a40,0x44ffffff); txt(c,Expeditions.NAME[d]+"  -  "+Expeditions.MINUTES[d]+" min",x+u(10),y+u(18),12,0xffffffff); txt(c,Expeditions.BLURB[d]+"  Odds "+(int)(ex.chance(d,ld)*100)+"%",x+u(10),y+u(38),10,0xffb0b0b0); button(c,x+w-u(150),y+u(10),u(140),u(32),"Send: "+Expeditions.COST[d]+"g",bl==null?0xcc3a6a7a:0x88444444,()->{ String b2=ex.block(dd,ld); if(b2!=null) showToast(b2); else ex.send(dd,ld); }); } y+=hh+u(4); }
        txt(c,"Done: "+ex.done+"   Failed: "+ex.failed,x,y+u(18),11,0xff909090); y+=u(34);
        c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawBest(Canvas c,Game g){
        final Bestiary b=g.bestiary; panel(c,"Bestiary Mastery",true); listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,"Hunt each kind of foe to earn mastery: Novice at 10 kills, Veteran at 50, Master at 200. Every tier pays a reward and adds +0.3% damage and health. Tiers earned: "+b.tiers()+"/"+(Bestiary.N*Bestiary.TIER.length)+" (+"+String.format("%.1f",b.tiers()*0.3f)+"%).",x,y+u(8),w,12)+u(10);
        for(int f=0;f<Bestiary.N;f++){ float hh=u(40); if(vis(y,hh)){ rrect(c,x,y,w,hh,0x44303a40,0x44ffffff); String[] rk={"unranked","Novice","Veteran","Master"}; txt(c,Bestiary.name(f)+"  -  "+rk[b.tier[f]],x+u(10),y+u(17),13,b.tier[f]>=3?0xffffd060:0xffffffff); int nx=b.nextAt(f); txt(c,b.kills[f]+" slain"+(nx>0?"   (next tier at "+nx+")":"   (mastered)"),x+u(10),y+u(33),10,0xffb0b0b0); if(nx>0) bar(c,x+w-u(180),y+u(14),u(170),u(10),Math.min(1f,b.kills[f]/(float)nx),0xff60b060); } y+=hh+u(4); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    static String left(long ms){ long m=ms/60000L; return (m/1440)+"d "+((m/60)%24)+"h "+(m%60)+"m"; }
    void drawEvents(Canvas c,Game g){
        final LiveEvents ev=g.live; ev.sync(); panel(c,"Limited-Time Events",true);
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        txt(c,"LIMITED TIME! Ends in "+left(ev.msLeft())+"   -   Total price: $0.00",x,y+u(16),13,0xffff9060); y+=u(22);
        y=wrap(c,"Everything here is free. Always. No gems, no timers to skip, no 'starter packs'. Just play, earn tokens, and spend them. Leftover tokens turn into gold when an event ends.",x,y+u(4),w,11)+u(10);
        { rrect(c,x,y,w,u(4),0xffe06040,0); y+=u(10); txt(c,"World Boss  (same place for everyone, one per event rotation)",x,y+u(16),14,0xffff9060); y+=u(24); String wl=ev.wbLine(); y=wrap(c,wl!=null?wl+". It wakes when you come within 260 units. Reward: gold, 20 tokens for every live event, and a 50% chance of a relic.":"The world boss of this rotation has been slain. A new one arrives with the next event rotation.",x+u(6),y+u(2),w,12)+u(14); }
        ev.dailySync(); rrect(c,x,y,w,u(4),0xff60c0a0,0); y+=u(10); txt(c,"Daily challenges   -   streak: "+ev.streak+" day"+(ev.streak==1?"":"s")+" (every 7th day brings a relic)",x,y+u(16),14,0xff90f0c0); y+=u(26);
        for(int i=0;i<LiveEvents.D_N;i++){ boolean dn=(ev.dMask&(1<<i))!=0; txt(c,(dn?"[done] ":"[ ] ")+ev.dailyText(i)+"   "+ev.dProg[i]+"/"+ev.dNeed[i]+"   reward "+ev.dailyReward()+" gold + 5 tokens",x+u(6),y+u(16),12,dn?0xff80c080:0xffffffff); y+=u(22); }
        y+=u(14);
        for(int ri=0;ri<ev.recs.size();ri++){ final LiveEvents.Rec r=ev.recs.get(ri); final int e=r.ev;
            rrect(c,x,y,w,u(4),0xffe0a040,0); y+=u(10); txt(c,LiveEvents.NAME[e],x,y+u(16),16,0xffffd060); txt(c,LiveEvents.TOKEN[e]+": "+r.tok,x+w-u(220),y+u(16),14,0xff90e0ff); y+=u(26);
            y=wrap(c,LiveEvents.FLAVOR[e],x,y+u(2),w,11)+u(4); y=wrap(c,"Earn: "+LiveEvents.HOW[e],x,y+u(2),w,11)+u(8);
            txt(c,"Milestones",x,y+u(14),13,0xffffe0a0); y+=u(20); float mw=(w-u(4)*(LiveEvents.MS-1))/LiveEvents.MS;
            if(vis(y,u(50))) for(int i=0;i<LiveEvents.MS;i++){ final int ii=i; boolean got=(r.ms&(1<<i))!=0; boolean can=ev.canClaim(r,i); float bx=x+i*(mw+u(4)); button(c,bx,y,mw,u(34),got?"Claimed":can?"Claim: "+LiveEvents.MSNAME[i]:LiveEvents.MSAT[i]+": "+LiveEvents.MSNAME[i],can?0xcc3a7a3a:got?0x88333333:0x88444466,()->{ ev.claim(r,ii); }); }
            y+=u(42); txt(c,"Event shop",x,y+u(14),13,0xffffe0a0); y+=u(20);
            for(int i=0;i<LiveEvents.SHOP;i++){ final int ii=i; float hh=u(32); if(vis(y,hh)){ boolean ok=ev.canBuy(r,i); txt(c,LiveEvents.SHOPNAME[i]+"   ("+r.bought[i]+"/"+LiveEvents.SHOPLIM[i]+")",x+u(6),y+u(21),12,ok?0xffffffff:0xff909090); button(c,x+w-u(190),y,u(190),u(28),"Buy: "+LiveEvents.SHOPCOST[i]+" "+LiveEvents.TOKEN[e],ok?0xcc3a6a7a:0x88444444,()->{ if(!ev.buy(r,ii)) showToast(r.bought[ii]>=LiveEvents.SHOPLIM[ii]?"Sold out for this event":ii==2&&g.treasure.maps.size()>=g.destiny.mapCap()?"Your map case is full":"Not enough "+LiveEvents.TOKEN[e]); }); } y+=hh+u(2); }
            y+=u(14); }
        txt(c,"New events arrive every 3 days (real time), even while you are away.",x,y+u(14),10,0xff909090); y+=u(30);
        c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawJobs(Canvas c,Game g){
        final World.Poi p=jobPoi==null?null:g.findPoi(jobPoi); if(p==null){ open(S_ATLAS); return; } final Jobs js=g.jobs;
        panel(c,"Job Board - "+p.name,true); button(c,W-u(280),u(14),u(170),u(32),"Back",0xcc3a4a6a,()->open(S_ATLAS));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        if(!js.near(p)){ y=wrap(c,"You have wandered away from the board. Return to "+p.name+" to take jobs.",x,y+u(10),w,13)+u(10); }
        txt(c,"Your jobs ("+js.active.size()+"/"+Jobs.MAX_ACTIVE+")   -   completed: "+js.done,x,y+u(16),14,0xffffe0a0); y+=u(26);
        if(js.active.isEmpty()){ txt(c,"None. Take a job below.",x,y+u(12),11,0xffb0b0b0); y+=u(20); }
        for(int i=0;i<js.active.size();i++){ final int ii=i; Jobs.Job j=js.active.get(i); float hh=u(46); if(vis(y,hh)){ rrect(c,x,y,w,hh,0x44303a40,0x44ffffff); txt(c,j.title+"  ("+j.reward+"g)",x+u(10),y+u(18),12,0xffffffff); String pr=j.kind==Jobs.WANTED?"hunt it down":j.kind==Jobs.COURIER?(int)Math.max(0,j.timer)+"s left":(j.kind==Jobs.CULL?Math.max(0,g.kills-j.base):Math.max(0,g.hunted-j.base))+"/"+j.need; txt(c,Jobs.KIND[j.kind]+" - "+pr,x+u(10),y+u(36),10,0xffb0b0b0); button(c,x+w-u(110),y+u(8),u(100),u(30),"Drop",0xcc6a2a2a,()->{ js.abandon(ii); }); } y+=hh+u(4); }
        y+=u(8); txt(c,"On the board",x,y+u(16),14,0xffffe0a0); y+=u(26); java.util.ArrayList<Jobs.Job> bd=js.board(p);
        for(int i=0;i<bd.size();i++){ final int ii=i; Jobs.Job j=bd.get(i); float hh=u(46); if(vis(y,hh)){ boolean tk=js.taken(p,i); rrect(c,x,y,w,hh,tk?0x22202020:0x44303a40,0x44ffffff); txt(c,j.title,x+u(10),y+u(18),12,tk?0xff808080:0xffffffff); txt(c,Jobs.KIND[j.kind]+" - pays "+j.reward+" gold"+(j.kind==Jobs.COURIER?" - "+(int)j.timer+"s to deliver":""),x+u(10),y+u(36),10,0xffb0b0b0);
            if(tk) txt(c,"taken",x+w-u(80),y+u(28),11,0xff808080); else { boolean ok=js.near(p)&&(j.kind==Jobs.SUPPLY?g.mat[j.mat]+0.001f>=j.need:js.active.size()<Jobs.MAX_ACTIVE); button(c,x+w-u(130),y+u(8),u(120),u(30),j.kind==Jobs.SUPPLY?"Deliver":"Take job",ok?0xcc3a6a3a:0x88444444,()->{ if(!js.accept(p,ii)) showToast(j.kind==Jobs.SUPPLY?"You do not have the goods":"No room for another job"); }); } } y+=hh+u(4); }
        txt(c,"Board refreshes in "+(int)(Jobs.EPOCH-(g.playTime%Jobs.EPOCH))+"s",x,y+u(14),10,0xff909090); y+=u(30);
        txt(c,"Tavern dice  (gold: "+g.gold+")   won "+js.diceWon+" / lost "+js.diceLost,x,y+u(16),14,0xffffe0a0); y+=u(26);
        if(!js.diceMsg.isEmpty()){ txt(c,(js.lastDie1>0?"You: "+js.lastDie1+"+"+js.lastDie2+"   House: "+js.lastHouse1+"+"+js.lastHouse2+"   ":"")+js.diceMsg,x,y+u(12),12,0xffd0d0ff); y+=u(22); }
        if(vis(y,u(34))){ float bwb=(w-u(18))/Jobs.BETS.length; for(int k=0;k<Jobs.BETS.length;k++){ final int bet=Jobs.BETS[k]; button(c,x+k*(bwb+u(6)),y,bwb,u(32),"Bet "+bet,g.gold>=bet&&js.near(p)?0xcc6a3a7a:0x88444444,()->{ if(js.near(p)) js.play(bet); else showToast("Sit down at the tavern first"); }); } } y+=u(42);
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawFire(Canvas c,Game g){
        final Camp cp=g.camp; panel(c,"Camp",true); button(c,W-u(280),u(14),u(170),u(32),"Back",0xcc3a4a6a,()->open(S_PAUSE));
        listBegin(u(56)); c.save(); c.clipRect(listRect); float w=Math.min(W-u(48),u(560)),x=(W-w)/2f,y=listRect.top-scroll+u(8); final float y00=listRect.top-scroll;
        y=wrap(c,"Rest by a fire anywhere in the wild: your party heals, companions grow closer, and you can cook a meal that strengthens everyone for 15 minutes. The fire burns for two minutes and goes out if you wander off or enemies come.",x,y,w,12)+u(10);
        if(cp.active) txt(c,"Camp burning: "+(int)cp.t+"s left",x,y+u(14),14,0xffffb060); else { String b=cp.block(); txt(c,b==null?"You can make camp here.":b,x,y+u(14),14,b==null?0xffa0ffa0:0xffffa0a0); }
        y+=u(28);
        if(!cp.active){ final boolean can=cp.block()==null; button(c,x,y,w,u(38),"Make camp here",can?0xcc8a4a1a:0x88444444,()->{ if(cp.start()) open(S_NONE); else showToast(cp.block()); }); y+=u(48); }
        else { button(c,x,y,w,u(34),"Put out the fire and move on",0xcc5a3a3a,()->{ cp.end("You put out the fire."); }); y+=u(44); }
        txt(c,"Cooking  (food: "+(int)g.mat[0]+")"+(cp.mealT>0?"   Current meal: "+Camp.MEAL[cp.meal]+" ("+(int)(cp.mealT/60)+"m left)":""),x,y+u(14),13,0xffffe0a0); y+=u(26);
        y=wrap(c,"Sworn Circle: "+g.bonds.circle()+" companion"+(g.bonds.circle()==1?"":"s")+" at the highest bond (+"+g.bonds.circle()+"% damage and health for the whole party, up to 6).",x,y,w,11)+u(8);
        txt(c,"Around the fire",x,y+u(14),13,0xffffe0a0); y+=u(24); float tw=(w-u(12))/3f;
        button(c,x,y,tw,u(34),cp.storyUsed?"Stories told":"Tell stories",cp.canStory()?0xcc3a5a7a:0x88444444,()->{ if(!cp.story()) showToast(cp.active?"Already done this camp":"Light a fire first"); });
        button(c,x+tw+u(6),y,tw,u(34),cp.sharpUsed?"Blades honed":"Sharpen (3 iron)",cp.canSharpen()?0xcc7a5a2a:0x88444444,()->{ if(!cp.sharpen()) showToast(cp.active?(cp.sharpUsed?"Already done this camp":"Needs 3 iron"):"Light a fire first"); });
        button(c,x+2*(tw+u(6)),y,tw,u(34),cp.sparUsed?"Sparred":"Spar",cp.canSpar()?0xcc7a3a4a:0x88444444,()->{ if(!cp.spar()) showToast(cp.active?(cp.sparUsed?"Already done this camp":"You need a companion"):"Light a fire first"); }); y+=u(46);
        for(int k=0;k<Camp.MEAL.length;k++){ final int kk=k; final boolean can=cp.canCook(k); button(c,x,y,w,u(36),Camp.MEAL[k]+" - "+Camp.MEAL_DESC[k]+"  (cost "+Camp.COOK_FOOD[k]+" food)",can?0xcc3a6a3a:0x88444444,()->{ if(!cp.cook(kk)) showToast(cp.active?"Not enough food":"Light a fire first"); }); y+=u(42); }
        c.restore(); listEnd(y-y00+u(12));
    }
    void drawSpy(Canvas c,Game g){
        final Intrigue in=g.intrigue; panel(c,"Spy Network",true); button(c,W-u(280),u(14),u(170),u(32),"Journal",0xcc3a4a6a,()->open(S_JOURNAL));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,"Informants in rival realms feed your agents. Gold "+g.gold+".  Operations: "+in.ops+" · enemy spies caught: "+in.caught+". Allies and vassals cannot be spied on. Networks slowly wither.",x,y+u(6),w,11)+u(6);
        for(int i=0;i<Defs.REALM.length;i++){ final int r=i; float hh=u(112); if(vis(y,hh)){ rrect(c,x,y,w,hh,0x44303a40,0x44ffffff);
            txt(c,Defs.REALM[r]+" - "+Game.ST_NAME[g.stance[r]],x+u(10),y+u(20),14,0xffffe0a0); txt(c,"Informants "+(int)in.net[r]+"/100"+(in.intel[r]>0?"  ·  Intel "+(int)in.intel[r]+"s":"")+(in.opCd[r]>0?"  ·  Lying low "+(int)in.opCd[r]+"s":""),x+u(10),y+u(40),10,0xffc8d0d8);
            final String rb=in.recruitBlock(r); button(c,x+w-u(170),y+u(8),u(160),u(28),"Recruit "+in.recruitCost(r)+"g",rb==null?0xcc2a6a4a:0x88444444,()->{ String b=in.recruitBlock(r); if(b!=null) showToast(b); else in.recruit(r); });
            float bw3=(w-u(20)-u(12))/3f; for(int k=0;k<Intrigue.N_OPS;k++){ final int kk=k; String ob=in.opBlock(r,k); button(c,x+u(10)+k*(bw3+u(6)),y+u(56),bw3,u(46),Intrigue.OP[k]+" "+in.opCost(k)+"g",ob==null?0xcc7a2a3a:0x88444444,()->{ String b=in.opBlock(r,kk); if(b!=null) showToast(b); else in.run(r,kk); }); } } y+=hh+u(6); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawCourt(Canvas c,Game g){
        final Court ct=g.court; panel(c,"Imperial Court",true); button(c,W-u(280),u(14),u(170),u(32),"Journal",0xcc3a4a6a,()->open(S_JOURNAL));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,g.empire?"Your word is law. Decrees issued: "+ct.issued+".  Gold "+g.gold+".":"Only an Emperor may hold court. Proclaim the Empire from the king's hub (25 settlements).",x,y+u(6),w,11)+u(6);
        for(int i=0;i<Court.N;i++){ final int k=i; float hh=u(66); if(vis(y,hh)){ rrect(c,x,y,w,hh,0x44303a40,0x44ffffff); txt(c,Court.NAME[k]+(ct.cd[k]>0?"  ("+(int)ct.cd[k]+"s)":""),x+u(10),y+u(20),14,0xffffe0a0); wrap(c,Court.DESC[k],x+u(10),y+u(38),w-u(150),9);
            final String bb=ct.block(k); button(c,x+w-u(120),y+u(18),u(110),u(28),"Decree",bb==null?0xcc7a5a1a:0x88444444,()->{ String b=ct.block(k); if(b!=null) showToast(b); else ct.issue(k); }); } y+=hh+u(6); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawAlch(Canvas c,Game g){
        final Alchemy al=g.alch; panel(c,"Alchemy",true); button(c,W-u(280),u(14),u(170),u(32),"Journal",0xcc3a4a6a,()->open(S_JOURNAL));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=wrap(c,"Gold "+g.gold+".  Active: "+(al.mightT>0?"Might "+(int)al.mightT+"s  ":"")+(al.stoneT>0?"Stoneskin "+(int)al.stoneT+"s  ":"")+(al.oil>0?"Venom "+al.oil+" hits":"")+(al.mightT<=0&&al.stoneT<=0&&al.oil<=0?"nothing":"")+".  Brewed "+al.brewed+", used "+al.used+".",x,y+u(6),w,10)+u(6);
        for(int i=0;i<Alchemy.N;i++){ final int k=i; float hh=u(74); if(vis(y,hh)){ rrect(c,x,y,w,hh,0x44303a40,0x44ffffff); txt(c,Alchemy.NAME[k]+"  x"+al.stock[k],x+u(10),y+u(20),14,0xffffe0a0); wrap(c,Alchemy.DESC[k],x+u(10),y+u(26),w-u(240),9); txt(c,"Cost "+Alchemy.GOLD[k]+"g, "+Game.costText(Alchemy.MAT[k]),x+u(10),y+hh-u(8),10,0xffb0b0b0);
            final String bb=al.brewBlock(k),ub=al.useBlock(k); button(c,x+w-u(220),y+u(8),u(100),u(26),"Brew",bb==null?0xcc3a6a4a:0x88444444,()->{ String b=al.brewBlock(k); if(b!=null) showToast(b); else al.brew(k); }); button(c,x+w-u(110),y+u(8),u(100),u(26),k==Alchemy.FLASK?"Throw":"Use",ub==null?0xcc7a4a2a:0x88444444,()->{ String b=al.useBlock(k); if(b!=null) showToast(b); else al.use(k); }); } y+=hh+u(6); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawNecro(Canvas c,Game g){
        final Necro nc=g.necro; panel(c,"Necromancy",true); button(c,W-u(280),u(14),u(170),u(32),"War Room",0xcc7a3a3a,()->open(S_NEM));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        txt(c,"Resurrection",x,y+u(12),14,0xff58d070); y+=u(22);
        if(!nc.hasRes()) y=wrap(c,"No hero has trained Resurrection yet. Raise Thrall lifts a nearby corpse as a permanent undead troop; undead eat no food and take no squad room.",x,y,w,10)+u(6);
        else { y=wrap(c,"Undead "+nc.undeadTotal()+" of "+nc.cap()+".  Townsfolk dread: prices +"+(int)(nc.dread()*100)+"%.  Dead Tide "+(int)(nc.tideChance()*100)+"% (their kills rise too, even in Atlas battles).  Last Rites "+(int)(15*nc.rank(Trees.R_RITES))+"%.  Bound Dead +"+(int)((nc.bondMul()-1f)*100)+"% strength.  Raised "+nc.raised+", converted "+nc.converted+".",x,y,w,10)+u(6); }
        y+=u(4); txt(c,"Dark Altar",x,y+u(12),14,0xff58d070); y+=u(22);
        final World.Poi hp=hubPoi!=null&&g.owned.containsKey(hubPoi.id)?hubPoi:null;
        if(!nc.altarUnlocked()) y=wrap(c,"Unlocked by the Resurrection capstone (Dark Altar). Once built in a settlement you own, it turns the garrison or the townsfolk into undead.",x,y,w,10)+u(6);
        else if(hp==null) y=wrap(c,"Open one of your settlements from the Atlas and choose Necromancy to use its Dark Altar.",x,y,w,10)+u(6);
        else { final Game.Own o=g.owned.get(hp.id); txt(c,"At "+hp.name+(o.altar>0?"  -  Altar built":"  -  no Altar yet")+(o.depop>0?"  (depopulated "+(int)o.depop+"s)":""),x,y+u(12),12,0xffffe0a0); y+=u(22);
            final String bb=nc.altarBlock(hp); button(c,x,y,w,u(30),"Build Dark Altar "+nc.altarGold()+"g, "+Game.costText(nc.altarMat()),bb==null?0xcc5a2a7a:0x88444444,()->{ String b=nc.altarBlock(hp); if(b!=null) showToast(b); else nc.buildAltar(hp); }); y+=u(34);
            final String rb=nc.riteBlock(hp); button(c,x,y,w,u(30),"Rite of Bones: raise "+Necro.RITE_N+" undead for "+Necro.RITE_COST*Necro.RITE_N+"g",rb==null?0xcc3a6a4a:0x88444444,()->{ String b=nc.riteBlock(hp); if(b!=null) showToast(b); else nc.riteOfBones(hp); }); y+=u(34);
            final String gb=nc.garrisonBlock(hp); button(c,x,y,w,u(30),"Convert garrison ("+o.stock()+" troops) to undead",gb==null?0xcc7a2a4a:0x88444444,()->{ String b=nc.garrisonBlock(hp); if(b!=null) showToast(b); else nc.convertGarrison(hp); }); y+=u(34);
            final String cb=nc.citizenBlock(hp); button(c,x,y,w,u(30),"Convert citizens (~"+(o.altar>0?nc.citizenCount(hp):0)+") to undead - a terrible crime",cb==null?0xcc7a1a1a:0x88444444,()->{ String b=nc.citizenBlock(hp); if(b!=null) showToast(b); else nc.convertCitizens(hp); }); y+=u(34);
            if(gb!=null&&o.altar>0) y=wrap(c,"Garrison: "+gb+".  Citizens: "+(cb==null?"ready":cb)+".",x,y,w,9)+u(4); }
        y+=u(6); txt(c,"Skinwalker",x,y+u(12),14,0xffc07848); y+=u(22);
        if(!nc.hasSkin()) y=wrap(c,"No hero has trained Skinwalker yet. Skin Ripper steals the shape of a foe below the health threshold (or of a fresh corpse); Shapeshift wears it.",x,y,w,10)+u(6);
        else for(final Game.Unit h:g.roster){ if(nc.points(h,Trees.TREE_SKIN)<=0) continue; ArrayList<Necro.Shape> sh=nc.shapesOf(h); Necro.Shape cur=nc.selected(h);
            txt(c,h.name.split(" ")[0]+"  -  shapes "+sh.size()+"/"+nc.maxShapes(h)+"  -  rips below "+(int)(nc.threshold(h)*100)+"% health"+(nc.inForm(h)?"  -  SHIFTED ("+(h.formT>1e8f?"permanent":(int)h.formT+"s")+")":""),x,y+u(12),12,0xffffe0a0);
            if(h.sk[Trees.K_SHIFT]>0) button(c,x+w-u(150),y-u(2),u(150),u(24),nc.inForm(h)?"Revert":"Shift",0xcc5a4a2a,()->{ if(!nc.shift(h)) showToast("Cannot shift now"); });
            y+=u(26); for(int i=0;i<sh.size();i++){ final int ii=i; final Necro.Shape s=sh.get(i); float hh=u(30); if(vis(y,hh)){ boolean sel=s==cur; rrect(c,x,y,w,hh,sel?0x66604020:0x44303a40,sel?0xffffd24a:0x44ffffff); txt(c,Defs.FOE[s.cls].name+"  Lv"+s.level+(s.boss?"  (boss)":"")+(s.ally?"  (ally)":""),x+u(8),y+u(19),12,0xffe8e8e8); button(c,x+w-u(96),y+u(3),u(90),u(24),sel?"Chosen":"Select",0xcc3a5a8a,()->nc.select(h,ii)); } y+=hh+u(3); }
            if(sh.isEmpty()) y=wrap(c,"No shapes yet.",x,y,w,10)+u(2); y+=u(6); }
        y+=u(10); c.restore(); listEnd(y+scroll-listRect.top);
    }
    void drawBeasts(Canvas c,Game g){
        final Beasts bs=g.beasts; panel(c,"Beasts",true); button(c,W-u(280),u(14),u(170),u(32),"War Room",0xcc7a3a3a,()->open(S_NEM));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        final World.Poi hp=hubPoi!=null&&g.owned.containsKey(hubPoi.id)?hubPoi:null; StringBuilder sb=new StringBuilder();
        for(Game.Unit h:g.roster) if(bs.slots(h)>0||bs.points(h)>0) sb.append(h.name.split(" ")[0]).append(" ").append(bs.used(h)).append("/").append(bs.slots(h)).append(" (tames to level ").append(bs.cap(h)).append(")    ");
        if(sb.length()==0) y=wrap(c,"No hero has trained Beast Tamer yet. Spend skill points in the Beast Tamer tree: Tame Beast lets you win over wild animals; Beast Bond adds slots (they stack across heroes). Beasts that die are gone for good.",x,y,w,10)+u(8);
        else { txt(c,"Beast slots: "+bs.partyCount()+" in party of "+bs.totalSlots(),x,y+u(12),12,0xffffd24a); y+=u(18); y=wrap(c,sb.toString(),x,y,w,10)+u(6); }
        txt(c,"In your party",x,y+u(12),13,0xffffd24a); y+=u(30); int np=0;
        for(final Beasts.Rec r:new ArrayList<>(bs.list)){ if(r.loc!=null) continue; np++; float h=u(66); if(vis(y,h)){ rrect(c,x,y,w,h,0x66204a30,0xff70c090); float fr=r.u!=null?r.u.hp/Math.max(1f,r.u.maxhp):r.hpFrac;
                txt(c,r.name+"  Lv"+r.level+"  ("+bs.species(r)+(r.female?", F":", M")+")  -  follows "+(r.owner==null?"?":r.owner.split(" ")[0]),x+u(8),y+u(16),12,0xffe0ffe0); bar(c,x+u(8),y+u(22),w-u(200),u(6),fr,0xff50d070);
                txt(c,"Bred bonus +"+(int)(r.bq*100)+"%   Training "+r.train+"   XP "+r.xp+"/"+(8*r.level),x+u(8),y+u(46),10,0xffb0d8b8);
                float bw=u(60); button(c,x+w-u(190),y+u(8),bw+u(8),u(24),"Follow",0xcc3a5a8a,()->{ if(!bs.reassign(r)) showToast("No other hero has a free slot"); });
                button(c,x+w-u(116),y+u(8),bw,u(24),"Store",bs.storeBlock(r,hp)==null?0xcc2a6a4a:0x88444444,()->{ String b=bs.storeBlock(r,hp); if(b!=null) showToast(b); else bs.store(r,hp); });
                button(c,x+w-u(52),y+u(8),u(46),u(24),"Free",0xcc7a3a3a,()->bs.release(r)); }
            y+=h+u(5); }
        if(np==0) y=wrap(c,"No beasts with you.",x,y,w,10)+u(4);
        y+=u(8);
        if(hp==null) y=wrap(c,"Open one of your settlements from the Atlas and choose Beasts to build and use the Vet, Pen, Breeder and Training Ground.",x,y,w,10)+u(6);
        else { final Game.Own o=g.owned.get(hp.id); txt(c,"At "+hp.name,x,y+u(12),13,0xffffd24a); y+=u(30);
            for(int k=0;k<4;k++){ final int kk=k; float h=u(48); if(vis(y,h)){ rrect(c,x,y,w,h,0x44303a40,0x44ffffff); int lv=bs.level(o,k); txt(c,Beasts.BNAME[k]+"  level "+lv+"/3",x+u(8),y+u(16),12,lv>0?0xffe0ffe0:0xffa0a0a0); txt(c,Beasts.BDESC[k],x+u(8),y+u(34),9,0xffb0b0b0);
                    String bb=bs.block(hp,k); button(c,x+w-u(190),y+u(8),u(182),u(32),bb!=null&&!bs.unlocked(k)?"Locked":(lv==0?"Build ":"Upgrade ")+bs.cost(hp,k)+"g",bb==null?0xcc2a6a4a:0x88444444,()->{ String b=bs.block(hp,kk); if(b!=null) showToast(b); else bs.build(hp,kk); }); }
                y+=h+u(4); }
            ArrayList<Beasts.Rec> st=bs.stored(hp.id); txt(c,"Penned here: "+st.size()+"/"+bs.capOf(o),x,y+u(14),12,0xffffd24a); y+=u(30);
            for(final Beasts.Rec r:st){ float h=u(66); if(vis(y,h)){ boolean sel=r.id==beastPair[0]||r.id==beastPair[1]; rrect(c,x,y,w,h,0x66203a4a,sel?0xffffd24a:0xff70a0c0);
                    txt(c,r.name+"  Lv"+r.level+"  ("+bs.species(r)+(r.female?", F":", M")+")  HP "+(int)(r.hpFrac*100)+"%",x+u(8),y+u(16),12,0xffe0f0ff); txt(c,"Bred bonus +"+(int)(r.bq*100)+"%   Training "+r.train+(r.cd>0f?"   resting "+(int)r.cd+"s":""),x+u(8),y+u(34),10,0xffb0c8d8);
                    float bw=(w-u(24))/4f; float by=y+u(40);
                    button(c,x+u(8),by,bw-u(4),u(22),"Withdraw",bs.withdrawBlock(r)==null?0xcc2a6a4a:0x88444444,()->{ String b=bs.withdrawBlock(r); if(b!=null) showToast(b); else bs.withdraw(r); });
                    button(c,x+u(8)+bw,by,bw-u(4),u(22),"Heal "+bs.healCost(r)+"g",bs.healBlock(r,hp)==null?0xcc7a5a1a:0x88444444,()->{ String b=bs.healBlock(r,hp); if(b!=null) showToast(b); else bs.heal(r,hp); });
                    button(c,x+u(8)+2*bw,by,bw-u(4),u(22),"Train "+bs.trainCost(r)+"g",bs.trainBlock(r,hp)==null?0xcc5a4a8a:0x88444444,()->{ String b=bs.trainBlock(r,hp); if(b!=null) showToast(b); else bs.train(r,hp); });
                    final int rid=r.id; button(c,x+u(8)+3*bw,by,bw-u(4),u(22),sel?"Unpair":"Pair",0xcc3a5a8a,()->{ if(beastPair[0]==rid) beastPair[0]=0; else if(beastPair[1]==rid) beastPair[1]=0; else if(beastPair[0]==0) beastPair[0]=rid; else beastPair[1]=rid; }); }
                y+=h+u(5); }
            if(st.isEmpty()) y=wrap(c,"The pens are empty. Use Store on a party beast while your party is near this settlement.",x,y,w,10)+u(4);
            final Beasts.Rec ba=bs.rec(beastPair[0]),bb2=bs.rec(beastPair[1]); String bbl=bs.breedBlock(ba,bb2,hp);
            button(c,x,y,w,u(32),ba!=null&&bb2!=null?"Breed "+ba.name.split(" ")[0]+" and "+bb2.name.split(" ")[0]+" - "+bs.breedCost(ba,bb2)+"g":"Breed: tap Pair on a male and a female",bbl==null?0xcc2a6a4a:0x88444444,()->{ String b=bs.breedBlock(ba,bb2,hp); if(b!=null) showToast(b); else { bs.breed(ba,bb2,hp); beastPair[0]=beastPair[1]=0; } }); y+=u(38);
            for(Beasts.Breed bz:bs.breeds){ if(!bz.poi.equals(hp.id)) continue; Beasts.Rec a1=bs.rec(bz.a),b1=bs.rec(bz.b); txt(c,"Expecting young from "+(a1==null?"?":a1.name.split(" ")[0])+" and "+(b1==null?"?":b1.name.split(" ")[0])+": "+(int)Math.max(0f,bz.t)+"s",x+u(8),y+u(12),10,0xffc0e0c0); y+=u(18); } }
        c.restore(); listEnd(y+scroll-listRect.top); }
    void drawWar(Canvas c,Game g){
        final Nemesis nm=g.nemesis; panel(c,"War Room",true); { ArrayList<String> wl=new ArrayList<>(); ArrayList<Integer> wt=new ArrayList<>(),wc=new ArrayList<>(); wl.add("Journal"); wt.add(S_JOURNAL); wc.add(0xcc3a4a6a); wl.add("Necromancy"); wt.add(S_NECRO); wc.add(0xcc5a2a7a); jTop=chips(c,wl,wt,wc,u(58)); }
        listBegin(jTop); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        int[] rc=nm.rankCounts(); txt(c,"Troops: "+rc[0]+" recruits, "+rc[1]+" regulars, "+rc[2]+" veterans, "+rc[3]+" elite, "+rc[4]+" champions   -   Nemeses slain "+nm.slain+"   -   Heroes born "+nm.ascended,x,y+u(12),11,0xffe0e0ff); y+=u(28);
        txt(c,"Nemeses",x,y+u(12),13,0xffffd24a); y+=u(30);
        if(nm.list.isEmpty()){ y=wrap(c,"No foe has risen against you yet. Those who strike down your heroes or slaughter your soldiers grow in power, earn names and come back for you.",x,y,w,10)+u(6); }
        for(int i=nm.list.size()-1;i>=0;i--){ final Nemesis.Nem n=nm.list.get(i); boolean al=n.state==Nemesis.ALIVE,tc=n.state==Nemesis.TURNCOAT; float h=u(84); if(vis(y,h)){ rrect(c,x,y,w,h,al?0x66603030:tc?0x66304a60:0x44303030,al?0xffd08060:tc?0xff70b0e0:0x44ffffff);
                txt(c,n.full()+"  -  "+Defs.FOE[n.type].name+" Lv"+n.level+(n.scarred?"  (scarred)":""),x+u(8),y+u(16),13,al?0xffffd0a0:tc?0xffa0d8ff:0xff999999);
                String st=tc?"SWORN TO YOU":n.state==Nemesis.LOST?"FELL IN YOUR SERVICE":!al?"SLAIN":(n.u!=null&&!n.u.dead&&g.units.contains(n.u))?"Roaming the wilds":"Out there, hunting you"; txt(c,st+"   -   Bounty "+nm.bounty(n)+"g   -   downed heroes "+n.kills+", soldiers slain "+n.sold+(n.escapes>0?", escaped "+n.escapes+"x":"")+(n.sworn!=null?"   -   sworn to avenge "+n.sworn:"")+(n.betrayals>0?"   -   betrayed you "+n.betrayals+"x":""),x+u(8),y+u(33),10,0xffc0c0c0);
                StringBuilder tb=new StringBuilder(); for(String t:n.traits){ if(tb.length()>0) tb.append(", "); tb.append(n.known||!al?Nemesis.traitName(t)+(Nemesis.isWeak(t)?" (weak)":""):"?"); } wrap(c,"Traits: "+tb,x+u(8),y+u(48),w-u(190),9);
                if(al&&n.known) button(c,x+w-u(176),y+u(46),u(168),u(32),"Parley "+nm.parleyCost(n)+"g ("+(int)(nm.parleyChance(n)*100)+"%)",nm.parleyBlock(n)==null?0xcc2a6a8a:0x88444444,()->{ if(nm.parleyBlock(n)!=null) showToast(nm.parleyBlock(n)); else nm.parley(n); });
                if(al&&!n.known) button(c,x+w-u(176),y+u(10),u(168),u(32),"Intel "+nm.intelCost(n)+"g",g.gold>=nm.intelCost(n)?0xcc8a6a1a:0x88444444,()->{ if(!nm.buyIntel(n)) showToast("Need "+nm.intelCost(n)+" gold"); }); }
            y+=h+u(6); }
        y+=u(6); txt(c,"Veterans of your companies",x,y+u(12),13,0xffffd24a); y+=u(30); ArrayList<Game.Unit> vet=nm.veterans(12);
        if(vet.isEmpty()) y=wrap(c,"Soldiers earn ranks by killing foes: Regular at 4 points, Veteran 12, Elite 28, Champion 55. Each rank adds health, damage and armour. A soldier who lands the killing blow on a boss rises as a hero.",x,y,w,10)+u(6);
        for(Game.Unit v:vet){ if(vis(y,u(22))){ txt(c,Nemesis.stars(v.rank)+" "+Nemesis.rankName(v)+" "+v.name+"   Lv"+v.level+"   "+v.vk+" pts   ("+(v.team!=null?v.team.name:"")+")",x+u(8),y+u(14),11,0xffe0e0e0); } y+=u(22); }
        y+=u(8); txt(c,"Legends",x,y+u(12),13,0xffffd24a); y+=u(30);
        if(nm.legends.isEmpty()) y=wrap(c,"No soldier has yet slain a boss.",x,y,w,10)+u(4);
        for(String lg:nm.legends){ String[] p=lg.split("\\|"); int cl=Integer.parseInt(p[1]); y=wrap(c,p[0]+" the "+Defs.CLASS[cl].name+" - rose from the ranks by slaying "+p[2]+".",x+u(8),y,w-u(16),10)+u(4); }
        c.restore(); listEnd(y+scroll-listRect.top); }
    void drawCreed(Canvas c,Game g){
        final Creed cr=g.creed; panel(c,"Creed & Edicts",true); button(c,W-u(280),u(14),u(150),u(32),"Conscience",0xcc3a4a6a,()->open(S_MORAL));
        listBegin(u(54)); float x=u(26),w=W-u(52),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        y=drawFaith(c,g,x,y,w);
        txt(c,"Sworn vows "+cr.vowCount()+"/"+cr.maxVows()+(cr.obT>0f?"   ·   OATHBREAKER "+(int)cr.obT+"s (-10% damage, merchants +8%)":""),x,y+u(12),13,cr.obT>0f?0xffff6040:0xffe0e0ff); y+=u(24);
        for(int v=0;v<4;v++){ final int vv=v; boolean on=cr.vow[v]; rrect(c,x,y,w,u(70),on?0x66306030:0x66202a3a,on?0xff80e080:0x44ffffff); txt(c,Creed.VOW_NAME[v]+(on?"  (sworn)":""),x+u(8),y+u(16),13,on?0xffa0ffa0:0xffffffff); float y2=wrap(c,"Rule: "+Creed.VOW_RULE[v],x+u(8),y+u(32),w-u(130),9); y2=wrap(c,"Boon: "+Creed.VOW_BOON[v],x+u(8),y2,w-u(130),9);
            String bl=on?null:cr.swearBlock(v); button(c,x+w-u(112),y+u(14),u(104),u(34),on?"Renounce":"Swear",on?0xcc7a3a3a:bl==null?0xcc2a8a4a:0x88444444,()->{ if(cr.vow[vv]) cr.renounce(vv); else if(!cr.swear(vv)) showToast(cr.swearBlock(vv)==null?"Cannot swear":cr.swearBlock(vv)); }); if(bl!=null&&!on) txt(c,bl,x+w-u(112),y+u(60),8,0xffe09090); y+=u(76); }
        y+=u(6); txt(c,"Crown Edicts "+cr.edictCount()+"/"+Creed.MAXED+"   ·   next edict costs "+cr.edictCost()+" gold",x,y+u(12),13,0xffffd24a); y+=u(30);
        for(int i=0;i<Creed.ED.length;i++){ final int ii=i; String[] e=Creed.EDF[i]; boolean on=cr.ed[i]; int wgt=Integer.parseInt(e[3]); rrect(c,x,y,w,u(60),on?0x66306030:0x66202a3a,on?0xff80e080:0x44ffffff); txt(c,e[1]+(wgt>0?"  (kind)":wgt<0?"  (harsh)":""),x+u(8),y+u(15),12,on?0xffa0ffa0:0xffffffff); wrap(c,e[2],x+u(8),y+u(29),w-u(130),9);
            String bl=on?null:cr.enactBlock(i); button(c,x+w-u(112),y+u(12),u(104),u(34),on?"Repeal":"Enact",on?0xcc7a3a3a:bl==null?0xcc2a6a8a:0x88444444,()->{ if(cr.ed[ii]) cr.repeal(ii); else if(!cr.enact(ii)) showToast(cr.enactBlock(ii)==null?"Cannot enact":cr.enactBlock(ii)); }); y+=u(66); }
        y+=u(6); txt(c,"Law & notoriety",x,y+u(12),13,0xffffd24a); y+=u(30); boolean anyH=false; for(int r=0;r<g.justice.heat.length;r++){ final int rr=r; float hv=g.justice.heat[r]; if(hv<1f) continue; anyH=true; int lv=Justice.levelIdx(hv); txt(c,g.justice.realmName(r)+"  ·  "+Justice.level(hv)+" ("+(int)hv+")",x,y+u(12),11,0xff000000|Justice.LEVEL_COLOR[lv]); bar(c,x,y+u(18),w-u(250),u(6),hv/100f,0xff000000|Justice.LEVEL_COLOR[lv]); button(c,x+w-u(240),y-u(2),u(118),u(30),"Fine "+g.justice.fineCost(r)+"g",g.gold>=g.justice.fineCost(r)?0xcc2a6a8a:0x88444444,()->{ if(!g.justice.payFine(rr)) showToast("Not enough gold"); }); button(c,x+w-u(118),y-u(2),u(114),u(30),"Bribe "+g.justice.bribeCost(r)+"g",g.gold>=g.justice.bribeCost(r)?0xcc7a5a2a:0x88444444,()->{ if(!g.justice.bribe(rr)) showToast("Not enough gold"); }); y+=u(36); }
        if(!anyH){ txt(c,"No realm holds a grudge against you.",x,y+u(10),10,0xff999999); y+=u(20); }
        y+=u(6); txt(c,"Your companions' hearts",x,y+u(12),13,0xffffd24a); y+=u(30);
        boolean anyC=false; for(int i=1;i<g.roster.size();i++){ final Game.Unit h=g.roster.get(i); anyC=true; int t=Creed.tier(h.appr); txt(c,h.name+"  ·  "+Creed.MOOD[t]+"  ("+(int)h.appr+")  ·  "+cr.temperName(h),x,y+u(12),11,0xff000000|Creed.MOOD_COLOR[t]); bar(c,x,y+u(18),w-u(210),u(6),(h.appr+100f)/200f,0xff000000|Creed.MOOD_COLOR[t]);
            final String q=cr.talk(h); y=wrap(c,"\""+q+"\"",x+u(4),y+u(28),w-u(220),9)+u(2); String gb=cr.giftBlock(h); button(c,x+w-u(200),y-u(36),u(96),u(30),"Gift "+cr.giftCost(h)+"g",gb==null?0xcc8a6a1a:0x88444444,()->{ if(!cr.gift(h)) showToast(cr.giftBlock(h)==null?"Cannot":cr.giftBlock(h)); }); y+=u(14); }
        if(!anyC){ txt(c,"Recruit companions to see how they judge your deeds.",x,y+u(10),10,0xff999999); y+=u(20); }
        c.restore(); listEnd(y+scroll-listRect.top); }
    void drawPop(Canvas c,Game g){
        final World.Poi p2=hubPoi; if(p2==null||!g.isOwned(p2)){ open(S_NONE); return; } final Folk f=g.folk; final Townsfolk t=f.town; final Game.Own o=g.owned.get(p2.id);
        panel(c,"Townsfolk of "+p2.name,false); button(c,W-u(104),u(18),u(80),u(34),"Back",0xcc7a3a3a,()->{ open(S_ATLAS); selPoi=p2.id; atlasCx=p2.x; atlasCz=p2.z; });
        listBegin(u(66)); float x=u(28),w=W-u(56),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        ArrayList<Folk.Npc> l=t.residentsAt(p2); int[] lv=t.levels(p2); txt(c,"Residents "+l.size()+"/"+t.cap(p2)+"   ·   Homes "+o.homes+"   ·   Market "+o.market+"   ·   Loyalty "+(int)o.loy+"%",x,y+u(12),12,0xffe0e0ff); y+=u(22);
        if(t.waiting(p2)>0&&l.size()<t.cap(p2)){ y=wrap(c,t.waiting(p2)+" more trades could move in at any moment.",x,y,w,10)+u(4); }
        else if(l.size()>=t.cap(p2)){ y=wrap(c,"Every house is full. Build more Civilian Homes to make room.",x,y,w,10)+u(4); }
        for(Folk.Npc n:l){ Townsfolk.Arch a=Townsfolk.ABY.get(n.arch); int dn=0,tot=0; for(Folk.Q q:f.questsOf(n)){ tot++; if(f.state(q)==2) dn++; } txt(c,(a!=null&&a.unique?"\u2605 ":"")+n.name+" — "+n.title,x,y+u(13),13,a!=null&&a.unique?0xffffd24a:0xffffffff); y+=u(20); txt(c,"Requires: "+(a==null?"":Townsfolk.reqText(a))+"   ·   Tasks "+dn+"/"+tot+(f.npcMark(n)==2?"   (ready to hand in)":f.npcMark(n)==1?"   (has work)":""),x+u(6),y+u(10),10,0xffaabbcc); y+=u(20); }
        { final Events.Ev ev=g.townEvents.of(p2.id); if(ev!=null){ rrect(c,x,y,w,u(40),ev.type==Events.FESTIVAL?0x66306030:0x66603030,0xffd0b060); txt(c,Events.name(ev.type)+" in "+p2.name+" - "+(int)ev.t+"s left  (income "+String.format("%+.0f%%",(g.townEvents.incomeMul(p2.id)-1f)*100)+")",x+u(8),y+u(24),12,0xffffe08a); String eb=g.townEvents.aidBlock(p2.id); final String pid=p2.id; button(c,x+w-u(190),y+u(4),u(182),u(32),(ev.type==Events.FESTIVAL?"Fund feast ":"Pay healers ")+g.townEvents.aidCost(p2.id)+"g",eb==null?0xcc8a6a1a:0x88444444,()->{ if(!g.townEvents.aid(pid)) showToast(g.townEvents.aidBlock(pid)); }); y+=u(48); } }
        String nd=t.needs(p2); y+=u(6); txt(c,"Who is still missing",x,y+u(12),13,0xffffd24a); y+=u(32); if(nd.length()==0) y=wrap(c,"Nothing more to unlock here right now.",x,y,w,10)+u(4); else for(String ln:nd.split("\n")){ y=wrap(c,"\u2022 "+ln,x+u(6),y,w-u(12),10)+u(2); }
        c.restore(); listEnd(y+scroll-listRect.top); }
    /** wrapping row of chips (never shrinks text to illegibility); returns the y below the last row */
    float rosterBottom; float jTop=u(66); boolean notesOpen; int logN; String logLast; long logUntil;
    float chips(Canvas c,ArrayList<String> labels,ArrayList<Integer> targets,ArrayList<Integer> cols,float top){
        float x=u(22),y=top,h=u(30),gap=u(6),maxX=W-u(22);
        for(int i=0;i<labels.size();i++){ float w=tw(labels.get(i),12)+u(22); if(x+w>maxX&&x>u(22)){ x=u(22); y+=h+gap; } final int tg=targets.get(i); button(c,x,y,w,h,labels.get(i),(tg==screen)?0xcc2a8a4a:cols.get(i),()->open(tg)); x+=w+gap; }
        return y+h+u(8); }
    void drawJournal(Canvas c,Game g){
        final Folk f=g.folk; panel(c,"Quest Journal",true); { ArrayList<String> nl=new ArrayList<>(); ArrayList<Integer> ns=new ArrayList<>(); ArrayList<Integer> nc2=new ArrayList<>(); nl.add("Season "+g.season.level()+(g.season.claimable()>0?"!":"")); ns.add(S_SEASON); nc2.add(0xcc8a5a2a); nl.add("Expeditions ("+g.exped.list.size()+(g.exped.readyCount()>0?"!":"")+")"); ns.add(S_EXPED); nc2.add(0xcc7a6a3a); nl.add("Bestiary ("+g.bestiary.tiers()+")"); ns.add(S_BEST); nc2.add(0xcc3a6a3a); nl.add("Events ("+g.live.recs.size()+")"); ns.add(S_EVENTS); nc2.add(0xcc9a3a8a); nl.add("Feats ("+g.feats.count()+")"); ns.add(S_FEATS); nc2.add(0xcc7a6a2a); nl.add("Destiny ("+g.destiny.free()+")"); ns.add(S_DEST); nc2.add(0xcc7a3a3a); nl.add("Trials ("+g.trials.count()+")"); ns.add(S_TRIALS); nc2.add(0xcc6a5a2a); if(g.empire){ nl.add("Court"); ns.add(S_COURT); nc2.add(0xcc7a5a1a); } nl.add("Alchemy"); ns.add(S_ALCH); nc2.add(0xcc2a7a6a); nl.add("Necromancy"); ns.add(S_NECRO); nc2.add(0xcc5a2a7a); nl.add("Beasts"); ns.add(S_BEAST); nc2.add(0xcc3a7a4a); nl.add("War Room"); ns.add(S_NEM); nc2.add(0xcc7a3a3a);
            jTop=chips(c,nl,ns,nc2,u(58)); } listBegin(jTop); float x=u(28),w=W-u(56),y=listRect.top-scroll+u(4); c.save(); c.clipRect(0,listRect.top,W,listRect.bottom);
        txt(c,"Active "+f.act.size()+"/8   ·   Completed "+f.doneCount()+"/"+Folk.QUESTS.size()+"   ·   Companions "+f.joined.size()+"/"+Folk.HEROES.size(),x,y+u(12),12,0xffe0e0ff); y+=u(26);
        if(f.act.isEmpty()){ txt(c,"No active quests. Talk to the named people in towns and villages (hub > People).",x,y+u(10),10,0xff999999); y+=u(24); }
        for(Folk.Active a:new ArrayList<>(f.act.values())) y=questCard(c,g,a.q,x,y,w,true);
        { ArrayList<String[]> lg=f.legacy.list(); y+=u(4); txt(c,"Legacy of your choices ("+lg.size()+"/"+Legacy.BY.size()+")",x,y+u(14),13,0xffffd24a); y+=u(30); if(lg.isEmpty()){ txt(c,"Decisions you make in story quests leave lasting marks on the world.",x,y+u(10),10,0xff999999); y+=u(20); } for(String[] e:lg){ txt(c,e[1],x+u(4),y+u(11),11,0xffffe08a); y+=u(16); y=wrap(c,e[2],x+u(10),y,w-u(14),9)+u(4); } }
        if(!g.chronicle.isEmpty()){ y+=u(4); txt(c,"Changes you made to the world ("+g.chronicle.size()+")",x,y+u(14),13,0xffffd24a); y+=u(30); for(int ci=g.chronicle.size()-1;ci>=0;ci--) y=wrap(c,g.chronicle.get(ci),x+u(10),y+u(2),w-u(14),10)+u(4); }
        txt(c,"Companion quests (only that companion can finish them)",x,y+u(14),13,0xffffd24a); y+=u(30); boolean any=false;
        for(Folk.Q q:Folk.QUESTS){ if(!q.npc.startsWith("@")||f.state(q)!=0) continue; if(f.acceptBlock(q)!=null&&!f.joinedHero(q.npc.substring(1))) continue; y=questCard(c,g,q,x,y,w,true); any=true; }
        if(!any){ txt(c,"Recruit the unique companions to unlock their personal quests.",x,y+u(10),10,0xff999999); y+=u(20); }
        y+=u(8); txt(c,"Unique companions",x,y+u(14),13,0xffffd24a); y+=u(30);
        for(Folk.Hero hd:Folk.HEROES){ boolean j=f.joined.contains(hd.id); boolean r=f.unlocked.contains(hd.id); txt(c,(j?"\u2713 ":r?"! ":"\u2022 ")+hd.name+" ("+Defs.CLASS[hd.cls].name+") — "+(j?"with you":r?"ready to join (find "+hd.name.split(" ")[0]+")":"find them in "+(f.home(Folk.NBY.get(hd.id))==null?"the realm":f.home(Folk.NBY.get(hd.id)).name)),x,y+u(10),10,j?0xff90e090:r?0xffffd24a:0xffbbbbbb); y+=u(15); }
        c.restore(); listEnd(y+scroll-listRect.top); }
    void drawBnt(Canvas c,Game g){
        final World.Poi p2=hubPoi; if(p2==null){ open(S_NONE); return; } panel(c,"Bounty Board — "+p2.name,true); float x=u(24),y=u(52);
        txt(c,"Active "+g.bounties.size()+"/"+g.bountyCap()+"  ·  Renown: "+Game.TIER_NAME[g.renownTier()]+" ("+g.renown+")  ·  Pay +"+(int)((g.bountyBonus()-1)*100)+"%  ·  Gold "+g.gold,x,y+u(8),11,0xffe080);
        listBegin(u(76)); float ly=listRect.top-scroll,rowH=u(60); c.save(); c.clipRect(listRect); int rows=0;
        for(final Game.Bounty b:new ArrayList<>(g.bounties)){ rows++; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),rowH-u(4),0x88203a2a,b.done?0xffffd060:0x6688ff88);
            txt(c,"► "+b.title+"   ("+b.town+")",u(34),ly+u(18),13,b.done?0xffffd060:0xffffff); txt(c,(b.type==0?"Progress "+b.prog+"/"+b.need:(b.done?"Target slain":"Hunt the outlaw — "+dirText(g,b.wx,b.wz)))+"   ·   Reward "+(int)(b.reward*g.bountyBonus())+"g",u(34),ly+u(38),11,0xffaaddff);
            button(c,W-u(24)-u(230),ly+u(12),u(110),u(32),b.done?"Claim":"In progress",b.done?0xcc2a8a4a:0x88444444,()->{ if(b.done) g.claimBounty(b); });
            button(c,W-u(24)-u(114),ly+u(12),u(104),u(32),"Abandon",0xcc7a3a3a,()->g.abandonBounty(b)); } ly+=rowH; }
        txt(c,"AVAILABLE CONTRACTS",u(30),ly+u(14),11,0xffffd060); ly+=u(22);
        for(final Game.Bounty b:g.boardFor(p2)){ rows++; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),rowH-u(4),0x88202a3a,0x44ffffff);
            txt(c,b.title,u(34),ly+u(18),13,0xffffff); txt(c,(b.type==0?"Kill "+b.need+" anywhere":"Named boss, "+(int)Math.sqrt(Game.dist2xz(p2.x,p2.z,b.wx,b.wz))+"m from here, level "+b.level)+"   ·   Reward "+(int)(b.reward*g.bountyBonus())+"g",u(34),ly+u(38),11,0xffaaddff);
            button(c,W-u(24)-u(114),ly+u(12),u(104),u(32),g.bounties.size()<g.bountyCap()?"Accept":"Full",g.bounties.size()<g.bountyCap()?0xcc2a6a8a:0x88444444,()->{ if(!g.acceptBounty(b)) showToast("Too many active bounties"); }); } ly+=rowH; }
        c.restore(); listEnd(rows*rowH+u(26));
    }
    String dirText(Game g,float tx,float tz){ Game.Unit a=g.active; if(a==null) return ""; float dx=tx-a.x,dz=tz-a.z; String[] dirs={"E","SE","S","SW","W","NW","N","NE"}; int di=((int)Math.round(Math.atan2(dz,dx)/(Math.PI/4))+8)%8; return (int)Math.sqrt(dx*dx+dz*dz)+"m "+dirs[di]; }
    void drawTree(Canvas c,Game g){
        panel(c,"Skill Trees",true); if(selHero>=g.roster.size()||selHero<0) selHero=0; final Game.Unit h=g.roster.get(selHero); float x=u(24),y=u(52);
        button(c,x,y,u(36),u(30),"<",0xcc3a4a6a,()->{ selHero=(selHero+g.roster.size()-1)%g.roster.size(); }); button(c,x+u(42),y,u(36),u(30),">",0xcc3a4a6a,()->{ selHero=(selHero+1)%g.roster.size(); });
        txt(c,h.name+" — Lv "+h.level+" "+Defs.CLASS[h.cls].name+"   ·   Skill points: "+g.skillPoints(h),x+u(88),y+u(21),13,g.skillPoints(h)>0?0xffffd060:0xffffff);
        final int rc=g.respecSkillCost(h); button(c,W-u(24)-u(150),y,u(150),u(30),"Reset ("+rc+"g)",g.skillSpent(h)>0&&g.gold>=rc?0xcc7a3a2a:0x88444444,()->{ if(!g.respecSkills(h)) showToast("Nothing to reset or not enough gold"); });
        float tw=(W-u(48)-u(5)*6)/7; for(int t=0;t<Trees.NT;t++){ final int tt=t; button(c,x+(t%7)*(tw+u(5)),y+u(38)+(t/7)*u(32),tw,u(28),Trees.TREE[t]+" "+g.treeSpent(h,t),(selTree==t?0xff000000:0x99000000)|(Trees.COL[t]&0xfefefe)>>1,()->{ selTree=tt; scroll=0; }); }
        if(selTree<0||selTree>=Trees.NT) selTree=0; final float blY=y+u(38)+((Trees.NT+6)/7)*u(32)+u(12); txt(c,Trees.TREE_BLURB[selTree]+"  Tier 2 needs 3 points in this tree, tier 3 needs 7. One skill point per level.",x,blY,10,0xffaaddff);
        listBegin(blY+u(6)); float ly=listRect.top-scroll,rowH=u(66); c.save(); c.clipRect(listRect);
        for(int i=0;i<Trees.PER;i++){ final int perk=selTree*Trees.PER+i; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ String why=g.perkBlock(h,perk); boolean locked=why!=null&&why.startsWith("Needs"); rrect(c,u(24),ly,W-u(48),rowH-u(4),locked?0x66181a22:0x88202a3a,0x44000000|(Trees.COL[selTree]&0xffffff));
            int tier=Trees.tier(perk); txt(c,"T"+(tier+1)+"  "+Trees.NAME[perk]+(Trees.isActive(perk)?"  [ACTIVE]":"")+(perk==Trees.S_COMPANY||perk==Trees.C_WALL?"  [STANCE]":""),u(34),ly+u(18),13,locked?0x888888:0xff000000|Trees.COL[selTree]);
            wrap(c,Trees.DESC[perk],u(34),ly+u(32),W-u(48)-u(250),10);
            for(int r=0;r<Trees.MAX[perk];r++){ p.setColor(r<h.sk[perk]?0xffffd060:0x55808890); c.drawCircle(W-u(24)-u(120)-u(14)-r*u(14),ly+u(18),u(5),p); }
            if(locked) txt(c,why,W-u(24)-u(116),ly+u(56),9,0xff9090,Paint.Align.LEFT,true);
            boolean can=why==null; final String lbl=h.sk[perk]>=Trees.MAX[perk]?"Maxed":locked?"Locked":"Learn"; button(c,W-u(24)-u(110),ly+u(26),u(100),u(30),lbl,can?0xcc2a8a4a:0x88444444,()->{ if(!g.trainPerk(h,perk)) showToast(g.perkBlock(h,perk)==null?"Cannot learn":g.perkBlock(h,perk)); }); }
            ly+=rowH; }
        c.restore(); listEnd(Trees.PER*rowH);
    }

    // ---------------- naval & colonies ----------------
    World.Poi portPoi; Bases.Camp campSel; Sea.Ship crewSel;
    void seaButtons(Canvas c,final Game g,final Game.Unit a,boolean helm){
        final Sea sea=g.sea; Sea.Ship fl=sea.flagship;
        if(helm){ Sea.Ship tg=sea.boardable();
            if(tg!=null) { final boolean ok=sea.canBoard(tg); quick(c,"Board",ok?0xa02020:0x553030,0,null,null,()->{ if(!g.sea.startBoarding()) showToast(g.sea.canBoard(g.sea.boardable())?"Cannot board":"Batter her below 60% hull first"); }); }
            quick(c,"Crews",0x2a4a6a,0,null,null,()->open(S_CREW));
            quick(c,"Land",0x2a6a4a,0,null,null,()->{ g.sea.disembark(); });
            return; }
        if(sea.boarding!=null){ quick(c,"Cut",0x8a3a2a,0,null,null,()->g.sea.cutLoose()); return; }
        if(g.command) return;
        if(sea.nearHelm()) quick(c,"Helm",0x2a5a8a,0,null,null,()->{ if(!g.sea.takeHelm()) showToast("Cannot take the helm"); });
        else if(sea.hasFlagship) quick(c,"Ship",0x2a5a8a,Math.max(0f,sea.flagCd)/45f,null,null,()->{ g.sea.summon(); });
        final Sea.Ship bs=g.bases.deployShip(); if(bs!=null&&g.bases.deployBlock(bs)==null) quick(c,"Found",0x7a5a1a,0,null,null,()->{ Bases.Camp cc=g.bases.deploy(bs); if(cc!=null){ campSel=cc; } });
        final Bases.Camp nc=g.bases.nearCamp(a.x,a.z,14f); if(nc!=null) quick(c,"Camp",0x6a4a2a,0,null,null,()->{ campSel=nc; open(S_CAMP); }); }
    void drawSeaPanel(Canvas c,Game g){ Sea sea=g.sea; Sea.Ship f=sea.flagship; if(f==null) return; float pw=u(250),ph=u(54),px=W/2-pw/2,py=u(8); rrect(c,px,py,pw,ph,0x99101820,0x55a0c0e0);
        txt(c,f.name+"  ·  "+(int)f.hp+"/"+(int)f.maxhp,px+u(10),py+u(16),12,0xffffff); p.setStyle(Paint.Style.FILL); p.setColor(0xff301818); c.drawRect(px+u(10),py+u(22),px+pw-u(10),py+u(30),p); p.setColor(f.hp/f.maxhp>0.35f?0xff40b060:0xffd04040); c.drawRect(px+u(10),py+u(22),px+u(10)+(pw-u(20))*Math.max(0f,f.hp/f.maxhp),py+u(30),p);
        txt(c,"Port "+(f.cdL<=0?"ready":String.format("%.1f",f.cdL))+"   Starboard "+(f.cdR<=0?"ready":String.format("%.1f",f.cdR))+"   Fleet "+sea.fleet.size(),px+u(10),py+u(46),10,0xffaaddff);
        float wa=sea.wind*6.2832f; float cx=px+pw-u(22),cy=py+u(40); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2)); p.setColor(0xff80d0ff); c.drawLine(cx-(float)Math.sin(wa)*u(9),cy-(float)Math.cos(wa)*u(9),cx+(float)Math.sin(wa)*u(9),cy+(float)Math.cos(wa)*u(9),p); p.setStyle(Paint.Style.FILL); c.drawCircle(cx+(float)Math.sin(wa)*u(9),cy+(float)Math.cos(wa)*u(9),u(3),p); }
    float pt(Canvas c,String s,float y,int col){ txt(c,s,u(34),y+u(14),11,col); return y+u(18); }
    float pw(Canvas c,String s,float y,int col){ return wrap(c,s,u(34),y+u(12),W-u(68),11)+u(6); }
    float pb(Canvas c,float y,String label,boolean ok,Runnable r){ button(c,u(30),y,W-u(60),u(30),label,ok?0xcc2a6a4a:0x88444444,r); return y+u(34); }
    void drawPort(Canvas c,final Game g){
        final Sea sea=g.sea; final World.Poi q=portPoi; panel(c,"Port"+(q!=null?" - "+q.name:""),true);
        if(q==null||!g.isOwned(q)){ txt(c,"Open a port from one of your coastal cities in the Atlas.",u(34),u(80),13,0xffffff); return; }
        listBegin(u(46)); float top=listRect.top-scroll,y=top; c.save(); c.clipRect(listRect); int yl=sea.yardLevel(q);
        y=pb(c,y,"Ship crews: post your heroes aboard",true,()->open(S_CREW));
        y=pt(c,"Shipyard level "+yl+" of 5 - fleet "+sea.fleet.size()+"/"+sea.fleetCap()+" ships (plus the flagship). Gold "+g.gold,y,0xffe080);
        if(!sea.treasures.isEmpty()) y=pt(c,"Treasure maps held: "+sea.treasures.size()+" (marked with a red X on the Atlas)",y,0xffff9090);
        if(yl>0&&yl<5){ int[] um=sea.yardUpMat(q); y=pb(c,y,"Upgrade shipyard to level "+(yl+1)+" ("+sea.NAME[sea.unlockedAt(yl+1)]+") - "+sea.yardUpGold(q)+"g, "+Game.costText(um),sea.canUpgradeYard(q),()->{ if(!sea.upgradeYard(q)) showToast("Not enough gold or materials"); }); }
        y+=u(4); txt(c,"A SHIP OF YOUR OWN",u(34),y+u(14),12,0xff80d0ff); y+=u(20);
        if(sea.qStage==0) y=pw(c,"Take or build a city with a shipyard to begin.",y,0xffffffff);
        else if(sea.qStage==1){ y=pw(c,"The shipwright needs materials for a flagship. Ironwood comes from slain bosses and the lairs of beasts; sailcloth from bounty boards and arena prizes; cannon castings from ruin delves and captured forts.",y,0xffcccccc); for(int k=0;k<3;k++) y=pt(c,Sea.Q_NAME[k]+": "+sea.qHave[k]+" / "+Sea.Q_NEED[k],y,sea.qHave[k]>=Sea.Q_NEED[k]?0xff80ff80:0xffffffff); }
        else if(sea.qStage==2){ y=pw(c,"Materials gathered. The keel awaits.",y,0xffa0ffa0); y=pb(c,y,"Lay the keel - "+sea.keelGold()+"g, "+Game.costText(sea.keelMat()),sea.canLayKeel(),()->{ if(!sea.layKeel(q)) showToast("Not enough gold or materials"); }); }
        else { Sea.Ship f=sea.flagship; y=pt(c,sea.flagName+" - "+(f!=null&&f.alive()?"afloat "+(int)f.hp+"/"+(int)f.maxhp:sea.flagDown?"lost at sea, can be raised again"+(sea.flagCd>0?" in "+(int)sea.flagCd+"s":""):"waiting in dock"),y,0xff80ff80); y=pw(c,"Stand beside open water and press the Ship button to summon her. If she sinks you can always summon her again.",y,0xffcccccc);
            for(int k=0;k<5;k++){ final int kk=k; int[] um=sea.upMat(k); y=pb(c,y,Sea.UP_NAME[k]+" "+sea.up[k]+"/5 - "+Sea.UP_DESC[k]+(sea.up[k]<5?"  ["+sea.upGold(k)+"g, "+Game.costText(um)+"]":""),sea.canUpgradeFlag(k),()->{ if(!sea.upgradeFlag(kk)) showToast(sea.up[kk]>=5?"Maxed":"Needs gold, materials and a shipyard of level "+Math.max(1,sea.up[kk])); }); } }
        y+=u(4); txt(c,"FLEET",u(34),y+u(14),12,0xff80d0ff); y+=u(20);
        if(sea.fleet.isEmpty()) y=pt(c,"No ships yet. Build some below, or capture them.",y,0xffaaaaaa);
        for(final Sea.Ship s:new ArrayList<>(sea.fleet)){ y=pt(c,s.name+" ("+Sea.NAME[s.type]+") hull "+(int)s.hp+"/"+(int)s.maxhp+" crew "+s.crew+(Sea.BASE[s.type]>=0?" - becomes a "+Bases.CAMP_NAME[Sea.BASE[s.type]]:""),y,0xffffffff); y=pb(c,y,"Scrap for "+(int)(Sea.GOLD[s.type]*0.4f)+"g",true,()->sea.scrap(s)); }
        y=pb(c,y,"Repair the fleet - "+sea.repairCost()+"g",sea.repairCost()>0&&g.gold>=sea.repairCost(),()->{ if(!sea.repairAll()) showToast("Nothing to repair or not enough gold"); });
        y=pb(c,y,"Muster the fleet at this port",!sea.fleet.isEmpty(),()->sea.muster(q));
        y+=u(4); txt(c,"WARSHIPS",u(34),y+u(14),12,0xff80d0ff); y+=u(20);
        int[] war={0,1,2,3,4}; for(final int t:war){ boolean un=yl>=Sea.YARD[t]; y=pb(c,y,Sea.NAME[t]+" - "+(un?Sea.GOLD[t]+"g, "+Sea.TIM[t]+" timber, "+Sea.IRON[t]+" iron  ("+Sea.BLURB[t]+")":"needs shipyard level "+Sea.YARD[t]),sea.canBuyShip(t,q),()->{ if(!sea.buyShip(t,q)) showToast(fleetMsg(g,q,t)); }); }
        y+=u(4); txt(c,"BASE SHIPS - sail to a far shore, then unload one to found a colony",u(34),y+u(14),12,0xff80d0ff); y+=u(20);
        int[] bases={6,7,8,9,10}; for(final int t:bases){ boolean un=yl>=Sea.YARD[t]; y=pb(c,y,Sea.NAME[t]+" - "+(un?Sea.GOLD[t]+"g, "+Sea.TIM[t]+" timber, "+Sea.IRON[t]+" iron  ("+Sea.BLURB[t]+")":"needs shipyard level "+Sea.YARD[t]),sea.canBuyShip(t,q),()->{ if(!sea.buyShip(t,q)) showToast(fleetMsg(g,q,t)); }); if(un) y=pw(c,Bases.CAMP_DESC[Sea.BASE[t]],y-u(2),0xffaaaaaa); }
        y+=u(4); txt(c,"COLONIES ("+g.bases.camps.size()+"/"+Bases.MAX_CAMPS+")",u(34),y+u(14),12,0xff80d0ff); y+=u(20);
        if(g.bases.camps.isEmpty()) y=pt(c,"None yet.",y,0xffaaaaaa);
        for(final Bases.Camp cc:g.bases.camps){ y=pt(c,cc.name+" Lv"+cc.lv+" - "+(int)Math.hypot(cc.x-g.active.x,cc.z-g.active.z)+" m away - garrison "+g.bases.garrison(cc),y,0xffffffff); }
        c.restore(); listEnd(y-top+u(20)); }
    String fleetMsg(Game g,World.Poi q,int t){ if(g.sea.yardLevel(q)<Sea.YARD[t]) return "Shipyard too small"; if(g.sea.fleet.size()>=g.sea.fleetCap()) return "Fleet is full"; if(g.sea.portWater(q)==null) return "No open water near this port"; return "Not enough gold or materials"; }
    void drawCamp(Canvas c,final Game g){ final Bases.Camp cc=campSel; panel(c,cc!=null?cc.name:"Colony",true); if(cc==null||!g.bases.camps.contains(cc)){ txt(c,"This colony is gone.",u(34),u(80),13,0xffffff); return; }
        float y=u(54); y=pt(c,Bases.CAMP_NAME[cc.type]+" - level "+cc.lv+"/3",y,0xffffe080); y=pw(c,Bases.CAMP_DESC[cc.type],y,0xffcccccc); y=pt(c,"Income per minute: "+g.bases.incomeText(cc)+(cc.pillagedT>0?"  (pillaged: "+(int)cc.pillagedT+"s)":""),y,0xffa0ffa0); y=pt(c,"Garrison "+g.bases.garrison(cc)+"/"+g.bases.cap(cc)+" - defense "+(int)g.bases.defenseOf(cc),y,0xffffffff); y+=u(6);
        y=pb(c,y,cc.lv<3?"Upgrade to level "+(cc.lv+1)+" - "+g.bases.upGold(cc)+"g, "+Game.costText(g.bases.upMat(cc)):"Fully upgraded",g.bases.canUpgrade(cc),()->{ if(!g.bases.upgrade(cc)) showToast("Not enough gold or materials"); });
        y=pb(c,y,"Hire a guard - "+g.bases.guardCost(cc)+"g",g.gold>=g.bases.guardCost(cc)&&g.bases.garrison(cc)<g.bases.cap(cc),()->{ if(!g.bases.hireGuard(cc)) showToast("Garrison full or not enough gold"); });
        y=pb(c,y,"Rest here (restore heroes)",true,()->g.bases.restAtCamp(cc));
        if(cc.type==4) y=pt(c,"If your party falls, you wake at this mission.",y,0xfffff0b0);
        y=pb(c,y,"Abandon colony",true,()->{ g.bases.abandon(cc); open(S_NONE); }); }
    // ---- v94 Runes & Tech ----
    Game.Unit loreHero; int loreTab,loreLv=1,loreKindSel;
    boolean vis(float ly,float h){ return ly+h>=listRect.top&&ly<=listRect.bottom; }
    void drawLore(Canvas c,final Game g){
        final Lore L=g.lore; panel(c,"Runes & Tech",true); if(loreHero==null||!g.roster.contains(loreHero)) loreHero=g.active; final Game.Unit h=loreHero;
        float hw=(W-u(48))/8f; for(int i=0;i<g.roster.size()&&i<8;i++){ final Game.Unit hh=g.roster.get(i); button(c,u(24)+i*hw,u(44),hw-u(4),u(26),hh.name.split(" ")[0],hh==h?0xcc2a8a4a:0xcc3a4a6a,()->{ loreHero=hh; }); }
        String[] tn={"Runes (Magic)","Tech (Science)","Workshop"}; float tw=(W-u(48))/3f; for(int i=0;i<3;i++){ final int k=i; button(c,u(24)+i*tw,u(74),tw-u(4),u(28),tn[i],loreTab==i?0xcc7a4a2a:0xcc3a4a6a,()->{ loreTab=k; scroll=0; }); }
        listBegin(u(108)); float ly=listRect.top-scroll,content=0; c.save(); c.clipRect(listRect);
        if(loreTab<2){ final int kind=loreTab; Lore.Relic[] sl=L.slots(h,kind); String[] nm=Lore.names(kind),ds=Lore.descs(kind); int filled=0; for(Lore.Relic r:sl) if(r!=null) filled++;
            String aff=L.affinity(h,kind)==2?" [strong affinity]":L.affinity(h,kind)==1?" [some affinity]":""; String res=kind==Lore.RUNE?"Mana "+(int)Math.max(0,h.mana)+"/"+(int)L.maxMana(h)+"  ·  Arcana "+h.arc+"/"+Lore.SKILL_MAX+aff:"Heat "+(int)h.heat+"/100  ·  Engineering "+h.eng+"/"+Lore.SKILL_MAX;
            ly=pt(c,h.name+": "+res+(kind==Lore.RUNE?"  (casting takes time; casting dry causes backlash)":"  (overheating makes a device misfire)"),ly,0xffffe080); content+=u(18);
            ly=pt(c,"Equipped "+filled+"/"+Lore.SLOTS+" - tap Remove to take one off. You can change your loadout any time.",ly+u(4),0xffaaddff); content+=u(22);
            for(int i=0;i<Lore.SLOTS;i++){ final int si=i; final Lore.Relic r=sl[i]; if(vis(ly,u(32))){ rrect(c,u(24),ly,W-u(48),u(30),0x88202a3a,r!=null?0x88000000|r.color():0x33ffffff);
                    if(r==null) txt(c,(i+1)+".  empty",u(34),ly+u(19),11,0xff808080); else { txt(c,(i+1)+".  "+r.name()+"  -  "+ds[r.type],u(34),ly+u(19),11,0xff000000|r.color()); final String ub=L.upgradeBlock(h,r); button(c,W-u(200),ly+u(2),u(84),u(26),"Up Lv"+(r.lvl+1),ub==null?0xcc2a6a4a:0x88444444,()->{ if(!L.upgrade(h,r)) showToast(L.upgradeBlock(h,r)); }); button(c,W-u(110),ly+u(2),u(80),u(26),"Remove",0xcc7a4a2a,()->{ L.unequip(h,kind,si); }); } } ly+=u(33); content+=u(33); }
            ly=pt(c,"Abilities from your loadout (Pin up to 12 to choose your quick-cast bar)",ly+u(6),0xffffe080); content+=u(24); int na=0;
            for(int id:L.abilities(h)){ final Lore.R r=Lore.REC[id]; if(r.kind!=kind) continue; na++; if(vis(ly,u(34))){ rrect(c,u(24),ly,W-u(48),u(32),0x88203a2a,0x44ffffff); txt(c,r.name+"   power "+String.format("%.1f",L.power(h,r))+"  x"+String.format("%.1f",L.scale(h,r))+"   "+(kind==Lore.RUNE?(int)r.cost+" mana":(int)L.heatCost(h,r)+" heat")+"   "+String.format("%.0f",L.cooldownOf(h,r))+"s",u(34),ly+u(14),11,0xffffffff); txt(c,r.desc+(r.dark?" (costs alignment)":""),u(34),ly+u(27),9,0xffc0e0c0); final int pid=id; boolean pn=L.pinned(h,id); button(c,W-u(110),ly+u(3),u(80),u(26),pn?"Unpin":"Pin",pn?0xcc7a4a2a:0xcc3a4a6a,()->{ L.togglePin(h,pid); }); } ly+=u(35); content+=u(35); }
            if(na==0){ ly=pt(c,"None yet. Equip every ingredient of a recipe (below) to gain it.",ly,0xffaaaaaa); content+=u(18); }
            ly=pt(c,"Stash",ly+u(6),0xffffe080); content+=u(24); ArrayList<Lore.Relic> st=L.stash(kind); if(st.isEmpty()){ ly=pt(c,"Nothing spare. Craft more in the Workshop tab.",ly,0xffaaaaaa); content+=u(18); }
            for(final Lore.Relic r:st){ if(vis(ly,u(32))){ rrect(c,u(24),ly,W-u(48),u(30),0x88202a3a,0x44ffffff); txt(c,r.name()+"  -  "+ds[r.type],u(34),ly+u(19),11,0xff000000|r.color()); final String ub=L.upgradeBlock(h,r); button(c,W-u(200),ly+u(2),u(84),u(26),"Up Lv"+(r.lvl+1),ub==null?0xcc2a6a4a:0x88444444,()->{ if(!L.upgrade(h,r)) showToast(L.upgradeBlock(h,r)); }); button(c,W-u(110),ly+u(2),u(80),u(26),"Equip",0xcc2a6a4a,()->{ if(!L.equip(h,r,-1)) showToast("All "+Lore.SLOTS+" slots are full"); }); } ly+=u(33); content+=u(33); }
            ly=pt(c,"Recipes (green = equipped)",ly+u(6),0xffffe080); content+=u(24);
            for(int id=0;id<Lore.REC.length;id++){ final Lore.R r=Lore.REC[id]; if(r.kind!=kind) continue; if(vis(ly,u(30))){ boolean on=L.power(h,r)>0; rrect(c,u(24),ly,W-u(48),u(28),on?0x88203a2a:0x66202028,0x33ffffff); txt(c,r.name+":",u(34),ly+u(18),11,on?0xff90ff90:0xffffffff); float tx=u(34)+u(120); for(int ing:r.ing){ boolean eq=false; for(Lore.Relic q:sl) if(q!=null&&q.type==ing) eq=true; String t2=nm[ing]+(ing==r.ing[0]?"*":""); txt(c,t2,tx,ly+u(18),11,eq?0xff90ff90:0xff909090); tx+=u(14)+tp.measureText(t2); } } ly+=u(31); content+=u(31); }
            ly=pt(c,"* = core ingredient, counted twice in the ability's power.",ly,0xffaaaaaa); content+=u(18);
        } else {
            ly=pt(c,"Gold "+g.gold+"  ·  "+matLine(g),ly,0xffffe080); content+=u(18);
            for(int k=0;k<2;k++){ final int kind=k; World.Poi np=L.near(kind); int nl=L.nearLevel(kind); ly=pt(c,(k==0?"Sanctum":"Forge")+": best level "+L.facLevel(kind)+(np!=null?"  ·  you stand in "+np.name+" (level "+nl+": craft up to level "+L.craftCap(kind)+")":"  ·  not at one"),ly+u(4),k==0?0xffc0a0ff:0xffffc080); content+=u(22); }
            ly=pt(c,"Build in a settlement you own (stand there to craft and study):",ly+u(4),0xffaaddff); content+=u(22);
            ArrayList<String> ids=new ArrayList<>(g.owned.keySet()); Collections.sort(ids); if(ids.isEmpty()){ ly=pt(c,"You own no settlements yet.",ly,0xffaaaaaa); content+=u(18); }
            for(String id:ids){ final World.Poi p2=g.findPoi(id); final Game.Own o=g.owned.get(id); if(p2==null) continue; if(vis(ly,u(34))){ rrect(c,u(24),ly,W-u(48),u(32),0x88202a3a,0x44ffffff); txt(c,p2.name,u(34),ly+u(20),12,0xffffffff);
                    for(int k=0;k<2;k++){ final int kind=k; int lv=k==0?o.sanctum:o.forge; String why=L.facBlock(p2,kind); button(c,W-u(430)+k*u(212),ly+u(3),u(204),u(26),(k==0?"Sanctum ":"Forge ")+lv+(lv<5?" > "+(lv+1)+"  "+L.facCost(p2,kind)+"g":""),why==null?0xcc2a6a4a:0x88444444,()->{ if(!L.buildFac(p2,kind)) showToast(L.facBlock(p2,kind)); }); } } ly+=u(35); content+=u(35); }
            ly=pt(c,"Study and craft at "+h.name+" (Arcana "+h.arc+", Engineering "+h.eng+")",ly+u(8),0xffffe080); content+=u(26);
            if(vis(ly,u(32))){ for(int k=0;k<2;k++){ final int kind=k; String why=L.studyBlock(h,kind); button(c,u(30)+k*(W-u(60))/2f,ly,(W-u(60))/2f-u(6),u(28),"Study "+(k==0?"Arcana":"Engineering")+" - "+L.studyCost(h,kind)+"g",why==null?0xcc2a6a4a:0x88444444,()->{ if(!L.study(h,kind)) showToast(L.studyBlock(h,kind)); }); } } ly+=u(34); content+=u(34);
            if(vis(ly,u(32))){ for(int k=0;k<2;k++){ final int kind=k; String why=L.expBlock(h,kind); button(c,u(30)+k*(W-u(60))/2f,ly,(W-u(60))/2f-u(6),u(28),"Experiment: "+(k==0?"Runes":"Tech")+" "+L.expGold(kind)+"g ("+(int)(L.expChance(h,kind)*100)+"%)",why==null?0xcc5a3a8a:0x88444444,()->{ if(L.expBlock(h,kind)!=null) showToast(L.expBlock(h,kind)); else L.experiment(h,kind); }); } } ly+=u(34); content+=u(34);
            if(vis(ly,u(32))){ button(c,u(30),ly,u(60),u(28),"-",0xcc3a4a6a,()->{ loreLv=Math.max(1,loreLv-1); }); txt(c,"Craft level "+loreLv+"   (cost "+L.craftGold(loreLv)+"g, "+Game.costText(L.craftMats(loreKindSel,loreLv))+")",u(100),ly+u(19),12,0xffffffff); button(c,W-u(210),ly,u(60),u(28),"+",0xcc3a4a6a,()->{ loreLv=Math.min(Lore.MAXLV,loreLv+1); }); button(c,W-u(140),ly,u(110),u(28),loreKindSel==0?"Making Runes":"Making Tech",0xcc7a4a2a,()->{ loreKindSel=1-loreKindSel; }); } ly+=u(34); content+=u(34);
            String[] nm=Lore.names(loreKindSel),ds=Lore.descs(loreKindSel); for(int t=0;t<nm.length;t++){ final int tt=t; if(vis(ly,u(30))){ String why=L.craftBlock(h,loreKindSel,t,loreLv); rrect(c,u(24),ly,W-u(48),u(28),0x88202a3a,0x33ffffff); if(L.known(loreKindSel,t)) txt(c,nm[t]+" - "+ds[t],u(34),ly+u(18),11,0xffffffff); else txt(c,"??? undiscovered (tier "+L.tierOf(loreKindSel,t)+"; find tomes from bosses, or experiment)",u(34),ly+u(18),11,0xff909090); button(c,W-u(140),ly+u(1),u(110),u(26),"Craft Lv"+loreLv,why==null?0xcc2a6a4a:0x88444444,()->{ Lore.Relic r=L.craft(h,loreKindSel,tt,loreLv); if(r==null) showToast(L.craftBlock(h,loreKindSel,tt,loreLv)); }); } ly+=u(31); content+=u(31); }
            ly=pt(c,"Special forces for "+h.name+"'s squad ("+g.soldierCount(h)+"/"+g.squadCap(h)+"). Needs a barracks and a Sanctum/Forge here.",ly+u(8),0xffffe080); content+=u(26);
            for(int sp=1;sp<Lore.SPEC.length;sp++){ final int sid=sp; final Lore.Spec S=Lore.SPEC[sp]; if(vis(ly,u(46))){ String why=L.specBlock(h,sp); rrect(c,u(24),ly,W-u(48),u(44),why==null?0x88203a2a:0x66202028,0x33ffffff); txt(c,S.name+"  ("+(S.kind==0?"Sanctum ":"Forge ")+S.minFac+")  -  "+L.specGold(h,sp)+"g, "+Game.costText(L.specMats(sp)),u(34),ly+u(17),11,0xffffffff); txt(c,S.desc+" Casts "+S.rec+".",u(34),ly+u(33),9,0xffc0e0c0); button(c,W-u(140),ly+u(8),u(110),u(28),"Train",why==null?0xcc2a6a4a:0x88444444,()->{ if(L.train(h,sid)==null) showToast(L.specBlock(h,sid)); }); } ly+=u(47); content+=u(47); }
            ly=pt(c,"Rules: craft level needs that much Arcana/Engineering, and a Sanctum/Forge of level (craft level / 3). Study raises the skill, but needs a better facility.",ly+u(4),0xffaaaaaa); content+=u(22); }
        c.restore(); listEnd(content+u(60)); }
    void drawCrew(Canvas c,final Game g){
        final Sea sea=g.sea; panel(c,"Ship crews",true); final ArrayList<Sea.Ship> ships=sea.myShips();
        if(crewSel==null||!ships.contains(crewSel)) crewSel=ships.isEmpty()?null:ships.get(0);
        listBegin(u(54)); float ly=listRect.top-scroll; c.save(); c.clipRect(listRect); float rowH=u(58),content=0;
        ly=pw(c,"Heroes posted aboard a ship give it bonuses by class: Gunners (archers, mages, necromancers, rangers, warlocks) add firepower, Surgeons (clerics, paladins, druids, bards) repair the hull, Navigators (urchins, rogues, monks) add speed and turning, Marines (squires, knights, berserkers) toughen the hull. All of them fight in boardings. The best-levelled hero is the captain. If a ship goes down they are rescued, hurt.",ly,0xffbbddee); content+=u(76);
        if(ships.isEmpty()){ txt(c,"You have no ships. Summon your flagship or build one at a port.",u(34),ly+u(20),12,0xffffffff); }
        for(final Sea.Ship s:ships){ if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ boolean sel=s==crewSel; rrect(c,u(24),ly,W-u(48),rowH-u(4),sel?0xaa2a4a6a:0x88202a3a,sel?0xaaffe080:0x44ffffff);
                ArrayList<Game.Unit> of=sea.officers(s); StringBuilder nm=new StringBuilder(); for(Game.Unit h:of){ if(nm.length()>0) nm.append(", "); nm.append(h.name.split(" ")[0]).append(" (").append(Sea.ROLE[Sea.roleOf(h.cls)]).append(")"); }
                txt(c,s.name+(s.flag?"  (flagship)":"")+"   crew "+of.size()+"/"+sea.slotsOf(s),u(34),ly+u(18),13,sel?0xffffe080:0xffffff); txt(c,nm.length()==0?"no officers posted":nm.toString(),u(34),ly+u(34),10,0xffaaddff); txt(c,sea.crewSummary(s),u(34),ly+u(48),10,0xffa0ffa0);
                final Sea.Ship ss=s; button(c,W-u(24)-u(80),ly+u(14),u(72),u(30),sel?"Selected":"Select",sel?0x88444444:0xcc2a5a8a,()->{ crewSel=ss; }); }
            ly+=rowH; content+=rowH; }
        if(crewSel!=null){ ly=pt(c,"Heroes — tap to post to "+crewSel.name+" (tap a posted hero to recall)",ly+u(6),0xffffe080); content+=u(24); float hr=u(42);
            for(final Game.Unit h:g.roster){ if(ly+hr>=listRect.top&&ly<=listRect.bottom){ boolean there=h.team!=null&&h.team==sea.crewTeamOf(crewSel); boolean away=h.team!=null&&h.team.crew; boolean me=h==g.active; Sea.Ship at=away?sea.shipOfCrew(h.team):null;
                    rrect(c,u(24),ly,W-u(48),hr-u(4),there?0xaa2a6a3a:0x88202a3a,0x44ffffff); txt(c,h.name+" - Lv "+h.level+" "+Defs.CLASS[h.cls].name,u(34),ly+u(17),12,0xffffff); txt(c,Sea.ROLE[Sea.roleOf(h.cls)]+": "+Sea.ROLE_FX[Sea.roleOf(h.cls)]+(me?"   (you command)":away&&at!=null?"   aboard "+at.name:""),u(34),ly+u(32),10,0xffaaddff);
                    final String lab=there||away?"Recall":"Post"; button(c,W-u(24)-u(80),ly+u(6),u(72),u(28),me?"-":lab,me?0x88444444:there||away?0xcc7a4a2a:0xcc2a6a4a,()->{ if(me) return; if(there||away){ if(!sea.unassign(h)) showToast("Cannot recall him now"); } else { String why=sea.crewBlock(h,crewSel); if(why!=null) showToast(why); else sea.assign(h,crewSel); } }); }
                ly+=hr; content+=hr; } }
        c.restore(); listEnd(content+u(20)); }
    void drawTal(Canvas c,Game g){
        panel(c,"Talents",true); if(selHero>=g.roster.size()||selHero<0) selHero=0; final Game.Unit h=g.roster.get(selHero); float x=u(24),y=u(52);
        button(c,x,y,u(36),u(30),"<",0xcc3a4a6a,()->{ selHero=(selHero+g.roster.size()-1)%g.roster.size(); }); button(c,x+u(42),y,u(36),u(30),">",0xcc3a4a6a,()->{ selHero=(selHero+1)%g.roster.size(); });
        txt(c,h.name+" — Lv "+h.level+" "+Defs.CLASS[h.cls].name+"   ·   Points: "+g.talentPoints(h),x+u(88),y+u(21),13,g.talentPoints(h)>0?0xffffd060:0xffffff);
        final int rc=g.respecCost(h); button(c,W-u(24)-u(150),y,u(150),u(30),"Reset ("+rc+"g)",g.talentSpent(h)>0&&g.gold>=rc?0xcc7a3a2a:0x88444444,()->{ if(!g.respecTalents(h)) showToast("Nothing to reset or not enough gold"); });
        txt(c,"One point per level gained after level 1. Each talent has up to "+Game.TAL_MAX+" ranks.",x,y+u(48),10,0xffaaddff);
        listBegin(u(112)); float ly=listRect.top-scroll,rowH=u(56); c.save(); c.clipRect(listRect);
        for(int k=0;k<8;k++){ final int kk=k; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),rowH-u(4),0x88202a3a,0x44ffffff);
            txt(c,(k==7?"\u2605 "+Aug.SIG_NAME[h.cls%Aug.SIG_NAME.length]:Game.TAL_NAME[k])+"   rank "+h.tal[k]+"/"+Game.TAL_MAX,u(34),ly+u(18),13,k==7?0xffffd060:0xffffff); txt(c,k==7?Aug.sigDesc(h.cls):Game.TAL_DESC[k],u(34),ly+u(36),10,0xffaaddff);
            for(int r=0;r<Game.TAL_MAX;r++){ p.setColor(r<h.tal[k]?0xffffd060:0x55808890); c.drawCircle(u(250)+r*u(16),ly+u(14),u(5),p); }
            boolean can=g.talentPoints(h)>0&&h.tal[k]<Game.TAL_MAX; button(c,W-u(24)-u(110),ly+u(10),u(100),u(32),h.tal[k]>=Game.TAL_MAX?"Maxed":"Train +1",can?0xcc2a8a4a:0x88444444,()->{ g.spendTalent(h,kk); }); }
            ly+=rowH; }
        c.restore(); listEnd(7*rowH);
    }
    void drawAug(Canvas c,Game g){
        panel(c,"Augments",true); if(selHero>=g.roster.size()||selHero<0) selHero=0; final Game.Unit h=g.roster.get(selHero); float x=u(24),y=u(52);
        button(c,x,y,u(36),u(30),"<",0xcc3a4a6a,()->{ selHero=(selHero+g.roster.size()-1)%g.roster.size(); augConfirm=-1; }); button(c,x+u(42),y,u(36),u(30),">",0xcc3a4a6a,()->{ selHero=(selHero+1)%g.roster.size(); augConfirm=-1; });
        txt(c,h.name+" — Lv "+h.level+" "+Defs.CLASS[h.cls].name+"   ("+Aug.count(h)+"/2 augments)   ·   "+g.augClaimedCount()+"/"+Aug.N+" claimed",x+u(88),y+u(21),13,0xffffff);
        float sw=(W-u(60))/2f;
        for(int sl=0;sl<2;sl++){ int k=h.aug[sl]; float bx=x+sl*(sw+u(12)); rrect(c,bx,y+u(38),sw,u(70),0x88202a3a,k>=0?0xaa000000|Aug.COLOR[k]:0x44ffffff);
            if(k>=0){ txt(c,"◆ "+Aug.NAME[k]+"  ["+Aug.tierName(k)+"]",bx+u(10),y+u(56),13,Aug.COLOR[k]|0xff000000); wrap(c,Aug.DESC[k],bx+u(10),y+u(72),sw-u(20),10); } else txt(c,"Empty augment slot",bx+u(10),y+u(78),12,0xff808890); }
        txt(c,"Unique runes: only one of each exists. Bonding is PERMANENT. Slay a Bearer to claim its rune.",x,y+u(124),10,0xffaaddff);
        listBegin(u(184)); float ly=listRect.top-scroll,rowH=u(58); c.save(); c.clipRect(listRect); int rows=0; float contentH=0;
        if(!g.runes.isEmpty()){ txt(c,"RUNES IN YOUR POSSESSION",u(30),ly+u(14),11,0xffffd060); ly+=u(22); contentH+=u(22); }
        for(final int k:new ArrayList<>(g.runes)){ if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),rowH-u(4),0x88202a3a,0xaa000000|Aug.COLOR[k]);
            txt(c,"◆ "+Aug.NAME[k]+"  ["+Aug.tierName(k)+"]",u(34),ly+u(16),13,Aug.COLOR[k]|0xff000000); wrap(c,Aug.DESC[k],u(34),ly+u(32),W-u(48)-u(230),10);
            boolean can=g.canAttach(h,k); boolean conf=augConfirm==k; String lbl=conf?"CONFIRM — permanent!":can?"Bond to "+h.name.split(" ")[0]:(Aug.has(h,k)?"Already bonded":"No free slot");
            button(c,W-u(24)-u(190),ly+u(10),u(180),rowH-u(24),lbl,conf?0xccaa2a2a:can?0xcc5a2a7a:0x88444444,()->{ if(!g.canAttach(h,k)){ showToast(h.name+" cannot bond this rune"); return; } if(augConfirm!=k){ augConfirm=k; showToast("Tap again to bond "+Aug.NAME[k]+" to "+h.name+" FOREVER"); } else { g.attachAug(h,k); augConfirm=-1; showToast(h.name+" bonded with "+Aug.NAME[k]); } }); }
            ly+=rowH; contentH+=rowH; }
        // claimed codex entries
        ArrayList<Integer> cl=new ArrayList<>(); for(int k=0;k<Aug.N;k++) if(g.augClaimed[k]) cl.add(k);
        txt(c,"COLLECTION ("+cl.size()+" claimed)",u(30),ly+u(14),11,0xffffd060); ly+=u(22); contentH+=u(22);
        for(int k:cl){ if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ String own=g.augOwner(k); rrect(c,u(24),ly,W-u(48),rowH-u(4),0x66202a3a,0x66000000|Aug.COLOR[k]);
            txt(c,"◆ "+Aug.NAME[k]+"  ["+Aug.tierName(k)+"]",u(34),ly+u(16),12,Aug.COLOR[k]|0xff000000); wrap(c,Aug.DESC[k],u(34),ly+u(32),W-u(48)-u(200),10); txt(c,own!=null?"Borne by "+own:"In your possession",W-u(34),ly+u(26),11,0xffffe080,Paint.Align.RIGHT,true); }
            ly+=rowH; contentH+=rowH; }
        // whispers: nearest unclaimed bearers
        ArrayList<Integer> un=new ArrayList<>(); for(int k=0;k<Aug.N;k++) if(!g.augClaimed[k]) un.add(k);
        final float ax=g.active.x,az=g.active.z; final Game gg=g; for(int i0=0;i0<Math.min(12,un.size());i0++){ int bi=i0; float bd=1e18f; for(int j0=i0;j0<un.size();j0++){ float[] q0=g.augPos(un.get(j0)); float d0=Game.dist2xz(q0[0],q0[1],ax,az); if(d0<bd){ bd=d0; bi=j0; } } Integer tmp=un.get(i0); un.set(i0,un.get(bi)); un.set(bi,tmp); }
        txt(c,"WHISPERS — nearest unclaimed Bearers ("+un.size()+" remain in the world)",u(30),ly+u(14),11,0xffffd060); ly+=u(22); contentH+=u(22);
        String[] dirs={"E","SE","S","SW","W","NW","N","NE"}; int shown=Math.min(12,un.size());
        for(int n=0;n<shown;n++){ int k=un.get(n); if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ float[] p=g.augPos(k); float dx=p[0]-ax,dz=p[1]-az; int di=((int)Math.round(Math.atan2(dz,dx)/(Math.PI/4))+8)%8; float dist=(float)Math.sqrt(dx*dx+dz*dz); int lv=g.augLevel(k);
            rrect(c,u(24),ly,W-u(48),rowH-u(4),0x44202a3a,0x33ffffff); txt(c,"◆ ???  ("+Aug.tierName(k)+")",u(34),ly+u(18),12,0xff808890); txt(c,"A Bearer (lvl ~"+lv+") dwells about "+((int)(dist/100)*100)+" m to the "+dirs[di],u(34),ly+u(38),10,0xff9aa8c0); }
            ly+=rowH; contentH+=rowH; }
        c.restore(); listEnd(contentH);
    }
    void drawKing(Canvas c,Game g){
        panel(c,"Kingdom of "+g.kingdom.replace("Kingdom of ",""),true); float x=u(24),y=u(52);
        txt(c,g.title()+" "+g.active.name+(g.epithet().isEmpty()?"":" "+g.epithet()),x,y+u(14),15,0xffffff); txt(c,"Settlements: "+g.ownedCount()+"   Gold: "+g.gold+"   Income: ~"+(int)g.incomePerMin+"/min",x,y+u(32),12,0xffe080);
        float cw=Math.min(u(340),W-u(48)),bx=W-u(24)-cw;
        if(!g.crowned) button(c,bx,y+u(12),cw,u(30),g.canCrown()?"Crown yourself King ("+g.crownCost()+"g + "+Game.costText(g.crownMat())+")":"Crown: 6 settlements, a Keep, "+g.crownCost()+"g + "+Game.costText(g.crownMat()),g.canCrown()?0xcc8a6a1a:0x88444444,()->{ if(g.canCrown()) g.crown(); });
        else if(!g.empire) button(c,bx,y,u(280),u(30),g.canEmpire()?"Proclaim EMPIRE ("+g.empireCost()+"g + mats)":"Empire: 25 settlements, "+g.empireCost()+"g + "+Game.costText(g.empireMat()),g.canEmpire()?0xcc8a2a8a:0x88444444,()->{ if(g.canEmpire()) g.proclaimEmpire(); });
        else txt(c,"✦ The Empire stands eternal ✦",bx,y+u(20),14,0xff90ff);
        txt(c,g.hint(),x,y+u(52),11,0xaaddff);
        txt(c,matLine(g),x,y+u(68),11,0xffffff); listBegin(u(128)); float ly=listRect.top-scroll,rowH=u(92); c.save(); c.clipRect(listRect);
        ArrayList<String> ids=new ArrayList<>(g.owned.keySet()); Collections.sort(ids);
        for(String id:ids){ final World.Poi p2=g.findPoi(id); final Game.Own o=g.owned.get(id); if(ly+rowH>=listRect.top&&ly<=listRect.bottom){
            rrect(c,u(24),ly,W-u(48),rowH-u(5),0x88202a3a,0x55ffd24a);
            txt(c,p2.name+" — "+World.typeName(p2)+" (lvl "+p2.level+", "+Defs.REALM[g.realmOf(p2)]+", "+Terrain.name(p2.biome)+")",u(34),ly+u(18),13,0xffffff); float[] yl=g.yieldOf(p2,o); txt(c,"Defense "+(int)g.defenseOf(p2,o)+"  Gold "+String.format("%.1f",g.incomeOf(p2,o))+"/10s  ·  per min: "+String.format("%.0fF %.0fT %.0fS %.0fI",yl[0],yl[1],yl[2],yl[3])+"  ·  Content "+Math.round(o.loy)+"%",u(34),ly+u(34),11,o.loy<25?0xffff7060:o.loy>=80?0xff90e890:0xffaaaaaa);
            float ux=u(34),uw=(W-u(68))/5f;
            for(int k=0;k<5;k++){ final int kk=k; int cost=g.upgradeCost(p2,k); int lvk=Game.bLevel(o,k); int[] mc=g.matCost(k,lvk); boolean ok=g.gold>=cost&&g.canPay(mc); button(c,ux+k*uw,ly+u(40),uw-u(6),u(26),Game.B_NAME[k]+" "+lvk+" · "+cost+"g",ok?0xcc2a6a4a:0x88444444,()->{ if(!g.upgrade(p2,kk)) showToast(g.gold<g.upgradeCost(p2,kk)?"Not enough gold":"Not enough materials ("+Game.costText(g.matCost(kk,Game.bLevel(o,kk)))+")"); }); txt(c,Game.costText(mc),ux+k*uw+u(4),ly+u(78),10,g.canPay(mc)?0xffc8d8a8:0xffff8080); } }
            ly+=rowH; }
        c.restore(); listEnd(ids.size()*rowH); if(ids.isEmpty()) txt(c,"You hold no settlements yet. Claim a village or conquer a camp!",u(34),listRect.top+u(24),13,0xaaaaaa);
    }
    void drawHub(Canvas c,Game g){
        final World.Poi p2=hubPoi; if(p2==null){ open(S_NONE); return; } boolean town=p2.type==World.T_TOWN||p2.type==World.T_VILLAGE; boolean own=g.isOwned(p2);
        panelBanner=Art.banner(p2.type); panel(c,p2.name+" — "+World.typeName(p2)+(own?" (yours)":""),false); panelBanner=null;
        button(c,W-u(104),u(18),u(80),u(34),"Leave",0xcc7a3a3a,()->open(S_NONE));
        txt(c,"Realm of "+Defs.REALM[g.realmOf(p2)]+" ("+g.lordName(g.realmOf(p2))+", "+Game.ST_NAME[g.stance[g.realmOf(p2)]]+") · level "+p2.level+" · Gold "+g.gold,u(28),u(62),12,0xffe080);
        float bw=(W-u(80))/2f,bh=u(44),x=u(28),y=u(70); int col=0;
        ArrayList<Object[]> items=new ArrayList<>();
        items.add(new Object[]{"Rest & Save (heals party)",0xcc2a6a4a,(Runnable)()->{ g.restAt(p2); host.saveNow(); showToast("Rested and saved"); }});
        final boolean shut=!own&&g.justice.heat[g.realmOf(p2)]>=60f; final String shutMsg="The doors are barred: "+Defs.REALM[g.realmOf(p2)]+" calls you a criminal. Pay a fine or bribe an official.";
        if(town){ items.add(new Object[]{shut?"Recruit Heroes (barred)":"Recruit Heroes",shut?0x88444444:0xcc3a4a9a,(Runnable)()->{ if(shut) showToast(shutMsg); else open(S_RECRUIT); }});
            items.add(new Object[]{shut?"Blacksmith (barred)":"Blacksmith (buy / sell)",shut?0x88444444:0xcc6a4a1a,(Runnable)()->{ if(shut){ showToast(shutMsg); return; } shopTab=0; open(S_SHOP); }});
            items.add(new Object[]{"Healing Potion — "+g.potionCost()+"g",shut?0x88444444:0xcc802040,(Runnable)()->{ if(shut){ showToast(shutMsg); return; } if(!g.buyPotion()) showToast("Not enough gold"); }});
            items.add(new Object[]{"Choose Fighting Style ("+(20*g.active.level)+"g)",0xcc5a2a7a,(Runnable)()->open(S_CLASS)}); }
        if(!own&&town){ items.add(new Object[]{"Claim by tribute — "+g.claimCost(p2)+"g",g.gold>=g.claimCost(p2)?0xcc8a6a1a:0x88444444,(Runnable)()->{ if(g.claimByGold(p2)){ showToast(p2.name+" is yours!"); } else showToast("Not enough gold"); }});
            items.add(new Object[]{"Conquer by force (fight the guards)",0xcc9a2a2a,(Runnable)()->{ g.startConquest(p2); open(S_NONE); }}); }
        if(town&&g.mountCost(g.active)>=0) items.add(new Object[]{"Stable: buy "+Game.MOUNT_NAME[g.active.mount+1]+" — "+g.mountCost(g.active)+"g",g.gold>=g.mountCost(g.active)?0xcc6a4a2a:0x88444444,(Runnable)()->{ if(!g.buyMount(g.active)) showToast("Not enough gold"); }});
        if(town) items.add(new Object[]{"Give alms — "+g.almsCost(p2)+"g"+(g.almsCd>0?" ("+(int)g.almsCd+"s)":""),g.almsCd<=0&&g.gold>=g.almsCost(p2)?0xcc3a6a7a:0x88444444,(Runnable)()->{ if(!g.giveAlms(p2)) showToast(g.almsCd>0?"The poor have been given alms recently":"Not enough gold"); else showToast("The poor bless your name"); }});
        if(p2.type==World.T_TOWN){ items.add(new Object[]{"Arena Pit: gauntlet, mutators and fame ("+Game.RANK[g.arenaRank()]+")",0xcc8a4a2a,(Runnable)()->{ pitPoi=p2.id; open(S_PIT); }}); String ab=g.arenaBlock(p2); items.add(new Object[]{"Arena tournament — "+g.arenaCost(p2)+"g (3 rounds, wins: "+g.arenaWins+")",ab==null?0xcc7a3a3a:0x88444444,(Runnable)()->{ String why=g.arenaBlock(p2); if(why!=null) showToast(why); else if(g.startArena(p2)) open(S_NONE); }});
            if(g.sea.hasFlagship){ String nb=g.naumachiaBlock(p2); items.add(new Object[]{"Naumachia: flood the arena — "+g.naumachiaCost(p2)+"g (fleet battle, flagship needed)",nb==null?0xcc2a5a8a:0x88444444,(Runnable)()->{ String why=g.naumachiaBlock(p2); if(why!=null) showToast(why); else if(g.startArena(p2,true)) open(S_NONE); }});
                String pb=g.naumachiaBlock(p2,true); items.add(new Object[]{"Prize match: board and capture "+g.sea.prizeName()+" — "+g.prizeMatchCost(p2)+"g",pb==null?0xcc8a6a1a:0x88444444,(Runnable)()->{ String why=g.naumachiaBlock(p2,true); if(why!=null) showToast(why); else if(g.startArena(p2,true,true)) open(S_NONE); }}); } }
        if(p2.type==World.T_RUIN&&own){ String db=g.delveBlock(p2); items.add(new Object[]{"Delve the depths — 5 floors (done: "+g.delves+")",db==null?0xcc3a5a7a:0x88444444,(Runnable)()->{ String why=g.delveBlock(p2); if(why!=null) showToast(why); else if(g.startDelve(p2)) open(S_NONE); }}); if(g.delves>=1){ items.add(new Object[]{"Endless descent — go deeper (best depth "+g.deepBest+")",db==null?0xcc5a3a7a:0x88444444,(Runnable)()->{ String why=g.delveBlock(p2); if(why!=null) showToast(why); else if(g.startDelve(p2,true)) open(S_NONE); }}); } }
        if(town) items.add(new Object[]{"Tavern rumour — "+g.rumorCost()+"g",g.gold>=g.rumorCost()?0xcc4a3a6a:0x88444444,(Runnable)()->{ if(!g.buyRumor()) showToast(g.gold<g.rumorCost()?"Not enough gold":"Nothing new to hear"); else showToast("Rumour marked on the Atlas"); }});
        { int fn=g.folk.npcsAt(p2).size(); if(fn>0) items.add(new Object[]{"People of "+p2.name+" ("+fn+")"+(g.folk.attention(p2)?" !":""),0xcc7a5a2a,(Runnable)()->open(S_FOLK)}); }
        if(own) items.add(new Object[]{"Great Towers (HARP / Terraform)",0xcc4a3a7a,(Runnable)()->open(S_WONDER)});
        if(town) items.add(new Object[]{"Tavern games (dice, arm-wrestling)",0xcc6a3a5a,(Runnable)()->{ g.tavern.reset(); open(S_GAMES); }});
        if(town) items.add(new Object[]{"Bounty Board"+(g.bounties.isEmpty()?"":" ("+g.bounties.size()+" active)"),0xcc7a4a2a,(Runnable)()->open(S_BNT)});
        items.add(new Object[]{"Strategic Map (Atlas)",0xcc6a4a1a,(Runnable)()->{ open(S_ATLAS); selPoi=p2.id; atlasCx=p2.x; atlasCz=p2.z; }});
        if(own) items.add(new Object[]{"Manage Kingdom",0xcc8a6a1a,(Runnable)()->open(S_KING)});
        int rowsN=(items.size()+1)/2; float gap=u(6); float bh2=Math.max(u(28),Math.min(bh,(H-y-u(8))/rowsN-gap));
        for(Object[] it:items){ final Runnable r=(Runnable)it[2]; button(c,x+(col%2)*(bw+u(8)),y+(col/2)*(bh2+gap),bw,bh2,(String)it[0],(Integer)it[1],r); col++; }
    }
    void drawShop(Canvas c,Game g){
        panel(c,"Blacksmith — Gold "+g.gold,true); final World.Poi p2=hubPoi; if(p2==null) return; float x=u(24),y=u(52);
        float tbw=Math.min(u(130),(W-u(48)-u(12))/3f); String[] tbn={"Buy","Sell","Forge"}; for(int ti=0;ti<3;ti++){ final int tk=ti; button(c,x+ti*(tbw+u(6)),y,tbw,u(32),tbn[ti],shopTab==ti?0xcc2a8a4a:0xcc3a4a6a,()->shopTab=tk); }
        if(shopTab==2) txt(c,fit(matLine(g),W-u(48),10),x,y+u(50),10,0xffd0e8c0);
        if(shopTab==1) button(c,x,y+u(38),Math.min(u(220),W-u(48)),u(30),"Sell all junk",0xcc7a5a1a,()->{ int n=0,tot=0; for(Item it:new ArrayList<>(g.inv)){ boolean worse=true; for(Game.Unit h:g.roster) if(h.gear[it.slot]==null||it.power>h.gear[it.slot].power*0.98f) worse=false; if(worse){ tot+=Math.max(1,it.value/2); g.sell(it); n++; } } showToast("Sold "+n+" items for "+tot+"g"); });
        listBegin(shopTab==0?u(92):u(110)); float ly=listRect.top-scroll,rowH=u(40); c.save(); c.clipRect(listRect); int count=0; final Game.Unit h=g.active;
        if(shopTab==2){ ArrayList<Item> fl=new ArrayList<>(); for(int i=0;i<5;i++) if(h.gear[i]!=null) fl.add(h.gear[i]); fl.addAll(g.inv); int nEq=0; for(int i=0;i<5;i++) if(h.gear[i]!=null) nEq++; int idx=0;
            for(final Item it:fl){ boolean eq=idx<nEq; idx++; if(ly+u(46)>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),u(44),0x88202a3a,0x55000000|it.color());
                txt(c,(eq?"[E] ":"")+it.name,u(34),ly+u(16),12,it.color()); txt(c,Defs.SLOT[it.slot]+" · "+it.stat(),u(34),ly+u(32),10,0xaaaaaa);
                float bx=W-u(30); final int[] fm=g.forgeMat(it); boolean can=g.canReforge(it);
                if(!eq){ bx-=u(74); button(c,bx,ly+u(6),u(70),u(32),"Salvage",0xcc7a3a3a,()->g.salvage(it)); }
                if(g.canImbue(it)){ String[] ln={"","Fire","Frost","Venom"}; boolean ok=g.gold>=g.imbueGold(it)&&g.canPay(g.imbueMat()); for(int t=3;t>=1;t--){ final int tt=t; bx-=u(52); button(c,bx,ly+u(6),u(48),u(32),ln[t],ok?0xcc5a2a7a:0x88444444,()->{ if(!g.imbue(it,tt)) showToast("Imbue needs "+g.imbueGold(it)+"g + "+Game.costText(g.imbueMat())); }); } }
                bx-=u(150); button(c,bx,ly+u(6),u(146),u(32),can?"Reforge +"+(it.plus+1)+" · "+g.forgeGold(it)+"g "+Game.costText(fm):"Max reforged",can&&g.gold>=g.forgeGold(it)&&g.canPay(fm)?0xcc2a6a4a:0x88444444,()->{ if(!g.reforge(it)) showToast(g.canReforge(it)?"Need "+g.forgeGold(it)+"g + "+Game.costText(g.forgeMat(it)):"Already at max"); }); }
                ly+=u(46); count++; }
            c.restore(); listEnd(count*u(46)); return; }
        if(shopTab==0){ Item[] st=g.shopStock(p2); for(final Item it:st){ if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),rowH-u(3),0x88202a3a,0x55000000|it.color()); txt(c,it.name,u(34),ly+u(16),13,it.color()); txt(c,Defs.SLOT[it.slot]+" · ilvl "+it.ilvl+" · "+it.stat()+(g.betterThanEquipped(h,it)?" ▲":""),u(34),ly+u(32),10,0xaaaaaa);
                button(c,W-u(24)-u(110),ly+u(4),u(100),rowH-u(10),g.buyPrice(it)+"g",g.gold>=g.buyPrice(it)?0xcc2a6a4a:0x88444444,()->{ if(g.buy(it)) showToast("Bought "+it.name); else showToast("Can't afford / pack full"); }); } ly+=rowH; count++; } }
        else { for(final Item it:new ArrayList<>(g.inv)){ if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),rowH-u(3),0x88202a3a,0x55000000|it.color()); txt(c,it.name,u(34),ly+u(16),13,it.color()); txt(c,Defs.SLOT[it.slot]+" · "+it.stat(),u(34),ly+u(32),10,0xaaaaaa);
                button(c,W-u(24)-u(110),ly+u(4),u(100),rowH-u(10),"Sell "+Math.max(1,it.value/2)+"g",0xcc7a5a1a,()->g.sell(it)); } ly+=rowH; count++; } }
        c.restore(); listEnd(count*rowH);
    }
    void drawMoral(Canvas c,Game g){
        panel(c,"Conscience",true); button(c,W-u(280),u(14),u(170),u(32),"Creed & Edicts",0xcc7a5a2a,()->open(S_CREED)); listBegin(u(50)); float ly=listRect.top-scroll,x=u(26),w=W-u(52),y0=ly; c.save(); c.clipRect(listRect);
        int mt=g.moralTier(); int col=0xff000000|Morality.COLOR[mt];
        txt(c,Morality.TIER[mt]+(g.epithet().isEmpty()?"":"  ("+g.active.name.split(" ")[0]+" "+g.epithet()+")")+"   "+String.format("%+.1f",g.align),x,ly+u(18),16,col);
        float bx=x,by=ly+u(28),bw=w,bh=u(12); int[] edges={-100,-70,-40,-15,15,40,70,100}; for(int i=0;i<7;i++){ p.setColor(0x96000000|Morality.COLOR[i]); float x1=bx+bw*(edges[i]+100)/200f,x2=bx+bw*(edges[i+1]+100)/200f; c.drawRect(x1,by,x2-1,by+bh,p); }
        float mx=bx+bw*(g.align+100f)/200f; p.setColor(0xffffffff); c.drawRect(mx-u(2),by-u(4),mx+u(2),by+bh+u(4),p);
        txt(c,"Tyrant",bx,by+bh+u(14),9,0xffc08080); txt(c,"Paragon",bx+bw,by+bh+u(14),9,0xffffe070,Paint.Align.RIGHT,true);
        ly+=u(66); txt(c,"What your reputation does",x,ly,12,0xffffd24a); ly+=u(16);
        for(String pl:Morality.perkLines(g.align)){ txt(c,"• "+pl,x+u(6),ly,10,0xffdde8ff); ly+=u(14); }
        Game.Unit a=g.active; int ln=Morality.lean(a.cls); if(ln!=0){ float r=Morality.resonance(a.cls,g.align); txt(c,a.name.split(" ")[0]+" is "+(ln>0?"an honourable":"a dark")+" class: "+(r>1.001f?String.format("+%.1f%% damage from your conscience.",(r-1f)*100f):r<0.999f?String.format("uneasy: %.1f%% damage.",(r-1f)*100f):"unmoved for now."),x+u(6),ly,10,r<0.999f?0xffff9060:0xffa0e0a0); ly+=u(14); }
        ly+=u(10); txt(c,"Tax policy (all settlements)",x,ly,12,0xffffd24a); ly+=u(8); float bw3=(w-u(12))/3f;
        for(int k=0;k<3;k++){ final int kk=k; button(c,x+k*(bw3+u(6)),ly,bw3,u(30),Morality.TAX_NAME[k],g.taxPolicy==k?0xcc8a6a1a:0xcc2a3a5a,()->g.setTax(kk)); } ly+=u(44); txt(c,Morality.TAX_DESC[g.taxPolicy],x+u(4),ly,10,0xffaaddff); ly+=u(22);
        txt(c,"Conduct of war (towns you conquer)",x,ly,12,0xffffd24a); ly+=u(8);
        for(int k=0;k<3;k++){ final int kk=k; button(c,x+k*(bw3+u(6)),ly,bw3,u(30),Morality.CONDUCT_NAME[k],g.conduct==k?0xcc8a6a1a:0xcc2a3a5a,()->g.setConduct(kk)); } ly+=u(44); ly=wrap(c,Morality.CONDUCT_DESC[g.conduct],x+u(4),ly,w-u(8),10)+u(10);
        txt(c,"Standing in the realms",x,ly,12,0xffffd24a); ly+=u(16); boolean anyR=false;
        for(int r=0;r<Defs.REALM.length;r++){ int mn=g.mercyN[r],tn=g.terrorN[r]; if(mn==0&&tn==0) continue; anyR=true; int cm=Math.min(3,mn),ct=Math.min(3,tn); int disc=Math.round(100f*(1f-(1f-0.1f*cm)*(1f-0.08f*ct))); int loy=6*cm-8*ct;
            txt(c,Defs.REALM[r]+(mn>0?"  Merciful x"+mn:"")+(tn>0?"  Feared x"+tn:""),x+u(6),ly,10,mn>=tn?0xff90d8ff:0xffff8870); ly+=u(13);
            txt(c,"Claims cost "+disc+"% less; bloodless towns start at "+(60+loy)+" loyalty.",x+u(14),ly,9,0xffaab8cc); ly+=u(14); }
        if(!anyR){ txt(c,"No realm knows your name yet. Spare or crush a garrison and word will spread.",x+u(6),ly,10,0xff888888); ly+=u(14); }
        ly+=u(8);
        txt(c,"Recent deeds",x,ly,12,0xffffd24a); ly+=u(16);
        if(g.deeds.isEmpty()){ txt(c,"None yet. A boy with nothing has no deeds to his name.",x+u(6),ly,10,0xff888888); ly+=u(14); }
        for(String d:g.deeds){ txt(c,d,x+u(6),ly,10,d.startsWith("+")?0xff90d8ff:0xffff8870); ly+=u(14); }
        ly+=u(8); c.restore(); listEnd(ly-y0);
    }
    void drawMerchant(Canvas c,Game g){
        final Game.Ev e=g.merchant; if(e==null||e.wares==null){ open(S_NONE); return; }
        panel(c,"Travelling Merchant — Gold "+g.gold,false); button(c,W-u(104),u(18),u(80),u(34),"Leave",0xcc7a3a3a,()->{ g.merchant=null; open(S_NONE); });
        listBegin(u(58)); float ly=listRect.top-scroll,rowH=u(46); c.save(); c.clipRect(listRect);
        for(int i=0;i<e.wares.size();i++){ final int ii=i; final Game.Ware w=e.wares.get(i); if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ rrect(c,u(24),ly,W-u(48),u(42),0x88202a3a,0x55000000|(w.item!=null?w.item.color():0xffd040));
                txt(c,w.name,u(34),ly+u(16),12,w.item!=null?w.item.color():0xffffff); txt(c,w.desc,u(34),ly+u(32),10,0xaaaaaa);
                boolean can=!w.sold&&g.gold>=w.price; button(c,W-u(30)-u(110),ly+u(5),u(106),u(32),w.sold?"Sold":w.price+"g",can?0xcc2a6a4a:0x88444444,()->{ String why=g.buyWare(e,ii); if(why!=null) showToast(why); }); } ly+=rowH; }
        boolean any=false; for(Game.Ware w:e.wares) if(!w.sold) any=true;
        if(any){ button(c,u(24),ly+u(4),W-u(48),u(34),"Rob the merchant (-4 honour, his guards will fight)",0xcc7a2a2a,()->{ g.robMerchant(e); open(S_NONE); }); ly+=u(44); }
        c.restore(); listEnd(ly-(listRect.top-scroll));
    }
    void drawDilemma(Canvas c,Game g){
        int id=g.dilemma; if(id<0||id>=Morality.D_COUNT){ open(S_NONE); return; }
        panel(c,g.dilemmaTitle(id),false); float y=wrap(c,g.dilemmaText(id),u(30),u(70),W-u(60),14)+u(10); float bh=u(42),bw=W-u(60);
        for(int k=0;k<3;k++){ final int kk=k; boolean can=g.dilemmaCan(id,k); button(c,u(30),y,bw,bh,"",can?(k==0?0xcc2a6a4a:k==1?0xcc3a4a6a:0xcc7a3a3a):0x88444444,()->{ if(!g.resolveDilemma(kk)) showToast("You cannot afford that"); else open(S_NONE); });
            txt(c,g.dilemmaLabel(id,k),u(42),y+u(17),14,0xffffffff); String hint=g.dilemmaHint(id,k); float hs=10f; tp.setTextSize(hs*d); while(hs>7f&&tp.measureText(hint)>bw-u(24)){ hs-=0.5f; tp.setTextSize(hs*d); } txt(c,hint,u(42),y+u(33),hs,can?0xffbfe0ff:0xff999999); y+=bh+u(6); }
        txt(c,"Your choice will be remembered.",u(30),y+u(6),11,0xff888888);
    }
    void drawRecruit(Canvas c,Game g){
        panel(c,"Tavern — Recruit Heroes ("+g.roster.size()+"/8) — Gold "+g.gold,true); final World.Poi p2=hubPoi; if(p2==null) return; Game.Offer[] os=g.recruitOffers(p2); float y=u(58);
        for(final Game.Offer o:os){ boolean has=false; for(Game.Unit h:g.roster) if(h.name.equals(o.name)) has=true; Defs.Cls cl=Defs.CLASS[o.cls]; rrect(c,u(24),y,W-u(48),u(78),0x88202a3a,0x55ffffff);
            portrait(c,o.cls,u(34),y+u(9),u(60)); float rx=u(34)+u(70); txt(c,fit(o.name+" — Level "+o.level+" "+cl.name,W-u(48)-u(200)-u(70),15),rx,y+u(22),15,0xffffff); txt(c,fit(cl.desc,W-u(260)-u(70),11),rx,y+u(40),11,0xaaaaaa); txt(c,fit("Skills: "+Defs.SKILL_NAME[cl.s1]+" · "+Defs.SKILL_NAME[cl.s2]+"   Style: "+(cl.style==0?"melee":cl.style==1?"bow":"magic"),W-u(260)-u(70),11),rx,y+u(58),11,0xaaddff);
            boolean ref=Morality.refuses(o.cls,g.align); button(c,W-u(24)-u(150),y+u(18),u(140),u(40),has?"Recruited":ref?"Refuses you":o.cost+"g",has||ref?0x88444444:g.gold>=o.cost?0xcc2a6a4a:0x88444444,()->{ String why=g.recruitBlock(o); if(why!=null||!g.recruit(o)) showToast(why!=null?why:"Not enough gold"); }); if(ref) txt(c,(Morality.lean(o.cls)>0?"Honourable":"Dark")+" heroes shun your reputation",W-u(24)-u(150),y+u(70),9,0xffff9060); y+=u(86); }
        txt(c,"New recruits appear after you rest at a tavern.",u(34),y+u(10),11,0xaaaaaa);
    }
    void drawClass(Canvas c,Game g){
        panel(c,"Choose "+g.active.name.split(" ")[0]+"'s Fighting Style — "+(20*g.active.level)+"g",true); listBegin(u(54)); float ly=listRect.top-scroll,rowH=u(54); c.save(); c.clipRect(listRect);
        for(int i=1;i<Defs.CLASS.length;i++){ final int k=i; Defs.Cls cl=Defs.CLASS[i]; if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ boolean cur=g.active.cls==i; rrect(c,u(24),ly,W-u(48),rowH-u(4),0x88202a3a,cur?0xffffd24a:0x44ffffff);
            portrait(c,i,u(32),ly+u(4),u(42)); txt(c,cl.name+(cur?"  (current)":""),u(84),ly+u(18),14,0xffffff); txt(c,fit(cl.desc+"  ["+(cl.style==0?"melee":cl.style==1?"bow":"magic")+" · "+Defs.SKILL_NAME[cl.s1]+" / "+Defs.SKILL_NAME[cl.s2]+"]",W-u(84)-u(150),10),u(84),ly+u(36),10,0xaaddff);
            button(c,W-u(24)-u(110),ly+u(8),u(100),u(32),cur?"—":"Train",cur?0x88444444:0xcc5a2a7a,()->{ if(g.active.cls!=k){ if(!g.changeClass(g.active,k)) showToast("Not enough gold"); } }); } ly+=rowH; }
        c.restore(); listEnd((Defs.CLASS.length-1)*rowH);
    }


    // ================= ATLAS (strategic map) =================
    float sx(float wx){ return W/2+(wx-atlasCx)/mpp; } float sy(float wz){ return H/2+(wz-atlasCz)/mpp; }
    Game.Team selTeamObj(Game g){ return g.teamById(selTeam); }
    Bitmap tileFor(Game g,int lvl,int tx,int tz){
        long key=((long)(tx+200000)<<28)^((long)(tz+200000)<<4)^lvl; Bitmap b=tiles.get(key); long[] info=tileInfo.get(key); long now=System.currentTimeMillis();
        boolean need=b==null||(info!=null&&info[0]!=g.explored.size()&&now-info[1]>2500);
        if(need&&builtThisFrame<2){ builtThisFrame++; if(tiles.size()>600){ tiles.clear(); tileInfo.clear(); b=null; } float cell=8f*(1<<lvl),tileM=cell*32; int[] px=new int[32*32];
            for(int j=0;j<32;j++)for(int i=0;i<32;i++){ float wx=tx*tileM+(i+0.5f)*cell,wz=tz*tileM+(j+0.5f)*cell;
                if(!g.isExplored(wx,wz)){ px[j*32+i]=0xff0f1118; continue; }
                int col=g.world.terrainColor(wx,wz); float sh=1+Math.max(-0.28f,Math.min(0.28f,(g.world.height(wx-cell,wz-cell)-g.world.height(wx+cell,wz+cell))*0.025f));
                int r=Math.min(255,(int)(((col>>16)&255)*sh)),gg=Math.min(255,(int)(((col>>8)&255)*sh)),bb=Math.min(255,(int)((col&255)*sh)); px[j*32+i]=0xff000000|(r<<16)|(gg<<8)|bb; }
            if(b==null) b=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888); b.setPixels(px,0,32,0,0,32,32); tiles.put(key,b); tileInfo.put(key,new long[]{g.explored.size(),now}); }
        return b; }
    final ArrayList<float[]> lblRects=new ArrayList<>(); final ArrayList<Object[]> lblDraw=new ArrayList<>();
    /** true (and reserves the space) if a centred map label fits without covering an earlier one */
    boolean lblFree(String s,float cx,float y,float size){ float w=tw(s,size)+u(4),hh=size*d*1.1f; float l=cx-w/2,t=y-hh; for(float[] r:lblRects) if(l<r[2]&&l+w>r[0]&&t<r[3]&&t+hh>r[1]) return false; lblRects.add(new float[]{l,t,l+w,t+hh}); return true; }
    boolean aShowL,aShowR; float aLw,aRw,aTop=0;
    void drawAtlas(Canvas c,Game g){
        boolean narrow=W<u(720); aTop=narrow?u(84):u(54); if(selPoi!=null){ aShowR=true; aShowL=false; }
        aLw=narrow?(aShowL?Math.min(u(210),W*0.8f):0):u(210); aRw=narrow?(aShowR?Math.min(u(250),W*0.88f):0):u(250);
        builtThisFrame=0; lblRects.clear(); p.setStyle(Paint.Style.FILL); p.setColor(0xff0b0d12); c.drawRect(0,0,W,H,p);
        mpp=Math.max(0.8f,Math.min(10f,mpp)); int lvl=mpp<2.4f?0:mpp<5.2f?1:2; float cell,tileM; int t0x,t1x,t0z,t1z;
        while(true){ cell=8f*(1<<lvl); tileM=cell*32; t0x=(int)Math.floor((atlasCx-W/2*mpp)/tileM); t1x=(int)Math.floor((atlasCx+W/2*mpp)/tileM); t0z=(int)Math.floor((atlasCz-H/2*mpp)/tileM); t1z=(int)Math.floor((atlasCz+H/2*mpp)/tileM);
            if((t1x-t0x+1)*(t1z-t0z+1)<=120||lvl>=5) break; lvl++; }
        p.setFilterBitmap(true);
        for(int tx=t0x;tx<=t1x;tx++)for(int tz=t0z;tz<=t1z;tz++){ Bitmap b=tileFor(g,lvl,tx,tz); if(b==null) continue; rf.set(sx(tx*tileM),sy(tz*tileM),sx((tx+1)*tileM)+1,sy((tz+1)*tileM)+1); c.drawBitmap(b,null,rf,p); }
        // owned territory
        p.setStyle(Paint.Style.FILL);
        int rx=World.floorDiv(atlasCx,World.REG),rz=World.floorDiv(atlasCz,World.REG); int span=(int)Math.ceil(Math.max(W,H)/2*mpp/World.REG)+1;
        ArrayList<World.Poi> vis=new ArrayList<>();
        if(span<=14){ for(int i=rx-span;i<=rx+span;i++)for(int j=rz-span;j<=rz+span;j++){ World.Poi q=g.world.poiOfRegion(i,j); if(q==null||q.name==null) continue; vis.add(q); } }
        else { for(String id:g.owned.keySet()) vis.add(g.findPoi(id)); }
        for(World.Poi q:vis){ if(g.isOwned(q)&&poiShown(g,q)){ p.setColor(0x33ffd040); c.drawCircle(sx(q.x),sy(q.z),90/mpp,p); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1.5f)); p.setColor(0x99ffd040); c.drawCircle(sx(q.x),sy(q.z),90/mpp,p); p.setStyle(Paint.Style.FILL); } }
        // POIs (icons for all, labels reserved biggest-first so crowded maps stay readable)
        ArrayList<World.Poi> lblOrder=new ArrayList<>(vis); Collections.sort(lblOrder,(a1,b1)->(b1.level+(g.isOwned(b1)?50:0))-(a1.level+(g.isOwned(a1)?50:0))); java.util.HashSet<String> lblOk=new java.util.HashSet<>();
        if(mpp<6.5f) for(World.Poi q:lblOrder){ if(q==null||q.id==null||!g.isExplored(q.x,q.z)||!poiShown(g,q)) continue; boolean own0=g.isOwned(q); float r0=u(q.type==World.T_TOWN||q.type==World.T_FORT?9:7); if(lblFree(q.name+(own0?" \u2605":"")+" L"+q.level,sx(q.x),sy(q.z)+r0+u(12),10)) lblOk.add(q.id); }
        for(World.Poi q:vis){ if(!g.isExplored(q.x,q.z)||!poiShown(g,q)) continue; float x=sx(q.x),y=sy(q.z); boolean own=g.isOwned(q); int col=own?0xffd040:q.type==World.T_TOWN?0x60a0ff:q.type==World.T_VILLAGE?0x60e080:g.cleared.contains(q.id)?0x909090:q.type==World.T_CAMP?0xff5040:q.type==World.T_RUIN?0xc060ff:0xffa030;
            float r=u(q.type==World.T_TOWN||q.type==World.T_FORT?9:7); p.setColor(0xff000000|col); path.reset();
            boolean pa=poiArt(c,q,own,x,y,r*1.55f,col); if(pa){ }
            else if(q.type==World.T_CAMP){ path.moveTo(x,y-r); path.lineTo(x+r,y+r); path.lineTo(x-r,y+r); path.close(); c.drawPath(path,p); }
            else if(q.type==World.T_RUIN){ path.moveTo(x,y-r); path.lineTo(x+r,y); path.lineTo(x,y+r); path.lineTo(x-r,y); path.close(); c.drawPath(path,p); }
            else { c.drawRect(x-r,y-r,x+r,y+r,p); if(q.type==World.T_FORT){ p.setColor(0xff000000); c.drawRect(x-r*0.3f,y-r,x+r*0.3f,y-r*0.3f,p); } }
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1.2f)); p.setColor(q.id.equals(selPoi)?0xffffffff:0xff000000); c.drawCircle(x,y,r+u(3),p); p.setStyle(Paint.Style.FILL);
            if(mpp<6.5f&&lblOk.contains(q.id)) lblDraw.add(new Object[]{q.name+(own?" ★":"")+" L"+q.level,x,y+r+u(12),own?0xffe080:0xdddddd}); }
        for(Object[] ld:lblDraw) txt(c,(String)ld[0],(Float)ld[1],(Float)ld[2],10,(Integer)ld[3],Paint.Align.CENTER,true); lblDraw.clear();
        // quest-givers and destinations
        for(float[] fm:g.folk.markers()){ float x=sx(fm[0]),y=sy(fm[1]); if(x<-20||x>W+20||y<-20||y>H+20) continue; int k=(int)fm[2]; if(k==3){ p.setColor(0xffff5040); path.reset(); float r=u(7); path.moveTo(x,y-r); path.lineTo(x+r,y); path.lineTo(x,y+r); path.lineTo(x-r,y); path.close(); c.drawPath(path,p); txt(c,"Q",x,y+u(4),10,0xffffffff,Paint.Align.CENTER,false); } else { float bx=x+u(11),by=y-u(13); p.setColor(0xff000000); c.drawCircle(bx,by,u(8.5f),p); p.setColor(k==2?0xff40e070:0xffffd040); c.drawCircle(bx,by,u(7.2f),p); txt(c,k==2?"?":"!",bx,by+u(4.5f),13,0xff101018,Paint.Align.CENTER,true); } }
        // naval markers: treasure, colonies, ships
        for(float[] tr:g.sea.treasures){ float x=sx(tr[0]),y=sy(tr[1]),r=u(8); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(3)); p.setColor(0xffe03030); c.drawLine(x-r,y-r,x+r,y+r,p); c.drawLine(x-r,y+r,x+r,y-r,p); p.setStyle(Paint.Style.FILL); if(mpp<6.5f) txt(c,"Treasure",x,y+r+u(12),10,0xffff8080,Paint.Align.CENTER,true); }
        for(Bases.Camp cc:g.bases.camps){ float x=sx(cc.x),y=sy(cc.z),r=u(8); p.setColor(0xff40d0b0); path.reset(); path.moveTo(x,y-r); path.lineTo(x+r,y); path.lineTo(x,y+r); path.lineTo(x-r,y); path.close(); c.drawPath(path,p); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(1.2f)); p.setColor(0xff000000); c.drawPath(path,p); p.setStyle(Paint.Style.FILL); if(mpp<6.5f) txt(c,cc.name,x,y+r+u(12),10,0xff80ffe0,Paint.Align.CENTER,true); }
        for(Sea.Ship sh:g.sea.ships){ if(sh.team!=0||!sh.alive()) continue; float x=sx(sh.x),y=sy(sh.z),r=u(sh.flag?8:6); p.setColor(sh.flag?0xffffd040:0xff60b0ff); path.reset(); path.moveTo(x+(float)Math.sin(sh.hd)*r*1.3f,y+(float)Math.cos(sh.hd)*r*1.3f); path.lineTo(x+(float)Math.sin(sh.hd+2.5f)*r,y+(float)Math.cos(sh.hd+2.5f)*r); path.lineTo(x+(float)Math.sin(sh.hd-2.5f)*r,y+(float)Math.cos(sh.hd-2.5f)*r); path.close(); c.drawPath(path,p); }
        // team routes and markers
        for(Game.Team t:g.teams){ if(t.order!=Game.O_HOLD){ p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2)); p.setColor(t.order==Game.O_ATTACK?0xccff5040:0xcc60d0ff); p.setPathEffect(new DashPathEffect(new float[]{u(8),u(6)},0));
                path.reset(); path.moveTo(sx(t.x),sy(t.z)); if(t.path!=null&&t.pi<t.path.size()){ for(int k=t.pi;k<t.path.size();k++) path.lineTo(sx(t.path.get(k)[0]),sy(t.path.get(k)[1])); } else { float[] tp=g.baseTarget(t); path.lineTo(sx(tp[0]),sy(tp[1])); }
                c.drawPath(path,p); p.setPathEffect(null); p.setStyle(Paint.Style.FILL); } }
        for(Game.Team t:g.teams){ if(t.crew) continue; float x=sx(t.x),y=sy(t.z); boolean mine=t==g.playerTeam(); boolean army=t.leader==null; int col=mine?0xffffff:army?0xff9a30:0x40d0ff; float r=u(mine?10:8);
            p.setColor(0xff000000|col); c.drawCircle(x,y,r,p); p.setColor(0xff101018); c.drawCircle(x,y,r-u(2.5f),p); p.setColor(0xff000000|col); txt(c,t.heroes()>0?"H":"A",x,y+u(4),11,col,Paint.Align.CENTER,false);
            if(t.id==selTeam){ p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u(2.5f)); p.setColor(0xffffe040); c.drawCircle(x,y,r+u(4),p); p.setStyle(Paint.Style.FILL); }
            if(lblFree(t.name+" ("+t.members.size()+")",x,y-r-u(5),10)||mine) txt(c,t.name+" ("+t.members.size()+")",x,y-r-u(5),10,mine?0xffffff:0xbfefff,Paint.Align.CENTER,true); }
        for(Game.Unit e:g.units){ if(e.kind!=2||e.dead) continue; float x=sx(e.x),y=sy(e.z); if(x<0||x>W||y<0||y>H) continue; p.setColor(e.prey()?0xff50c050:0xffff3030); c.drawCircle(x,y,e.prey()?u(1.5f):u(2.2f),p); }
        { float[] cq=new float[4]; for(Game.Route rt:new ArrayList<>(g.routes)){ int n=g.cartCount(rt); for(int i=0;i<n;i++){ if(!g.cartPos(rt,i,cq)) continue; float x=sx(cq[0]),y=sy(cq[1]); if(x<0||x>W||y<0||y>H) continue; p.setColor(0xff302010); c.drawCircle(x,y,u(3.6f),p); p.setColor(0xffffd060); c.drawCircle(x,y,u(2.4f),p); } } }
        for(Game.Rumor ru:new ArrayList<>(g.rumors)){ float x=sx(ru.x),y=sy(ru.z); if(x<0||x>W||y<0||y>H) continue; p.setColor(0xff000000|(ru.kind==0?0xd070ff:ru.kind==1?0xff7040:0x60d0ff)); c.drawCircle(x,y,u(7),p); txt(c,"?",x,y+u(4),12,0xffffff,Paint.Align.CENTER,true); }
        for(Game.LordArmy la:new ArrayList<>(g.lordArmies)){ float x=sx(la.x),y=sy(la.z); if(x<0||x>W||y<0||y>H) continue; float tx=sx(la.tx),ty=sy(la.tz); p.setColor(0x66000000|Game.realmColor(la.from)); p.setStrokeWidth(u(1.5f)); c.drawLine(x,y,tx,ty,p); p.setColor(0xffffffff); c.drawRect(x-u(5),y-u(4),x+u(5),y+u(4),p); p.setColor(0xff000000|Game.realmColor(la.from)); c.drawRect(x-u(3.8f),y-u(2.8f),x+u(3.8f),y+u(2.8f),p); }
        for(Game.Ev ev:g.events){ float x=sx(ev.x),y=sy(ev.z); if(x<0||x>W||y<0||y>H) continue; p.setColor(0xffffffff); c.drawCircle(x,y,u(5f),p); p.setColor(0xff000000|Game.EV_COLOR[ev.type]); c.drawCircle(x,y,u(3.7f),p); }
        // map hint when picking a target
        if(atlasMode!=0){ float hw=Math.min(u(340),W-u(16)); rrect(c,W/2-hw/2,aTop+u(4),hw,u(26),0xcc402010,0xffffd070); txt(c,atlasMode==1?"Tap the map to set destination":atlasMode==2?"Tap an enemy site to attack":"Tap one of your settlements to garrison",W/2,aTop+u(22),12,0xffffff,Paint.Align.CENTER,false); }
        // top bar
        if(!narrow){ rrect(c,u(4),u(4),W-u(8),u(46),0xdd10141c,0x66ffffff);
        button(c,u(8),u(10),u(88),u(32),"◀ 3D World",0xcc2a6a3a,()->{ open(S_NONE); });
        button(c,u(100),u(10),u(60),u(32),g.paused?"▶ Play":"❚❚ Pause",g.paused?0xcc8a5a1a:0xcc3a4a6a,()->{ g.paused=!g.paused; });
        button(c,u(164),u(10),u(46),u(32),g.simSpeed+"×",0xcc3a4a6a,()->{ g.simSpeed=g.simSpeed==1?2:g.simSpeed==2?4:g.simSpeed==4?8:1; });
        button(c,u(214),u(10),u(34),u(32),"+",0xcc3a4a6a,()->mpp=Math.max(0.8f,mpp/1.35f)); button(c,u(252),u(10),u(34),u(32),"−",0xcc3a4a6a,()->mpp=Math.min(10f,mpp*1.35f));
        button(c,u(290),u(10),u(70),u(32),"Center",0xcc3a4a6a,()->{ atlasCx=g.active.x; atlasCz=g.active.z; });
        int day=(int)(g.time/480f)+1; txt(c,"ATLAS · "+g.title()+" "+g.kingdom+" · "+g.gold+"g · +"+(int)g.incomePerMin+"/min · Day "+day,u(372),u(24),12,0xffe080); txt(c,matLine(g),u(372),u(42),11,g.starving?0xffff6060:0xffd0e8c0); }
        else { rrect(c,u(4),u(4),W-u(8),u(76),0xdd10141c,0x66ffffff); float bx=u(8),by=u(8),gp=u(4);
            float[] bwn={u(58),u(60),u(42),u(34),u(34),u(66)}; String[] bln={"◀ 3D",g.paused?"▶ Play":"❚❚ Pause",g.simSpeed+"×","+","−","Center"};
            float tot=gp*5; for(float v:bwn) tot+=v; float k=Math.min(1.25f,(W-u(16))/tot);
            for(int i=0;i<6;i++){ final int q=i; float w=bwn[i]*k; button(c,bx,by,w,u(32),bln[i],i==0?0xcc2a6a3a:(i==1&&g.paused)?0xcc8a5a1a:0xcc3a4a6a,()->{ switch(q){ case 0: open(S_NONE); break; case 1: g.paused=!g.paused; break; case 2: g.simSpeed=g.simSpeed==1?2:g.simSpeed==2?4:g.simSpeed==4?8:1; break; case 3: mpp=Math.max(0.8f,mpp/1.35f); break; case 4: mpp=Math.min(10f,mpp*1.35f); break; default: atlasCx=g.active.x; atlasCz=g.active.z; } }); bx+=w+gp; }
            by=u(44); bx=u(8); float w3=(W-u(16)-gp*2)/3f;
            button(c,bx,by,w3,u(30),aShowL?"Armies ✓":"Armies",aShowL?0xcc2a8a4a:0xcc3a4a6a,()->{ aShowL=!aShowL; if(aShowL){ aShowR=false; selPoi=null; } }); bx+=w3+gp;
            button(c,bx,by,w3,u(30),aShowR?"Info ✓":"Info",aShowR?0xcc2a8a4a:0xcc3a4a6a,()->{ aShowR=!aShowR; if(aShowR) aShowL=false; else selPoi=null; }); bx+=w3+gp;
            button(c,bx,by,w3,u(30),"Show: "+PF_NAME[poiFilter],poiFilter==0?0xcc3a4a6a:0xcc8a5a1a,()->{ poiFilter=(poiFilter+1)%4; });
            int day=(int)(g.time/480f)+1; float sy2=H-u(40); rrect(c,u(4),sy2,W-u(8),u(36),0xcc10141c,0x55ffffff); txt(c,fit(g.title()+" "+g.kingdom+" · "+g.gold+"g · +"+(int)g.incomePerMin+"/min · Day "+day,W-u(24),11),u(12),sy2+u(14),11,0xffffe080); txt(c,fit(matLine(g),W-u(24),10),u(12),sy2+u(29),10,g.starving?0xffff6060:0xffd0e8c0); }
        drawAtlasLeft(c,g); drawAtlasRight(c,g);
        if(!narrow) button(c,u(218),H-u(38),u(104),u(32),"Show: "+PF_NAME[poiFilter],poiFilter==0?0xcc3a4a6a:0xcc8a5a1a,()->{ poiFilter=(poiFilter+1)%4; });
    }
    void drawAtlasLeft(Canvas c,Game g){
        float pw=aLw,top=aTop; if(pw<=0) return; rrect(c,0,top,pw,H-top,0xcc10141c,0x55ffffff); txt(c,"Companies & Armies",u(8),top+u(16),12,0xffd24a);
        listRect.set(u(4),top+u(22),pw-u(4),H-u(4)); inList=true; scroll=sL; float ly=listRect.top-scroll,rowH=u(52); c.save(); c.clipRect(listRect);
        for(final Game.Team t:g.commandTeams()){ if(ly+rowH>=listRect.top&&ly<=listRect.bottom){ boolean mine=t==g.playerTeam(); rrect(c,u(6),ly,pw-u(12),rowH-u(4),t.id==selTeam?0xcc304a6a:0x88202a3a,mine?0xffffffff:t.leader==null?0x99ff9a30:0x6640d0ff);
                txt(c,t.name+(mine?" (you)":""),u(12),ly+u(15),12,0xffffff); txt(c,(t.heroes()>0?t.heroes()+"H ":"")+t.soldiers()+" troops"+(t.undead()>0?" +"+t.undead()+" undead":"")+" · "+Game.ORDER_NAME[t.order],u(12),ly+u(30),10,0xaaddff);
                txt(c,"Power "+fmtPow(g.teamPower(t)),u(12),ly+u(44),10,0xffd070); reg(u(6),ly,pw-u(12),rowH-u(4),()->{ selTeam=t.id; selPoi=null; atlasMode=0; atlasCx=t.x; atlasCz=t.z; if(W<u(720)){ aShowL=false; aShowR=true; } }); }
            ly+=rowH; }
        c.restore(); listEnd(g.commandTeams().size()*rowH); sL=scroll; mL=scrollMax; inList=false; listRect.setEmpty();
    }
    static String fmtPow(float v){ return v>=1e6f?String.format("%.1fM",v/1e6f):v>=1e3f?String.format("%.0fk",v/1e3f):String.format("%.0f",v); }
    static final String[] PF_NAME={"All sites","Mine","Targets","Towns"}; private int poiFilter;
    boolean poiShown(Game g,World.Poi q){ if(poiFilter==0||q.id.equals(selPoi)) return true; boolean own=g.isOwned(q);
        if(poiFilter==1) return own; if(poiFilter==2) return !own&&q.type!=World.T_TOWN&&q.type!=World.T_VILLAGE&&!g.cleared.contains(q.id); return q.type==World.T_TOWN||q.type==World.T_VILLAGE; }
    void atlasTap(Game g,float x,float y){
        float wx=atlasCx+(x-W/2)*mpp,wz=atlasCz+(y-H/2)*mpp; float best=u(30); Game.Team bt=null; World.Poi bp=null;
        for(Game.Team t:g.teams){ if(t.crew) continue; float d=(float)Math.hypot(sx(t.x)-x,sy(t.z)-y); if(d<best){ best=d; bt=t; } }
        float bpd=u(28); int rx=World.floorDiv(wx,World.REG),rz=World.floorDiv(wz,World.REG);
        for(int i=rx-1;i<=rx+1;i++)for(int j=rz-1;j<=rz+1;j++){ World.Poi q=g.world.poiOfRegion(i,j); if(q==null||q.name==null||!g.isExplored(q.x,q.z)||!poiShown(g,q)) continue; float d=(float)Math.hypot(sx(q.x)-x,sy(q.z)-y); if(d<bpd){ bpd=d; bp=q; } }
        Game.Team sel=selTeamObj(g);
        if(atlasMode==2&&sel!=null&&bp!=null){ if(g.isOwned(bp)) g.orderGarrison(sel,bp); else g.orderAttack(sel,bp); atlasMode=0; return; }
        if(atlasMode==3&&sel!=null&&bp!=null&&g.isOwned(bp)){ g.orderGarrison(sel,bp); say(g,sel.name+" garrisons "+bp.name); atlasMode=0; return; }
        if(atlasMode==1&&sel!=null){ g.orderMove(sel,wx,wz); atlasMode=0; return; }
        if(atlasMode!=0){ atlasMode=0; return; }
        if(bt!=null&&(bp==null||best<=bpd)){ selTeam=bt.id; selPoi=null; if(W<u(720)){ aShowR=true; aShowL=false; } return; }
        if(bp!=null){ selPoi=bp.id; return; }
        selPoi=null;
    }
    void say(Game g,String s){ g.say(s); }
    void drawAtlasRight(Canvas c,Game g){
        float pw=aRw,top=aTop,x0=W-pw; if(pw<=0) return; rrect(c,x0,top,pw,H-top,0xcc10141c,0x55ffffff);
        listRect.set(x0+u(4),top+u(4),W-u(4),H-u(4)); inList=true; scroll=sR; float y=listRect.top-scroll; c.save(); c.clipRect(listRect); float bw=pw-u(16),bx=x0+u(8);
        final Game.Team t=selTeamObj(g); final World.Poi poi=selPoi!=null?g.findPoi(selPoi):null; float start=y;
        if(poi!=null&&t==null||poi!=null&&selPoi!=null&&atlasPoiFocus){ }
        if(poi!=null){ y=drawPoiPanel(c,g,poi,t,bx,y,bw); }
        else if(t!=null){ y=drawTeamPanel(c,g,t,bx,y,bw); }
        else { y=wrap(c,"Tap a company or army to give orders. Tap a settlement to manage it. Drag to pan, pinch or +/− to zoom. Unexplored land is dark: send armies or heroes to reveal it.",bx,y+u(16),bw,11); }
        c.restore(); listEnd(y-start+u(10)); sR=scroll; mR=scrollMax; inList=false; listRect.setEmpty();
    }
    boolean atlasPoiFocus=false;
    float drawTeamPanel(Canvas c,final Game g,final Game.Team t,float bx,float y,float bw){
        boolean mine=t==g.playerTeam();
        txt(c,t.name+(mine?"  (your team)":""),bx,y+u(16),14,0xffffff); y+=u(22);
        txt(c,Game.ORDER_NAME[t.order]+(t.targetPoi!=null&&t.order>=Game.O_ATTACK?" → "+g.findPoi(t.targetPoi).name:"")+" · "+(t.real?"in the field":"afar"),bx,y+u(12),11,0xaaddff); y+=u(18);
        txt(c,"Power "+fmtPow(g.teamPower(t))+" · stance "+Game.STANCE_NAME[Math.max(0,Math.min(4,t.stance))].toLowerCase(),bx,y+u(12),11,0xffd070); y+=u(22);
        for(final Game.Unit m:new ArrayList<>(t.members)){ if(m.kind!=0) continue; rrect(c,bx,y,bw,u(60),0x88202a3a,m==g.active?0xffffd24a:0x44ffffff);
            txt(c,m.name.split(" ")[0]+" L"+m.level+" "+Defs.CLASS[m.cls].name+(t.leader==m?" ★":"")+(m.down?" (down)":""),bx+u(6),y+u(15),11,0xffffff); bar(c,bx+u(6),y+u(20),bw-u(12),u(6),m.hp/m.maxhp,0x40d060);
            float bw2=(bw-u(16))/3f; button(c,bx+u(4),y+u(31),bw2,u(25),"Control",0xcc2a6a4a,()->{ if(!m.down){ g.setActive(m); selTeam=m.team.id; g.command=true; showToast("Now controlling "+m.name.split(" ")[0]); } });
            boolean alone=m.team.members.size()==1; button(c,bx+u(8)+bw2,y+u(31),bw2,u(25),alone?"Own team":"Lead own",alone?0x88444444:0xcc6a4a8a,()->{ if(!alone){ g.heroOwnTeam(m); selTeam=m.team.id; } });
            boolean inM=m.team==g.playerTeam(); button(c,bx+u(12)+2*bw2,y+u(31),bw2,u(25),inM?"Yours":"To mine",inM?0x88444444:0xcc2a6a6a,()->{ if(!inM) g.assignHero(m,g.playerTeam()); }); y+=u(64); }
        int[] cnt=new int[4]; int nbeast=0; for(Game.Unit m:t.members) if(m.beast) nbeast++; for(Game.Unit m:t.members) if(m.kind==1&&!m.beast&&!m.undead) cnt[Math.min(3,m.cls==2?2:m.cls==3?3:1)]++; if(t.soldiers()+t.undead()>0){ txt(c,"Troops: "+cnt[1]+" footmen · "+cnt[2]+" archers · "+cnt[3]+" mages"+(t.undead()>0?"  ("+t.undead()+" undead, no upkeep)":""),bx,y+u(12),11,0xffffff); y+=u(20); }
        if(nbeast>0){ txt(c,"Beasts: "+nbeast,bx,y+u(12),11,0xffa0e0b0); y+=u(20); }
        float bw2=(bw-u(6))/2f; float by=y; int k=0;
        Object[][] acts={ {"Move to…",0xcc3a5a9a,(Runnable)()->{ atlasMode=1; }}, {"Attack site…",0xcc9a2a2a,(Runnable)()->{ atlasMode=2; }}, {"Garrison…",0xcc2a6a4a,(Runnable)()->{ atlasMode=3; }}, {"Hold",0xcc4a4a5a,(Runnable)()->{ g.orderHold(t); }},
            {mine?"Take control":"Take direct control",0xcc2a8a4a,(Runnable)()->{ g.takeControl(t); prevCmd=false; open(S_NONE); rend.commandView=false; }}, {"Stance: "+(t.stance==0?"defend":t.stance==1?"hold":"charge"),0xcc5a4a2a,(Runnable)()->{ t.stance=(t.stance+1)%3; }},
            {t.order==Game.O_CAMP?"Break camp":"Make camp (hunt)",t.order==Game.O_CAMP?0xcc8a4a2a:0xcc6a5a2a,(Runnable)()->{ if(t.order==Game.O_CAMP) g.orderHold(t); else g.orderCamp(t); }} };
        for(Object[] a:acts){ button(c,bx+(k%2)*(bw2+u(6)),by+(k/2)*u(36),bw2,u(32),(String)a[0],(Integer)a[1],(Runnable)a[2]); k++; } y=by+((k+1)/2)*u(36);
        if(!mine){ button(c,bx,y,bw2,u(32),"Join my team",0xcc2a6a6a,()->g.orderJoinPlayer(t)); button(c,bx+bw2+u(6),y,bw2,u(32),"Disband ✕",0xcc6a2a2a,()->{ if(t.heroes()==0&&g.teams.size()>1){ g.say(t.name+" disbanded."); for(Game.Unit m:new ArrayList<>(t.members)){ m.dead=true; g.removeUnit(m); } t.members.clear(); selTeam=g.playerTeam().id; } else showToast("Heroes can't be disbanded"); }); y+=u(36); }
        if(t.soldiers()>=2){ button(c,bx,y,bw,u(30),"Split off half the troops as a new army",0xcc5a4a8a,()->{ Game.Team a=g.splitTeam(t,0.5f); if(a!=null) selTeam=a.id; }); y+=u(34); }
        return y; }
    float drawPoiPanel(Canvas c,final Game g,final World.Poi q,final Game.Team sel,float bx,float y,float bw){
        final boolean own=g.isOwned(q); txt(c,q.name+(own?" ★":""),bx,y+u(16),15,own?0xffe080:0xffffff); y+=u(22);
        txt(c,World.typeName(q)+" · level "+q.level+" · "+Defs.REALM[g.realmOf(q)]+" · "+Terrain.name(q.biome)+(g.unrestOf(q)>0?" · IN DISORDER":""),bx,y+u(12),11,g.unrestOf(q)>0?0xffffa040:0xaaddff); y+=u(18);
        float bw2=(bw-u(6))/2f;
        if(q.type==World.T_TOWN||q.type==World.T_VILLAGE){ button(c,bx,y,bw,u(30),"Job Board & Tavern"+(g.jobs.near(q)?"":" (travel here first)"),g.jobs.near(q)?0xcc6a5a2a:0xcc4a4a4a,()->{ if(g.jobs.near(q)){ jobPoi=q.id; open(S_JOBS); } else showToast("Walk to "+q.name+" to use its job board"); }); y+=u(34); }
        if(own){ final Game.Own o=g.owned.get(q.id); txt(c,"Defense "+(int)g.defenseOf(q,o)+" · Income "+String.format("%.1f",g.incomeOf(q,o))+"/10s",bx,y+u(12),11,0xffd070); y+=u(18); if(g.boonOf(q)>0){ txt(c,Game.BOON_NAME[g.boonOf(q)]+" - "+Game.BOON_DESC[g.boonOf(q)],bx,y+u(12),10,0xff9fe0a0); y+=u(16); }
            txt(c,"Reserve: "+o.troops[1]+" footmen · "+o.troops[2]+" archers · "+o.troops[3]+" mages  (cap "+Game.resCap(o)+")",bx,y+u(12),10,0xffffff); y+=u(20);
            String[] tn={"Footman","Archer","Mage"}; for(int i=0;i<3;i++){ final int cls=i+1; button(c,bx+(i%2)*(bw2+u(6)),y+(i/2)*u(34),bw2,u(30),"Hire "+tn[i]+" "+g.troopCost(q)+"g",g.gold>=g.troopCost(q)?0xcc7a5a1a:0x88444444,()->{ if(!g.recruitTroop(q,cls)) showToast("Reserve full or not enough gold"); }); } y+=u(70);
            button(c,bx,y,bw,u(32),"Form army from reserve ("+o.stock()+")",o.stock()>0?0xcc2a6a4a:0x88444444,()->{ Game.Team a=g.formArmy(q); if(a!=null) selTeam=a.id; else showToast("No troops in reserve"); }); y+=u(36);
            if(sel!=null){ button(c,bx,y,bw,u(32),"Garrison "+sel.name+" here",0xcc3a5a9a,()->g.orderGarrison(sel,q)); y+=u(36);
                button(c,bx,y,bw,u(32),"Reinforce "+sel.name+" from reserve",o.stock()>0?0xcc5a4a8a:0x88444444,()->{ Game.Team a=g.formArmy(q); if(a!=null){ a.order=Game.O_JOINTEAM; a.targetTeam=sel.id; showToast("Reinforcements dispatched"); } }); y+=u(36); }
            String[] nm={"Walls","Barracks","Market","Keep"}; int[] lv={o.walls,o.barracks,o.market,o.keep}; for(int k=0;k<4;k++){ final int kk=k; int cost=g.upgradeCost(q,k); button(c,bx+(k%2)*(bw2+u(6)),y+(k/2)*u(34),bw2,u(30),nm[k]+" "+lv[k]+" · "+cost+"g",g.gold>=cost?0xcc2a6a4a:0x88444444,()->{ if(!g.upgrade(q,kk)) showToast("Not enough gold"); }); } y+=u(72);
            { final int hl=o.homes; final int hc=g.homesCost(q); button(c,bx,y,bw,u(30),"Civilian Homes "+hl+"/6 · "+hc+"g, "+Game.costText(g.homesMat(q))+(hl>=6?" (max)":""),hl<6&&g.gold>=hc&&g.canPay(g.homesMat(q))?0xcc2a6a4a:0x88444444,()->{ if(!g.buildHomes(q)) showToast("Not enough gold or materials"); }); y+=u(34); }
            button(c,bx,y,bw,u(30),"Feats - "+g.feats.count()+" of "+Feats.NAME.length+" earned",0xcc7a6a2a,()->open(S_FEATS)); y+=u(34);
            if(g.empire){ button(c,bx,y,bw,u(30),"Imperial Court - issue decrees",0xcc7a5a1a,()->open(S_COURT)); y+=u(34); }
            button(c,bx,y,bw,u(30),"Spy Network - informants, intel, sabotage",0xcc4a3a6a,()->open(S_SPY)); y+=u(34);
            button(c,bx,y,bw,u(30),"Buy a treasure map - "+g.destiny.mapPrice()+" gold ("+g.treasure.maps.size()+"/"+g.destiny.mapCap()+" held)",g.treasure.maps.size()<g.destiny.mapCap()&&g.gold>=g.destiny.mapPrice()?0xcc6a4a1a:0x88444444,()->{ if(g.buyMap()) showToast("Treasure map bought"); }); y+=u(34);
            button(c,bx,y,bw,u(30),"Wanderer's Trials - "+g.trials.count()+" of "+Trials.N+" passed",0xcc6a5a2a,()->open(S_TRIALS)); y+=u(34);
            button(c,bx,y,bw,u(30),"Alchemy - brew potions, oils, flasks",0xcc2a7a6a,()->open(S_ALCH)); y+=u(34);
            if(g.necro.hasRes()||g.necro.hasSkin()){ button(c,bx,y,bw,u(30),"Necromancy - undead "+g.necro.undeadTotal()+"/"+g.necro.cap()+(o.altar>0?" · Dark Altar":""),0xcc5a2a7a,()->{ hubPoi=q; open(S_NECRO); }); y+=u(34); }
            if(g.beasts.bestPoints()>0||!g.beasts.list.isEmpty()){ button(c,bx,y,bw,u(30),"Beasts - Vet "+o.vet+" · Pen "+o.pen+" · Breeder "+o.breeder+" · Training "+o.trainer,0xcc3a7a4a,()->{ hubPoi=q; open(S_BEAST); }); y+=u(34); }
            { final int nres=g.folk.town.residentsAt(q).size(); button(c,bx,y,bw,u(30),"Townsfolk "+nres+"/"+g.folk.town.cap(q)+(g.folk.attention(q)?" !":""),0xcc7a5a2a,()->{ hubPoi=q; open(S_POP); }); y+=u(34); }
            if(g.bases.hasChapel(q)){ if(g.bases.hasChurch(q)){ txt(c,"Church: you wake here if your party falls.",bx,y+u(12),10,0xfffff0b0); y+=u(18); } else { button(c,bx,y,bw,u(30),"Build a church - "+g.bases.churchGold(q)+"g, "+Game.costText(g.bases.churchMat())+" (respawn point)",g.bases.canBuildChurch(q)?0xcc7a6a2a:0x88444444,()->{ if(!g.bases.buildChurch(q)) showToast("Not enough gold or materials"); }); y+=u(34); } }
            if(g.sea.coastal(q)){ final int yl=g.sea.yardLevel(q); if(yl>0) { button(c,bx,y,bw,u(30),"Shipyard level "+yl+" - open the port",0xcc2a5a8a,()->{ portPoi=q; open(S_PORT); }); y+=u(34); } else { button(c,bx,y,bw,u(30),"Build a shipyard - "+g.sea.yardBuildGold(q)+"g, 120 timber, 60 stone, 60 iron",g.sea.canBuildYard(q)?0xcc2a5a8a:0x88444444,()->{ if(!g.sea.buildYard(q)) showToast("Not enough gold or materials"); }); y+=u(34); } }
            int tot=0; for(int v:g.rare) tot+=v; StringBuilder tb=new StringBuilder(); for(int k=0;k<6;k++) if(g.rare[k]>0) tb.append(g.rare[k]).append(' ').append(Defs.RARE_NAME[k]).append("  ");
            if(tot>0||o.special>0){ txt(c,"TROPHIES: "+(tot>0?tb.toString().trim():"none"),bx,y+u(12),10,0xffe0a0); y+=u(18);
                if(o.special>0){ txt(c,"Special: "+Defs.SPECIAL_NAME[o.special-1]+" - "+Defs.SPECIAL_DESC[o.special-1],bx,y+u(12),10,0x80ffb0); y+=u(20); }
                else for(int k=0;k<6;k++){ if(g.rare[k]<1) continue; final int kk=k; boolean can=g.canBuildSpecial(q,k); button(c,bx,y,bw,u(30),"Raise "+Defs.SPECIAL_NAME[k]+" (2 "+Defs.RARE_NAME[k]+", "+g.specialGold(q,k)+"g, "+Game.costText(g.specialMat(k))+")",can?0xcc7a4a8a:0x88444444,()->{ if(!g.buildSpecial(q,kk)) showToast(g.rare[kk]<2?"Needs 2 "+Defs.RARE_NAME[kk]:"Not enough gold or materials"); }); y+=u(34); }
                for(int k=0;k<6;k++){ if(g.rare[k]<(k==1?2:1)) continue; final int kk=k; boolean can=g.canCraftLegend(k); button(c,bx,y,bw,u(30),"Forge "+Defs.LEG_ITEM[k]+" ("+Defs.LEG_EFFECT[k]+") "+g.legendGold(k)+"g",can?0xcc9a6a1a:0x88444444,()->{ if(!g.craftLegend(kk)) showToast("Not enough gold, materials or pack space"); }); y+=u(34); } }
            else { txt(c,"Slay legendary beasts from bounty boards for rare trophies.",bx,y+u(12),10,0xaaaaaa); y+=u(20); } }
        else { boolean town=q.type==World.T_TOWN||q.type==World.T_VILLAGE; float gp=g.garrisonPower(q); txt(c,"Enemy strength "+fmtPow(gp),bx,y+u(12),11,0xff9090,Paint.Align.LEFT,true); y+=u(18);
            if(sel!=null){ float tp=g.teamPower(sel); float ratio=tp/Math.max(1,gp); txt(c,sel.name+" odds "+String.format("%.1f",ratio)+":1 — "+(ratio>=2f?"strong":ratio>=1.2f?"favourable":ratio>=1f?"risky":"hopeless"),bx,y+u(12),11,ratio>=1.2f?0x80ff80:ratio>=1f?0xffe080:0xff7070,Paint.Align.LEFT,true); y+=u(22);
                button(c,bx,y,bw,u(34),(town?"Conquer ":"Attack ")+q.name+" with "+sel.name,0xcc9a2a2a,()->{ g.orderAttack(sel,q); }); y+=u(38); }
            else { txt(c,"Select a company or army to attack.",bx,y+u(12),11,0xaaaaaa); y+=u(20); }
            if(town){ button(c,bx,y,bw,u(32),"Claim by tribute — "+g.claimCost(q)+"g",g.gold>=g.claimCost(q)?0xcc8a6a1a:0x88444444,()->{ if(!g.claimByGold(q)) showToast("Not enough gold"); }); y+=u(36); } }
        button(c,bx,y,bw,u(28),"Close",0xcc444455,()->{ selPoi=null; }); y+=u(32);
        return y; }

    // ---------------- touch ----------------
    private float pinch;
    @Override public boolean onTouchEvent(MotionEvent e){
        int act=e.getActionMasked(); int idx=e.getActionIndex();
        if(act==MotionEvent.ACTION_DOWN||act==MotionEvent.ACTION_POINTER_DOWN){ pinch=0; down(e.getPointerId(idx),e.getX(idx),e.getY(idx)); }
        else if(act==MotionEvent.ACTION_MOVE){
            if(screen==S_ATLAS&&e.getPointerCount()==2){ float dx=e.getX(0)-e.getX(1),dy=e.getY(0)-e.getY(1); float dd=(float)Math.sqrt(dx*dx+dy*dy); if(pinch>0&&dd>10) mpp=Math.max(0.8f,Math.min(10f,mpp*pinch/dd)); pinch=dd; }
            else if(screen==S_NONE&&e.getPointerCount()>=2&&game!=null&&!game.command&&twoFingerCam(e)){ }
            else { pinch=0; for(int i=0;i<e.getPointerCount();i++) move(e.getPointerId(i),e.getX(i),e.getY(i)); } }
        else if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_POINTER_UP||act==MotionEvent.ACTION_CANCEL){ up(e.getPointerId(idx),e.getX(idx),e.getY(idx),act==MotionEvent.ACTION_CANCEL); }
        return true;
    }
    /** two non-joystick fingers: pinch to zoom the 3D camera (and keep them from rotating it) */
    boolean twoFingerCam(MotionEvent e){ int a=-1,b=-1; for(int i=0;i<e.getPointerCount();i++){ Ptr q=ptrs.get(e.getPointerId(i)); if(q!=null&&q.kind==1){ if(a<0) a=i; else if(b<0) b=i; } } if(a<0||b<0) return false;
        float dx=e.getX(a)-e.getX(b),dy=e.getY(a)-e.getY(b); float dd=(float)Math.sqrt(dx*dx+dy*dy); if(pinch>0&&dd>10) rend.camDist=Math.max(4.5f,Math.min(20f,rend.camDist*pinch/dd)); pinch=dd; for(int i=0;i<e.getPointerCount();i++){ Ptr q=ptrs.get(e.getPointerId(i)); if(q!=null){ q.lx=e.getX(i); q.ly=e.getY(i); q.moved=true; } }
        for(int i=0;i<e.getPointerCount();i++){ if(i!=a&&i!=b) move(e.getPointerId(i),e.getX(i),e.getY(i)); } return true; }
    Reg hit(float x,float y){ for(int i=regs.size()-1;i>=0;i--){ Reg r=regs.get(i); if(r.r.contains(x,y)) return r; } return null; }
    void down(int id,float x,float y){
        Ptr p2=new Ptr(); p2.sx=p2.lx=x; p2.sy=p2.ly=y; ptrs.put(id,p2); Game g=game; Reg r=hit(x,y); if(r!=null) Sfx.play(Sfx.CLICK);
        if(screen==S_ATLAS){ p2.reg=r; p2.kind=5; p2.panel=(x<aLw&&y>aTop)?1:(x>W-aRw&&y>aTop)?2:0; if(p2.panel!=0) p2.kind=3; return; }
        if(screen!=S_NONE){ p2.kind=3; p2.reg=r; return; }
        if(r!=null){ p2.kind=2; p2.reg=r; if(r.down!=null&&g!=null) synchronized(g){ r.down.run(); } return; }
        if(g!=null&&!g.command&&x<(W>H?W*0.45f:W*0.55f)&&y>(W>H?H*0.22f:H*0.35f)&&!joyOn){ p2.kind=0; joyOn=true; joyR=u(58); joyCx=Math.max(joyR+u(8),Math.min(W*0.6f-joyR,x)); joyCy=Math.max(H*0.3f,Math.min(H-joyR-u(8),y)); thumbX=thumbY=0; moveJoy(x,y); return; }
        if(g!=null&&!g.command&&joyOn&&x>W*0.45f&&ptrs.size()==2){ p2.kind=1; return; }
        p2.kind=1;
    }
    void moveJoy(float x,float y){ float dx=x-joyCx,dy=y-joyCy; float l=(float)Math.sqrt(dx*dx+dy*dy); if(l>joyR){ dx=dx/l*joyR; dy=dy/l*joyR; } thumbX=dx;thumbY=dy; Game g=game; if(g!=null){ float f=Math.min(1f,l/joyR); if(f<0.12f){ g.inX=0; g.inZ=0; } else { float m=(f-0.12f)/0.88f; float nx=dx/Math.max(1f,l>joyR?joyR:l),nz=-dy/Math.max(1f,l>joyR?joyR:l); float nl=(float)Math.sqrt(nx*nx+nz*nz); if(nl>0.001f){ nx/=nl; nz/=nl; } g.inX=nx*m; g.inZ=nz*m; } } }
    void move(int id,float x,float y){
        Ptr p2=ptrs.get(id); if(p2==null) return; float dx=x-p2.lx,dy=y-p2.ly; if(Math.abs(x-p2.sx)+Math.abs(y-p2.sy)>u(12)) p2.moved=true; p2.lx=x;p2.ly=y; Game g=game;
        if(p2.kind==3&&p2.moved){ if(screen==S_ATLAS){ if(p2.panel==1) sL=Math.max(0,Math.min(mL,sL-dy)); else if(p2.panel==2) sR=Math.max(0,Math.min(mR,sR-dy)); } else scroll=Math.max(0,Math.min(scrollMax,scroll-dy)); }
        else if(p2.kind==5&&p2.moved&&p2.reg==null&&ptrs.size()==1){ atlasCx-=dx*mpp; atlasCz-=dy*mpp; }
        else if(p2.kind==0) moveJoy(x,y);
        else if(p2.kind==1&&g!=null){ if(g.command){ float s=0.075f; float c=(float)Math.cos(g.camYaw),sn=(float)Math.sin(g.camYaw); rend.panX+=(-c*dx*s)+(-sn*dy*s)*1f; rend.panZ+=(sn*dx*s)+(-c*dy*s)*1f; rend.panX=clampPan(rend.panX); rend.panZ=clampPan(rend.panZ); g.camYaw-=0; }
            else { g.camYaw-=dx*0.006f; rend.camPitch=Math.max(0.12f,Math.min(1.25f,rend.camPitch+dy*0.004f)); } }
    }
    /** Tap something in the 3D world: walk up to it and then talk / gather / enter / attack. */
    void worldTap(Game g,float x,float y){ synchronized(g){ final Game.Unit me=g.active; if(me==null||me.down||me.dead) return;
        float[] a=rend.screenToGround(x,y,me.y),b=rend.screenToGround(x,y,me.y+1.7f); if(a==null) return; if(b==null) b=a;
        Object[] pk=g.pickTap(a[0],a[1],b[0],b[1]); if(pk==null){ return; } int t=((Integer)pk[0]).intValue(); float tx=a[0],tz=a[1];
        if(t==4){ final Game.Unit f=(Game.Unit)pk[1]; tx=f.x; tz=f.z; showToast(g.af?"Focus "+f.name:"Auto-fight: "+f.name); g.startAutoFight(f); }
        else if(t==1){ final Game.Unit fu=(Game.Unit)pk[1]; final Folk.Npc n=g.folk.npcOf(fu); tx=fu.x; tz=fu.z; showToast("Talk to "+n.name); g.walkTo(fu.x,fu.z,fu,3.2f,()->{ World.Poi hp=g.folk.homeOf(n); if(hp==null) hp=g.world.nearestPoi(fu.x,fu.z,60f); if(hp==null){ showToast(n.name+": \""+n.greet+"\""); return; } hubPoi=hp; open(S_FOLK); }); }
        else if(t==5){ Game.Ev e=(Game.Ev)pk[1]; tx=e.x; tz=e.z; showToast("Heading to the merchant"); g.walkTo(e.x,e.z,null,4f,null); }
        else if(t==3){ final World.Feature f=(World.Feature)pk[1]; tx=f.x; tz=f.z; showToast("Gather"); g.walkTo(f.x,f.z,null,1.7f,()->{ g.gatherTarget=f; g.startGather(); }); }
        else { final World.Poi p=(World.Poi)pk[1]; tx=p.x; tz=p.z; showToast(p.name); g.walkTo(p.x,p.z,null,12f,()->{ World.Poi h=g.hub(); if(h!=null){ hubPoi=h; open(S_HUB); } else showToast(p.name+" - approach to deal with it"); }); }
        g.fx(2,tx,g.world.height(tx,tz),tz,0,0,1.6f,0.7f,0xffe080); } }
    float clampPan(float v){ return Math.max(-90,Math.min(90,v)); }
    void up(int id,float x,float y,boolean cancel){
        Ptr p2=ptrs.remove(id); if(p2==null) return; Game g=game;
        if(p2.kind==0){ joyOn=false; thumbX=thumbY=0; if(g!=null){ g.inX=0; g.inZ=0; } }
        else if(p2.kind==2&&p2.reg!=null){ Reg r=p2.reg; if(r.up!=null&&g!=null) synchronized(g){ r.up.run(); } if(!cancel&&!p2.moved&&r.click!=null&&r.r.contains(x,y)){ if(g!=null) synchronized(g){ r.click.run(); } else r.click.run(); } }
        else if(p2.kind==5){ if(!cancel&&!p2.moved){ if(p2.reg!=null&&p2.reg.click!=null&&p2.reg.r.contains(x,y)){ if(g!=null) synchronized(g){ p2.reg.click.run(); } } else if(p2.reg==null&&g!=null) synchronized(g){ atlasTap(g,x,y); } } }
        else if(p2.kind==3){ if(!cancel&&!p2.moved&&p2.reg!=null&&p2.reg.click!=null&&p2.reg.r.contains(x,y)){ if(g!=null) synchronized(g){ p2.reg.click.run(); } else p2.reg.click.run(); } }
        else if(p2.kind==1&&g!=null&&!g.command&&!p2.moved&&!cancel&&screen==S_NONE){ worldTap(g,x,y); }
        else if(p2.kind==1&&g!=null&&g.command&&!p2.moved&&!cancel){ synchronized(g){ float[] gp=rend.screenToGround(x,y,g.active.y); if(gp!=null){ Game.Unit t=g.unitAt(gp[0],gp[1],4.5f); if(t!=null&&t.kind==0&&g.roster.contains(t)){ g.setActive(t); showToast("Controlling "+t.name); g.fx(2,t.x,g.world.height(t.x,t.z),t.z,0,0,2f,0.8f,0x60ff90); } else if(t!=null&&t.kind!=2&&t.team==g.active.team){ g.fx(2,t.x,g.world.height(t.x,t.z),t.z,0,0,2f,0.8f,0x60ff90); } else if(t!=null){ g.commandAttack(t); showToast("Focus: "+t.name); } else { g.commandMove(gp[0],gp[1]); g.fx(2,gp[0],g.world.height(gp[0],gp[1]),gp[1],0,0,2f,0.8f,0x60ff90); } } } }
    }
}
