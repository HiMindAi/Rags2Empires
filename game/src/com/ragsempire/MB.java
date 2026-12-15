package com.ragsempire;
import java.nio.*;

/** Tiny low-poly mesh builder: flat-shaded triangles with baked sun lighting. Vertex = x y z r g b. */
final class MB {
    float[] v=new float[6*3*512]; int n=0; // floats used
    static final float LX,LY,LZ; static { float l=(float)Math.sqrt(0.45*0.45+0.8*0.8+0.35*0.35); LX=0.45f/l; LY=0.8f/l; LZ=0.35f/l; }
    void ensure(int add){ if(n+add>v.length){ float[] nv=new float[Math.max(v.length*2,n+add)]; System.arraycopy(v,0,nv,0,n); v=nv; } }
    void vert(float x,float y,float z,float r,float g,float b){ v[n++]=x;v[n++]=y;v[n++]=z;v[n++]=r;v[n++]=g;v[n++]=b; }
    /** triangle with normal oriented away from interior hint point (hx,hy,hz). */
    void tri(float ax,float ay,float az,float bx,float by,float bz,float cx,float cy,float cz,int col,float hx,float hy,float hz){
        ensure(18);
        float ux=bx-ax,uy=by-ay,uz=bz-az,wx=cx-ax,wy=cy-ay,wz=cz-az;
        float nx=uy*wz-uz*wy,ny=uz*wx-ux*wz,nz=ux*wy-uy*wx; float l=(float)Math.sqrt(nx*nx+ny*ny+nz*nz); if(l<1e-9f) return; nx/=l;ny/=l;nz/=l;
        float mx=(ax+bx+cx)/3-hx,my=(ay+by+cy)/3-hy,mz=(az+bz+cz)/3-hz; if(nx*mx+ny*my+nz*mz<0){ nx=-nx;ny=-ny;nz=-nz; }
        float sh=0.52f+0.48f*Math.max(0,nx*LX+ny*LY+nz*LZ);
        float r=((col>>16)&255)/255f*sh,g=((col>>8)&255)/255f*sh,b=(col&255)/255f*sh;
        vert(ax,ay,az,r,g,b); vert(bx,by,bz,r,g,b); vert(cx,cy,cz,r,g,b);
    }
    /** Draw a static model. Colour classes: 0 literal, 1 tinted by t1 (foliage/cloth), 2 tinted by t2 (stone). */
    void model(Models.Model mo,float x,float y,float z,float rot,float sx,float sy,float sz,int t1,int t2){
        if(mo==null) return; float c=(float)Math.cos(rot),s=(float)Math.sin(rot); float hx0=mo.cx*sx,hy0=mo.cy*sy,hz0=mo.cz*sz; float hx=x+hx0*c+hz0*s,hy=y+hy0,hz=z-hx0*s+hz0*c; float[] X=new float[3],Y=new float[3],Z=new float[3];
        for(int t=0;t<mo.n;t++){ for(int k=0;k<3;k++){ float lx=mo.p[t*9+k*3]*sx,ly=mo.p[t*9+k*3+1]*sy,lz=mo.p[t*9+k*3+2]*sz; X[k]=x+lx*c+lz*s; Y[k]=y+ly; Z[k]=z-lx*s+lz*c; }
            int col; int cl=mo.cls[t]; int rg=mo.rgb[t]; if(cl==0) col=rg; else { float mu=((rg>>16)&255)/127.5f; int base=cl==1?t1:t2; int r=Math.min(255,(int)(((base>>16)&255)*mu)),g=Math.min(255,(int)(((base>>8)&255)*mu)),b=Math.min(255,(int)((base&255)*mu)); col=(r<<16)|(g<<8)|b; }
            tri(X[0],Y[0],Z[0],X[1],Y[1],Z[1],X[2],Y[2],Z[2],col,hx,hy,hz); }
    }
    /** axis-aligned-in-local-frame box whose base centre is (cx,cy,cz), rotated by rot about Y. */
    void box(float cx,float cy,float cz,float sx,float sy,float sz,float rot,int col){
        float c=(float)Math.cos(rot),s=(float)Math.sin(rot); float[] X=new float[8],Y=new float[8],Z=new float[8];
        for(int i=0;i<8;i++){ float lx=((i&1)==0?-1:1)*sx/2, lz=((i&2)==0?-1:1)*sz/2, ly=(i&4)==0?0:sy; X[i]=cx+lx*c+lz*s; Z[i]=cz-lx*s+lz*c; Y[i]=cy+ly; }
        float hx=cx,hy=cy+sy/2,hz=cz; int[][] f={{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
        for(int[] q:f){ tri(X[q[0]],Y[q[0]],Z[q[0]],X[q[1]],Y[q[1]],Z[q[1]],X[q[2]],Y[q[2]],Z[q[2]],col,hx,hy,hz); tri(X[q[0]],Y[q[0]],Z[q[0]],X[q[2]],Y[q[2]],Z[q[2]],X[q[3]],Y[q[3]],Z[q[3]],col,hx,hy,hz); }
    }
    /** cone/pyramid with seg sides; base at y. */
    void cone(float cx,float cy,float cz,float r,float h,int seg,float rot,int col){
        float hx=cx,hy=cy+h*0.35f,hz=cz;
        for(int i=0;i<seg;i++){ float a0=rot+i*6.2832f/seg,a1=rot+(i+1)*6.2832f/seg;
            float x0=cx+(float)Math.cos(a0)*r,z0=cz+(float)Math.sin(a0)*r,x1=cx+(float)Math.cos(a1)*r,z1=cz+(float)Math.sin(a1)*r;
            tri(x0,cy,z0,x1,cy,z1,cx,cy+h,cz,col,hx,hy,hz); tri(x0,cy,z0,x1,cy,z1,cx,cy,cz,col,hx,hy,hz); }
    }
    /** rough ball: two cones glued at the equator with jitter, centre (cx,cy,cz). */
    void blob(float cx,float cy,float cz,float rx,float ry,float rz,int seg,int seed,int col){
        java.util.Random r=new java.util.Random(seed); float[] px=new float[seg],pz=new float[seg],py=new float[seg];
        for(int i=0;i<seg;i++){ float a=i*6.2832f/seg; float k=0.85f+0.3f*r.nextFloat(); px[i]=cx+(float)Math.cos(a)*rx*k; pz[i]=cz+(float)Math.sin(a)*rz*k; py[i]=cy+(r.nextFloat()-0.5f)*ry*0.3f; }
        for(int i=0;i<seg;i++){ int j=(i+1)%seg;
            tri(px[i],py[i],pz[i],px[j],py[j],pz[j],cx,cy+ry,cz,col,cx,cy,cz); tri(px[i],py[i],pz[i],px[j],py[j],pz[j],cx,cy-ry*0.8f,cz,col,cx,cy,cz); }
    }
    FloatBuffer buffer(){ FloatBuffer fb=ByteBuffer.allocateDirect(n*4).order(ByteOrder.nativeOrder()).asFloatBuffer(); fb.put(v,0,n); fb.position(0); return fb; }
    int verts(){ return n/6; }
}
