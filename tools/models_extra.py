QV='/home/claude/probe/quaternius-showcase/public/glb/'
_v=lambda k,f,pk='medieval_village_pack',n='w':('qv_'+k,QV+pk+'/'+f+'.glb',n,'lit')
M+=[_v('house1','House_1'),_v('house2','House_2'),_v('house3','House_3'),_v('house4','House_4'),_v('sawmill','Sawmill'),_v('belltower','Bell_Tower','medieval_village_pack','h'),_v('gazebo','Gazebo'),_v('fence','Fence'),_v('rock2','Rock_2'),_v('rock3','Rock_3'),_v('tower','Tower','modular_medieval_buildings_pack','h'),_v('ltower','LargeTower','modular_medieval_buildings_pack','h'),_v('ptower','PointyTower','modular_medieval_buildings_pack','h'),_v('inn','Inn'),_v('mill','Mill'),_v('smith','Blacksmith'),_v('stable','Stable'),_v('well','Well'),
 _v('stand1','MarketStand_1'),_v('stand2','MarketStand_2'),_v('cart','Cart','medieval_village_pack','x'),_v('hay','Hay'),_v('bonfire','Bonfire_Lit'),_v('bench','Bench_1'),_v('barrel','Barrel','medieval_village_pack','h'),_v('crate','Crate'),_v('bags','Bags'),_v('cauldron','Cauldron'),
 _v('rock1','Rock_1'),
 _v('wtower','WatchTowerWRoof','modular_medieval_buildings_pack','h'),_v('sqtower','LargeSquareTowerBricks','modular_medieval_buildings_pack','h'),
 _v('wall','WallBricks','modular_medieval_buildings_pack','x'),_v('gate','WallEntranceBricks','modular_medieval_buildings_pack','x'),_v('twall','TallWallBricks','modular_medieval_buildings_pack','x'),_v('dummy','Dummy','modular_medieval_buildings_pack','h'),_v('target','TargetWithArrows','modular_medieval_buildings_pack','h'),_v('banner','Banner','modular_medieval_buildings_pack','h'),]
QW=QV+'medieval_weapons_pack/'
M+=[('qw_'+k.lower(),QW+k+'.glb','n','lit') for k in ['Sword','Sword_2','Sword_Big','Sword_Golden','Claymore','Axe','Axe_Small','Axe_Double','Hammer_Small','Hammer_Double','Dagger','Dagger_2','Spear']]
QI='/home/claude/probe/quaternius-showcase/public/glb/rpg_items_pack/'
M+=[('rq_'+k.lower(),QI+k+'.glb','h','lit') for k in ['Crown','Crown2','Coin','Pouch','Sword','Axe_small','Hammer_Double','Arrow','Dagger','Bow_Wooden','Crystal1','Crystal2','Crystal3','Crystal4','Crystal5','ChickenLeg','Star','Potion1_Filled','Armor_Metal','Armor_Leather','Ring2','Chest_Ingots','Gold_Ingots','Heart','Key1','Book1_Closed']]
M+=[('rq_helm1',QV+'single_knight_pack/Helmet1.glb','h','lit'),('rq_helm2',QV+'single_knight_pack/Helmet2.glb','h','lit')]
M+=[('qw_'+k.lower(),QW+k+'.glb','n','lit') for k in ['Shield_Heater','Shield_Heater_2','Shield_Round','Shield_Round_2']]
