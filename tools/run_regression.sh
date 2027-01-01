cd /home/claude/rpg
CP=shim_out:out:testlib:test
for t in StaleChunkTest TapInteractTest FeelTest ClipTest AnimStateTest ChargeTest PoiDryTest TouchFuzz SaveFuzz HudLayoutTest WaterTest ExpandTest AlchTest AlliesTest AmbTest ArenaTest ArmyTest AtomTest AugTest BeastTest BestiaryTest BondsTest BountyTest CampTest CdTest ChainTest ChampTest ColosseumTest CombatTest CombatTest2 ConscienceTest CorpseTest CourtTest CreedTest CrewTest DeepTest DelveTest DestinyTest DiploTest DiscoverTest EventTest EventsTest ExpedTest FaithTest FeatsTest FishTest FoeCastTest FolkTest ForgeTest GatherTest HarborTest InfilTest IntrigueTest JobsTest JusticeTest LairTest LiveEventsTest LookTest LoreAllTest LoreTest MarchTest MatTest MerchantTest MoralTest MountTest NavalLoreTest NecroTest NemesisTest PitTest QuestRelicTest QuestTest RelicTest ResTest RivalTest RoadTest RouteTest RumorTest SagaTest SeaTest SeasonTest SetTest ShoreTest SiegeFar SiegeTest SigTest SpecTest StepTest TalentTest TavernTest TerrTest ThunderTest TownTest TreasureTest TreeTest TreeTest2 TrialsTest WantedTest WarTest WeaponTest WeatherTest WildlifeTest WondersTest; do
  timeout 100 java -cp $CP com.ragsempire.$t 2>&1 | grep -v Picked | tail -3 | sed "s/^/[$t] /"
done
timeout 100 java -cp $CP com.ragsempire.UiFuzz 2>&1 | grep -v Picked | tail -1
timeout 100 java -cp $CP com.ragsempire.GlFuzz 2>&1 | grep -v Picked | tail -1
echo DONE
