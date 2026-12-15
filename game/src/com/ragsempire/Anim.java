package com.ragsempire;
import java.util.*;

/** Animated rigid-part models (Kenney CC0 kits) decoded from AnimData. See tools/build_anim.py. */
final class Anim {
    static final int IDLE=0,WALK=1,RUN=2,ATTACK=3,DIE=4,ATTACK2=5,SHOOT=6,CAST=7,SIT=8,ATTACK2H=9,BLOCK=10,HIT=11;
    static final class Model {
        int nparts; int[] clipId,nf,durMs; boolean[] loop; float[][] verts; int[][] rgb; float[][][] pose; // pose[clip][frame][part*12+k]
        int clip(int id){ for(int i=0;i<clipId.length;i++) if(clipId[i]==id) return i; return -1; }
        boolean has(int id){ return clip(id)>=0; }
        float duration(int id){ int c=clip(id); return c<0?0.5f:durMs[c]/1000f; }
        boolean hasClip(int id){ return clip(id)>=0; }
        /** writes part matrices (column-major 4x4 per part) for a clip at phase 0..1 into out (size nparts*16). Returns false when the clip is missing. */
        boolean pose(int id,float phase,float[] out){
            int c=clip(id); if(c<0) return false; int n=nf[c]; float f; int i,j;
            if(loop[c]){ phase-=(float)Math.floor(phase); f=phase*n; i=(int)f; if(i>=n) i=n-1; j=(i+1)%n; }
            else { phase=Math.max(0f,Math.min(1f,phase)); f=phase*(n-1); i=(int)f; if(i>=n-1) i=n-1; j=Math.min(i+1,n-1); }
            float t=f-(int)f; float[] a=pose[c][i],b=pose[c][j];
            for(int p=0;p<nparts;p++){ int o=p*12,q=p*16;
                for(int r=0;r<3;r++) for(int k=0;k<4;k++){ float v=a[o+r*4+k]*(1-t)+b[o+r*4+k]*t; out[q+k*4+r]=v; }
                out[q+3]=0; out[q+7]=0; out[q+11]=0; out[q+15]=1; }
            return true; }
    }
    static final HashMap<String,Model> ALL=new HashMap<String,Model>();
    static final HashMap<String,float[]> HAND=new HashMap<String,float[]>();
    static final HashMap<String,String> ROLE=new HashMap<String,String>();
    static Model get(String k){ return ALL.get(k); }
    private static int u16(byte[] d,int o){ return (d[o]&0xff)|((d[o+1]&0xff)<<8); }
    private static int s16(byte[] d,int o){ return (short)((d[o]&0xff)|(d[o+1]<<8)); }
    static {
        try{ StringBuilder sb=new StringBuilder(); for(String c:AnimData.B64) sb.append(c); byte[] z=Models.b64(sb.toString()); java.util.zip.Inflater inf=new java.util.zip.Inflater(); inf.setInput(z); java.io.ByteArrayOutputStream bo=new java.io.ByteArrayOutputStream(z.length*4); byte[] tmp=new byte[65536]; while(!inf.finished()){ int n=inf.inflate(tmp); if(n==0&&(inf.needsInput()||inf.needsDictionary())) break; bo.write(tmp,0,n); } byte[] d=bo.toByteArray(); int o=0;
            for(String name:AnimData.NAMES){ int len=(d[o]&0xff)|((d[o+1]&0xff)<<8)|((d[o+2]&0xff)<<16)|((d[o+3]&0xff)<<24); o+=4; int end=o+len;
                Model m=new Model(); m.nparts=d[o++]&0xff; int nc=d[o++]&0xff; m.clipId=new int[nc]; m.nf=new int[nc]; m.durMs=new int[nc]; m.loop=new boolean[nc];
                for(int c=0;c<nc;c++){ m.clipId[c]=d[o++]&0xff; m.nf[c]=d[o++]&0xff; m.durMs[c]=u16(d,o); o+=2; m.loop[c]=d[o++]!=0; }
                m.verts=new float[m.nparts][]; m.rgb=new int[m.nparts][];
                for(int p=0;p<m.nparts;p++){ int nt=u16(d,o); o+=2; float[] v=new float[nt*9]; int[] col=new int[nt];
                    for(int t=0;t<nt;t++){ for(int k=0;k<9;k++){ v[t*9+k]=s16(d,o)/4000f; o+=2; } o++; col[t]=((d[o]&0xff)<<16)|((d[o+1]&0xff)<<8)|(d[o+2]&0xff); o+=3; }
                    m.verts[p]=v; m.rgb[p]=col; }
                m.pose=new float[nc][][];
                for(int c=0;c<nc;c++){ m.pose[c]=new float[m.nf[c]][m.nparts*12]; for(int f=0;f<m.nf[c];f++) for(int k=0;k<m.nparts*12;k++){ m.pose[c][f][k]=s16(d,o)/4000f; o+=2; } }
                if(o!=end) throw new RuntimeException("anim size "+name);
                ALL.put(name,m); }
            for(int i=0;i<AnimData.NAMES.length&&i<AnimData.HANDS.length;i++) { HAND.put(AnimData.NAMES[i],AnimData.HANDS[i]); if(i<AnimData.ROLES.length&&AnimData.ROLES[i].length()>0) ROLE.put(AnimData.NAMES[i],AnimData.ROLES[i]); }
        }catch(Throwable t){ ALL.clear(); }
    }
}
