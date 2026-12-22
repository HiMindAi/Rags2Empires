package com.ragsempire;
import java.util.*;
import org.json.*;

/** Unique named people, their quest chains and the companions who join when a chain is finished.
 *  Quests can be restricted to the player alone, to a particular companion, or to a class; everything else counts whoever you are playing. */
public final class Folk {
    final Game g;
    public Folk(Game g){ this.g=g; }

    // ---------- data ----------
    public static final class Npc { public String id,name,title,greet; public int[] types; public int rmin,rmax; public String hero; }
    public static final class Obj { public int type,arg,n; }
    public static final class Q { public String id,npc,title,offer,done,reward,whoArg=""; public int minLv,who; public String prev; public Obj[] objs; }
    public static final class Hero { public String id,name,title,blurb; public int cls,passive; public String weapon,personal; public int[][] runes,techs; }
    public static final int WHO_ANY=0,WHO_PLAYER=1,WHO_HERO=2,WHO_CLASS=3;
    public static final int K=0,KA=1,KB=2,V=3,C=4,M=5,GD=6,H=7,F=8,S=9,A=10,N=11,D=12,O=13,T=14,I=15,W=16;
    public static final int P_REGEN=1,P_VAMP=2,P_THORN=3,P_GOLD=4,P_XP=5,P_CRIT=6,P_WARD=7,P_MANA=8;
    public static final String[] PASSIVE={"","Stitching wounds: regenerates health constantly","Bloodthirst: heals from the damage dealt","Thorned hide: reflects part of the damage taken","Sticky fingers: every kill earns extra coin","Quick study: every kill earns extra experience","Deadly aim: deals much more damage","Iron discipline: takes much less damage","Deep wells: Rune mana returns faster"};
    static final String[] NPC_DATA={
        // id|name|title|ring min|ring max|types (T=town V=village)|greeting
        "pip|Pip|Prince of the Gutter|0|1|TV|Oi! Spare a thought for a prince of the gutter?",
        "brenna|Mother Brenna|Innkeeper|0|2|TV|Sit, sit. You look like you could use a bowl of something hot.",
        "aldric|Ser Aldric Thorne|Disgraced Knight|1|3|T|I was a knight once. Now I drink from a borrowed cup.",
        "vesna|Vesna Hollowmere|Hedge-Witch|1|4|V|The runes told me you'd come. They are rarely wrong, and never polite.",
        "oswin|Oswin Cogwright|Tinker-Master|1|4|T|Mind the springs! Everything in here is wound tight and eager to hurt someone.",
        "ketil|Ketil Longtongue|Skald|1|4|T|A song for the road? Or a coin for a better one?",
        "dagny|Dagny Ironhand|Shield-Maiden|2|5|TV|Strength settles every argument eventually. I prefer to settle them early.",
        "salla|Harbourmaster Salla|Keeper of the Tides|1|5|T|The sea gives and takes. Mostly she takes.",
        "gravedigger|Old Moss|Gravedigger|1|4|V|Shh. Some of my customers have not yet agreed to stay put.",
        "isolde|Lady Isolde of the March|Border Steward|2|5|T|Politics is war with better manners. Sit. Be careful what you agree to.",
        "nettle|Old Nettle|Beekeeper|0|3|V|Slow hands, slow steps, slow breath. The bees teach patience.",
        "tam|Tam the Drummer Boy|Boy with a Drum|0|2|V|I lost my brother in the woods. Please, will you help?",
        "theo|Theo Starwright|Astronomer|2|5|T|The sky is a ledger, and someone is moving the figures.",
        "maren|Sister Maren Vael|Wandering Cleric|1|4|T|Peace be on you. Peace is also what I will beat out of anything that disagrees.",
        "nadir|Nadir the Pale|Contract-Taker|2|5|V|You did not see me. We have not spoken. Now, listen.",
        "hob|Old Hob|Warden of the Wood|2|5|V|Tread softly, and leave the saplings be."
    };
    static final String[] HERO_DATA={
        // id|name|title|cls|passive|weapon|blurb|personal quest id
        "pip|Pip|Prince of Rags|0|4|Pip's Lucky Knife|A street urchin who knows every alley and every purse. Every kill earns him extra coin.|p_pip",
        "aldric|Ser Aldric Thorne|The Penitent Knight|13|7|Oathbreaker's Penance|A fallen knight seeking one last honourable fight. Takes much less damage.|p_aldric",
        "vesna|Vesna Hollowmere|Hedge-Witch|10|8|Thirteenth Rune Staff|A witch whose old magic runs deep. Rune mana returns faster.|p_vesna",
        "maren|Sister Maren Vael|Wandering Cleric|8|1|Mace of Quiet Mercy|A cleric who walks the roads tending the dying. Constantly regenerates health.|p_maren",
        "ketil|Ketil Longtongue|The Skald|12|5|Saga-Singer's Lyre|A bard who turns every battle into a verse. Every kill earns extra experience.|p_ketil",
        "dagny|Dagny Ironhand|Shield-Maiden|7|2|Ironhand's Cleaver|A fearless northern berserker. Heals from the damage she deals.|p_dagny",
        "nadir|Nadir the Pale|Contract-Taker|18|6|Pale Contract|A quiet professional with a long list of names. Deals much more damage.|p_nadir",
        "hob|Old Hob|Warden of the Wood|17|3|Hob's Thornstaff|A gruff forest warden. His hide reflects part of the damage he takes.|p_hob"
    };
    static final String[] QUEST_DATA={
        // id|npc|title|minLv|prev|who|objectives|reward|offer|done
        "pip1|pip|A Crust for Pip|1||player|M:0:15|g1 x1|A gap-toothed urchin who reminds you of yourself eyes your pack. 'Spare some food, mate? Fifteen portions feeds the whole gang. I'll remember it.'|He wolfs it down and grins. 'You're all right. You know what it's like out here.'",
        "pip2|pip|The Warm Cellar|2|pip1|player|O:1|g3 x2|'The gutter kids freeze every winter. If you ever hold a town of your own, find us a cellar. Just one.'|Pip stares at you. 'You really did it. A real roof.' He tries not to cry, and fails.",
        "pip3|pip|Crown of Rags|6|pip2|player|O:3;G:400|g8 x6 i3 hpip|'Three towns of your own, and four hundred in the purse for the gang's first honest year. Then take me with you. I know every back alley in the land.'|'A king of the gutter and a king of the throne.' Pip salutes sloppily. 'I'm yours.'",
        "bren1|brenna|Wolves at the Door|1||any|K:WOLF:6|g2 x2|'Grey thieves raid my smokehouse every night. Six of them dead and I'll feed you for a week.'|'Bless you. The smokehouse sleeps tonight.'",
        "bren2|brenna|The Larder Runs Dry|2|bren1|any|H:4|g2 x2 p3|'The winter stores are thin. Four good beasts from the wild would see the house through.'|She hangs the game and pats your arm. 'That will keep the pot full till spring.'",
        "bren3|brenna|A Fish Supper for the Fleet|3|bren2|any|F:8|g4 x3 i2|'A fleet comes into port hungry on market day. Eight fish by the evening bell would earn a good name for my kitchen.'|'Not a single guest left hungry! Take this, with my thanks.'",
        "ald1|aldric|Honour in the Dust|3||any|K:BANDIT:10|g4 x4|'Bandits strip the road and the king's men look away. Ten of them dead, and perhaps I will remember what a sword is for.'|He straightens his stooped back. 'It has been a long time since I was proud of anything.'",
        "ald2|aldric|The Black Banner|5|ald1|cls:13,1,5,17|KB:1|g6 x6 i3|'A warlord flies a black banner over the old fort. A knight's duty falls on a knight, a squire, a paladin or a warden. Slay him.'|'The banner burns. For the first time in years, I feel clean.'",
        "ald3|aldric|Oath of the Fallen|8|ald2|any|C:0:2|g8 x8 haldric|'Take two strongholds in a righteous war and I will kneel and swear to you the oath I once broke.'|He kneels, and the old words come back to him. 'My sword is yours, my liege.'",
        "ves1|vesna|Hex and Hollow|3||any|K:SKELETON:8|g3 x3 t1|'Something has stirred the old bones beneath the hollow. Break eight of them and I will teach you a little of what I know.'|She presses a scrap of vellum into your hand. 'Read it by candlelight. Not by moonlight. Never by moonlight.'",
        "ves2|vesna|Words of Power|5|ves1|any|S:15|g4 x5 t2|'Fifteen spells cast in anger or in craft. The runes only listen to those who use them.'|'They liked that. Runes can be flattered, you know.'",
        "ves3|vesna|The Cursed Grove|9|ves2|cls:3,16,10,6,14|K:WRAITH:2;S:20|g9 x9 hvesna|'Two wraiths haunt the grove and only a caster can unpick their binding. Burn them out and I shall walk with you.'|'The grove breathes easier. And so do I. Where do we go next?'",
        "osw1|oswin|Gears for the Gatehouse|4||any|M:3:20|g3 x3|'The gatehouse winch has seized. Twenty iron and I can rebuild it in a day.'|He hammers away, whistling. 'Good iron. Good as new.'",
        "osw2|oswin|Lightning in a Jar|6|osw1|player|K:DMAGE:3|g5 x5 t2|'Dark mages sling lightning like confetti. Bring me their staves, three of them, and I will bottle it for you.'|'Marvellous! Look at that coil! You are, if I may say so, a menace.'",
        "osw3|oswin|The Great Mainspring|10|osw2|any|W:3;M:3:60|g10 x10 i4|'The great clock of the keep needs a mainspring the size of a cart axle. Craft three Rune or Tech devices to prove you can wind it, and sixty iron to forge it.'|The great clock ticks for the first time in a century, and Oswin weeps openly.",
        "ket1|ketil|Songs for Silver|2||any|A:1|g3 x3|'A song needs a story. Win a round in the arena and I will sing it to every tavern on the road.'|'Oh, the verse writes itself!'",
        "ket2|ketil|Verses of Valour|5|ket1|any|KB:2|g5 x5|'Slay two great beasts, or two chieftains, and I shall name you in the next saga.'|'That is a ballad worth a hundred ale-houses.'",
        "ket3|ketil|The Saga of the Sea|9|ket2|player|N:3|g9 x9 hketil|'Sink three ships and let me sail with you to sing it. A skald must see his saga to sing it true.'|'The sea sings of you already, and I have the first verse.'",
        "dag1|dagny|Trial by Combat|4||any|K:ORC:12|g4 x4|'Twelve orcs. No tricks. No hiding. That is how the north tests a stranger.'|She slaps your shoulder, hard enough to bruise. 'You will do.'",
        "dag2|dagny|Blood and Iron|7|dag1|cls:7,13,1,5,17|K:TROLL:2|g7 x7 i3|'Two trolls fed on my father's steading. Only a front-line fighter should face them: a berserker, knight, squire, paladin or warden.'|'Their bones will make a fine fence. Ha!'",
        "dag3|dagny|Last Stand in the Deep|10|dag2|any|D:1|g10 x10 hdagny|'Delve to the bottom of the old ruin and come back alive. Then I will carry a shield for you.'|'You came back. The north will hear of this.'",
        "sal1|salla|Tide Tables|3||any|T:3|g3 x3|'Walk the shores, the forests and the heights, and tell me what the weather does in each. Three kinds of land.'|She scratches fresh marks into her charts. 'Good. That will save a ship or two.'",
        "sal2|salla|Pirates Off the Point|6|sal1|any|N:2|g6 x6|'Two pirate ships prey on my harbour. Sink them and I will name a quay after you.'|'Two less. The tide is kinder this week.'",
        "sal3|salla|The Drowned Hoard|10|sal2|player|N:5|g10 x10 i4|'Five more ships to the bottom, and I will tell you where the old pirate-king hid his hoard.'|'There. Where the rocks fork. Take what the sea has kept.'",
        "grv1|gravedigger|Restless Dead|3||any|K:SKELETON:10|g3 x3|'Ten of my customers would not stay in the ground. Put them back for me.'|'Rest well, rest well. I'll top up the soil.'",
        "grv2|gravedigger|The Pale Ladies|7|grv1|any|K:WRAITH:3|g7 x7 i3|'The pale ladies haunt the lower graves. Three of them dispelled, if you can do it.'|'They sleep now. I hope.'",
        "grv3|gravedigger|What the Barrow Keeps|10|grv2|player|D:2|g10 x10 t3|'Delve into the old barrow twice, and fetch back the thing that keeps waking the dead.'|He takes the thing in a cloth, and drops it into a deep, deep hole.",
        "iso1|isolde|A Seat at the Table|5||any|O:2|g5 x5|'Hold two settlements of your own and I will take your counsel seriously.'|'Welcome, then, to the game.'",
        "iso2|isolde|A Quiet Knife|7|iso1|player|I:2|g7 x7 i3|'There are two garrisons I would like quietly weakened. You will have been nowhere near.'|'Remarkable. And you were never here.'",
        "iso3|isolde|The Warden of the March|11|iso2|any|C:0:3;O:4|g12 x12 i4|'Take three more holdings, and hold four at once, and the March is yours to keep.'|She lays a ring on the table. 'The March is yours. Do not make me regret it.'",
        "net1|nettle|Honey for the Wounded|1||any|H:3|g1 x2 p2|'The bees will pay for wax and meat. Three beasts from the wild, and I will make you a salve.'|She dabs a salve onto your wounds. 'Better, no?'",
        "net2|nettle|The Long Walk|3|net1|any|T:4|g3 x3|'My hives sleep in four different kinds of land. Walk all four and tell me what blooms.'|'Heather, thistle and snow-clover. Lovely.'",
        "net3|nettle|The Standing Stones|6|net2|any|V:RUIN|g5 x5 i2|'There are old stones where the first bees swarmed. Visit them for me and bring back the quiet.'|'The old ones are pleased. They sent honey.'",
        "tam1|tam|My Brother's Drum|1||any|V:CAMP|g2 x2|'My brother took his drum to a camp in the hills and did not come back. Please go and look.'|Tam finds his brother's drum on your pack and weeps and laughs at once.",
        "tam2|tam|Bandits in the Reeds|3|tam1|any|K:BANDIT:8|g3 x3 i2|'The ones who took him are still out there. Eight of them, I counted.'|'Now no one will be stolen from again.'",
        "the1|theo|Charting the Heavens|6||any|V:RUIN;T:4|g5 x5|'Visit a ruin whose stones align with the stars, and chart four different lands on the way.'|He copies your notes in a fever. 'It matches! It matches!'",
        "the2|theo|Stone for the Observatory|8|the1|any|M:2:50|g7 x7|'Fifty stone for the observatory's footings. The heavens deserve a steady floor.'|The foundations are laid by dawn.",
        "the3|theo|The Star That Fell|12|the2|player|K:WYVERN:1;S:25|g12 x12 t4|'A star fell and woke a wyvern. Slay it and cast twenty-five spells to read the fallen metal.'|He reads the glowing metal, and gives you the first and most dangerous verse.",
        "mar1|maren|Salt and Prayer|3||any|K:SKELETON:6|g3 x3|'The graveyard bones are walking. Salt and steel, six of them, and a prayer.'|'Rest in peace, and stay there.'",
        "mar2|maren|The Plague Cart|6|mar1|any|M:0:40;G:200|g6 x6 d2|'A cart of the sick waits outside the walls. Forty food and two hundred gold for medicine and bread.'|She tends them for three days and nights. Then she comes to find you.",
        "mar3|maren|A Light in the Dark|9|mar2|cls:8,5,11|K:WRAITH:2|g9 x9 hmaren|'Two wraiths feed on the dying. Only a cleric, paladin or monk's light can break them. Do it, and I walk with you.'|'The dark flinches from you. I would walk with that kind of light.'",
        "nad1|nadir|The First Contract|5||player|I:1|g5 x5|'A small job, and a test. One garrison quietly weakened. Do not be seen.'|'Competent. I did not think you would be.'",
        "nad2|nadir|Eight Knives|7|nad1|any|K:BANDIT:8|g7 x7|'Eight bandits stole from the wrong people. Remove them.'|'Eight names crossed off. A pleasure.'",
        "nad3|nadir|The Third Contract|10|nad2|cls:4,18,15,12|I:3|g10 x10 hnadir|'Three infiltrations for a rogue, an assassin, a duelist or a bard, and I will join you. The contract is the last I will take alone.'|'Well. It seems we are partners now.'",
        "hob1|hob|Wolves and Wardens|4||any|K:WOLF:10|g4 x4|'The wolves are thin on food and thick on cheek. Ten of them gone before the lambs are dropped.'|'The forest is quieter now.'",
        "hob2|hob|The Bear Below the Hill|7|hob1|any|K:BEAR:3|g7 x7 i3|'Three great bears have made dens under the hill, close by the village. Please.'|'They will not be missed, though I wish they had listened.'",
        "hob3|hob|The Warden's Charge|10|hob2|any|K:WYVERN:1;T:5|g10 x10 hhob|'A wyvern roosts above the old road. Slay it, and cross five kinds of land. Then I will walk with you.'|'My old legs can walk again. I will come.'",
        // personal quests: only that companion can complete them, anywhere
        "p_pip|@pip|Pip's Reckoning|5||hero:Pip|KA:25|g8 x8 i4 s|'I want to prove I'm not a thief any more, boss. Let me take on twenty-five of them on my own.'|'Twenty-five. Not a single purse lifted. I might be getting the hang of this.'",
        "p_aldric|@aldric|A Knight's Penance|6||hero:Ser Aldric Thorne|C:0:1|g8 x8 i4 s|'Let me lead the assault on one stronghold with my own hand, so that I might earn my spurs again.'|'My spurs. I can feel them. Thank you.'",
        "p_vesna|@vesna|The Thirteenth Rune|6||hero:Vesna Hollowmere|S:30|g8 x8 i4 s|'Let me cast thirty spells, and the thirteenth rune will wake. The runes only listen when I do the work.'|The thirteenth rune glows, and she laughs like a young woman.",
        "p_maren|@maren|Mercy Unbound|6||hero:Sister Maren Vael|K:SKELETON:15|g8 x8 i4 s|'Let me lay fifteen of the walking dead to rest, for the sake of their families.'|'Peace. For them and a little for me.'",
        "p_ketil|@ketil|The Skald's Last Verse|6||hero:Ketil Longtongue|A:2|g8 x8 i4 s|'Let me win two arena rounds with my own voice and lyre, and the last verse will write itself.'|'It is a good verse. I think it is the best I have written.'",
        "p_dagny|@dagny|Blood Price|6||hero:Dagny Ironhand|KB:2|g8 x8 i4 s|'Two great beasts must pay for my father's death. Let me bring them down myself.'|She sheathes her cleaver. 'My father can rest.'",
        "p_nadir|@nadir|The Final Contract|6||hero:Nadir the Pale|I:3|g8 x8 i4 s|'One last contract. Three garrisons, no witnesses, and only my hand will do.'|'Now I am a man with no unfinished business. Strange.'",
        "p_hob|@hob|The Warden's Walk|6||hero:Old Hob|T:5|g8 x8 i4 s|'Let me walk five kinds of land myself, and see how the forest has changed.'|'It has changed. And it has not. Good.'"
    };
    public static final ArrayList<Npc> NPCS=new ArrayList<>(); public static final ArrayList<Q> QUESTS=new ArrayList<>(); public static final ArrayList<Hero> HEROES=new ArrayList<>();
    static final HashMap<String,Q> QBY=new HashMap<>(); static final HashMap<String,Npc> NBY=new HashMap<>(); static final HashMap<String,Hero> HBY=new HashMap<>();
    static int foeId(String s){ switch(s){ case "WOLF": return Defs.WOLF; case "BANDIT": return Defs.BANDIT; case "GOBLIN": return Defs.GOBLIN; case "SKELETON": return Defs.SKELETON; case "ORC": return Defs.ORC; case "TROLL": return Defs.TROLL; case "BEAR": return Defs.BEAR; case "BARCHER": return Defs.BARCHER; case "DMAGE": return Defs.DMAGE; case "WYVERN": return Defs.WYVERN; case "WRAITH": return Defs.WRAITH; default: return Defs.WOLF; } }
    static int typeOf(String s){ switch(s){ case "K": return K; case "KA": return KA; case "KB": return KB; case "V": return V; case "C": return C; case "M": return M; case "G": return GD; case "H": return H; case "F": return F; case "S": return S; case "A": return A; case "N": return N; case "D": return D; case "O": return O; case "T": return T; case "I": return I; default: return W; } }
    static {
        for(String s:NPC_DATA){ String[] f=s.split("\\|"); Npc n=new Npc(); n.id=f[0]; n.name=f[1]; n.title=f[2]; n.rmin=Integer.parseInt(f[3]); n.rmax=Integer.parseInt(f[4]); n.types=new int[f[5].length()]; for(int i=0;i<n.types.length;i++) n.types[i]=f[5].charAt(i)=='T'?World.T_TOWN:World.T_VILLAGE; n.greet=f[6]; NPCS.add(n); NBY.put(n.id,n); }
        for(String s:HERO_DATA){ String[] f=s.split("\\|"); Hero h=new Hero(); h.id=f[0]; h.name=f[1]; h.title=f[2]; h.cls=Integer.parseInt(f[3]); h.passive=Integer.parseInt(f[4]); h.weapon=f[5]; h.blurb=f[6]; h.personal=f[7]; HEROES.add(h); HBY.put(h.id,h); if(NBY.containsKey(h.id)) NBY.get(h.id).hero=h.id; }
        for(String s:QUEST_DATA){ String[] f=s.split("\\|"); Q q=new Q(); q.id=f[0]; q.npc=f[1]; q.title=f[2]; q.minLv=Integer.parseInt(f[3]); q.prev=f[4].isEmpty()?null:f[4];
            String w=f[5]; if(w.equals("player")) q.who=WHO_PLAYER; else if(w.startsWith("hero:")){ q.who=WHO_HERO; q.whoArg=w.substring(5); } else if(w.startsWith("cls:")){ q.who=WHO_CLASS; q.whoArg=w.substring(4); } else q.who=WHO_ANY;
            String[] os=f[6].split(";"); q.objs=new Obj[os.length]; for(int i=0;i<os.length;i++){ String[] p=os[i].split(":"); Obj o=new Obj(); o.type=typeOf(p[0]); if(o.type==K){ o.arg=foeId(p[1]); o.n=Integer.parseInt(p[2]); } else if(o.type==V){ o.arg=p[1].equals("RUIN")?World.T_RUIN:p[1].equals("CAMP")?World.T_CAMP:p[1].equals("FORT")?World.T_FORT:World.T_TOWN; o.n=1; } else if(o.type==C||o.type==M){ o.arg=Integer.parseInt(p[1]); o.n=Integer.parseInt(p[2]); } else { o.n=Integer.parseInt(p[1]); } q.objs[i]=o; }
            q.reward=f[7]; q.offer=f[8]; q.done=f[9]; QUESTS.add(q); QBY.put(q.id,q); }
    }
    // ---------- state ----------
    public static final class Active { public Q q; public int[] prog,last; public String tid; public float tx,tz; }
    public final LinkedHashMap<String,Active> act=new LinkedHashMap<>(); public final HashSet<String> done=new HashSet<>(),unlocked=new HashSet<>(),joined=new HashSet<>();
    final HashMap<String,World.Poi> homes=new HashMap<>(); float pollT;

    // ---------- placement ----------
    public World.Poi home(Npc n){ World.Poi p=homes.get(n.id); if(p!=null) return p; ArrayList<World.Poi> c=new ArrayList<>(); for(int rx=-n.rmax;rx<=n.rmax;rx++) for(int rz=-n.rmax;rz<=n.rmax;rz++){ int r=Math.max(Math.abs(rx),Math.abs(rz)); if(r<n.rmin||r>n.rmax) continue; World.Poi q=g.world.poiOfRegion(rx,rz); if(q==null||q.id==null) continue; boolean ok=false; for(int t:n.types) if(q.type==t) ok=true; if(ok) c.add(q); }
        if(c.isEmpty()){ p=g.world.nearestPoi(0,0,4000); } else { int best=Integer.MAX_VALUE; int start=Math.abs((int)((n.id.hashCode()*31L+g.world.seed)%c.size())); for(int k=0;k<c.size();k++){ World.Poi q=c.get((start+k)%c.size()); int cnt=0; for(World.Poi o:homes.values()) if(o==q) cnt++; if(cnt<best){ best=cnt; p=q; if(cnt==0) break; } } }
        if(p!=null) homes.put(n.id,p); return p; }
    public ArrayList<Npc> npcsAt(World.Poi p){ ArrayList<Npc> l=new ArrayList<>(); if(p==null) return l; for(Npc n:NPCS){ if(n.hero!=null&&joined.contains(n.hero)) continue; if(home(n)==p||(home(n)!=null&&home(n).id.equals(p.id))) l.add(n); } return l; }
    /** something here is ready: a quest to turn in or accept, or a companion to invite */
    public boolean attention(World.Poi p){ for(Npc n:npcsAt(p)){ for(Q q:QUESTS){ if(!q.npc.equals(n.id)) continue; Active a=act.get(q.id); if(a!=null&&complete(a)) return true; if(state(q)==0&&acceptBlock(q)==null) return true; } if(n.hero!=null&&canAsk(HBY.get(n.hero))) return true; } return false; }
    public World.Poi poiById(String id){ return g.findPoi(id); }
    // ---------- eligibility ----------
    public boolean classOk(String list,int cls){ for(String s:list.split(",")) if(Integer.parseInt(s.trim())==cls) return true; return false; }
    public boolean eligible(Q q){ Game.Unit a=g.active; if(a==null||a.dead||a.down) return false; switch(q.who){ case WHO_PLAYER: return !g.roster.isEmpty()&&a==g.roster.get(0); case WHO_HERO: return a.name.equals(q.whoArg); case WHO_CLASS: return classOk(q.whoArg,a.cls); default: return true; } }
    public String whoText(Q q){ switch(q.who){ case WHO_PLAYER: return "Player only"; case WHO_HERO: return q.whoArg+" only"; case WHO_CLASS: { StringBuilder b=new StringBuilder(); for(String s:q.whoArg.split(",")){ if(b.length()>0) b.append("/"); b.append(Defs.CLASS[Integer.parseInt(s.trim())].name); } return "Class: "+b; } default: return "Anyone in your party"; } }
    String partyBlock(Q q){ if(q.who==WHO_HERO){ for(Game.Unit h:g.roster) if(h.name.equals(q.whoArg)) return null; return q.whoArg+" must be in your party"; } if(q.who==WHO_CLASS){ for(Game.Unit h:g.roster) if(classOk(q.whoArg,h.cls)) return null; return "Needs a "+whoText(q).substring(7).replace("/"," or ")+" in your party"; } return null; }
    // ---------- quest flow ----------
    public int state(Q q){ return done.contains(q.id)?2:act.containsKey(q.id)?1:0; }
    public String acceptBlock(Q q){ if(state(q)!=0) return "Already "+(state(q)==2?"done":"under way"); if(q.prev!=null&&!done.contains(q.prev)) return "Finish the earlier task first"; if(g.active==null||g.active.level<q.minLv) return "Needs level "+q.minLv; if(act.size()>=8) return "Your journal is full (8)"; if(q.npc.startsWith("@")&&!joinedHero(q.npc.substring(1))) return "Companion not with you"; return partyBlock(q); }
    boolean joinedHero(String id){ Hero h=HBY.get(id); if(h==null) return false; for(Game.Unit u:g.roster) if(u.name.equals(h.name)) return true; return false; }
    public boolean accept(Q q){ if(acceptBlock(q)!=null) return false; Active a=new Active(); a.q=q; a.prog=new int[q.objs.length]; a.last=new int[q.objs.length]; for(int i=0;i<q.objs.length;i++){ a.last[i]=stat(q.objs[i]); if(q.objs[i].type==V){ pickTarget(a,i); } } act.put(q.id,a); g.say("Quest: "+q.title+(q.who!=WHO_ANY?" ("+whoText(q)+")":"")); g.snd(Sfx.CLICK,g.active.x,g.active.z); return true; }
    void pickTarget(Active a,int i){ Obj o=a.q.objs[i]; Npc n=NBY.get(a.q.npc.startsWith("@")?a.q.npc.substring(1):a.q.npc); World.Poi h=n==null?null:home(n); float ox=h!=null?h.x:g.active.x,oz=h!=null?h.z:g.active.z; if(a.q.npc.startsWith("@")){ ox=g.active.x; oz=g.active.z; } int crx=World.floorDiv(ox,World.REG),crz=World.floorDiv(oz,World.REG); ArrayList<World.Poi> c=new ArrayList<>(),far=new ArrayList<>();
        for(int dx=-6;dx<=6;dx++) for(int dz=-6;dz<=6;dz++){ World.Poi q=g.world.poiOfRegion(crx+dx,crz+dz); if(q==null||q.id==null||q.type!=o.arg) continue; float d=(float)Math.hypot(q.x-ox,q.z-oz); if(d>=100f&&d<=900f) c.add(q); else if(d>=100f) far.add(q); }
        if(c.isEmpty()) c=far; if(c.isEmpty()){ World.Poi q=g.world.nearestPoi(ox,oz,3000); if(q!=null) c.add(q); } if(c.isEmpty()) return; World.Poi t=c.get(Math.abs(a.q.id.hashCode()%c.size())); a.tid=t.id; a.tx=t.x; a.tz=t.z; }
    public boolean abandon(String id){ return act.remove(id)!=null; }
    int stat(Obj o){ switch(o.type){ case H: return g.hunted; case F: return g.fished; case A: return g.arenaWins; case N: return g.sea.shipsSunk; case D: return g.delves; default: return 0; } }
    int have(Obj o){ switch(o.type){ case M: return (int)g.mat[o.arg]; case GD: return g.gold; case O: return g.owned.size(); default: return 0; } }
    public int progress(Active a,int i){ Obj o=a.q.objs[i]; if(o.type==M||o.type==GD||o.type==O) return Math.min(o.n,have(o)); return Math.min(o.n,a.prog[i]); }
    public boolean complete(Active a){ for(int i=0;i<a.q.objs.length;i++) if(progress(a,i)<a.q.objs[i].n) return false; return true; }
    public String objLine(Active a,int i){ Obj o=a.q.objs[i]; String s; switch(o.type){ case K: s="Slay "+o.n+" "+Defs.FOE[o.arg].name+"s"; break; case KA: s="Defeat "+o.n+" enemies"; break; case KB: s="Slay "+o.n+" great beast"+(o.n>1?"s":"")+" or chieftain"+(o.n>1?"s":""); break; case V: { World.Poi t=a.tid==null?null:poiById(a.tid); s="Reach "+(t!=null?t.name:"the "+World.TYPE_NAME[o.arg].toLowerCase())+(t!=null?" "+where(t.x,t.z):""); break; } case C: s=(o.arg==1?"Clear ":"Conquer ")+o.n+(o.arg==1?" lair":" stronghold")+(o.n>1?"s":""); break; case M: s="Bring "+o.n+" "+Game.MAT_NAME[o.arg].toLowerCase(); break; case GD: s="Pay "+o.n+" gold"; break; case H: s="Hunt "+o.n+" wild beasts"; break; case F: s="Catch "+o.n+" fish"; break; case S: s="Cast "+o.n+" Rune or Tech abilities"; break; case A: s="Win "+o.n+" arena round"+(o.n>1?"s":""); break; case N: s="Sink "+o.n+" ships"; break; case D: s="Delve "+o.n+" ruin"+(o.n>1?"s":"")+" to the bottom"; break; case O: s="Hold "+o.n+" settlement"+(o.n>1?"s":""); break; case T: s="Walk through "+o.n+" different kinds of land"; break; case I: s="Infiltrate "+o.n+" garrison"+(o.n>1?"s":""); break; default: s="Craft "+o.n+" Rune or Tech devices"; }
        return s+" ("+progress(a,i)+"/"+o.n+")"; }
    String where(float x,float z){ float dx=x-g.active.x,dz=z-g.active.z; float d=(float)Math.sqrt(dx*dx+dz*dz); String[] c={"E","NE","N","NW","W","SW","S","SE"}; int k=(int)Math.round(Math.atan2(-dz,dx)/(Math.PI/4)); k=((k%8)+8)%8; return "— "+(int)d+" m "+c[k]; }
    public String trackLine(){ for(Active a:act.values()){ for(int i=0;i<a.q.objs.length;i++) if(progress(a,i)<a.q.objs[i].n) return a.q.title+": "+objLine(a,i); return a.q.title+": return to turn it in"; } return ""; }
    public int rewardGold(Q q,int lv){ for(String t:q.reward.split(" ")) if(t.startsWith("g")&&t.length()>1&&Character.isDigit(t.charAt(1))) return Integer.parseInt(t.substring(1))*(40+10*lv); return 0; }
    public String rewardText(Q q){ StringBuilder b=new StringBuilder(); int lv=g.active==null?1:g.active.level; for(String t:q.reward.split(" ")){ char c=t.charAt(0); String r=null; if(c=='g'&&t.length()>1) r=rewardGold(q,lv)+" gold"; else if(c=='x') r=Integer.parseInt(t.substring(1))*(20+8*lv)+" xp"; else if(c=='i') r=(Integer.parseInt(t.substring(1))>=4?"epic":"fine")+" gear"; else if(c=='m') r=t.substring(1).split(":")[1]+" "+Game.MAT_NAME[Integer.parseInt(t.substring(1).split(":")[0])].toLowerCase(); else if(c=='t') r="a Rune/Tech tome"; else if(c=='s'&&t.length()==1) r="a skill point"; else if(c=='p') r=t.substring(1)+" potions"; else if(c=='h'){ Hero h=HBY.get(t.substring(1)); if(h!=null) r=h.name+" will join you"; } else if(c=='d') r="honour"; if(r!=null){ if(b.length()>0) b.append(", "); b.append(r); } } return b.toString(); }
    public boolean turnIn(String id){ Active a=act.get(id); if(a==null||!complete(a)) return false; Q q=a.q; for(Obj o:q.objs){ if(o.type==M) g.mat[o.arg]=Math.max(0,g.mat[o.arg]-o.n); else if(o.type==GD) g.gold-=o.n; }
        act.remove(id); done.add(id); int lv=g.active.level; Game.Unit who=g.active;
        for(String t:q.reward.split(" ")){ char c=t.charAt(0); try{ if(c=='g'&&t.length()>1) g.gold+=rewardGold(q,lv); else if(c=='x') g.addXpPublic(who,(long)Integer.parseInt(t.substring(1))*(20+8*lv)); else if(c=='i'){ g.giveItem(Item.gen(g.rng,lv+2,g.rng.nextInt(5),Integer.parseInt(t.substring(1)))); } else if(c=='m'){ String[] p=t.substring(1).split(":"); g.mat[Integer.parseInt(p[0])]+=Integer.parseInt(p[1]); } else if(c=='t') g.lore.grantTome(Math.min(4,1+lv/8),"tome"); else if(c=='s'&&t.length()==1) g.awardSkillPoint(who,"quest: "+q.title); else if(c=='p') g.potions+=Integer.parseInt(t.substring(1)); else if(c=='h'){ unlocked.add(t.substring(1)); } else if(c=='d') g.deed(Integer.parseInt(t.substring(1)),"Kept a promise"); }catch(Exception e){} }
        g.fx(1,who.x,who.y,who.z,0,0,5f,1.4f,0xffd040); g.snd(Sfx.FANFARE,who.x,who.y); g.say("Quest complete: "+q.title+"! "+q.done); return true; }
    // ---------- heroes ----------
    public boolean canAsk(Hero h){ return unlocked.contains(h.id)&&!joined.contains(h.id); }
    public String joinBlock(Hero h){ if(!canAsk(h)) return "Not ready"; if(g.roster.size()>=8) return "Your roster is full"; return null; }
    public boolean join(Hero h){ if(joinBlock(h)!=null) return false; int lv=5; for(Game.Unit u:g.roster) lv=Math.max(lv,u.level-1); Game.Unit u=g.makeHero(h.name,h.cls,lv); u.uniq=h.passive; u.x=g.active.x+1; u.z=g.active.z+1; u.y=g.world.height(u.x,u.z);
        Item w=null; for(int i=0;i<80;i++){ w=Item.gen(g.rng,lv+6,0,5); if(w.wtype==Defs.CLASS[h.cls].pref) break; } w.name=h.weapon; w.rarity=5; w.power*=1.2f; w.value*=3; u.gear[0]=w; u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp;
        gearRelics(u,h); g.roster.add(u); g.addToTeam(g.active.team,u); g.addUnit(u); joined.add(h.id); g.say(h.name+", "+h.title+", joins your company! "+PASSIVE[h.passive]+"."); g.snd(Sfx.FANFARE,g.active.x,g.active.z); g.fx(1,u.x,u.y,u.z,0,0,5f,1.4f,0xffd040); return true; }
    void gearRelics(Game.Unit u,Hero h){ int[][] r,t; switch(h.id){ case "pip": r=new int[][]{}; t=new int[][]{{1,2},{7,2}}; break; case "aldric": r=new int[][]{{10,3},{3,2}}; t=new int[][]{}; break; case "vesna": r=new int[][]{{5,4},{15,3},{19,3},{7,2}}; t=new int[][]{}; break; case "maren": r=new int[][]{{4,4},{12,3},{10,2}}; t=new int[][]{}; break; case "ketil": r=new int[][]{{2,2},{12,2}}; t=new int[][]{{1,2}}; break; case "dagny": r=new int[][]{{15,3},{0,2}}; t=new int[][]{}; break; case "nadir": r=new int[][]{{5,3}}; t=new int[][]{{8,3},{7,2}}; break; default: r=new int[][]{{18,3},{3,2}}; t=new int[][]{}; }
        for(int[] x:r) g.lore.equip(u,g.lore.give(0,x[0],x[1]),-1); for(int[] x:t) g.lore.equip(u,g.lore.give(1,x[0],x[1]),-1); }
    // ---------- passives ----------
    boolean anyPassive(int p){ for(Game.Unit u:g.roster) if(u.uniq==p&&!u.dead&&!u.down) return true; return false; }
    /** applied to every hit: bonus and mitigation, plus bloodthirst and thorns */
    public float hit(Game.Unit src,Game.Unit t,float dmg){ if(dmg<=0f) return dmg; if(src!=null&&src.kind==0){ if(src.uniq==P_CRIT) dmg*=1.25f; if(src.uniq==P_VAMP&&t.kind==2){ src.hp=Math.min(src.maxhp,src.hp+dmg*0.08f); } }
        if(t!=null&&t.kind==0){ if(t.uniq==P_WARD) dmg*=0.78f; if(t.uniq==P_THORN&&src!=null&&src.kind==2&&!src.dead&&src!=t){ src.hp-=dmg*0.15f; if(src.hp<1f) src.hp=1f; } } return dmg; }
    public float manaMul(Game.Unit u){ return u!=null&&u.uniq==P_MANA?1.6f:1f; }
    // ---------- events ----------
    public void onKill(Game.Unit killer,Game.Unit t){ if(g.active==null) return; if(anyPassive(P_GOLD)) g.gold+=Math.max(1,Math.round((2+t.level*1.5f)*0.5f)); if(anyPassive(P_XP)) g.addXpPublic(g.active,(long)Math.max(1,t.level*2));
        if(act.isEmpty()||Game.dist2xz(g.active.x,g.active.z,t.x,t.z)>90f*90f) return; for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; boolean hit=(o.type==K&&t.cls==o.arg)||o.type==KA||(o.type==KB&&t.boss); if(hit&&a.prog[i]<o.n) bump(a,i,1); } } }
    public void onConquer(boolean lair){ for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; if(o.type==C&&(o.arg==0||lair)&&a.prog[i]<o.n) bump(a,i,1); } } }
    public void onCast(Game.Unit u){ if(u!=g.active) return; counter(S); } public void onCraft(){ counter(W); } public void onInfil(){ counter(I); }
    public void onTerrain(int nb){ for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; if(o.type!=T||a.prog[i]>=o.n) continue; int bit=1<<nb; if((a.last[i]&bit)==0){ a.last[i]|=bit; bump(a,i,1); } } } }
    void counter(int type){ for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++) if(a.q.objs[i].type==type&&a.prog[i]<a.q.objs[i].n) bump(a,i,1); } }
    void bump(Active a,int i,int n){ a.prog[i]=Math.min(a.q.objs[i].n,a.prog[i]+n); if(complete(a)) g.say(a.q.title+": ready to turn in!"); else if(a.prog[i]>=a.q.objs[i].n||a.prog[i]%3==0) g.say(a.q.title+": "+objLine(a,i)); }
    /** polled twice a second: stat deltas, destinations, regeneration */
    public void tick(float dt){ if(g.active==null) return; for(Game.Unit u:g.roster){ if(u.uniq==P_REGEN&&!u.dead&&!u.down&&u.hp<u.maxhp) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*0.012f*dt); }
        pollT-=dt; if(pollT>0f) return; pollT=0.5f; for(Active a:new ArrayList<>(act.values())){ boolean el=eligible(a.q); for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; int t=o.type; if(t==H||t==F||t==A||t==N||t==D){ int s=stat(o); if(el&&s>a.last[i]&&a.prog[i]<o.n) bump(a,i,s-a.last[i]); a.last[i]=s; } else if(t==V&&el&&a.tid!=null&&a.prog[i]<o.n&&Game.dist2xz(g.active.x,g.active.z,a.tx,a.tz)<30f*30f) bump(a,i,1); } } }
    // ---------- save ----------
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ o.put("done",new JSONArray(done)); o.put("unl",new JSONArray(unlocked)); o.put("join",new JSONArray(joined)); JSONArray aa=new JSONArray(); for(Active a:act.values()){ JSONObject j=new JSONObject(); j.put("id",a.q.id); j.put("p",new JSONArray(a.prog)); j.put("l",new JSONArray(a.last)); if(a.tid!=null){ j.put("t",a.tid); j.put("x",(double)a.tx); j.put("z",(double)a.tz); } aa.put(j); } o.put("act",aa); }catch(Exception e){} return o; }
    public void load(JSONObject o){ done.clear(); unlocked.clear(); joined.clear(); act.clear(); if(o==null) return; try{ JSONArray d=o.optJSONArray("done"); if(d!=null) for(int i=0;i<d.length();i++) done.add(d.getString(i)); d=o.optJSONArray("unl"); if(d!=null) for(int i=0;i<d.length();i++) unlocked.add(d.getString(i)); d=o.optJSONArray("join"); if(d!=null) for(int i=0;i<d.length();i++) joined.add(d.getString(i));
        JSONArray aa=o.optJSONArray("act"); if(aa!=null) for(int i=0;i<aa.length();i++){ JSONObject j=aa.getJSONObject(i); Q q=QBY.get(j.getString("id")); if(q==null) continue; Active a=new Active(); a.q=q; a.prog=new int[q.objs.length]; a.last=new int[q.objs.length]; JSONArray p=j.optJSONArray("p"),l=j.optJSONArray("l"); for(int k=0;k<q.objs.length;k++){ if(p!=null&&k<p.length()) a.prog[k]=p.getInt(k); if(l!=null&&k<l.length()) a.last[k]=l.getInt(k); } a.tid=j.optString("t",null); a.tx=(float)j.optDouble("x",0); a.tz=(float)j.optDouble("z",0); act.put(q.id,a); } }catch(Exception e){} }
}
