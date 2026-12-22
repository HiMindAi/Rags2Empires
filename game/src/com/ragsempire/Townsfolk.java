package com.ragsempire;
import java.util.*;
import org.json.*;

/** Procedural residents: every town and village has townsfolk, and settlements the player builds attract more
 *  once they have the buildings each trade needs. Each resident carries a six-step quest chain built from a
 *  template (see Folk.Q ids "q~arch~slot~residentId"). */
public final class Townsfolk {
    public static final class Arch { public String id,title,reqs,voice; public int tier,group; public int[] pats; }
    // objective pattern: obj|base|label|ask
    static final String[] PAT={
        "K:WOLF:{n}|6|Wolf Cull|Slay {n} wolves","K:BANDIT:{n}|6|Road Bandits|Cut down {n} bandits","K:GOBLIN:{n}|8|Goblin Pests|Drive off {n} goblins","K:SKELETON:{n}|8|Restless Dead|Lay {n} skeletons to rest",
        "K:ORC:{n}|5|Orc Raiders|Slay {n} orcs","K:TROLL:{n}|2|Troll Trouble|Bring down {n} trolls","K:BEAR:{n}|3|Bear Menace|Hunt down {n} bears","H:{n}|4|Game for the Pot|Hunt {n} wild beasts",
        "F:{n}|6|Fresh Catch|Catch {n} fish","M:0:{n}|20|Food Run|Bring me {n} food","M:1:{n}|30|Timber Needed|Bring me {n} timber","M:2:{n}|25|Quarry Stone|Bring me {n} stone",
        "M:3:{n}|15|Iron Order|Bring me {n} iron","G:{n}|120|A Fair Donation|Spare {n} gold","S:{n}|15|Spellwork|Cast {n} Rune or Tech abilities","A:{n}|1|Arena Glory|Win {n} arena rounds",
        "N:{n}|2|Sea Raiders|Sink {n} ships","D:{n}|1|Deep Delve|Delve {n} ruins to the very bottom","V:RUIN|1|Scout the Ruin|Go and look at a ruin I have heard whispers of","V:FORT|1|Scout the Fort|Scout out a fort for me",
        "V:CAMP|1|Scout the Camp|Find an enemy camp and report back","C:1:{n}|1|Clear a Lair|Clear {n} monster lairs","C:0:{n}|1|Take a Stronghold|Conquer {n} strongholds","KB:{n}|1|Great Beast|Slay {n} great beasts or chieftains",
        "I:{n}|1|Quiet Work|Infiltrate {n} garrisons unseen","T:{n}|3|Far Roads|Walk through {n} different kinds of land","O:{n}|1|Hold Land|Hold {n} settlements","W:{n}|3|Craftwork|Craft {n} Runes or Techs",
        "K:DMAGE:{n}|3|Dark Mages|Slay {n} dark mages","K:WRAITH:{n}|3|Wraiths|Destroy {n} wraiths","K:WYVERN:{n}|1|Wyvern Hunt|Slay {n} wyverns","K:BARCHER:{n}|6|Bandit Archers|Take down {n} bandit archers","KA:{n}|20|Fight Back|Defeat {n} enemies"};
    // groups of classes allowed on the class-restricted step: 0 warriors, 1 archers, 2 casters, 3 rogues, 4 holy
    static final String[] GROUP={"1,13,5,7,17","2,9,14","3,16,10,6","4,18,15","5,8,11,14"};
    // id|Title|requirements (h homes, m market, k keep, w workshop, f forge, s sanctum, b barracks, a walls)|tier|group|voice|six patterns
    static final String[] ARCH_DATA={
        "baker|Baker|h1|0|0|The ovens are hot and the shelves are bare.|9,0,8,13,32,21",
        "tanner|Tanner|h1|0|1|Hides pay my rent, if anyone brings them.|7,6,0,5,23,32",
        "fishmonger|Fishmonger|h1m1|0|1|Salt, scales and a bad back. Still, the sea provides.|8,16,13,8,16,23",
        "miller|Miller|h1|0|0|The wheel turns whether I like it or not.|9,1,10,13,4,22",
        "weaver|Weaver|h1m1|0|3|Cloth sells. Cloth with a story sells better.|13,1,9,25,28,24",
        "potter|Potter|h1|0|0|Clay is patient. I am not.|11,2,13,25,3,17",
        "midwife|Midwife|h2|0|4|Every house in this place started with my hands.|7,13,3,14,29,26",
        "shepherd|Shepherd|h1|0|1|The flock does not count itself.|0,6,0,7,1,23",
        "woodcutter|Woodcutter|h1|0|0|The forest gives, the forest takes. Mostly it takes.|10,6,2,10,5,21",
        "mason|Stonemason|h2w1|1|0|A wall is a promise made of stone.|11,5,12,19,22,26",
        "smith|Journeyman Smith|h2f1|1|0|I am not a master yet. Help me become one.|12,4,12,17,23,22",
        "armorer|Armourer|h2f1b1|1|0|Every dent in a breastplate is a customer's story.|12,1,4,22,5,23",
        "fletcher|Fletcher|h2|1|1|Straight shafts, sharp heads, honest feathers.|7,31,10,31,30,21",
        "chandler|Chandler|h1m1|1|3|Tallow, wax and wicks. Light is a trade like any other.|13,9,2,18,3,25",
        "merchant|Wool Merchant|h2m1|1|3|Bales to move, roads to survive.|1,13,25,20,22,26",
        "spicer|Spice-Trader|h3m2|2|3|A pinch of pepper is worth a fortune, if it arrives.|16,13,25,1,15,26",
        "banker|Moneylender|h3m2|2|3|I lend coin. Others lend courage. We are not so different.|13,1,24,13,26,22",
        "alewife|Alewife|h2m1|1|0|The tap runs dry and the regulars grow restless.|9,0,8,15,1,32",
        "scribe|Scribe|h2k1|2|2|Ink, vellum and secrets. Mostly secrets.|14,18,13,27,28,17",
        "physician|Physician|h3s1|2|4|Fevers, fractures and the occasional curse.|7,3,13,14,29,5",
        "priest|Village Priest|h2s1|1|4|The flock needs a shepherd, and the shepherd needs a sword arm.|3,29,13,18,28,26",
        "alchemist|Alchemist|h3w1s1|2|2|Do not touch the green one. Or the blue one.|14,27,2,29,28,17",
        "scholar|Hedge-Scholar|h2k1|2|2|The books say there are things out there. The books are right.|18,17,14,27,29,23",
        "captain|Watch Captain|h3b1a1|2|0|My watch is thin and the nights are long.|1,4,32,22,5,26",
        "veteran|Old Veteran|h2b1|1|0|I have not held a sword in ten years. I remember how.|4,1,15,19,23,22",
        "hunter|Huntsman|h1|0|1|The deer are scarce and the wolves are bold.|7,6,0,7,23,30",
        "trapper|Trapper|h1|0|1|Snares, pits and patience.|0,6,7,25,5,30",
        "ferryman|Ferryman|h2|1|3|Rivers do not care who pays the toll.|8,16,1,25,16,23",
        "shipwright|Shipwright|h3m1w1|2|0|A ship is a hundred small decisions that float.|10,16,12,16,13,26",
        "jeweller|Jeweller|h3m2f1|2|3|Small things, large prices, longer memories.|13,24,12,21,24,17",
        "singer|Wandering Singer|h1m1|0|3|I have a song for every road. Help me find a new one.|15,25,8,20,25,15",
        "jester|Court Jester|h3k1m1|2|3|A fool sees what the wise are too proud to notice.|13,2,24,15,25,21",
        "noble|Minor Noble|h4k2|3|0|A name, a manor and far too many debts.|1,22,13,26,23,22",
        "beggar|Beggar|h1|0|3|Spare a coin? Or a favour? Favours last longer.|9,2,8,24,13,32",
        "reformed|Reformed Thief|h2|1|3|I used to take. Now I earn. It is harder.|24,1,24,13,24,22",
        "sexton|Sexton|h2s1|1|4|Some of my tenants refuse to stay put.|3,3,29,17,28,21",
        "cartwright|Cartwright|h2w1|1|0|Wheels, axles and bad roads.|10,1,25,19,5,26",
        "brewer|Brewer|h2m1|1|0|Barley, hops and a great deal of waiting.|9,1,8,15,32,21",
        "runewright|Rune-Wright|h3s2|3|2|The old marks are waking. Someone should be ready.|14,27,14,27,28,17",
        "techwright|Tech-Wright|h3w2|3|2|Gears, springs and stubborn physics.|12,27,11,27,28,17"};
    static final String[] FIRST={"Ada","Alric","Berta","Bram","Cora","Cedric","Dara","Doran","Edda","Emmet","Faye","Finn","Gwen","Garth","Hilda","Hugh","Ida","Ivo","Jory","Joan","Kara","Kell","Lena","Lorn","Mabel","Merrick","Nell","Nils","Orla","Osric","Petra","Piers","Rhea","Rolf","Sela","Soren","Tilda","Tobin","Una","Ulf","Vera","Wat","Wynn","Yara","Yorick","Zora"};
    static final String[] LAST={"Ashby","Barrow","Cooper","Dunmore","Eastwick","Fairweather","Greaves","Hallow","Ironside","Kettle","Lockwood","Marsh","Nightingale","Oakes","Pike","Quarrel","Redfern","Stone","Thatcher","Underhill","Vane","Wicker","Yarrow","Thorne","Brook","Fenwick","Gale","Holt","Ketch","Moss"};
    public static final ArrayList<Arch> ARCHS=new ArrayList<>(); static final HashMap<String,Arch> ABY=new HashMap<>();
    static final int SLOTS=6;
    static{ for(String s:ARCH_DATA){ String[] f=s.split("\\|"); Arch a=new Arch(); a.id=f[0]; a.title=f[1]; a.reqs=f[2]; a.tier=Integer.parseInt(f[3]); a.group=Integer.parseInt(f[4]); a.voice=f[5]; String[] p=f[6].split(","); a.pats=new int[p.length]; for(int i=0;i<p.length;i++) a.pats[i]=Integer.parseInt(p[i]); ARCHS.add(a); ABY.put(a.id,a); } }

    final Game g; final Folk fk;
    final HashMap<String,ArrayList<Folk.Npc>> byPoi=new HashMap<>(); final HashMap<String,Folk.Npc> byId=new HashMap<>(); final HashSet<String> persist=new HashSet<>(); final HashMap<String,Integer> counter=new HashMap<>();
    final HashMap<String,ArrayList<Folk.Q>> qcache=new HashMap<>(); float arrT=20f;
    Townsfolk(Game g,Folk fk){ this.g=g; this.fk=fk; }
    public static int total(){ return ARCHS.size()*SLOTS; }

    // ---------- buildings ----------
    /** levels: h m k w f s b a */
    public int[] levels(World.Poi p){ Game.Own o=g.owned.get(p.id); if(o!=null) return new int[]{o.homes,o.market,o.keep,o.workshop,o.forge,o.sanctum,o.barracks,o.walls}; if(p.type==World.T_TOWN) return new int[]{3,2,1,1,1,1,1,1}; if(p.type==World.T_VILLAGE) return new int[]{2,1,0,0,0,0,0,0}; return new int[8]; }
    static final String LET="hmkwfsba";
    public static boolean meets(Arch a,int[] lv){ String r=a.reqs; for(int i=0;i<r.length();i+=2){ int k=LET.indexOf(r.charAt(i)); int need=r.charAt(i+1)-'0'; if(k<0||lv[k]<need) return false; } return true; }
    public static String reqText(Arch a){ StringBuilder b=new StringBuilder(); String[] nm={"Homes","Market","Keep","Workshop","Forge","Sanctum","Barracks","Walls"}; for(int i=0;i<a.reqs.length();i+=2){ if(b.length()>0) b.append(", "); b.append(nm[LET.indexOf(a.reqs.charAt(i))]).append(' ').append(a.reqs.charAt(i+1)); } return b.toString(); }
    public int cap(World.Poi p){ Game.Own o=g.owned.get(p.id); if(o!=null) return Math.min(12,2+o.homes*2); return p.type==World.T_TOWN?5:3; }
    static boolean housed(World.Poi p){ return p.type==World.T_TOWN||p.type==World.T_VILLAGE; }

    // ---------- residents ----------
    Folk.Npc make(World.Poi p,int k,Arch a){ Folk.Npc n=new Folk.Npc(); n.id=p.id+"~"+k; n.arch=a.id; n.res=true; n.poi=p.id; int h=Math.abs((n.id+g.world.seed).hashCode()); n.name=FIRST[h%FIRST.length]+" "+LAST[(h/47)%LAST.length]; n.title=a.title; n.greet=a.voice; n.types=new int[0]; byId.put(n.id,n); return n; }
    public ArrayList<Folk.Npc> residentsAt(World.Poi p){ if(p==null||p.id==null) return new ArrayList<>(); ArrayList<Folk.Npc> l=byPoi.get(p.id); if(l!=null) return l; l=new ArrayList<>(); byPoi.put(p.id,l);
        if(housed(p)||g.owned.containsKey(p.id)){ int[] lv=levels(p); final long seed=g.world.seed; ArrayList<Arch> el=new ArrayList<>(); for(Arch a:ARCHS) if(meets(a,lv)) el.add(a); final String pid=p.id; for(int a1=1;a1<el.size();a1++){ Arch cur=el.get(a1); int ck=Math.abs((pid+cur.id+seed).hashCode()); int b1=a1-1; while(b1>=0&&Math.abs((pid+el.get(b1).id+seed).hashCode())>ck){ el.set(b1+1,el.get(b1)); b1--; } el.set(b1+1,cur); } int cap=cap(p),k=0; for(Arch a:el){ if(l.size()>=cap) break; if(Math.abs((pid+a.id+"x"+seed).hashCode())%100>=70) continue; l.add(make(p,k++,a)); } counter.put(p.id,k); }
        return l; }
    public Folk.Npc byId(String id){ Folk.Npc n=byId.get(id); if(n!=null) return n; int i=id.indexOf('~'); if(i<0) return null; World.Poi p=g.findPoi(id.substring(0,i)); if(p!=null) residentsAt(p); return byId.get(id); }
    public World.Poi homeOf(Folk.Npc n){ return g.findPoi(n.poi); }

    /** settlements you own draw new people when the right buildings stand */
    public void tick(float dt){ arrT-=dt; if(arrT>0f) return; arrT=20f; for(String id:new ArrayList<>(g.owned.keySet())){ World.Poi p=g.findPoi(id); if(p==null) continue; ArrayList<Folk.Npc> l=residentsAt(p); persist.add(id); if(l.size()>=cap(p)) continue; if(g.rng.nextFloat()>0.30f+0.04f*levels(p)[1]) continue;
            int[] lv=levels(p); ArrayList<Arch> el=new ArrayList<>(); for(Arch a:ARCHS){ if(!meets(a,lv)) continue; boolean have=false; for(Folk.Npc n:l) if(n.arch.equals(a.id)) have=true; if(!have) el.add(a); } if(el.isEmpty()) continue;
            Arch a=el.get(g.rng.nextInt(el.size())); int k=counter.containsKey(id)?counter.get(id):l.size(); counter.put(id,k+1); Folk.Npc n=make(p,k,a); l.add(n); g.say("A "+a.title.toLowerCase()+", "+n.name+", has moved into "+p.name+".");
            if(g.active!=null) g.snd(Sfx.FANFARE,g.active.x,g.active.z); } }

    // ---------- quests ----------
    public ArrayList<Folk.Q> questsOf(Folk.Npc n){ ArrayList<Folk.Q> l=qcache.get(n.id); if(l!=null) return l; l=new ArrayList<>(); Arch a=ABY.get(n.arch); if(a!=null) for(int s=0;s<SLOTS;s++) l.add(quest(a,s,n.id)); qcache.put(n.id,l); return l; }
    public Folk.Q lazyQ(String qid){ if(!qid.startsWith("q~")) return null; String[] f=qid.split("~",4); if(f.length<4) return null; Arch a=ABY.get(f[1]); if(a==null) return null; int s; try{ s=Integer.parseInt(f[2]); }catch(Exception e){ return null; } if(s<0||s>=SLOTS) return null; Folk.Q q=Folk.QBY.get(qid); if(q!=null) return q; return quest(a,s,f[3]); }
    Folk.Q quest(Arch a,int s,String resid){ String qid="q~"+a.id+"~"+s+"~"+resid; Folk.Q q=Folk.QBY.get(qid); if(q!=null) return q;
        World.Poi p=null; int i=resid.indexOf('~'); if(i>0) p=g.findPoi(resid.substring(0,i)); int lv=p==null?1:Math.max(1,p.level);
        String[] pt=PAT[a.pats[s]].split("\\|"); int base=Integer.parseInt(pt[1]); String obj=pt[0]; int n=Math.max(1,Math.round(base*(1f+0.2f*s)*(1f+0.08f*(lv-1)))); char t0=obj.charAt(0);
        if(obj.startsWith("T:")) n=Math.min(7,n); else if(obj.startsWith("D:")) n=Math.min(3,Math.max(1,s/2)); else if(obj.startsWith("C:0")||obj.startsWith("O:")) n=Math.min(3,Math.max(1,s/2)); else if(obj.startsWith("KB:")||obj.startsWith("I:")||obj.startsWith("N:")||obj.startsWith("A:")||obj.startsWith("C:1")) n=Math.min(4,Math.max(1,(s+1)/2)); else if(obj.startsWith("K:TROLL")||obj.startsWith("K:WYVERN")||obj.startsWith("K:DMAGE")||obj.startsWith("K:WRAITH")) n=Math.min(6,n); else if(obj.startsWith("S:")) n=Math.min(150,n); else if(obj.startsWith("W:")) n=Math.min(10,n);
        q=new Folk.Q(); q.id=qid; q.npc=resid; q.title=pt[2]+" ("+a.title+")"; q.minLv=1+s*3+a.tier+Math.max(0,(lv-1)/2); q.prev=s==0?null:"q~"+a.id+"~"+(s-1)+"~"+resid;
        q.who=Folk.WHO_ANY; q.whoArg=""; if(s==2){ q.who=Folk.WHO_PLAYER; } else if(s==4){ q.who=Folk.WHO_CLASS; q.whoArg=GROUP[a.group]; }
        q.objs=Folk.parseObjs(obj.replace("{n}",""+n));
        String[] rw={"g1 x1","g2 x2 p1","g3 x3 d2","g4 x4 i2","g5 x5 i3 p2","g7 x7 i4 t s"}; q.reward=rw[s];
        q.offer="'"+a.voice+" "+pt[3].replace("{n}",""+n)+(s==2?" Only you, as master of the household, will do.":s==4?" This one wants a trained hand.":"")+".' ";
        q.done=s==5?"'You have done more for this place than a crown ever did.'":s==3?"'That was above and beyond. Truly.'":"'Thank you. That is one worry less.'";
        Folk.QBY.put(qid,q); return q; }
    /** generic fork for the fourth task of every resident chain */
    public static String[] genericChoice(String qid){ if(!qid.startsWith("q~")) return null; String[] f=qid.split("~",4); if(f.length<4||!f[2].equals("3")) return null; return GEN; }
    static final String[] GEN={"","Do it the honourable way","D3","The job is done properly, and everyone hears of it.","Cut a corner and pocket the saving","G140,D-2","It works well enough. Nobody asks too closely."};

    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONObject pp=new JSONObject(); for(String id:persist){ ArrayList<Folk.Npc> l=byPoi.get(id); if(l==null) continue; JSONArray a=new JSONArray(); for(Folk.Npc n:l){ JSONArray r=new JSONArray(); r.put(n.id); r.put(n.arch); a.put(r); } pp.put(id,a); } o.put("res",pp); JSONObject c=new JSONObject(); for(String id:persist) if(counter.containsKey(id)) c.put(id,(int)counter.get(id)); o.put("cnt",c); }catch(Exception e){} return o; }
    public void load(JSONObject o){ if(o==null) return; try{ JSONObject pp=o.optJSONObject("res"); JSONObject c=o.optJSONObject("cnt"); if(pp!=null) for(Iterator<String> it=pp.keys();it.hasNext();){ String id=it.next(); World.Poi p=g.findPoi(id); if(p==null) continue; JSONArray a=pp.getJSONArray(id); ArrayList<Folk.Npc> l=new ArrayList<>(); for(int i=0;i<a.length();i++){ JSONArray r=a.getJSONArray(i); Arch ar=ABY.get(r.getString(1)); if(ar==null) continue; String rid=r.getString(0); int k=0; try{ k=Integer.parseInt(rid.substring(rid.indexOf('~')+1)); }catch(Exception e){} l.add(make(p,k,ar)); } byPoi.put(id,l); persist.add(id); if(c!=null&&c.has(id)) counter.put(id,c.getInt(id)); } }catch(Exception e){} }
}
