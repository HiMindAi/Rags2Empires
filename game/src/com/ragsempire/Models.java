package com.ragsempire;
import java.util.*;

/** Static low-poly models (Kenney CC0 kits) decoded from ModelData. Coordinates are normalised (see tools/build_models.py). */
final class Models {
    static final class Model { final float[] p; final byte[] cls; final int[] rgb; final int n; final float cx,cy,cz;
        Model(float[] p,byte[] cls,int[] rgb){ this.p=p; this.cls=cls; this.rgb=rgb; n=cls.length; float sx=0,sy=0,sz=0; for(int i=0;i<p.length;i+=3){ sx+=p[i]; sy+=p[i+1]; sz+=p[i+2]; } int c=Math.max(1,p.length/3); cx=sx/c; cy=sy/c; cz=sz/c; } }
    static final HashMap<String,Model> ALL=new HashMap<>();
    static Model get(String k){ return ALL.get(k); }
    /** variant lookup, e.g. get("tree",3) -> tree0..tree{n-1}; returns null when absent. */
    static Model pick(String base,int count,int seed){ return ALL.get(base+Math.floorMod(seed,count)); }
    static byte[] b64(String in){ int n=in.length(); int pad=in.endsWith("==")?2:in.endsWith("=")?1:0; byte[] o=new byte[n/4*3-pad]; int oi=0,acc=0,bits=0; for(int i=0;i<n;i++){ char c=in.charAt(i); int v=c>='A'&&c<='Z'?c-'A':c>='a'&&c<='z'?c-'a'+26:c>='0'&&c<='9'?c-'0'+52:c=='+'?62:c=='/'?63:-1; if(v<0) continue; acc=(acc<<6)|v; bits+=6; if(bits>=8){ bits-=8; if(oi<o.length) o[oi++]=(byte)((acc>>bits)&0xff); } } return o; }
    static {
        try{ StringBuilder sb=new StringBuilder(); for(String c:ModelData.B64) sb.append(c); byte[] z0=b64(sb.toString()); java.util.zip.Inflater inf=new java.util.zip.Inflater(); inf.setInput(z0); java.io.ByteArrayOutputStream bo=new java.io.ByteArrayOutputStream(z0.length*3); byte[] tmp=new byte[65536]; while(!inf.finished()){ int n=inf.inflate(tmp); if(n==0&&(inf.needsInput()||inf.needsDictionary())) break; bo.write(tmp,0,n); } byte[] d=bo.toByteArray(); int o=0;
            for(String name:ModelData.NAMES){ int nt=(d[o]&0xff)|((d[o+1]&0xff)<<8); o+=2; float[] p=new float[nt*9]; byte[] cls=new byte[nt]; int[] rgb=new int[nt];
                for(int t=0;t<nt;t++){ for(int k=0;k<9;k++){ p[t*9+k]=(short)((d[o]&0xff)|(d[o+1]<<8))/4000f; o+=2; } cls[t]=d[o++]; int r=d[o++]&0xff,g=d[o++]&0xff,b=d[o++]&0xff; rgb[t]=(r<<16)|(g<<8)|b; }
                ALL.put(name,new Model(p,cls,rgb)); }
        }catch(Throwable t){ ALL.clear(); }
    }
}
