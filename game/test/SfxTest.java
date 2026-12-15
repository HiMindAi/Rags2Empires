import com.ragsempire.*; import java.util.*;
public class SfxTest { public static void main(String[] a) throws Exception {
  Sfx.start(); Thread.sleep(300);
  for(int i=0;i<Sfx.N;i++){ Sfx.play(i); Thread.sleep(130); }
  for(int m=0;m<4;m++){ java.lang.reflect.Field f=Sfx.class.getDeclaredField("mood"); f.setAccessible(true); f.setInt(null,m); Random r=new Random(1); int[] st=new int[4]; float pk=0; double e=0; int n=0; for(int k=0;k<200;k++){ short[] c=Sfx.musicChunk(r,st,2205); for(short s:c){ pk=Math.max(pk,Math.abs(s)); e+=s*(double)s; n++; } } System.out.println("mood "+m+" peak="+pk+" rms="+(int)Math.sqrt(e/n)); }
  Game g=Game.newGame(5); for(int i=0;i<400;i++) g.update(0.05f); int tot=0; HashSet<Integer> kinds=new HashSet<>(); for(int i=0;i<3;i++){ g.hurt(null,g.active,1,0,false); } int[] q=g.drainSounds(); System.out.println("drain "+q.length+" first="+(q.length>0?q[0]:-1)+" again="+g.drainSounds().length);
  System.out.println("plays="+android.media.AudioTrack.plays+" written="+android.media.AudioTrack.written+" peak="+android.media.AudioTrack.peak);
  Sfx.stop(); } }
