package com.ragsempire;
import android.graphics.*;
import java.util.*;

/** Generated image assets (assets/art/*.png). Every lookup is safe: a missing image returns null and callers fall back to the vector look. */
public final class Art {
    public interface Src { java.io.InputStream open(String path) throws java.io.IOException; }
    public static Src src;
    private static final HashMap<String,Bitmap> cache=new HashMap<>(); private static final HashSet<String> missing=new HashSet<>();
    private static final Rect sr=new Rect(); private static final RectF dr=new RectF(); private static final Path clip=new Path(); private static final Paint bp=new Paint(Paint.ANTI_ALIAS_FLAG);
    static { bp.setFilterBitmap(true); }
    private Art(){}
    public static synchronized Bitmap get(String name){
        if(src==null||name==null||missing.contains(name)) return null;
        Bitmap b=cache.get(name); if(b!=null) return b;
        try{ java.io.InputStream in=src.open("art/"+name+".png"); b=BitmapFactory.decodeStream(in); in.close(); }catch(Exception e){ b=null; }
        if(b==null||b.getWidth()<2){ missing.add(name); return null; } cache.put(name,b); return b; }
    public static boolean has(String name){ return get(name)!=null; }
    /** Cover-fit the image into the rect (crops, never stretches). Returns false when the art is missing. */
    public static boolean draw(Canvas c,String name,float x,float y,float w,float h,int alpha){
        Bitmap b=get(name); if(b==null||w<=0||h<=0) return false;
        float bw=b.getWidth(),bh=b.getHeight(),k=Math.max(w/bw,h/bh),vw=w/k,vh=h/k;
        sr.set((int)((bw-vw)/2),(int)((bh-vh)/2),(int)((bw+vw)/2),(int)((bh+vh)/2)); dr.set(x,y,x+w,y+h);
        bp.setAlpha(Math.max(0,Math.min(255,alpha))); c.drawBitmap(b,sr,dr,bp); return true; }
    /** Tile the image across a rect in square cells of the given size, shifted by the scroll offsets (for weather layers). */
    public static boolean drawTile(Canvas c,String name,float x,float y,float w,float h,float cell,float offX,float offY,int alpha){
        Bitmap b=get(name); if(b==null||cell<8||alpha<=0) return false; sr.set(0,0,b.getWidth(),b.getHeight()); bp.setAlpha(Math.min(255,alpha));
        float ox=((offX%cell)+cell)%cell,oy=((offY%cell)+cell)%cell;
        for(float yy=y-oy;yy<y+h;yy+=cell) for(float xx=x-ox;xx<x+w;xx+=cell){ dr.set(xx,yy,xx+cell,yy+cell); c.drawBitmap(b,sr,dr,bp); }
        return true; }
    /** Same, clipped to a rounded rectangle. */
    public static boolean drawRound(Canvas c,String name,float x,float y,float w,float h,float rad,int alpha){
        if(!has(name)) return false;
        c.save(); clip.reset(); dr.set(x,y,x+w,y+h); clip.addRoundRect(dr,rad,rad,Path.Direction.CW); c.clipPath(clip);
        boolean ok=draw(c,name,x,y,w,h,alpha); c.restore(); return ok; }
    public static String item(Item it){ if(it==null) return null; switch(it.slot){ case 0: return "weapon_"+Defs.WTYPE[Math.max(0,Math.min(Defs.WTYPE.length-1,it.wtype))].toLowerCase(Locale.ROOT); case 1: return "slot_helm"; case 2: return "slot_armor"; case 3: return "slot_boots"; default: return "slot_ring"; } }
    public static String skill(int id){ return "skill_"+id; }
    public static String foe(int type){ if(type<0||type>=Defs.FOE.length) return null; return "foe_"+Defs.FOE[type].name.toLowerCase(Locale.ROOT).replace(' ','_'); }
    public static String banner(int poiType){ switch(poiType){ case 0: return "banner_town"; case 1: return "banner_village"; case 2: return "banner_camp"; case 3: return "banner_ruin"; default: return "banner_fort"; } }
    public static String cls(String className){ return className==null?null:"cls_"+className.toLowerCase(Locale.ROOT).replace(' ','_'); }
}
