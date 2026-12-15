import sys,base64,struct,math
sys.path.insert(0,'/home/claude/tools'); import glb2tri as g
import numpy as np
K='/home/claude/shorepine/kenney/3d/'
# key: (file, normalise-by: 'h' height | 'w' max horizontal extent | 'x' x extent | 'hx'..., mode of colour)
M=[('tree0','nature/tree_default','h','nat'),('tree1','nature/tree_fat','h','nat'),('tree2','nature/tree_blocks','h','nat'),('tree3','nature/tree_oak','h','nat'),
   ('pine0','nature/tree_pineTallA','h','nat'),('pine1','nature/tree_pineTallB','h','nat'),('pine2','nature/tree_pineSmallA','h','nat'),
   ('cactus0','nature/cactus_short','h','nat'),('cactus1','nature/cactus_tall','h','nat'),
   ('rock0','nature/rock_largeA','w','nat'),('rock1','nature/rock_largeB','w','nat'),('rock2','nature/rock_largeC','w','nat'),('rock3','nature/rock_smallA','w','nat'),
   ('bush0','nature/plant_bush','w','nat'),('bush1','nature/plant_bushLarge','w','nat'),('bush2','nature/plant_bushSmall','w','nat'),
   ('shroom0','nature/mushroom_red','h','nat'),('shroom1','nature/mushroom_redGroup','h','nat'),('shroom2','nature/mushroom_tan','h','nat'),
   ('tent0','nature/tent_smallClosed','h','nat'),('tent1','nature/tent_detailedClosed','h','nat'),
   ('stump0','nature/stump_round','w','nat'),('stump1','nature/stump_old','w','nat'),
   ('house0','modular-buildings/building-sample-house-a','w','house'),('house1','modular-buildings/building-sample-house-b','w','house'),('house2','modular-buildings/building-sample-house-c','w','house'),('tower0','castle/tower-square','h','cast'),('wall0','castle/wall-narrow','z','cast'),
   ('chr_human','mini-dungeon/character-human','h','lit'),('chr_orc','mini-dungeon/character-orc','h','lit'),('chr_skel','graveyard/character-skeleton','h','lit'),('chr_ghost','graveyard/character-ghost','h','lit'),('chr_zombie','graveyard/character-zombie','h','lit'),('chr_vamp','graveyard/character-vampire','h','lit'),
   ('an_dog','cube-pets/animal-dog','h','lit'),('an_fox','cube-pets/animal-fox','h','lit'),('an_panda','cube-pets/animal-panda','h','lit'),('an_polar','cube-pets/animal-polar','h','lit'),('an_horse','prototype/animal-horse','h','lit'),
   ('w_sword','mini-dungeon/weapon-sword','h','lit'),('w_spear','mini-dungeon/weapon-spear','h','lit'),('w_shield','mini-dungeon/shield-round','h','lit'),('w_shieldr','mini-dungeon/shield-rectangle','h','lit'),('w_bow','mini-forest/weapon-bow','h','lit'),('w_axe','survival/tool-axe','h','lit'),('w_hammer','survival/tool-hammer','h','lit'),
   ('p_fire','survival/campfire-pit','w','lit'),('p_pillar','mini-dungeon/column','h','lit'),('p_stall0','fantasy-town/stall-red','w','lit'),('p_stall1','fantasy-town/stall-green','w','lit'),('p_chest','survival/chest','w','lit'),('p_cart','fantasy-town/cart','z','lit'),('p_crystal','tower-defense/detail-crystal-large','h','lit'),
   ('s_catapult','castle/siege-catapult','z','lit'),('s_ram','castle/siege-ram','z','lit'),('s_ballista','castle/siege-ballista','z','lit'),('s_tower','castle/siege-tower','h','lit'),('p_pennant','castle/flag-pennant','h','cast'),('p_flag','castle/flag','h','cast'),
   ('k_sword_1handed','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/sword_1handed.gltf','n','lit'),('k_sword_2handed','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/sword_2handed.gltf','n','lit'),('k_axe_1handed','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/axe_1handed.gltf','n','lit'),('k_axe_2handed','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/axe_2handed.gltf','n','lit'),('k_dagger','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/dagger.gltf','n','lit'),('k_staff','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/staff.gltf','n','lit'),('k_wand','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/wand.gltf','n','lit'),('k_shield_round','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/shield_round.gltf','n','lit'),('k_shield_square','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/shield_square.gltf','n','lit'),('k_shield_badge','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/shield_badge.gltf','n','lit'),('k_shield_spikes','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/shield_spikes.gltf','n','lit'),('k_crossbow_1handed','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/crossbow_1handed.gltf','n','lit'),('k_crossbow_2handed','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/crossbow_2handed.gltf','n','lit'),('k_spellbook_open','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/spellbook_open.gltf','n','lit'),('k_shield_round_barbarian','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/shield_round_barbarian.gltf','n','lit'),('k_quiver','/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Assets/gltf/quiver.gltf','n','lit'),
   ('sk_blade','/home/claude/kaykit-game-assets/skel/addons/kaykit_character_pack_skeletons/Assets/gltf/Skeleton_Blade.gltf','n','lit'),('sk_axe','/home/claude/kaykit-game-assets/skel/addons/kaykit_character_pack_skeletons/Assets/gltf/Skeleton_Axe.gltf','n','lit'),('sk_staff','/home/claude/kaykit-game-assets/skel/addons/kaykit_character_pack_skeletons/Assets/gltf/Skeleton_Staff.gltf','n','lit'),('sk_crossbow','/home/claude/kaykit-game-assets/skel/addons/kaykit_character_pack_skeletons/Assets/gltf/Skeleton_Crossbow.gltf','n','lit'),('sk_shield_s','/home/claude/kaykit-game-assets/skel/addons/kaykit_character_pack_skeletons/Assets/gltf/Skeleton_Shield_Small_A.gltf','n','lit'),('sk_shield_l','/home/claude/kaykit-game-assets/skel/addons/kaykit_character_pack_skeletons/Assets/gltf/Skeleton_Shield_Large_A.gltf','n','lit'),
   ('hx_home_a_red','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/red/building_home_A_red.gltf','w','lit'),('hx_home_b_red','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/red/building_home_B_red.gltf','w','lit'),('hx_home_a_blue','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/blue/building_home_A_blue.gltf','w','lit'),('hx_home_b_blue','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/blue/building_home_B_blue.gltf','w','lit'),('hx_home_a_green','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/green/building_home_A_green.gltf','w','lit'),('hx_home_b_green','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/green/building_home_B_green.gltf','w','lit'),('hx_home_a_yellow','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/yellow/building_home_A_yellow.gltf','w','lit'),('hx_home_b_yellow','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/yellow/building_home_B_yellow.gltf','w','lit'),('hx_tavern','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/red/building_tavern_red.gltf','w','lit'),('hx_smith','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/red/building_blacksmith_red.gltf','w','lit'),('hx_church','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/red/building_church_red.gltf','w','lit'),('hx_castle','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/blue/building_castle_blue.gltf','w','lit'),('hx_tower_a','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/blue/building_tower_A_blue.gltf','w','lit'),('hx_tower_b','/home/claude/kaykit-game-assets/hex/addons/kaykit_medieval_hexagon_pack/Assets/gltf/buildings/blue/building_tower_B_blue.gltf','w','lit'),
   ('d_barrel','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/barrel_large.gltf.glb','w','lit'),('d_keg','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/keg.gltf.glb','w','lit'),('d_crates','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/crates_stacked.gltf.glb','w','lit'),('d_bstack','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/barrel_small_stack.gltf.glb','w','lit'),('d_trunk','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/trunk_large_A.gltf.glb','w','lit'),('d_table','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/table_long.gltf.glb','w','lit'),('d_rubble','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/rubble_large.gltf.glb','w','lit'),('d_pillar','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/pillar.gltf.glb','h','lit'),('d_column','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/column.gltf.glb','h','lit'),('d_chest','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/chest.glb','w','lit'),('d_chestg','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/chest_gold.glb','w','lit'),('d_torch','/home/claude/kaykit-game-assets/dun/addons/kaykit_dungeon_remastered/Assets/gltf/torch_lit.gltf.glb','h','lit')]
if __import__('os').path.exists('/home/claude/tools/models_extra.py'): exec(open('/home/claude/tools/models_extra.py').read())
def mclass(name,col,mean):
    n=name.lower()
    if n.startswith('leafs'): return 1,0.75 if 'dark' in n else 1.0
    if n=='grass': return 1,1.0
    if n=='dirt': return 2,1.0
    if n=='colorred': return 1,1.0
    if n=='colorreddark': return 1,0.8
    return 0,1.0
out=[]; names=[]; tot=0
for key,f,norm,mode in M:
    path=(f if f.startswith('/') else K+f+'.glb'); js,bn=g.load(path); tr=g.tris(path)
    # recover material per tri: re-walk quickly by re-parsing with names
    # (tris() doesn't return material; recompute class via colour match for nature kit)
    mats={}
    for m in js['materials']:
        pb=m.get('pbrMetallicRoughness',{}); mats[tuple(np.round(np.array(pb.get('baseColorFactor',[1,1,1,1]))[:3],4))]=m['name']
    P=np.array([[v for v in t[:3]] for t in tr]).reshape(-1,3); mn=P.min(0); mx=P.max(0)
    ext=mx-mn
    ref={'h':ext[1],'w':max(ext[0],ext[2]),'x':ext[0],'z':ext[2],'n':1.0}[norm]
    cx=(mn[0]+mx[0])/2; cz=(mn[2]+mx[2])/2
    if norm=='n': cx=cz=0.0; mn=np.array([0.0,0.0,0.0])
    lum=[0.3*t[3][0]+0.59*t[3][1]+0.11*t[3][2] for t in tr]; mean=sum(lum)/len(lum)
    recs=[]
    for t,l in zip(tr,lum):
        a,b,c,col=t
        if mode=='nat':
            nm=mats.get(tuple(np.round(col[:3],4)),'?'); cl,mu=mclass(nm,col,mean)
        elif mode=='house':
            cl,mu=(1,1.0) if l<0.22 else (0,1.0)
        elif mode=='lit':
            cl,mu=0,1.0
        else:
            r_,g_,b_=col; red=(r_>g_*2.2 and r_>b_*2.2)
            cl,mu=(0,1.0) if red else (2,max(0.55,min(1.5,l/max(mean,1e-3))))
        pts=[]
        for v in (a,b,c): pts+= [ (v[0]-cx)/ref,(v[1]-mn[1])/ref,(v[2]-cz)/ref ]
        q=[int(round(x*4000)) for x in pts]
        if cl==0: rgb=[int(min(255,max(0,x*255))) for x in col[:3]]
        else: rgb=[int(min(255,mu*127.5)),0,0]
        recs.append(struct.pack('<9hBBBB',*q,cl,*rgb))
    blob=struct.pack('<H',len(recs))+b''.join(recs); out.append(blob); names.append(key); tot+=len(blob)
    print(key,len(recs),'tris','ref',round(float(ref),3),'dims',[round(float(e/ref),2) for e in ext])
print('total bytes',tot)
allb=b''.join(out); import zlib; zb=zlib.compress(allb,9); print('zlib',len(allb),'->',len(zb)); b64=base64.b64encode(zb).decode(); chunks=[b64[i:i+30000] for i in range(0,len(b64),30000)]
j=['package com.ragsempire;','/** 3D models: Kenney (kenney.nl) Nature Kit and Castle Kit, CC0 1.0. Converted to compact triangle lists by tools/build_models.py. */','final class ModelData {','    static final String[] NAMES={'+','.join('"%s"'%n for n in names)+'};','    static final String[] B64={'+','.join('"%s"'%c for c in chunks)+'};','}']
open('/home/claude/rpg/src/com/ragsempire/ModelData.java','w').write('\n'.join(j)+'\n'); print('b64',len(b64))
