package android.opengl; import java.nio.*; import java.util.*;
public class GLES20 {
  public static final int GL_LINK_STATUS=0x8B82,GL_COMPILE_STATUS=0x8B81,GL_TEXTURE_2D=0xDE1,GL_TEXTURE0=0x84C0,GL_TEXTURE_MIN_FILTER=0x2801,GL_TEXTURE_MAG_FILTER=0x2800,GL_TEXTURE_WRAP_S=0x2802,GL_TEXTURE_WRAP_T=0x2803,GL_LINEAR=0x2601,GL_LINEAR_MIPMAP_LINEAR=0x2703,GL_REPEAT=0x2901;
  public static int texturesAlive=0; public static boolean texUsed=false;
  public static void glGetProgramiv(int p,int n,int[] o,int off){ o[off]=1; } public static void glGetShaderiv(int s,int n,int[] o,int off){ o[off]=1; }
  public static void glGenTextures(int n,int[] t,int o){ for(int i=0;i<n;i++){ t[o+i]=nextId++; texturesAlive++; } } public static void glDeleteTextures(int n,int[] t,int o){ texturesAlive-=n; }
  public static void glBindTexture(int t,int id){ if(id!=0) texUsed=true; } public static void glTexParameteri(int t,int a,int b){} public static void glActiveTexture(int t){} public static void glUniform1i(int l,int v){} public static void glGenerateMipmap(int t){}

  public static final int GL_VERTEX_SHADER=0x8B31,GL_FRAGMENT_SHADER=0x8B30,GL_DEPTH_TEST=0xB71,GL_BLEND=0xBE2,GL_SRC_ALPHA=0x302,GL_ONE_MINUS_SRC_ALPHA=0x303,GL_ARRAY_BUFFER=0x8892,GL_FLOAT=0x1406,GL_STATIC_DRAW=0x88E4,GL_TRIANGLES=4,GL_COLOR_BUFFER_BIT=0x4000,GL_DEPTH_BUFFER_BIT=0x100;
  public static int draws=0; public static long verts=0; public static int buffersAlive=0; public static String problem=null; static int nextId=1; static int bound=0; static HashMap<Integer,Integer> size=new HashMap<>(); static boolean pos=false,col=false; static boolean program=false; static float[] mvp=new float[16];
  static void bad(String s){ if(problem==null) problem=s; }
  public static int glCreateShader(int t){ return nextId++; } public static void glShaderSource(int s,String src){} public static void glCompileShader(int s){} public static int glCreateProgram(){ return nextId++; } public static void glAttachShader(int p,int s){} public static void glLinkProgram(int p){}
  public static int glGetAttribLocation(int p,String n){ return n.equals("aPos")?0:1; } public static int glGetUniformLocation(int p,String n){ return nextId++; } public static void glEnable(int c){} public static void glBlendFunc(int a,int b){} public static void glUseProgram(int p){ program=true; } public static void glDepthMask(boolean b){}
  public static void glGenBuffers(int n,int[] b,int o){ for(int i=0;i<n;i++){ b[o+i]=nextId++; buffersAlive++; } }
  public static void glBindBuffer(int t,int b){ bound=b; } public static void glBufferData(int t,int bytes,Buffer d,int u){ if(bound==0){ bad("glBufferData with no bound buffer"); return; } FloatBuffer f=(FloatBuffer)d; if(f.capacity()*4!=bytes) bad("buffer size mismatch"); if(f.capacity()%6!=0) bad("buffer not multiple of 6 floats"); for(int i=0;i<f.capacity();i++){ float v=f.get(i); if(Float.isNaN(v)||Float.isInfinite(v)){ bad("NaN/Inf vertex data at "+i); break; } } size.put(bound,f.capacity()/6); }
  public static void glDeleteBuffers(int n,int[] b,int o){ for(int i=0;i<n;i++){ size.remove(b[o+i]); buffersAlive--; } }
  public static void glVertexAttribPointer(int i,int s,int t,boolean n,int stride,int off){ if(bound==0) bad("attrib pointer w/o buffer"); if(stride!=24) bad("stride"); if(i==0) pos=true; else col=true; } public static void glEnableVertexAttribArray(int i){}
  public static void glUniformMatrix4fv(int l,int c,boolean t,float[] v,int o){ for(int i=0;i<16;i++){ if(Float.isNaN(v[o+i])||Float.isInfinite(v[o+i])){ bad("NaN in MVP matrix"); break; } } }
  public static void glUniform4f(int l,float a,float b,float c,float d){ if(Float.isNaN(a+b+c+d)) bad("NaN tint"); } public static void glUniform3f(int l,float a,float b,float c){ if(Float.isNaN(a+b+c)) bad("NaN uniform3"); } public static void glUniform2f(int l,float a,float b){}
  public static void glDrawArrays(int m,int f,int c){ if(!program) bad("draw before useProgram"); Integer s=size.get(bound); if(s==null) bad("draw with unknown/unbound buffer"); else if(f+c>s) bad("draw count "+c+" exceeds buffer "+s); if(!pos||!col) bad("draw w/o attribs"); draws++; verts+=c; }
  public static void glClearColor(float r,float g,float b,float a){ if(Float.isNaN(r+g+b)) bad("NaN clear colour"); } public static void glClear(int m){} public static void glViewport(int x,int y,int w,int h){}
}
