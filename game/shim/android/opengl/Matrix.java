package android.opengl;
public class Matrix {
  public static void multiplyMM(float[] r,int ro,float[] a,int ao,float[] b,int bo){ if(r==a||r==b) throw new IllegalArgumentException("aliased multiplyMM"); for(int i=0;i<4;i++){ float b0=b[bo+i*4],b1=b[bo+i*4+1],b2=b[bo+i*4+2],b3=b[bo+i*4+3]; for(int j=0;j<4;j++) r[ro+i*4+j]=b0*a[ao+j]+b1*a[ao+4+j]+b2*a[ao+8+j]+b3*a[ao+12+j]; } }
  public static void multiplyMV(float[] r,int ro,float[] m,int mo,float[] v,int vo){ float x=v[vo],y=v[vo+1],z=v[vo+2],w=v[vo+3]; for(int i=0;i<4;i++) r[ro+i]=m[mo+i]*x+m[mo+4+i]*y+m[mo+8+i]*z+m[mo+12+i]*w; }
  public static void setIdentityM(float[] m,int o){ for(int i=0;i<16;i++) m[o+i]=0; for(int i=0;i<16;i+=5) m[o+i]=1; }
  public static void translateM(float[] m,int o,float x,float y,float z){ for(int i=0;i<4;i++) m[o+12+i]+=m[o+i]*x+m[o+4+i]*y+m[o+8+i]*z; }
  public static void scaleM(float[] m,int o,float x,float y,float z){ for(int i=0;i<4;i++){ m[o+i]*=x; m[o+4+i]*=y; m[o+8+i]*=z; } }
  public static void rotateM(float[] m,int mo,float a,float x,float y,float z){ float[] r=new float[16],t=new float[16]; setRotateM(r,0,a,x,y,z); multiplyMM(t,0,m,mo,r,0); System.arraycopy(t,0,m,mo,16); }
  public static void setRotateM(float[] m,int o,float a,float x,float y,float z){ m[o+3]=0;m[o+7]=0;m[o+11]=0;m[o+12]=0;m[o+13]=0;m[o+14]=0;m[o+15]=1; a*=(float)(Math.PI/180); float s=(float)Math.sin(a),c=(float)Math.cos(a); float l=(float)Math.sqrt(x*x+y*y+z*z); if(l>0){ x/=l;y/=l;z/=l; float nc=1-c,xy=x*y,yz=y*z,zx=z*x,xs=x*s,ys=y*s,zs=z*s; m[o]=x*x*nc+c; m[o+4]=xy*nc-zs; m[o+8]=zx*nc+ys; m[o+1]=xy*nc+zs; m[o+5]=y*y*nc+c; m[o+9]=yz*nc-xs; m[o+2]=zx*nc-ys; m[o+6]=yz*nc+xs; m[o+10]=z*z*nc+c; } }
  public static void perspectiveM(float[] m,int o,float fovy,float aspect,float n,float f){ float fl=1f/(float)Math.tan(fovy*Math.PI/360.0); float rl=1f/(n-f); for(int i=0;i<16;i++) m[o+i]=0; m[o]=fl/aspect; m[o+5]=fl; m[o+10]=(f+n)*rl; m[o+11]=-1; m[o+14]=2*f*n*rl; }
  public static void setLookAtM(float[] m,int o,float ex,float ey,float ez,float cx,float cy,float cz,float ux,float uy,float uz){ float fx=cx-ex,fy=cy-ey,fz=cz-ez; float rl=1f/(float)Math.sqrt(fx*fx+fy*fy+fz*fz); fx*=rl;fy*=rl;fz*=rl; float sx=fy*uz-fz*uy,sy=fz*ux-fx*uz,sz=fx*uy-fy*ux; float sl=1f/(float)Math.sqrt(sx*sx+sy*sy+sz*sz); sx*=sl;sy*=sl;sz*=sl; float tx=sy*fz-sz*fy,ty=sz*fx-sx*fz,tz=sx*fy-sy*fx;
    m[o]=sx;m[o+1]=tx;m[o+2]=-fx;m[o+3]=0;m[o+4]=sy;m[o+5]=ty;m[o+6]=-fy;m[o+7]=0;m[o+8]=sz;m[o+9]=tz;m[o+10]=-fz;m[o+11]=0;m[o+12]=0;m[o+13]=0;m[o+14]=0;m[o+15]=1; translateM(m,o,-ex,-ey,-ez); }
  public static boolean invertM(float[] mi,int oi,float[] m,int o){ double[][] a=new double[4][8]; for(int i=0;i<4;i++){ for(int j=0;j<4;j++) a[i][j]=m[o+j*4+i]; a[i][4+i]=1; }
    for(int c=0;c<4;c++){ int p=c; for(int r=c+1;r<4;r++) if(Math.abs(a[r][c])>Math.abs(a[p][c])) p=r; if(Math.abs(a[p][c])<1e-12) return false; double[] t=a[c];a[c]=a[p];a[p]=t; double d=a[c][c]; for(int j=0;j<8;j++) a[c][j]/=d; for(int r=0;r<4;r++) if(r!=c){ double f=a[r][c]; for(int j=0;j<8;j++) a[r][j]-=f*a[c][j]; } }
    for(int i=0;i<4;i++) for(int j=0;j<4;j++) mi[oi+j*4+i]=(float)a[i][4+j]; return true; }
}
