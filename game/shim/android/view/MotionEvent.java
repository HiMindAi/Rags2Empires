package android.view; public class MotionEvent { public static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3,ACTION_POINTER_DOWN=5,ACTION_POINTER_UP=6;
 public int act,idx,n=1; public int[] ids=new int[10]; public float[] xs=new float[10],ys=new float[10];
 public int getActionMasked(){return act;} public int getActionIndex(){return idx;} public int getPointerId(int i){return ids[i];} public float getX(int i){return xs[i];} public float getY(int i){return ys[i];} public int getPointerCount(){return n;} }
