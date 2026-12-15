import com.ragsempire.*;
public class Dist { public static void main(String[] a){ for(long seed: new long[]{123,77,5}){ World w=new World(seed); int[] c=new int[14]; int n=0; for(int i=-60;i<60;i++)for(int j=-60;j<60;j++){ float x=i*50f,z=j*50f; c[w.biome(x,z)]++; n++; }
 StringBuilder sb=new StringBuilder("seed "+seed+": "); for(int b=0;b<14;b++) sb.append(Terrain.NAME[b]+"="+(100*c[b]/n)+"% "); System.out.println(sb); } } }
