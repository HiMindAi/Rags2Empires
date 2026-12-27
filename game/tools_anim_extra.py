Q='/home/claude/probe/quaternius-showcase/public/glb/'
def _qa(p): return [(11,p+'|Idle_HitReact_Left',0,15),(0,p+'|Idle',1,15),(1,p+'|Walk',1,15),(2,p+'|Gallop',1,15),(3,p+'|Attack',0,20),(4,p+'|Death',0,20)]
def _qb(p): return [(8,p+'|Eating',1,8),(11,p+'|Idle_HitReact_Left',0,15),(0,p+'|Idle',1,15),(1,p+'|Walk',1,15),(2,p+'|Gallop',1,15),(3,p+'|Attack_Kick',0,20),(5,p+'|Attack_Headbutt',0,20),(4,p+'|Death',0,20)]
AA='AnimalArmature'
def _qe(a,n): return [(0,a+'|'+n+'_Idle',1,15),(1,a+'|'+n+'_Walk',1,15),(2,a+'|'+n+'_Run',1,15),(3,a+'|'+n+'_Attack',0,20),(4,a+'|'+n+'_Death',0,20)]
extra+=[('qa_wolf',Q+'animals_pack/Wolf.glb',_qa(AA)),('qa_horse',Q+'animals_pack/Horse.glb',_qb(AA))]
extra+=[('qa_bull',Q+'animals_pack/Bull.glb',_qb(AA)),('qa_fox',Q+'animals_pack/Fox.glb',_qa(AA)),
 ('qe_spider',Q+'easy_enemies_pack/Spider.glb',[(0,'SpiderArmature|Spider_Idle',1,15),(1,'SpiderArmature|Spider_Walk',1,15),(2,'SpiderArmature|Spider_Walk',1,15),(3,'SpiderArmature|Spider_Attack',0,20),(4,'SpiderArmature|Spider_Death',0,20)]),
 ('qe_rat',Q+'easy_enemies_pack/Rat.glb',_qe('RatArmature','Rat')),
 ('qe_wasp',Q+'easy_enemies_pack/Wasp.glb',[(0,'WaspArmature|Wasp_Flying',1,15),(1,'WaspArmature|Wasp_Flying',1,15),(2,'WaspArmature|Wasp_Flying',1,15),(3,'WaspArmature|Wasp_Attack',0,20),(4,'WaspArmature|Wasp_Death',0,20)])]
extra+=[('qa_deer',Q+'animals_pack/Deer.glb',_qb(AA)),('qa_stag',Q+'animals_pack/Stag.glb',_qb(AA)),('qa_cow',Q+'animals_pack/Cow.glb',_qb(AA)),('qa_alpaca',Q+'animals_pack/Alpaca.glb',_qb(AA))]
extra+=[('qa_donkey',Q+'animals_pack/Donkey.glb',_qb(AA))]
# --- v144 asset pass ---
G='/home/claude/shorepine/kenney/3d/graveyard/'
extra+=[('gy_skel',G+'character-skeleton.glb',CH),('gy_vamp',G+'character-vampire.glb',CH),('gy_keeper',G+'character-keeper.glb',CH)]
_CA='CharacterArmature|CharacterArmature|'
extra+=[('cl_cleric','/home/claude/assets_new/glb/Cleric.glb',[(0,_CA+'Idle',1,15),(1,_CA+'Walk',1,15),(2,_CA+'Run',1,15),(3,_CA+'Staff_Attack',0,20),(5,_CA+'Punch',0,20),(4,_CA+'Death',0,20),(7,_CA+'Spell1',0,20),(11,_CA+'RecieveHit',0,15)])]
