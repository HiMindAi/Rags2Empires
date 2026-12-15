package android.media;
public class AudioTrack { public static final int MODE_STATIC=0,MODE_STREAM=1; public static long written=0,plays=0; public static float peak=0; public static boolean nan=false;
 public AudioTrack(int a,int b,int c,int d,int e,int f){} public static int getMinBufferSize(int a,int b,int c){ return 4096; }
 public int write(short[] s,int o,int n){ written+=n; for(int i=0;i<n;i++){ float v=Math.abs(s[o+i]); if(v>peak) peak=v; } try{ Thread.sleep(0,1);}catch(Exception e){} return n; }
 public void play(){ plays++; } public void stop(){} public void release(){} public int reloadStaticData(){ return 0; } public int setStereoVolume(float a,float b){ return 0; } }
