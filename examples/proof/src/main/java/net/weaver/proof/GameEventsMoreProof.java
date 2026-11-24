package net.weaver.proof;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.weaver.api.game.event.block.AnvilDamageEvent;
import net.weaver.api.game.event.living.ArmadilloRollEvent;
import net.weaver.api.game.event.living.ArmadilloScuteEvent;
import net.weaver.api.game.event.living.DragonPhaseChangeEvent;
import net.weaver.api.game.event.living.RideableJumpEvent;
import net.weaver.api.game.event.living.WardenAngerEvent;
import net.weaver.api.game.event.player.ArrowPickupEvent;
import net.weaver.api.game.event.player.BucketEmptyEvent;
import net.weaver.api.game.event.player.BucketFillEvent;
import net.weaver.api.game.event.player.ElytraBoostEvent;
import net.weaver.api.game.event.player.FishingBiteEvent;
import net.weaver.api.game.event.player.FishingCatchEvent;
import net.weaver.api.game.event.player.FishingPullEvent;
import net.weaver.api.game.event.player.LodestoneBindEvent;
import net.weaver.api.game.event.player.PlayerRiptideEvent;
import net.weaver.api.game.event.player.PlayerSpectateEvent;
import net.weaver.api.game.event.player.WorkstationResultEvent;
import net.weaver.api.game.event.world.AreaEffectCloudApplyEvent;
import net.weaver.api.game.event.world.EndGatewayTeleportEvent;
import net.weaver.api.game.event.world.EndPortalCreateEvent;
import net.weaver.api.game.event.world.GolemBuildEvent;
import net.weaver.api.game.event.world.MapCreateEvent;
import net.weaver.api.game.event.world.StructureGenerateEvent;
import net.weaver.api.game.event.world.WorldBorderChangeEvent;
import net.weaver.api.game.event.world.WorldClockChangeEvent;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.RamTarget;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.ReplaceDisk;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SculkBlock;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.SculkVeinBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.redstone.ExperimentalRedstoneWireEvaluator;
import net.minecraft.world.level.redstone.Orientation;
import net.weaver.api.game.event.block.BrushCompleteEvent;
import net.weaver.api.game.event.block.ChiseledBookshelfEvent;
import net.weaver.api.game.event.block.DecoratedPotInsertEvent;
import net.weaver.api.game.event.block.DecoratedPotShatterEvent;
import net.weaver.api.game.event.block.EnchantmentReplaceBlockEvent;
import net.weaver.api.game.event.block.LightningCopperCleanEvent;
import net.weaver.api.game.event.block.ResinSpreadEvent;
import net.weaver.api.game.event.block.SculkSpreadEvent;
import net.weaver.api.game.event.living.GoatRamEvent;
import net.weaver.api.game.event.living.MobItemTransportEvent;
import net.weaver.api.game.event.player.BundleChangeEvent;
import net.weaver.api.game.event.world.CreakingSpawnEvent;
import net.weaver.api.event.Event;
import net.weaver.api.game.event.block.BlockEggHatchEvent;
import net.weaver.api.game.event.block.BlockFadeEvent;
import net.weaver.api.game.event.block.BlockFormEvent;
import net.weaver.api.game.event.block.BlockIgniteEvent;
import net.weaver.api.game.event.block.BlockTransformEvent;
import net.weaver.api.game.event.block.BlockWaxEvent;
import net.weaver.api.game.event.block.BlockWeatheringEvent;
import net.weaver.api.game.event.block.DragonEggTeleportEvent;
import net.weaver.api.game.event.block.JukeboxPlayEvent;
import net.weaver.api.game.event.block.JukeboxStopEvent;
import net.weaver.api.game.event.block.LecternBookEvent;
import net.weaver.api.game.event.block.LecternPageTurnEvent;
import net.weaver.api.game.event.block.RedstoneWirePowerEvent;
import net.weaver.api.game.event.block.RespawnAnchorChargeEvent;
import net.weaver.api.game.event.block.SculkCatalystEvent;
import net.weaver.api.game.event.block.SculkSensorActivateEvent;
import net.weaver.api.game.event.block.SculkShriekEvent;
import net.weaver.api.game.event.block.TrialSpawnerOminousEvent;
import net.weaver.api.game.event.block.TrialSpawnerRewardEvent;
import net.weaver.api.game.event.block.TrialSpawnerSpawnEvent;
import net.weaver.api.game.event.block.TurtleEggTrampleEvent;
import net.weaver.api.game.event.block.WardenSummonEvent;

/**
 * More events Weaver has and NeoForge does not (batch 9). Same rules as {@link GameEventsBeyondProof}:
 * each check drives the vanilla path with a canceling or changing listener, then without one where the
 * vanilla result can be checked, and restores what it touched. Rolls that vanilla makes with the random
 * source it is given are forced with a source that always returns zero.
 */
final class GameEventsMoreProof {
    /** A random source whose rolls always come out lowest, so chance-based paths always run. */
    private static final RandomSource ZERO = new LegacyRandomSource(1L) {
        @Override
        public float nextFloat() {
            return 0.0F;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    };

    private static final Block COPPER = Blocks.COPPER_BLOCK.weathering().unaffected();

    private final ServerLevel level;
    private final BlockPos base;
    private final GameEventsProof proof;
    private final List<BlockPos> touched = new ArrayList<>();
    private final List<Entity> spawned = new ArrayList<>();

    GameEventsMoreProof(ServerLevel level, BlockPos base, GameEventsProof proof) {
        this.level = level;
        this.base = base;
        this.proof = proof;
    }

    void run() {
        try {
            // batch 9a: blocks
            guard("lectern", () -> checkLectern(base));
            guard("copper weathering", () -> checkWeathering(base.east(4)));
            guard("wax", () -> checkWax(base.east(8)));
            guard("block transform", () -> checkTransform(base.east(12)));
            guard("concrete form", () -> checkConcrete(base.east(16)));
            guard("coral death", () -> checkCoral(base.east(20)));
            guard("turtle egg hatch", () -> checkTurtleHatch(base.east(24)));
            guard("sniffer egg hatch", () -> checkSnifferHatch(base.east(28)));
            guard("turtle egg trample", () -> checkTrample(base.east(32)));
            guard("sculk sensor", () -> checkSensor(base.east(36)));
            guard("sculk shrieker", () -> checkShrieker(base.east(40)));
            guard("sculk catalyst", () -> checkCatalyst(base.east(44)));
            guard("trial spawner", () -> checkTrialSpawner(base.north(10)));
            guard("jukebox", () -> checkJukebox(base.north(10).east(14)));
            guard("respawn anchor", () -> checkAnchor(base.north(10).east(18)));
            guard("redstone wire", () -> checkRedstone(base.north(10).east(22)));
            guard("block ignite", () -> checkIgnite(base.north(10).east(28)));
            guard("dragon egg", () -> checkDragonEgg(base.north(26)));
            // batch 9b: entities
            BlockPos west = base.west(20);
            guard("fishing", () -> checkFishing(west));
            guard("area effect cloud", () -> checkCloud(west.west(4)));
            guard("golem build", () -> checkGolem(west.west(8)));
            guard("wither build", () -> checkWither(west.west(12)));
            guard("dragon phase", this::checkDragonPhase);
            guard("warden anger", () -> checkWarden(west.west(16)));
            guard("rideable jump", () -> checkJump(west.west(20)));
            guard("armadillo", () -> checkArmadillo(west.west(24)));
            // batch 9c: players and world
            BlockPos row = west.north(8);
            guard("bucket fill", () -> checkBucketFill(row));
            guard("dispenser bucket fill", () -> checkDispenserFill(row.west(4)));
            guard("bucket empty", () -> checkBucketEmpty(row.west(8)));
            guard("arrow pickup", () -> checkArrowPickup(row.west(12)));
            guard("riptide", () -> checkRiptide(row.west(16)));
            guard("elytra boost", () -> checkBoost(row.west(20)));
            guard("workstation result", () -> checkWorkstations(row.west(24)));
            guard("anvil damage", () -> checkAnvil(row.west(28)));
            BlockPos far = west.north(16);
            guard("lodestone bind", () -> checkLodestone(far));
            guard("spectate", () -> checkSpectate(far.west(4)));
            guard("map create", () -> checkMap(far.west(8)));
            guard("world border", this::checkBorder);
            guard("world clock", this::checkClock);
            guard("end portal", () -> checkEndPortal(far.west(16)));
            guard("end gateway", () -> checkGateway(far.west(24)));
            guard("structure generate", this::checkStructures);
            // batch 10
            BlockPos ten = west.north(24);
            guard("experimental redstone", () -> checkExperimentalRedstone(ten));
            guard("lightning copper", () -> checkLightningCopper(ten.west(4)));
            guard("frost walker", () -> checkFrostWalker(ten.west(8)));
            guard("sculk spread", () -> checkSculkSpread(ten.west(12)));
            guard("bundle", () -> checkBundle(ten.west(20)));
            guard("chiseled bookshelf", () -> checkBookshelf(ten.west(24)));
            guard("brush", () -> checkBrush(ten.west(28)));
            guard("decorated pot", () -> checkDecoratedPot(ten.west(32)));
            BlockPos tenB = west.north(32);
            guard("creaking heart", () -> checkCreakingHeart(tenB));
            guard("copper golem transport", () -> checkTransport(tenB.west(6)));
            guard("goat ram", () -> checkGoatRam(tenB.west(12)));
            // batch 11
            BlockPos eleven = west.north(40);
            guard("sniffer dig", () -> checkSnifferDig(eleven));
            guard("wind charge", () -> checkWindCharge(eleven.west(6)));
            guard("mace smash", () -> checkMaceSmash(eleven.west(12)));
            guard("vault key", () -> checkVaultKey(eleven.west(18)));
            guard("ominous item spawner", () -> checkOminous(eleven.west(24)));
            // batch 12
            BlockPos twelve = west.north(48);
            guard("dried ghast", () -> checkDriedGhast(twelve));
            guard("copper golem statue", () -> checkCopperStatue(twelve.west(6)));
            guard("shelf", () -> checkShelf(twelve.west(12)));
            guard("spear", () -> checkSpear(twelve.west(18)));
            guard("enchantment impulse", () -> checkImpulse(twelve.west(26)));
            guard("leash", () -> checkLeash(twelve.west(32)));
            guard("baby and age lock", () -> checkAging(twelve.west(38)));
            BlockPos twelveB = west.north(58);
            guard("mob variant", () -> checkVariant(twelveB));
            guard("projectile deflect", () -> checkDeflect(twelveB.west(6)));
            guard("conduit", () -> checkConduit(twelveB.west(14)));
            guard("instrument", () -> checkInstrument(twelveB.west(22)));
            guard("copper bulb", () -> checkBulb(twelveB.west(26)));
            guard("big dripleaf", () -> checkDripleaf(twelveB.west(30)));
            guard("panda sneeze", () -> checkPanda(twelveB.west(34)));
            guard("mob equip", () -> checkMobEquip(twelveB.west(40)));
        } finally {
            for (Entity entity : spawned) {
                if (!entity.isRemoved()) {
                    entity.discard();
                }
            }
            for (int i = touched.size() - 1; i >= 0; i--) {
                level.setBlock(touched.get(i), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            discardLoose(new AABB(base).inflate(48.0));
        }
    }

    // ---- batch 9a: blocks -----------------------------------------------------------------

    private void checkLectern(BlockPos pos) {
        set(pos, Blocks.LECTERN.defaultBlockState());
        ServerPlayer player = detachedPlayer(pos.above());
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("proof"), "weaver", 0,
                List.of(Filterable.passThrough(Component.literal("one")), Filterable.passThrough(Component.literal("two")),
                        Filterable.passThrough(Component.literal("three"))), true));
        AtomicInteger placed = new AtomicInteger();
        cancelWhile(LecternBookEvent.class, placed, event -> event.pos().equals(pos)
                && event.kind() == LecternBookEvent.Kind.PLACE);
        LecternBlock.tryPlaceBook(player, level, pos, level.getBlockState(pos), book.copy());
        boolean emptyAfterCancel = !level.getBlockState(pos).getValue(LecternBlock.HAS_BOOK);
        proof.clearListeners();
        LecternBlock.tryPlaceBook(player, level, pos, level.getBlockState(pos), book.copy());
        LecternBlockEntity lectern = (LecternBlockEntity) level.getBlockEntity(pos);
        boolean hasBook = lectern != null && lectern.hasBook();
        proof.check(placed.get() == 1 && emptyAfterCancel && hasBook,
                "lectern place canceled fired=" + placed.get() + " empty=" + emptyAfterCancel + " then placed=" + hasBook);
        if (!hasBook) {
            return;
        }
        LecternMenu menu = (LecternMenu) lectern.createMenu(1, player.getInventory(), player);
        AtomicInteger turned = new AtomicInteger();
        cancelWhile(LecternPageTurnEvent.class, turned, event -> event.pos().equals(pos));
        menu.clickMenuButton(player, 2);
        int pageAfterCancel = lectern.getPage();
        proof.clearListeners();
        proof.listen(LecternPageTurnEvent.class, event -> {
            if (event.pos().equals(pos)) {
                event.setPage(2);
            }
        });
        menu.clickMenuButton(player, 2);
        int pageChanged = lectern.getPage();
        proof.clearListeners();
        proof.check(turned.get() == 1 && pageAfterCancel == 0 && pageChanged == 2,
                "lectern page turn canceled fired=" + turned.get() + " page=" + pageAfterCancel + " changed to=" + pageChanged);
        AtomicInteger taken = new AtomicInteger();
        cancelWhile(LecternBookEvent.class, taken, event -> event.pos().equals(pos)
                && event.kind() == LecternBookEvent.Kind.TAKE);
        boolean clicked = menu.clickMenuButton(player, 3);
        boolean keptBook = lectern.hasBook();
        proof.clearListeners();
        menu.clickMenuButton(player, 3);
        proof.check(taken.get() == 1 && !clicked && keptBook && !lectern.hasBook(),
                "lectern take canceled fired=" + taken.get() + " clicked=" + clicked + " kept=" + keptBook
                        + " then taken=" + !lectern.hasBook());
    }

    private void checkWeathering(BlockPos pos) {
        set(pos, COPPER.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockWeatheringEvent.class, fired, event -> event.pos().equals(pos));
        level.getBlockState(pos).randomTick(level, pos, ZERO);
        boolean kept = level.getBlockState(pos).is(COPPER);
        proof.clearListeners();
        proof.listen(BlockWeatheringEvent.class, event -> {
            if (event.pos().equals(pos)) {
                event.setNewState(Blocks.COPPER_BLOCK.weathering().oxidized().defaultBlockState());
            }
        });
        level.getBlockState(pos).randomTick(level, pos, ZERO);
        boolean changed = level.getBlockState(pos).is(Blocks.COPPER_BLOCK.weathering().oxidized());
        proof.clearListeners();
        set(pos, COPPER.defaultBlockState());
        level.getBlockState(pos).randomTick(level, pos, ZERO);
        boolean vanilla = level.getBlockState(pos).is(Blocks.COPPER_BLOCK.weathering().exposed());
        proof.check(fired.get() == 1 && kept && changed && vanilla, "copper weathering canceled fired=" + fired.get()
                + " kept=" + kept + " changed=" + changed + " vanilla=" + vanilla);
    }

    private void checkWax(BlockPos pos) {
        set(pos, COPPER.defaultBlockState());
        ServerPlayer player = detachedPlayer(pos.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.HONEYCOMB, 4));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockWaxEvent.class, fired, event -> event.pos().equals(pos));
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean kept = level.getBlockState(pos).is(COPPER) && player.getMainHandItem().getCount() == 4;
        proof.clearListeners();
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean waxed = level.getBlockState(pos).is(Blocks.COPPER_BLOCK.waxed().unaffected());
        proof.check(fired.get() == 1 && kept && waxed, "wax canceled fired=" + fired.get() + " kept=" + kept
                + " then waxed=" + waxed);
    }

    private void checkTransform(BlockPos pos) {
        set(pos, Blocks.OAK_LOG.defaultBlockState());
        ServerPlayer player = detachedPlayer(pos.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockTransformEvent.class, fired, event -> event.pos().equals(pos));
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean kept = level.getBlockState(pos).is(Blocks.OAK_LOG) && player.getMainHandItem().getDamageValue() == 0;
        proof.clearListeners();
        proof.listen(BlockTransformEvent.class, event -> {
            if (event.pos().equals(pos)) {
                event.setNewState(Blocks.STRIPPED_BIRCH_LOG.defaultBlockState());
            }
        });
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean changed = level.getBlockState(pos).is(Blocks.STRIPPED_BIRCH_LOG);
        proof.check(fired.get() == 1 && kept && changed, "block transform canceled fired=" + fired.get() + " kept="
                + kept + " changed=" + changed + " now=" + level.getBlockState(pos));
    }

    private void checkConcrete(BlockPos pos) {
        set(pos, Blocks.CONCRETE_POWDER.white().defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockFormEvent.class, fired, event -> event.pos().equals(pos)
                && event.cause() == BlockFormEvent.Cause.CONCRETE_POWDER);
        set(pos.east(), Blocks.WATER.defaultBlockState());
        boolean kept = level.getBlockState(pos).is(Blocks.CONCRETE_POWDER.white());
        proof.clearListeners();
        set(pos.west(), Blocks.WATER.defaultBlockState());
        boolean hardened = level.getBlockState(pos).is(Blocks.CONCRETE.white());
        set(pos.east(), Blocks.AIR.defaultBlockState());
        set(pos.west(), Blocks.AIR.defaultBlockState());
        proof.check(fired.get() >= 1 && kept && hardened, "concrete form canceled fired=" + fired.get() + " kept="
                + kept + " then hardened=" + hardened);
    }

    private void checkCoral(BlockPos pos) {
        set(pos, Blocks.TUBE_CORAL_BLOCK.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockFadeEvent.class, fired, event -> event.pos().equals(pos)
                && event.cause() == BlockFadeEvent.Cause.CORAL_DEATH);
        level.getBlockState(pos).tick(level, pos, level.getRandom());
        boolean kept = level.getBlockState(pos).is(Blocks.TUBE_CORAL_BLOCK);
        proof.clearListeners();
        level.getBlockState(pos).tick(level, pos, level.getRandom());
        boolean dead = level.getBlockState(pos).is(Blocks.DEAD_TUBE_CORAL_BLOCK);
        proof.check(fired.get() == 1 && kept && dead, "coral death canceled fired=" + fired.get() + " kept=" + kept
                + " then dead=" + dead);
    }

    private void checkTurtleHatch(BlockPos pos) {
        set(pos.below(), Blocks.SAND.defaultBlockState());
        set(pos, Blocks.TURTLE_EGG.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockEggHatchEvent.class, fired, event -> event.pos().equals(pos)
                && event.kind() == BlockEggHatchEvent.Kind.TURTLE);
        // the hatch roll uses the level's own random (about 1 in 500): tick until it passes once
        for (int i = 0; i < 40_000 && fired.get() == 0; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        }
        boolean kept = level.getBlockState(pos).getValue(TurtleEggBlock.HATCH) == 0;
        proof.clearListeners();
        for (int i = 0; i < 40_000 && level.getBlockState(pos).getValue(TurtleEggBlock.HATCH) == 0; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        }
        boolean cracked = level.getBlockState(pos).getValue(TurtleEggBlock.HATCH) == 1;
        proof.check(fired.get() == 1 && kept && cracked, "turtle egg hatch canceled fired=" + fired.get() + " kept="
                + kept + " then cracked=" + cracked);
    }

    private void checkSnifferHatch(BlockPos pos) {
        set(pos, Blocks.SNIFFER_EGG.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockEggHatchEvent.class, fired, event -> event.pos().equals(pos)
                && event.kind() == BlockEggHatchEvent.Kind.SNIFFER && !event.hatching());
        level.getBlockState(pos).tick(level, pos, level.getRandom());
        boolean kept = level.getBlockState(pos).getValue(SnifferEggBlock.HATCH) == 0;
        boolean retry = level.getBlockTicks().hasScheduledTick(pos, Blocks.SNIFFER_EGG);
        proof.clearListeners();
        level.getBlockState(pos).tick(level, pos, level.getRandom());
        boolean cracked = level.getBlockState(pos).getValue(SnifferEggBlock.HATCH) == 1;
        proof.check(fired.get() == 1 && kept && retry && cracked, "sniffer egg hatch canceled fired=" + fired.get()
                + " kept=" + kept + " retry=" + retry + " then cracked=" + cracked);
    }

    private void checkTrample(BlockPos pos) {
        set(pos.below(), Blocks.SAND.defaultBlockState());
        set(pos, Blocks.TURTLE_EGG.defaultBlockState());
        Entity pig = create(EntityTypes.PIG, pos.above());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(TurtleEggTrampleEvent.class, fired, event -> event.pos().equals(pos) && event.entity() == pig);
        // stepping breaks an egg 1 time in 100 (level random): step until it would once
        for (int i = 0; i < 5_000 && fired.get() == 0; i++) {
            level.getBlockState(pos).getBlock().stepOn(level, pos, level.getBlockState(pos), pig);
        }
        boolean kept = level.getBlockState(pos).is(Blocks.TURTLE_EGG);
        proof.clearListeners();
        for (int i = 0; i < 5_000 && level.getBlockState(pos).is(Blocks.TURTLE_EGG); i++) {
            level.getBlockState(pos).getBlock().stepOn(level, pos, level.getBlockState(pos), pig);
        }
        boolean broken = !level.getBlockState(pos).is(Blocks.TURTLE_EGG);
        proof.check(fired.get() == 1 && kept && broken, "turtle egg trample canceled fired=" + fired.get() + " kept="
                + kept + " then broken=" + broken);
    }

    private void checkSensor(BlockPos pos) {
        set(pos, Blocks.SCULK_SENSOR.defaultBlockState());
        SculkSensorBlock sensor = (SculkSensorBlock) Blocks.SCULK_SENSOR;
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(SculkSensorActivateEvent.class, fired, event -> event.pos().equals(pos));
        sensor.activate(null, level, pos, level.getBlockState(pos), 15, 5);
        boolean idle = level.getBlockState(pos).getValue(SculkSensorBlock.PHASE) == SculkSensorPhase.INACTIVE;
        proof.clearListeners();
        proof.listen(SculkSensorActivateEvent.class, event -> {
            if (event.pos().equals(pos)) {
                event.setPower(7);
            }
        });
        sensor.activate(null, level, pos, level.getBlockState(pos), 15, 5);
        int power = level.getBlockState(pos).getValue(SculkSensorBlock.POWER);
        proof.check(fired.get() == 1 && idle && power == 7, "sculk sensor canceled fired=" + fired.get() + " idle="
                + idle + " changed power=" + power);
    }

    private void checkShrieker(BlockPos pos) throws Exception {
        set(pos, Blocks.SCULK_SHRIEKER.defaultBlockState());
        SculkShriekerBlockEntity shrieker = (SculkShriekerBlockEntity) level.getBlockEntity(pos);
        Entity pig = create(EntityTypes.PIG, pos.above());
        AtomicInteger shrieks = new AtomicInteger();
        cancelWhile(SculkShriekEvent.class, shrieks, event -> event.pos().equals(pos));
        declared(SculkShriekerBlockEntity.class, "shriek", ServerLevel.class, Entity.class).invoke(shrieker, level, pig);
        boolean quiet = !level.getBlockState(pos).getValue(BlockStateProperties.SHRIEKING);
        proof.clearListeners();
        Field warning = SculkShriekerBlockEntity.class.getDeclaredField("warningLevel");
        warning.setAccessible(true);
        warning.setInt(shrieker, 4);
        AtomicInteger summons = new AtomicInteger();
        cancelWhile(WardenSummonEvent.class, summons, event -> event.pos().equals(pos));
        boolean summoned = (boolean) declared(SculkShriekerBlockEntity.class, "trySummonWarden", ServerLevel.class)
                .invoke(shrieker, level);
        warning.setInt(shrieker, 0);
        proof.check(shrieks.get() == 1 && quiet && summons.get() == 1 && !summoned, "sculk shrieker canceled shriek="
                + shrieks.get() + " quiet=" + quiet + " summon=" + summons.get() + " summoned=" + summoned);
    }

    private void checkCatalyst(BlockPos pos) {
        set(pos, Blocks.SCULK_CATALYST.defaultBlockState());
        SculkCatalystBlockEntity catalyst = (SculkCatalystBlockEntity) level.getBlockEntity(pos);
        ServerPlayer player = detachedPlayer(pos.above(3));
        Zombie zombie = create(EntityTypes.ZOMBIE, pos.above());
        zombie.setLastHurtByPlayer(player, 100);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(SculkCatalystEvent.class, fired, event -> event.entity() == zombie);
        zombie.kill(level);
        boolean noCursors = catalyst.getListener().getSculkSpreader().getCursors().isEmpty();
        proof.check(fired.get() == 1 && noCursors, "sculk catalyst canceled fired=" + fired.get() + " no cursors="
                + noCursors);
    }

    private void checkTrialSpawner(BlockPos pos) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                set(pos.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
            }
        }
        set(pos, Blocks.TRIAL_SPAWNER.defaultBlockState());
        TrialSpawner spawner = ((TrialSpawnerBlockEntity) level.getBlockEntity(pos)).getTrialSpawner();
        spawner.overrideEntityToSpawn(EntityTypes.ZOMBIE, level);
        AtomicInteger spawns = new AtomicInteger();
        cancelWhile(TrialSpawnerSpawnEvent.class, spawns, event -> event.pos().equals(pos));
        boolean added = false;
        for (int i = 0; i < 200 && spawns.get() == 0; i++) {
            added |= spawner.spawnMob(level, pos).isPresent();
        }
        proof.clearListeners();
        proof.check(spawns.get() == 1 && !added, "trial spawner spawn canceled fired=" + spawns.get() + " added=" + added);

        AtomicInteger rewards = new AtomicInteger();
        proof.listen(TrialSpawnerRewardEvent.class, event -> {
            if (event.pos().equals(pos)) {
                rewards.incrementAndGet();
                event.items().clear();
                event.items().add(new ItemStack(Items.DIAMOND, 3));
            }
        });
        spawner.ejectReward(level, pos, BuiltInLootTables.TRIAL_CHAMBERS_REWARD_COMMON);
        proof.clearListeners();
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3.0));
        boolean diamonds = items.size() == 1 && items.get(0).getItem().is(Items.DIAMOND)
                && items.get(0).getItem().getCount() == 3;
        items.forEach(Entity::discard);
        proof.check(rewards.get() == 1 && diamonds, "trial spawner reward changed fired=" + rewards.get()
                + " diamonds=" + diamonds + " items=" + items.size());

        AtomicInteger ominous = new AtomicInteger();
        cancelWhile(TrialSpawnerOminousEvent.class, ominous, event -> event.pos().equals(pos));
        spawner.applyOminous(level, pos);
        boolean normal = !level.getBlockState(pos).getValue(TrialSpawnerBlock.OMINOUS) && !spawner.isOminous();
        proof.check(ominous.get() == 1 && normal, "trial spawner ominous canceled fired=" + ominous.get()
                + " normal=" + normal);
    }

    private void checkJukebox(BlockPos pos) {
        set(pos, Blocks.JUKEBOX.defaultBlockState());
        JukeboxBlockEntity jukebox = (JukeboxBlockEntity) level.getBlockEntity(pos);
        AtomicInteger plays = new AtomicInteger();
        cancelWhile(JukeboxPlayEvent.class, plays, event -> event.pos().equals(pos));
        jukebox.setTheItem(new ItemStack(Items.MUSIC_DISC_CAT));
        boolean silent = !jukebox.getSongPlayer().isPlaying();
        proof.clearListeners();
        jukebox.setTheItem(ItemStack.EMPTY);
        jukebox.setTheItem(new ItemStack(Items.MUSIC_DISC_CAT));
        boolean playing = jukebox.getSongPlayer().isPlaying();
        AtomicInteger stops = new AtomicInteger();
        proof.listen(JukeboxStopEvent.class, event -> {
            if (event.pos().equals(pos)) {
                stops.incrementAndGet();
            }
        });
        jukebox.setTheItem(ItemStack.EMPTY);
        proof.check(plays.get() == 1 && silent && playing && stops.get() == 1, "jukebox play canceled fired="
                + plays.get() + " silent=" + silent + " then playing=" + playing + " stop=" + stops.get());
    }

    private void checkAnchor(BlockPos pos) {
        set(pos, Blocks.RESPAWN_ANCHOR.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(RespawnAnchorChargeEvent.class, fired, event -> event.pos().equals(pos) && event.charge() == 1);
        RespawnAnchorBlock.charge(null, level, pos, level.getBlockState(pos));
        int afterCancel = level.getBlockState(pos).getValue(RespawnAnchorBlock.CHARGE);
        proof.clearListeners();
        RespawnAnchorBlock.charge(null, level, pos, level.getBlockState(pos));
        int charged = level.getBlockState(pos).getValue(RespawnAnchorBlock.CHARGE);
        proof.check(fired.get() == 1 && afterCancel == 0 && charged == 1, "respawn anchor charge canceled fired="
                + fired.get() + " charge=" + afterCancel + " then=" + charged);
    }

    private void checkRedstone(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.REDSTONE_WIRE.defaultBlockState());
        AtomicInteger changed = new AtomicInteger();
        proof.listen(RedstoneWirePowerEvent.class, event -> {
            if (event.pos().equals(pos)) {
                changed.incrementAndGet();
                event.setPower(7);
            }
        });
        set(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        int power = level.getBlockState(pos).getValue(RedstoneWireBlock.POWER);
        proof.clearListeners();
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(RedstoneWirePowerEvent.class, canceled, event -> event.pos().equals(pos));
        set(pos.east(), Blocks.AIR.defaultBlockState());
        int kept = level.getBlockState(pos).getValue(RedstoneWireBlock.POWER);
        proof.check(changed.get() >= 1 && power == 7 && canceled.get() >= 1 && kept == 7, "redstone wire power changed="
                + changed.get() + " power=" + power + " canceled=" + canceled.get() + " kept=" + kept);
    }

    private void checkIgnite(BlockPos pos) {
        ServerPlayer player = detachedPlayer(pos.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
        set(pos, Blocks.STONE.defaultBlockState());
        touched.add(pos.above());
        AtomicInteger fires = new AtomicInteger();
        cancelWhile(BlockIgniteEvent.class, fires, event -> event.pos().equals(pos.above())
                && event.cause() == BlockIgniteEvent.Cause.FLINT_AND_STEEL);
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean noFire = level.getBlockState(pos.above()).isAir() && player.getMainHandItem().getDamageValue() == 0;
        proof.clearListeners();
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean fire = level.getBlockState(pos.above()).is(Blocks.FIRE);
        set(pos.above(), Blocks.AIR.defaultBlockState());
        proof.check(fires.get() == 1 && noFire && fire, "flint and steel fire canceled fired=" + fires.get()
                + " none=" + noFire + " then fire=" + fire);

        BlockPos campfire = pos.east(2);
        set(campfire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        AtomicInteger lights = new AtomicInteger();
        cancelWhile(BlockIgniteEvent.class, lights, event -> event.pos().equals(campfire));
        player.getMainHandItem().useOn(useOn(player, campfire, Direction.UP));
        boolean unlit = !level.getBlockState(campfire).getValue(CampfireBlock.LIT);
        proof.clearListeners();
        proof.check(lights.get() == 1 && unlit, "campfire light canceled fired=" + lights.get() + " unlit=" + unlit);

        BlockPos lava = pos.east(5);
        BlockPos planks = lava.offset(-1, 0, -1);
        int radius = level.getGameRules().get(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER);
        level.getGameRules().set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, -1, level.getServer());
        try {
            set(planks, Blocks.OAK_PLANKS.defaultBlockState());
            set(lava, Blocks.LAVA.defaultBlockState());
            touched.add(planks.above());
            AtomicInteger lavaFires = new AtomicInteger();
            cancelWhile(BlockIgniteEvent.class, lavaFires, event -> event.cause() == BlockIgniteEvent.Cause.LAVA
                    && event.pos().equals(planks.above()));
            level.getFluidState(lava).randomTick(level, lava, ZERO);
            boolean none = level.getBlockState(planks.above()).isAir();
            proof.clearListeners();
            level.getFluidState(lava).randomTick(level, lava, ZERO);
            boolean lit = level.getBlockState(planks.above()).is(Blocks.FIRE);
            set(planks.above(), Blocks.AIR.defaultBlockState());
            set(lava, Blocks.AIR.defaultBlockState());
            proof.check(lavaFires.get() >= 1 && none && lit, "lava ignite canceled fired=" + lavaFires.get() + " none="
                    + none + " then lit=" + lit);
        } finally {
            level.getGameRules().set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, radius, level.getServer());
        }
    }

    private void checkDragonEgg(BlockPos pos) {
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                set(pos.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
            }
        }
        set(pos, Blocks.DRAGON_EGG.defaultBlockState());
        ServerPlayer player = detachedPlayer(pos.north(2));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(DragonEggTeleportEvent.class, fired, event -> event.pos().equals(pos));
        for (int i = 0; i < 20 && fired.get() == 0; i++) {
            level.getBlockState(pos).attack(level, pos, player);
        }
        boolean stayed = level.getBlockState(pos).is(Blocks.DRAGON_EGG);
        proof.clearListeners();
        for (int i = 0; i < 20 && level.getBlockState(pos).is(Blocks.DRAGON_EGG); i++) {
            level.getBlockState(pos).attack(level, pos, player);
        }
        boolean moved = !level.getBlockState(pos).is(Blocks.DRAGON_EGG);
        BlockPos.betweenClosedStream(pos.offset(-16, -8, -16), pos.offset(16, 8, 16))
                .filter(p -> level.getBlockState(p).is(Blocks.DRAGON_EGG))
                .map(BlockPos::immutable).toList()
                .forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        proof.check(fired.get() == 1 && stayed && moved, "dragon egg teleport canceled fired=" + fired.get()
                + " stayed=" + stayed + " then moved=" + moved);
    }

    // ---- batch 9b: entities ---------------------------------------------------------------

    private void checkFishing(BlockPos pos) throws Exception {
        ServerPlayer angler = detachedPlayer(pos);
        angler.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FISHING_ROD));
        FishingHook hook = new FishingHook(angler, level, 0, 0);
        level.addFreshEntity(hook);
        spawned.add(hook);
        Method catching = declared(FishingHook.class, "catchingFish", BlockPos.class);
        Field untilHooked = FishingHook.class.getDeclaredField("timeUntilHooked");
        untilHooked.setAccessible(true);
        Field nibble = FishingHook.class.getDeclaredField("nibble");
        nibble.setAccessible(true);
        AtomicInteger bites = new AtomicInteger();
        cancelWhile(FishingBiteEvent.class, bites, event -> event.hook() == hook);
        // a hook one tick from a bite: catchingFish counts the wait down by 1 (0 under a roof, so retry)
        for (int i = 0; i < 20 && bites.get() == 0; i++) {
            untilHooked.setInt(hook, 1);
            catching.invoke(hook, hook.blockPosition());
        }
        boolean noBite = nibble.getInt(hook) == 0;
        proof.clearListeners();
        for (int i = 0; i < 20 && nibble.getInt(hook) == 0; i++) {
            untilHooked.setInt(hook, 1);
            catching.invoke(hook, hook.blockPosition());
        }
        boolean bitten = nibble.getInt(hook) > 0;
        proof.check(bites.get() == 1 && noBite && bitten, "fishing bite canceled fired=" + bites.get() + " no bite="
                + noBite + " then bitten=" + bitten);

        AtomicInteger catches = new AtomicInteger();
        listenWhile(FishingCatchEvent.class, event -> event.hook() == hook, event -> {
            catches.incrementAndGet();
            event.items().clear();
            event.items().add(new ItemStack(Items.DIAMOND));
        });
        hook.retrieve(angler.getMainHandItem());
        proof.clearListeners();
        List<ItemEntity> caught = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3.0));
        boolean diamond = caught.size() == 1 && caught.get(0).getItem().is(Items.DIAMOND);
        caught.forEach(Entity::discard);
        proof.check(catches.get() == 1 && diamond, "fishing catch changed fired=" + catches.get() + " diamond=" + diamond
                + " items=" + caught.size());

        Entity pig = create(EntityTypes.PIG, pos.east(2));
        FishingHook pulling = new FishingHook(angler, level, 0, 0);
        level.addFreshEntity(pulling);
        spawned.add(pulling);
        declared(FishingHook.class, "setHookedEntity", Entity.class).invoke(pulling, pig);
        AtomicInteger pulls = new AtomicInteger();
        cancelWhile(FishingPullEvent.class, pulls, event -> event.entity() == pig);
        pulling.retrieve(angler.getMainHandItem());
        boolean still = pig.getDeltaMovement().lengthSqr() == 0.0;
        proof.check(pulls.get() == 1 && still, "fishing pull canceled fired=" + pulls.get() + " still=" + still);
    }

    private void checkCloud(BlockPos pos) {
        Entity pig = create(EntityTypes.PIG, pos);
        AreaEffectCloud cloud = EntityTypes.AREA_EFFECT_CLOUD.create(level, EntitySpawnReason.COMMAND);
        cloud.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        cloud.setPotionContents(new PotionContents(Potions.SLOWNESS));
        cloud.setRadius(3.0F);
        cloud.setWaitTime(0);
        cloud.setDuration(600);
        level.addFreshEntity(cloud);
        spawned.add(cloud);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(AreaEffectCloudApplyEvent.class, fired, event -> event.cloud() == cloud && event.entity() == pig);
        for (int i = 0; i < 20 && fired.get() == 0; i++) {
            cloud.tick();
        }
        boolean clean = !((net.minecraft.world.entity.LivingEntity) pig).hasEffect(MobEffects.SLOWNESS);
        proof.clearListeners();
        Entity other = create(EntityTypes.PIG, pos);
        for (int i = 0; i < 20 && !((net.minecraft.world.entity.LivingEntity) other).hasEffect(MobEffects.SLOWNESS); i++) {
            cloud.tick();
        }
        boolean slowed = ((net.minecraft.world.entity.LivingEntity) other).hasEffect(MobEffects.SLOWNESS);
        proof.check(fired.get() == 1 && clean && slowed, "area effect cloud canceled fired=" + fired.get() + " clean="
                + clean + " then slowed=" + slowed);
    }

    private void checkGolem(BlockPos pos) {
        set(pos, Blocks.SNOW_BLOCK.defaultBlockState());
        set(pos.above(), Blocks.SNOW_BLOCK.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(GolemBuildEvent.class, fired, event -> event.type() == EntityTypes.SNOW_GOLEM
                && event.pos().equals(pos.above(2)));
        set(pos.above(2), Blocks.CARVED_PUMPKIN.defaultBlockState());
        boolean kept = level.getBlockState(pos).is(Blocks.SNOW_BLOCK) && level.getBlockState(pos.above(2)).is(Blocks.CARVED_PUMPKIN);
        proof.clearListeners();
        set(pos.above(2), Blocks.AIR.defaultBlockState());
        set(pos.above(2), Blocks.CARVED_PUMPKIN.defaultBlockState());
        List<SnowGolem> golems = level.getEntitiesOfClass(SnowGolem.class, new AABB(pos).inflate(3.0));
        boolean built = !golems.isEmpty() && level.getBlockState(pos).isAir();
        golems.forEach(Entity::discard);
        proof.check(fired.get() == 1 && kept && built, "golem build canceled fired=" + fired.get() + " kept=" + kept
                + " then built=" + built);
    }

    private void checkWither(BlockPos pos) {
        set(pos, Blocks.SOUL_SAND.defaultBlockState());
        set(pos.above(), Blocks.SOUL_SAND.defaultBlockState());
        set(pos.above().east(), Blocks.SOUL_SAND.defaultBlockState());
        set(pos.above().west(), Blocks.SOUL_SAND.defaultBlockState());
        set(pos.above(2).east(), Blocks.WITHER_SKELETON_SKULL.defaultBlockState());
        set(pos.above(2).west(), Blocks.WITHER_SKELETON_SKULL.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(GolemBuildEvent.class, fired, event -> event.type() == EntityTypes.WITHER);
        set(pos.above(2), Blocks.WITHER_SKELETON_SKULL.defaultBlockState());
        WitherSkullBlock.checkSpawn(level, pos.above(2));
        boolean kept = level.getBlockState(pos.above(2)).is(Blocks.WITHER_SKELETON_SKULL)
                && level.getEntitiesOfClass(WitherBoss.class, new AABB(pos).inflate(4.0)).isEmpty();
        proof.check(fired.get() >= 1 && kept, "wither build canceled fired=" + fired.get() + " kept=" + kept);
    }

    private void checkDragonPhase() {
        EnderDragon dragon = EntityTypes.ENDER_DRAGON.create(level, EntitySpawnReason.COMMAND);
        listenWhile(DragonPhaseChangeEvent.class, event -> event.dragon() == dragon
                && event.phase() == EnderDragonPhase.HOLDING_PATTERN, event -> event.setPhase(EnderDragonPhase.TAKEOFF));
        dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        boolean changed = dragon.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.TAKEOFF;
        proof.clearListeners();
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(DragonPhaseChangeEvent.class, canceled, event -> event.dragon() == dragon);
        dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING);
        boolean kept = dragon.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.TAKEOFF;
        dragon.discard();
        proof.check(changed && canceled.get() == 1 && kept, "dragon phase changed=" + changed + " canceled="
                + canceled.get() + " kept=" + kept);
    }

    private void checkWarden(BlockPos pos) {
        Warden warden = create(EntityTypes.WARDEN, pos);
        Entity pig = create(EntityTypes.PIG, pos.east(3));
        listenWhile(WardenAngerEvent.class, event -> event.warden() == warden, event -> event.setAmount(10));
        warden.increaseAngerAt(pig, 50, false);
        int changed = warden.getAngerManagement().getActiveAnger(pig);
        proof.clearListeners();
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(WardenAngerEvent.class, canceled, event -> event.warden() == warden);
        warden.increaseAngerAt(pig, 50, false);
        int kept = warden.getAngerManagement().getActiveAnger(pig);
        proof.check(changed == 10 && canceled.get() == 1 && kept == 10, "warden anger changed=" + changed + " canceled="
                + canceled.get() + " kept=" + kept);
    }

    private void checkJump(BlockPos pos) {
        Horse horse = create(EntityTypes.HORSE, pos);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(RideableJumpEvent.class, fired, event -> event.vehicle() == horse && event.power() == 60);
        horse.handleStartJump(60);
        boolean calm = !horse.isStanding();
        proof.check(fired.get() == 1 && calm, "rideable jump canceled fired=" + fired.get() + " calm=" + calm);
    }

    private void checkArmadillo(BlockPos pos) throws Exception {
        Armadillo armadillo = create(EntityTypes.ARMADILLO, pos);
        ServerPlayer player = detachedPlayer(pos.east(2));
        AtomicInteger brushed = new AtomicInteger();
        cancelWhile(ArmadilloScuteEvent.class, brushed, event -> event.armadillo() == armadillo
                && event.cause() == ArmadilloScuteEvent.Cause.BRUSH);
        armadillo.brushOffScute(player, new ItemStack(Items.BRUSH));
        boolean none = scutes(pos).isEmpty();
        proof.clearListeners();
        armadillo.brushOffScute(player, new ItemStack(Items.BRUSH));
        boolean dropped = !scutes(pos).isEmpty();
        scutes(pos).forEach(Entity::discard);
        proof.check(brushed.get() == 1 && none && dropped, "armadillo brush canceled fired=" + brushed.get() + " none="
                + none + " then dropped=" + dropped);

        Field scuteTime = Armadillo.class.getDeclaredField("scuteTime");
        scuteTime.setAccessible(true);
        scuteTime.setInt(armadillo, 1);
        AtomicInteger shed = new AtomicInteger();
        cancelWhile(ArmadilloScuteEvent.class, shed, event -> event.armadillo() == armadillo
                && event.cause() == ArmadilloScuteEvent.Cause.TIME);
        declared(Armadillo.class, "customServerAiStep", ServerLevel.class).invoke(armadillo, level);
        boolean noShed = scutes(pos).isEmpty();
        proof.clearListeners();
        proof.check(shed.get() == 1 && noShed, "armadillo shed canceled fired=" + shed.get() + " none=" + noShed);

        AtomicInteger rolls = new AtomicInteger();
        cancelWhile(ArmadilloRollEvent.class, rolls, event -> event.armadillo() == armadillo && event.rollingUp());
        armadillo.rollUp();
        boolean unrolled = !armadillo.isScared();
        proof.clearListeners();
        armadillo.rollUp();
        boolean rolled = armadillo.isScared();
        proof.check(rolls.get() == 1 && unrolled && rolled, "armadillo roll canceled fired=" + rolls.get() + " unrolled="
                + unrolled + " then rolled=" + rolled);
    }

    private List<ItemEntity> scutes(BlockPos pos) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3.0),
                item -> item.getItem().is(Items.ARMADILLO_SCUTE));
    }

    // ---- batch 9c: players and world -------------------------------------------------------

    private void checkBucketFill(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.WATER.defaultBlockState());
        ServerPlayer player = detachedPlayer(pos.above(2));
        player.setXRot(90.0F);
        player.setYRot(0.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BucketFillEvent.class, fired, event -> event.pos().equals(pos));
        Items.BUCKET.use(level, player, InteractionHand.MAIN_HAND);
        boolean wet = level.getFluidState(pos).isSource();
        proof.clearListeners();
        Items.BUCKET.use(level, player, InteractionHand.MAIN_HAND);
        boolean scooped = !level.getFluidState(pos).isSource();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && wet && scooped, "bucket fill canceled fired=" + fired.get() + " wet=" + wet
                + " then scooped=" + scooped);
    }

    private void checkDispenserFill(BlockPos pos) throws Exception {
        set(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        set(pos.east().below(), Blocks.STONE.defaultBlockState());
        set(pos.east(), Blocks.WATER.defaultBlockState());
        DispenserBlockEntity dispenser = (DispenserBlockEntity) level.getBlockEntity(pos);
        dispenser.setItem(0, new ItemStack(Items.BUCKET));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BucketFillEvent.class, fired, event -> event.pos().equals(pos.east()) && event.entity() == null);
        declared(DispenserBlock.class, "dispenseFrom", ServerLevel.class, BlockState.class, BlockPos.class)
                .invoke(Blocks.DISPENSER, level, level.getBlockState(pos), pos);
        boolean wet = level.getFluidState(pos.east()).isSource();
        dispenser.clearContent();
        set(pos.east(), Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && wet, "dispenser bucket fill canceled fired=" + fired.get() + " wet=" + wet);
    }

    private void checkBucketEmpty(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        touched.add(pos);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BucketEmptyEvent.class, fired, event -> event.pos().equals(pos));
        boolean poured = ((BucketItem) Items.WATER_BUCKET).emptyContents(null, level, pos, null);
        boolean dry = level.getBlockState(pos).isAir();
        boolean snowPoured = ((SolidBucketItem) Items.POWDER_SNOW_BUCKET).emptyContents(null, level, pos, null);
        boolean noSnow = level.getBlockState(pos).isAir();
        proof.clearListeners();
        boolean pouredAfter = ((BucketItem) Items.WATER_BUCKET).emptyContents(null, level, pos, null);
        boolean water = level.getFluidState(pos).isSource();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 2 && !poured && dry && !snowPoured && noSnow && pouredAfter && water,
                "bucket empty canceled fired=" + fired.get() + " dry=" + dry + " no snow=" + noSnow + " then water="
                        + water);
    }

    private void checkArrowPickup(BlockPos pos) {
        ServerPlayer player = detachedPlayer(pos);
        Arrow arrow = create(EntityTypes.ARROW, pos);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        arrow.setNoPhysics(true);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(ArrowPickupEvent.class, fired, event -> event.arrow() == arrow);
        arrow.playerTouch(player);
        boolean lying = !arrow.isRemoved();
        proof.clearListeners();
        arrow.playerTouch(player);
        boolean taken = arrow.isRemoved() && player.getInventory().countItem(Items.ARROW) == 1;
        proof.check(fired.get() == 1 && lying && taken, "arrow pickup canceled fired=" + fired.get() + " lying=" + lying
                + " then taken=" + taken);
    }

    private void checkRiptide(BlockPos pos) throws Exception {
        ServerPlayer player = detachedPlayer(pos);
        ItemStack trident = new ItemStack(Items.TRIDENT);
        trident.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.RIPTIDE), 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, trident);
        Field wet = Entity.class.getDeclaredField("wasTouchingWater");
        wet.setAccessible(true);
        wet.setBoolean(player, true);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(PlayerRiptideEvent.class, fired, event -> event.player() == player && event.strength() > 0.0F);
        boolean released = Items.TRIDENT.releaseUsing(trident, level, player, trident.getUseDuration(player) - 20);
        boolean still = player.getDeltaMovement().lengthSqr() == 0.0;
        proof.check(fired.get() == 1 && !released && still, "riptide canceled fired=" + fired.get() + " released="
                + released + " still=" + still);
    }

    private void checkBoost(BlockPos pos) {
        ServerPlayer player = detachedPlayer(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FIREWORK_ROCKET, 3));
        player.startFallFlying();
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(ElytraBoostEvent.class, fired, event -> event.player() == player);
        Items.FIREWORK_ROCKET.use(level, player, InteractionHand.MAIN_HAND);
        boolean kept = player.getMainHandItem().getCount() == 3
                && level.getEntitiesOfClass(FireworkRocketEntity.class, new AABB(pos).inflate(4.0)).isEmpty();
        proof.check(fired.get() == 1 && kept, "elytra boost canceled fired=" + fired.get() + " kept=" + kept);
    }

    private void checkWorkstations(BlockPos pos) {
        ServerPlayer player = detachedPlayer(pos);
        StonecutterMenu cutter = new StonecutterMenu(1, player.getInventory(), ContainerLevelAccess.create(level, pos));
        cutter.getSlot(0).set(new ItemStack(Items.STONE));
        AtomicInteger cuts = new AtomicInteger();
        listenWhile(WorkstationResultEvent.class, event -> event.menu() == cutter, event -> {
            cuts.incrementAndGet();
            event.setResult(new ItemStack(Items.DIAMOND, 2));
        });
        cutter.clickMenuButton(player, 0);
        boolean cutChanged = cutter.getSlot(1).getItem().is(Items.DIAMOND) && cutter.getSlot(1).getItem().getCount() == 2;
        proof.clearListeners();
        proof.check(cuts.get() == 1 && cutChanged, "stonecutter result changed fired=" + cuts.get() + " diamonds="
                + cutChanged);

        LoomMenu loom = new LoomMenu(2, player.getInventory(), ContainerLevelAccess.create(level, pos));
        AtomicInteger weaves = new AtomicInteger();
        cancelWhile(WorkstationResultEvent.class, weaves, event -> event.menu() == loom
                && event.kind() == WorkstationResultEvent.Kind.LOOM);
        loom.getSlot(0).set(new ItemStack(Items.BANNER.white()));
        loom.getSlot(1).set(new ItemStack(Items.DYE.red()));
        loom.clickMenuButton(player, 0);
        boolean noBanner = loom.getSlot(3).getItem().isEmpty();
        proof.clearListeners();
        proof.check(weaves.get() >= 1 && noBanner, "loom result canceled fired=" + weaves.get() + " empty=" + noBanner);

        CartographyTableMenu table = new CartographyTableMenu(3, player.getInventory(),
                ContainerLevelAccess.create(level, pos));
        AtomicInteger maps = new AtomicInteger();
        cancelWhile(WorkstationResultEvent.class, maps, event -> event.menu() == table);
        table.getSlot(0).set(MapItem.create(level, pos.getX(), pos.getZ(), (byte) 0, true, false));
        table.getSlot(1).set(new ItemStack(Items.PAPER));
        boolean noMap = table.getSlot(2).getItem().isEmpty();
        proof.check(maps.get() >= 1 && noMap, "cartography table result canceled fired=" + maps.get() + " empty=" + noMap);
    }

    private void checkAnvil(BlockPos pos) throws Exception {
        set(pos, Blocks.ANVIL.defaultBlockState());
        ServerPlayer player = detachedPlayer(pos.above());
        AnvilMenu menu = new AnvilMenu(4, player.getInventory(), ContainerLevelAccess.create(level, pos));
        Method onTake = declared(AnvilMenu.class, "onTake", net.minecraft.world.entity.player.Player.class, ItemStack.class);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(AnvilDamageEvent.class, fired, event -> event.pos().equals(pos)
                && event.cause() == AnvilDamageEvent.Cause.USE);
        // the anvil wears with a 12 % chance per use: use it until it would once
        for (int i = 0; i < 400 && fired.get() == 0; i++) {
            onTake.invoke(menu, player, ItemStack.EMPTY);
        }
        boolean intact = level.getBlockState(pos).is(Blocks.ANVIL);
        proof.check(fired.get() == 1 && intact, "anvil damage canceled fired=" + fired.get() + " intact=" + intact);
    }

    private void checkLodestone(BlockPos pos) {
        set(pos, Blocks.LODESTONE.defaultBlockState());
        ServerPlayer player = detachedPlayer(pos.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COMPASS));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(LodestoneBindEvent.class, fired, event -> event.pos().equals(pos));
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean unbound = !player.getMainHandItem().has(DataComponents.LODESTONE_TRACKER);
        proof.clearListeners();
        player.getMainHandItem().useOn(useOn(player, pos, Direction.UP));
        boolean bound = player.getMainHandItem().has(DataComponents.LODESTONE_TRACKER);
        proof.check(fired.get() == 1 && unbound && bound, "lodestone bind canceled fired=" + fired.get() + " unbound="
                + unbound + " then bound=" + bound);
    }

    private void checkSpectate(BlockPos pos) {
        ServerPlayer player = detachedPlayer(pos);
        Entity pig = create(EntityTypes.PIG, pos.east(2));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(PlayerSpectateEvent.class, fired, event -> event.player() == player && event.target() == pig);
        player.setCamera(pig);
        boolean own = player.getCamera() == player;
        proof.check(fired.get() == 1 && own, "spectate canceled fired=" + fired.get() + " own camera=" + own);
    }

    private void checkMap(BlockPos pos) {
        List<MapCreateEvent> seen = new ArrayList<>();
        listenWhile(MapCreateEvent.class, event -> event.cause() == MapCreateEvent.Cause.NEW, seen::add);
        ItemStack map = MapItem.create(level, pos.getX(), pos.getZ(), (byte) 1, true, false);
        boolean matches = seen.size() == 1 && seen.get(0).mapId().equals(map.get(DataComponents.MAP_ID))
                && seen.get(0).data().scale == 1;
        proof.check(matches, "map create fired=" + seen.size() + " id and scale match=" + matches);
    }

    private void checkBorder() {
        WorldBorder border = level.getWorldBorder();
        double size = border.getSize();
        double x = border.getCenterX();
        double z = border.getCenterZ();
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(WorldBorderChangeEvent.class, fired, event -> event.border() == border);
        border.setSize(size - 10.0);
        border.setCenter(x + 5.0, z);
        border.lerpSizeBetween(size, size - 10.0, 1000L, level.getGameTime());
        boolean kept = border.getSize() == size && border.getCenterX() == x && border.getCenterZ() == z;
        proof.check(fired.get() == 3 && kept, "world border canceled fired=" + fired.get() + " kept=" + kept);
    }

    private void checkClock() {
        Holder<WorldClock> clock = level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK)
                .getOrThrow(WorldClocks.OVERWORLD);
        ServerClockManager clocks = level.getServer().clockManager();
        long ticks = clocks.getInstance(clock).totalTicks();
        boolean paused = clocks.getInstance(clock).isPaused();
        float rate = clocks.getInstance(clock).rate();
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(WorldClockChangeEvent.class, fired, event -> event.clock().equals(clock));
        clocks.addTicks(clock, 1000);
        clocks.setTotalTicks(clock, ticks + 5000L);
        clocks.setPaused(clock, !paused);
        clocks.setRate(clock, rate * 2.0F + 1.0F);
        boolean kept = clocks.getInstance(clock).totalTicks() == ticks && clocks.getInstance(clock).isPaused() == paused
                && clocks.getInstance(clock).rate() == rate;
        proof.check(fired.get() == 4 && kept, "world clock canceled fired=" + fired.get() + " kept=" + kept);
    }

    private void checkEndPortal(BlockPos center) {
        BlockPos last = center.north(2);
        for (int i = -1; i <= 1; i++) {
            frame(center.offset(i, 0, -2), Direction.SOUTH, center.offset(i, 0, -2).equals(last));
            frame(center.offset(i, 0, 2), Direction.NORTH, false);
            frame(center.offset(-2, 0, i), Direction.EAST, false);
            frame(center.offset(2, 0, i), Direction.WEST, false);
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                touched.add(center.offset(dx, 0, dz));
            }
        }
        ServerPlayer player = detachedPlayer(last.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ENDER_EYE));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(EndPortalCreateEvent.class, fired, event -> event.pos().equals(last));
        player.getMainHandItem().useOn(useOn(player, last, Direction.UP));
        boolean eye = level.getBlockState(last).getValue(EndPortalFrameBlock.HAS_EYE);
        boolean closed = !level.getBlockState(center).is(Blocks.END_PORTAL);
        proof.check(fired.get() == 1 && eye && closed, "end portal canceled fired=" + fired.get() + " eye=" + eye
                + " closed=" + closed);
    }

    private void frame(BlockPos pos, Direction facing, boolean empty) {
        set(pos, Blocks.END_PORTAL_FRAME.defaultBlockState().setValue(EndPortalFrameBlock.FACING, facing)
                .setValue(EndPortalFrameBlock.HAS_EYE, !empty));
    }

    private void checkGateway(BlockPos pos) {
        set(pos, Blocks.END_GATEWAY.defaultBlockState());
        TheEndGatewayBlockEntity gateway = (TheEndGatewayBlockEntity) level.getBlockEntity(pos);
        gateway.setExitPosition(pos.above(10), true);
        Entity pig = create(EntityTypes.PIG, pos.east(2));
        EndGatewayBlock block = (EndGatewayBlock) Blocks.END_GATEWAY;
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(EndGatewayTeleportEvent.class, fired, event -> event.entity() == pig);
        boolean blocked = block.getPortalDestination(level, pig, pos) == null;
        proof.clearListeners();
        boolean open = block.getPortalDestination(level, pig, pos) != null;
        proof.check(fired.get() == 1 && blocked && open, "end gateway canceled fired=" + fired.get() + " blocked="
                + blocked + " then open=" + open);
    }

    private void checkStructures() {
        // a fresh, far-away area each run: structure starts are only decided when chunks first generate
        long slot = level.getRandom().nextInt(4096);
        int originX = 3000 + (int) (slot % 64L) * 40;
        int originZ = -3000 - (int) (slot / 64L) * 40;
        AtomicInteger seen = new AtomicInteger();
        java.util.concurrent.atomic.AtomicReference<StructureGenerateEvent> first =
                new java.util.concurrent.atomic.AtomicReference<>();
        proof.listen(StructureGenerateEvent.class, event -> {
            if (event.dimension() == level.dimension()) {
                seen.incrementAndGet();
                if (first.compareAndSet(null, event)) {
                    event.setCanceled(true);
                }
            }
        });
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                level.getChunk(originX + dx, originZ + dz, ChunkStatus.STRUCTURE_STARTS, true);
            }
        }
        proof.clearListeners();
        StructureGenerateEvent canceled = first.get();
        if (canceled == null) {
            proof.check(true, "structure generate audit-only reason=no-structure-in-area chunks=256");
            return;
        }
        boolean absent = level.getChunk(canceled.chunkPos().x(), canceled.chunkPos().z(), ChunkStatus.STRUCTURE_STARTS, true)
                .getStartForStructure(canceled.structure().value()) == null;
        proof.check(absent, "structure generate canceled seen=" + seen.get() + " first="
                + canceled.structure().getRegisteredName() + " absent=" + absent);
    }

    // ---- batch 10 ------------------------------------------------------------------------------

    private void checkExperimentalRedstone(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.REDSTONE_WIRE.defaultBlockState());
        ExperimentalRedstoneWireEvaluator evaluator = new ExperimentalRedstoneWireEvaluator(
                (RedstoneWireBlock) Blocks.REDSTONE_WIRE);
        // no neighbor updates: only the experimental evaluator below changes the wire
        touched.add(pos.east());
        level.setBlock(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
        listenWhile(RedstoneWirePowerEvent.class, event -> event.pos().equals(pos), event -> event.setPower(7));
        evaluator.updatePowerStrength(level, pos, level.getBlockState(pos), Orientation.random(level.getRandom()), false);
        int changed = level.getBlockState(pos).getValue(RedstoneWireBlock.POWER);
        proof.clearListeners();
        level.setBlock(pos.east(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(RedstoneWirePowerEvent.class, canceled, event -> event.pos().equals(pos));
        evaluator.updatePowerStrength(level, pos, level.getBlockState(pos), Orientation.random(level.getRandom()), false);
        int kept = level.getBlockState(pos).getValue(RedstoneWireBlock.POWER);
        proof.check(changed == 7 && canceled.get() == 1 && kept == 7, "experimental redstone changed=" + changed
                + " canceled=" + canceled.get() + " kept=" + kept);
    }

    private void checkLightningCopper(BlockPos pos) throws Exception {
        Block oxidized = Blocks.COPPER_BLOCK.weathering().oxidized();
        set(pos, oxidized.defaultBlockState());
        Method clear = declared(LightningBolt.class, "clearCopperOnLightningStrike",
                net.minecraft.world.level.Level.class, BlockPos.class);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(LightningCopperCleanEvent.class, fired, event -> event.pos().equals(pos));
        clear.invoke(null, level, pos);
        boolean kept = level.getBlockState(pos).is(oxidized);
        proof.clearListeners();
        clear.invoke(null, level, pos);
        boolean cleaned = !level.getBlockState(pos).is(oxidized);
        proof.check(fired.get() >= 1 && kept && cleaned, "lightning copper clean canceled fired=" + fired.get() + " kept="
                + kept + " then cleaned=" + cleaned);
    }

    private void checkFrostWalker(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.WATER.defaultBlockState());
        Entity pig = create(EntityTypes.PIG, pos.above());
        ReplaceDisk frost = new ReplaceDisk(LevelBasedValue.constant(1.0F), LevelBasedValue.constant(1.0F), Vec3i.ZERO,
                Optional.of(BlockPredicate.matchesBlocks(Blocks.WATER)),
                BlockStateProvider.holderOf(Blocks.FROSTED_ICE), Optional.empty());
        EnchantedItemInUse boots = new EnchantedItemInUse(new ItemStack(Items.DIAMOND_BOOTS), EquipmentSlot.FEET,
                (net.minecraft.world.entity.LivingEntity) pig);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(EnchantmentReplaceBlockEvent.class, fired, event -> event.pos().equals(pos));
        frost.apply(level, 1, boots, pig, Vec3.atCenterOf(pos));
        boolean water = level.getBlockState(pos).is(Blocks.WATER);
        proof.clearListeners();
        listenWhile(EnchantmentReplaceBlockEvent.class, event -> event.pos().equals(pos),
                event -> event.setNewState(Blocks.PACKED_ICE.defaultBlockState()));
        frost.apply(level, 1, boots, pig, Vec3.atCenterOf(pos));
        boolean packed = level.getBlockState(pos).is(Blocks.PACKED_ICE);
        proof.check(fired.get() == 1 && water && packed, "frost walker canceled fired=" + fired.get() + " water=" + water
                + " changed=" + packed);
    }

    private void checkSculkSpread(BlockPos pos) throws Exception {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.SCULK_VEIN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(Direction.DOWN), true));
        Method place = declared(SculkVeinBlock.class, "attemptPlaceSculk", SculkSpreader.class,
                net.minecraft.world.level.LevelAccessor.class, BlockPos.class, RandomSource.class);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(SculkSpreadEvent.class, fired, event -> event.pos().equals(pos.below())
                && event.kind() == SculkSpreadEvent.Kind.SCULK);
        place.invoke(Blocks.SCULK_VEIN, SculkSpreader.createLevelSpreader(), level, pos, level.getRandom());
        boolean stone = level.getBlockState(pos.below()).is(Blocks.STONE);
        proof.clearListeners();
        place.invoke(Blocks.SCULK_VEIN, SculkSpreader.createLevelSpreader(), level, pos, level.getRandom());
        boolean sculk = level.getBlockState(pos.below()).is(Blocks.SCULK);
        clearAround(pos, 2, Blocks.SCULK_VEIN);
        proof.check(fired.get() == 1 && stone && sculk, "sculk spread canceled fired=" + fired.get() + " stone=" + stone
                + " then sculk=" + sculk);

        BlockPos bed = pos.west(4);
        set(bed, Blocks.SCULK.defaultBlockState());
        touched.add(bed.above());
        AtomicInteger growths = new AtomicInteger();
        cancelWhile(SculkSpreadEvent.class, growths, event -> event.pos().equals(bed.above())
                && event.kind() == SculkSpreadEvent.Kind.GROWTH);
        ((SculkBlock) Blocks.SCULK).attemptUseCharge(new SculkSpreader.ChargeCursor(bed, 10), level, bed.east(30), ZERO,
                SculkSpreader.createLevelSpreader(), true);
        boolean bare = level.getBlockState(bed.above()).isAir();
        proof.check(growths.get() == 1 && bare, "sculk growth canceled fired=" + growths.get() + " bare=" + bare);
    }

    private void clearAround(BlockPos pos, int radius, Block block) {
        BlockPos.betweenClosedStream(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))
                .filter(p -> level.getBlockState(p).is(block)).map(BlockPos::immutable).toList()
                .forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
    }

    private void checkBundle(BlockPos pos) {
        ServerPlayer player = detachedPlayer(pos);
        // the bundle tells the open menu that slots changed; the inventory menu would sync the crafting
        // result over the (missing) connection, a plain chest menu does not
        player.containerMenu = net.minecraft.world.inventory.ChestMenu.oneRow(99, player.getInventory());
        Slot slot = player.inventoryMenu.getSlot(36);
        slot.set(new ItemStack(Items.DIAMOND));
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        AtomicInteger inserts = new AtomicInteger();
        cancelWhile(BundleChangeEvent.class, inserts, event -> event.bundle() == bundle
                && event.kind() == BundleChangeEvent.Kind.INSERT);
        Items.BUNDLE.overrideStackedOnOther(bundle, slot, ClickAction.PRIMARY, player);
        boolean outside = slot.getItem().is(Items.DIAMOND) && bundleEmpty(bundle);
        proof.clearListeners();
        Items.BUNDLE.overrideStackedOnOther(bundle, slot, ClickAction.PRIMARY, player);
        boolean inside = slot.getItem().isEmpty() && !bundleEmpty(bundle);
        AtomicInteger removes = new AtomicInteger();
        cancelWhile(BundleChangeEvent.class, removes, event -> event.bundle() == bundle
                && event.kind() == BundleChangeEvent.Kind.REMOVE && event.item().is(Items.DIAMOND));
        Items.BUNDLE.overrideStackedOnOther(bundle, slot, ClickAction.SECONDARY, player);
        boolean stillInside = slot.getItem().isEmpty() && !bundleEmpty(bundle);
        proof.check(inserts.get() == 1 && outside && inside && removes.get() == 1 && stillInside,
                "bundle canceled insert=" + inserts.get() + " outside=" + outside + " then inside=" + inside
                        + " canceled remove=" + removes.get() + " still inside=" + stillInside);
    }

    private static boolean bundleEmpty(ItemStack bundle) {
        BundleContents contents = bundle.get(DataComponents.BUNDLE_CONTENTS);
        return contents == null || contents.isEmpty();
    }

    private void checkBookshelf(BlockPos pos) throws Exception {
        set(pos, Blocks.CHISELED_BOOKSHELF.defaultBlockState());
        ChiseledBookShelfBlockEntity shelf = (ChiseledBookShelfBlockEntity) level.getBlockEntity(pos);
        ServerPlayer player = detachedPlayer(pos.above());
        Method add = declared(ChiseledBookShelfBlock.class, "addBook", net.minecraft.world.level.Level.class, BlockPos.class,
                net.minecraft.world.entity.player.Player.class, ChiseledBookShelfBlockEntity.class, ItemStack.class, int.class);
        Method remove = declared(ChiseledBookShelfBlock.class, "removeBook", net.minecraft.world.level.Level.class,
                BlockPos.class, net.minecraft.world.entity.player.Player.class, ChiseledBookShelfBlockEntity.class, int.class);
        AtomicInteger adds = new AtomicInteger();
        cancelWhile(ChiseledBookshelfEvent.class, adds, event -> event.pos().equals(pos)
                && event.kind() == ChiseledBookshelfEvent.Kind.ADD);
        add.invoke(null, level, pos, player, shelf, new ItemStack(Items.BOOK), 0);
        boolean empty = shelf.getItem(0).isEmpty();
        proof.clearListeners();
        add.invoke(null, level, pos, player, shelf, new ItemStack(Items.BOOK), 0);
        boolean added = shelf.getItem(0).is(Items.BOOK);
        AtomicInteger removes = new AtomicInteger();
        cancelWhile(ChiseledBookshelfEvent.class, removes, event -> event.pos().equals(pos)
                && event.kind() == ChiseledBookshelfEvent.Kind.REMOVE && event.book().is(Items.BOOK));
        remove.invoke(null, level, pos, player, shelf, 0);
        boolean kept = shelf.getItem(0).is(Items.BOOK);
        shelf.clearContent();
        proof.check(adds.get() == 1 && empty && added && removes.get() == 1 && kept, "chiseled bookshelf canceled add="
                + adds.get() + " empty=" + empty + " then added=" + added + " canceled remove=" + removes.get()
                + " kept=" + kept);
    }

    private void checkBrush(BlockPos pos) throws Exception {
        set(pos, Blocks.SUSPICIOUS_SAND.defaultBlockState());
        BrushableBlockEntity sand = (BrushableBlockEntity) level.getBlockEntity(pos);
        Field item = BrushableBlockEntity.class.getDeclaredField("item");
        item.setAccessible(true);
        item.set(sand, new ItemStack(Items.DIAMOND));
        ServerPlayer player = detachedPlayer(pos.above());
        Method completed = declared(BrushableBlockEntity.class, "brushingCompleted", ServerLevel.class,
                net.minecraft.world.entity.LivingEntity.class, ItemStack.class);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BrushCompleteEvent.class, fired, event -> event.pos().equals(pos) && event.item().is(Items.DIAMOND));
        completed.invoke(sand, level, player, new ItemStack(Items.BRUSH));
        boolean kept = level.getBlockState(pos).is(Blocks.SUSPICIOUS_SAND) && itemsNear(pos).isEmpty();
        proof.clearListeners();
        listenWhile(BrushCompleteEvent.class, event -> event.pos().equals(pos),
                event -> event.setItem(new ItemStack(Items.EMERALD)));
        completed.invoke(sand, level, player, new ItemStack(Items.BRUSH));
        List<ItemEntity> drops = itemsNear(pos);
        boolean emerald = drops.size() == 1 && drops.get(0).getItem().is(Items.EMERALD)
                && level.getBlockState(pos).is(Blocks.SAND);
        drops.forEach(Entity::discard);
        proof.check(fired.get() == 1 && kept && emerald, "brush complete canceled fired=" + fired.get() + " kept=" + kept
                + " changed=" + emerald);
    }

    private List<ItemEntity> itemsNear(BlockPos pos) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0), entity -> !entity.isRemoved());
    }

    private void checkDecoratedPot(BlockPos pos) {
        set(pos, Blocks.DECORATED_POT.defaultBlockState());
        DecoratedPotBlockEntity pot = (DecoratedPotBlockEntity) level.getBlockEntity(pos);
        ServerPlayer player = detachedPlayer(pos.above());
        ItemStack diamonds = new ItemStack(Items.DIAMOND, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, diamonds);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        AtomicInteger inserts = new AtomicInteger();
        cancelWhile(DecoratedPotInsertEvent.class, inserts, event -> event.pos().equals(pos));
        level.getBlockState(pos).useItemOn(diamonds, level, player, InteractionHand.MAIN_HAND, hit);
        boolean empty = pot.getTheItem().isEmpty() && diamonds.getCount() == 3;
        proof.clearListeners();
        level.getBlockState(pos).useItemOn(diamonds, level, player, InteractionHand.MAIN_HAND, hit);
        boolean filled = pot.getTheItem().is(Items.DIAMOND);
        proof.check(inserts.get() == 1 && empty && filled, "decorated pot insert canceled fired=" + inserts.get()
                + " empty=" + empty + " then filled=" + filled);

        Arrow arrow = create(EntityTypes.ARROW, pos.above(2));
        AtomicInteger shatters = new AtomicInteger();
        cancelWhile(DecoratedPotShatterEvent.class, shatters, event -> event.pos().equals(pos));
        level.getBlockState(pos).onProjectileHit(level, level.getBlockState(pos), hit, arrow);
        boolean whole = level.getBlockState(pos).is(Blocks.DECORATED_POT);
        pot.setTheItem(ItemStack.EMPTY);
        proof.check(shatters.get() == 1 && whole, "decorated pot shatter canceled fired=" + shatters.get() + " whole="
                + whole);
    }

    private void checkCreakingHeart(BlockPos pos) throws Exception {
        set(pos.above(), Blocks.PALE_OAK_LOG.defaultBlockState());
        set(pos.below(), Blocks.PALE_OAK_LOG.defaultBlockState());
        set(pos, Blocks.CREAKING_HEART.defaultBlockState().setValue(CreakingHeartBlock.STATE, CreakingHeartState.AWAKE)
                .setValue(CreakingHeartBlock.NATURAL, true));
        CreakingHeartBlockEntity heart = (CreakingHeartBlockEntity) level.getBlockEntity(pos);
        AtomicInteger spawns = new AtomicInteger();
        cancelWhile(CreakingSpawnEvent.class, spawns, event -> event.heartPos().equals(pos));
        Object protector = declared(CreakingHeartBlockEntity.class, "spawnProtector", ServerLevel.class,
                CreakingHeartBlockEntity.class).invoke(null, level, heart);
        proof.clearListeners();
        proof.check(spawns.get() == 1 && protector == null, "creaking spawn canceled fired=" + spawns.get() + " none="
                + (protector == null));

        Creaking creaking = create(EntityTypes.CREAKING, pos.east(3));
        heart.setCreakingInfo(creaking);
        AtomicInteger resin = new AtomicInteger();
        cancelWhile(ResinSpreadEvent.class, resin, event -> event.pos().distSqr(pos) <= 16.0);
        heart.creakingHurt();
        boolean noResin = BlockPos.betweenClosedStream(pos.offset(-3, -3, -3), pos.offset(3, 3, 3))
                .noneMatch(p -> level.getBlockState(p).is(Blocks.RESIN_CLUMP));
        proof.check(resin.get() >= 1 && noResin, "resin spread canceled fired=" + resin.get() + " none=" + noResin);
    }

    private void checkTransport(BlockPos pos) throws Exception {
        set(pos, Blocks.CHEST.defaultBlockState());
        set(pos.east(2), Blocks.CHEST.defaultBlockState());
        ChestBlockEntity source = (ChestBlockEntity) level.getBlockEntity(pos);
        ChestBlockEntity target = (ChestBlockEntity) level.getBlockEntity(pos.east(2));
        source.setItem(0, new ItemStack(Items.DIAMOND, 5));
        CopperGolem golem = create(EntityTypes.COPPER_GOLEM, pos.east());
        TransportItemsBetweenContainers behavior = new TransportItemsBetweenContainers(1.0F, state -> true, state -> true,
                1, 1, Map.of(), mob -> { }, transportTarget -> true);
        Method pickUp = declared(TransportItemsBetweenContainers.class, "pickUpItems", PathfinderMob.class, Container.class);
        Method putDown = declared(TransportItemsBetweenContainers.class, "putDownItem", PathfinderMob.class, Container.class);
        AtomicInteger picks = new AtomicInteger();
        cancelWhile(MobItemTransportEvent.class, picks, event -> event.mob() == golem
                && event.kind() == MobItemTransportEvent.Kind.PICK_UP);
        pickUp.invoke(behavior, golem, source);
        boolean stayed = source.getItem(0).getCount() == 5 && golem.getMainHandItem().isEmpty();
        proof.clearListeners();
        golem.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.EMERALD));
        AtomicInteger puts = new AtomicInteger();
        cancelWhile(MobItemTransportEvent.class, puts, event -> event.mob() == golem
                && event.kind() == MobItemTransportEvent.Kind.PUT_DOWN);
        putDown.invoke(behavior, golem, target);
        boolean carried = golem.getMainHandItem().is(Items.EMERALD) && target.isEmpty();
        source.clearContent();
        target.clearContent();
        proof.check(picks.get() == 1 && stayed && puts.get() == 1 && carried, "copper golem transport canceled pick="
                + picks.get() + " stayed=" + stayed + " put=" + puts.get() + " carried=" + carried);
    }

    private void checkGoatRam(BlockPos pos) throws Exception {
        Goat goat = create(EntityTypes.GOAT, pos);
        Pig pig = create(EntityTypes.PIG, pos);
        float health = pig.getHealth();
        RamTarget ram = new RamTarget(g -> UniformInt.of(10, 20), TargetingConditions.forNonCombat(), 2.0F, g -> 2.5,
                g -> SoundEvents.GOAT_RAM_IMPACT, g -> SoundEvents.GOAT_HORN_BREAK);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(GoatRamEvent.class, fired, event -> event.goat() == goat && event.target() == pig);
        declared(RamTarget.class, "tick", ServerLevel.class, Goat.class, long.class).invoke(ram, level, goat, 0L);
        boolean unhurt = pig.getHealth() == health && pig.getDeltaMovement().lengthSqr() == 0.0;
        proof.check(fired.get() == 1 && unhurt, "goat ram canceled fired=" + fired.get() + " unhurt=" + unhurt);
    }

    // ---- helpers ---------------------------------------------------------------------------

    private UseOnContext useOn(ServerPlayer player, BlockPos pos, Direction face) {
        Vec3 hit = Vec3.atCenterOf(pos).relative(face, 0.5);
        return new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, pos, false));
    }

    // ---- batch 11 ---------------------------------------------------------------------------

    private void checkSnifferDig(BlockPos pos) throws Exception {
        net.minecraft.world.entity.animal.sniffer.Sniffer sniffer =
                create(EntityTypes.SNIFFER, pos);
        AABB area = new AABB(pos).inflate(5.0);
        AtomicInteger fired = new AtomicInteger();
        listenWhile(net.weaver.api.game.event.living.SnifferDigEvent.class, event -> event.sniffer() == sniffer,
                event -> {
                    fired.incrementAndGet();
                    event.setItem(new ItemStack(Items.DIAMOND));
                });
        declared(net.minecraft.world.entity.animal.sniffer.Sniffer.class, "dropSeed").invoke(sniffer);
        boolean replaced = !level.getEntitiesOfClass(ItemEntity.class, area,
                item -> item.getItem().is(Items.DIAMOND)).isEmpty();
        proof.check(fired.get() >= 1 && replaced, "SnifferDigEvent fired=" + fired.get() + " item replaced=" + replaced);
        proof.clearListeners();
        discardLoose(area);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.SnifferDigEvent.class, canceled, event -> event.sniffer() == sniffer);
        declared(net.minecraft.world.entity.animal.sniffer.Sniffer.class, "dropSeed").invoke(sniffer);
        boolean nothing = level.getEntitiesOfClass(ItemEntity.class, area).isEmpty();
        proof.check(canceled.get() >= 1 && nothing, "SnifferDigEvent canceled=" + canceled.get() + " nothing dropped=" + nothing);
    }

    private void checkWindCharge(BlockPos pos) throws Exception {
        set(pos, Blocks.STONE.defaultBlockState());
        Method onHitBlock = declared(net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge.class,
                "onHitBlock", BlockHitResult.class);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        List<String> kinds = new ArrayList<>();
        AtomicReference<Vec3> moved = new AtomicReference<>();
        net.minecraft.world.entity.Entity thrown = create(EntityTypes.WIND_CHARGE, pos.above(2));
        net.minecraft.world.entity.Entity breeze = create(EntityTypes.BREEZE_WIND_CHARGE, pos.above(3));
        listenWhile(net.weaver.api.game.event.world.WindChargeBurstEvent.class,
                event -> event.charge() == thrown || event.charge() == breeze, event -> {
                    kinds.add(event.kind().name());
                    Vec3 elsewhere = event.position().add(0, 10, 0);
                    event.setPosition(elsewhere);
                    moved.set(elsewhere);
                });
        onHitBlock.invoke(thrown, hit);
        onHitBlock.invoke(breeze, hit);
        proof.check(kinds.equals(List.of("THROWN", "BREEZE")) && moved.get() != null,
                "WindChargeBurstEvent kinds=" + kinds + " position changeable=" + (moved.get() != null));
        proof.clearListeners();
        net.minecraft.world.entity.Entity third = create(EntityTypes.WIND_CHARGE, pos.above(2));
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.WindChargeBurstEvent.class, canceled, event -> event.charge() == third);
        onHitBlock.invoke(third, hit);
        proof.check(canceled.get() == 1 && third.isRemoved(),
                "WindChargeBurstEvent canceled=" + canceled.get() + " charge used up=" + third.isRemoved());
    }

    private void checkMaceSmash(BlockPos pos) {
        net.minecraft.world.entity.monster.zombie.Zombie attacker =
                create(EntityTypes.ZOMBIE, pos);
        net.minecraft.world.entity.monster.zombie.Zombie target =
                create(EntityTypes.ZOMBIE, pos.east(2));
        attacker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.MACE));
        attacker.fallDistance = 6.0;
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Float> original = new AtomicReference<>();
        listenWhile(net.weaver.api.game.event.living.MaceSmashEvent.class, event -> event.attacker() == attacker, event -> {
            fired.incrementAndGet();
            original.set(event.bonus());
            event.setBonus(42.0F);
        });
        net.minecraft.world.damagesource.DamageSource source = level.damageSources().mobAttack(attacker);
        float bonus = Items.MACE.getAttackDamageBonus(target, 6.0F, source);
        proof.check(fired.get() == 1 && original.get() != null && original.get() > 0 && bonus == 42.0F,
                "MaceSmashEvent fired=" + fired.get() + " vanilla bonus=" + original.get() + " changed bonus=" + bonus);
        proof.clearListeners();
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.MaceSmashEvent.class, canceled, event -> event.attacker() == attacker);
        float none = Items.MACE.getAttackDamageBonus(target, 6.0F, source);
        proof.check(canceled.get() == 1 && none == 0.0F, "MaceSmashEvent canceled=" + canceled.get() + " bonus=" + none);
    }

    private void checkVaultKey(BlockPos pos) {
        BlockState active = Blocks.VAULT.defaultBlockState().setValue(net.minecraft.world.level.block.VaultBlock.STATE,
                net.minecraft.world.level.block.entity.vault.VaultState.ACTIVE);
        set(pos, active);
        if (!(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.vault.VaultBlockEntity vault)) {
            proof.check(false, "VaultKeyUseEvent no vault block entity");
            return;
        }
        ServerPlayer player = detachedPlayer(pos.above());
        ItemStack key = vault.getConfig().keyItem().copy();
        AtomicInteger uses = new AtomicInteger();
        AtomicInteger rewards = new AtomicInteger();
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.block.VaultRewardEvent.class, event -> event.pos().equals(pos),
                event -> rewards.incrementAndGet());
        listenWhile(net.weaver.api.game.event.block.VaultKeyUseEvent.class, event -> event.pos().equals(pos), event -> {
            uses.incrementAndGet();
            seen.add("valid=" + event.validKey() + "/rewarded=" + event.alreadyRewarded());
            event.setRewardAgain(true);
        });
        net.minecraft.world.level.block.entity.vault.VaultBlockEntity.Server.tryInsertKey(level, pos, active,
                vault.getConfig(), vault.getServerData(), vault.getSharedData(), player, key.copy());
        net.minecraft.world.level.block.entity.vault.VaultBlockEntity.Server.tryInsertKey(level, pos, active,
                vault.getConfig(), vault.getServerData(), vault.getSharedData(), player, key.copy());
        proof.check(uses.get() == 2 && rewards.get() == 2
                        && seen.equals(List.of("valid=true/rewarded=false", "valid=true/rewarded=true")),
                "VaultKeyUseEvent uses=" + uses.get() + " " + seen + " rewards with reward-again=" + rewards.get());
        proof.clearListeners();
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.block.VaultKeyUseEvent.class, canceled, event -> event.pos().equals(pos));
        ItemStack kept = key.copy();
        net.minecraft.world.level.block.entity.vault.VaultBlockEntity.Server.tryInsertKey(level, pos, active,
                vault.getConfig(), vault.getServerData(), vault.getSharedData(), player, kept);
        proof.check(canceled.get() == 1 && kept.getCount() == key.getCount(),
                "VaultKeyUseEvent canceled=" + canceled.get() + " key kept=" + (kept.getCount() == key.getCount()));
        discardLoose(new AABB(pos).inflate(6.0));
    }

    private void checkOminous(BlockPos pos) throws Exception {
        AABB area = new AABB(pos).inflate(4.0);
        Method spawnItem = declared(net.minecraft.world.entity.OminousItemSpawner.class, "spawnItem");
        net.minecraft.world.entity.OminousItemSpawner spawner =
                net.minecraft.world.entity.OminousItemSpawner.create(level, new ItemStack(Items.ARROW));
        spawner.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(spawner);
        spawned.add(spawner);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> projectile = new AtomicReference<>();
        listenWhile(net.weaver.api.game.event.world.OminousItemSpawnEvent.class, event -> event.spawner() == spawner,
                event -> {
                    fired.incrementAndGet();
                    projectile.set(event.projectile());
                    event.setItem(new ItemStack(Items.EMERALD));
                });
        spawnItem.invoke(spawner);
        boolean emerald = !level.getEntitiesOfClass(ItemEntity.class, area, item -> item.getItem().is(Items.EMERALD)).isEmpty();
        proof.check(fired.get() == 1 && Boolean.TRUE.equals(projectile.get()) && emerald,
                "OminousItemSpawnEvent fired=" + fired.get() + " arrow is a projectile=" + projectile.get()
                        + " replaced by an emerald=" + emerald);
        proof.clearListeners();
        discardLoose(area);
        level.getEntitiesOfClass(net.minecraft.world.entity.projectile.arrow.AbstractArrow.class, area)
                .forEach(net.minecraft.world.entity.Entity::discard);
        net.minecraft.world.entity.OminousItemSpawner second =
                net.minecraft.world.entity.OminousItemSpawner.create(level, new ItemStack(Items.ARROW));
        second.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(second);
        spawned.add(second);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.OminousItemSpawnEvent.class, canceled, event -> event.spawner() == second);
        spawnItem.invoke(second);
        boolean nothing = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.arrow.AbstractArrow.class, area).isEmpty()
                && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty();
        proof.check(canceled.get() == 1 && nothing, "OminousItemSpawnEvent canceled=" + canceled.get() + " nothing came out=" + nothing);
    }

    // ---- batch 12 ---------------------------------------------------------------------------

    private void checkDriedGhast(BlockPos pos) throws Exception {
        net.minecraft.world.level.block.DriedGhastBlock block =
                (net.minecraft.world.level.block.DriedGhastBlock) Blocks.DRIED_GHAST;
        Method wet = declared(net.minecraft.world.level.block.DriedGhastBlock.class, "tickWaterlogged", BlockState.class,
                ServerLevel.class, BlockPos.class, RandomSource.class);
        Method dry = declared(net.minecraft.world.level.block.DriedGhastBlock.class, "tick", BlockState.class,
                ServerLevel.class, BlockPos.class, RandomSource.class);
        var hydration = net.minecraft.world.level.block.DriedGhastBlock.HYDRATION_LEVEL;
        var waterlogged = net.minecraft.world.level.block.DriedGhastBlock.WATERLOGGED;
        BlockState soaking = block.defaultBlockState().setValue(hydration, 0).setValue(waterlogged, true);
        set(pos, soaking);
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.block.DriedGhastHydrationEvent.class, event -> event.pos().equals(pos), event -> {
            seen.add(event.oldHydration() + "->" + event.newHydration());
            event.setNewHydration(3);
        });
        wet.invoke(block, soaking, level, pos, level.getRandom());
        int now = level.getBlockState(pos).getValue(hydration);
        proof.check(seen.equals(List.of("0->1")) && now == 3, "DriedGhastHydrationEvent " + seen + " changed to " + now);
        proof.clearListeners();
        BlockState drying = block.defaultBlockState().setValue(hydration, 2).setValue(waterlogged, false);
        set(pos, drying);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.block.DriedGhastHydrationEvent.class, canceled, event -> event.pos().equals(pos));
        dry.invoke(block, drying, level, pos, level.getRandom());
        int kept = level.getBlockState(pos).getValue(hydration);
        proof.check(canceled.get() == 1 && kept == 2, "DriedGhastHydrationEvent drying canceled=" + canceled.get() + " kept=" + kept);
        proof.clearListeners();
        // hatching
        AABB area = new AABB(pos).inflate(4.0);
        BlockState ready = block.defaultBlockState().setValue(hydration, 3).setValue(waterlogged, true);
        set(pos, ready);
        AtomicInteger stopped = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.GhastlingHatchEvent.class, stopped, event -> event.pos().equals(pos));
        wet.invoke(block, ready, level, pos, level.getRandom());
        boolean stays = level.getBlockState(pos).is(Blocks.DRIED_GHAST)
                && level.getEntitiesOfClass(net.minecraft.world.entity.animal.happyghast.HappyGhast.class, area).isEmpty();
        proof.check(stopped.get() == 1 && stays, "GhastlingHatchEvent canceled=" + stopped.get() + " block stays, no ghastling=" + stays);
        proof.clearListeners();
        AtomicInteger hatched = new AtomicInteger();
        listenWhile(net.weaver.api.game.event.world.GhastlingHatchEvent.class, event -> event.pos().equals(pos),
                event -> hatched.incrementAndGet());
        wet.invoke(block, ready, level, pos, level.getRandom());
        List<net.minecraft.world.entity.animal.happyghast.HappyGhast> babies =
                level.getEntitiesOfClass(net.minecraft.world.entity.animal.happyghast.HappyGhast.class, area);
        proof.check(hatched.get() == 1 && babies.size() == 1 && babies.get(0).isBaby(),
                "GhastlingHatchEvent fired=" + hatched.get() + " ghastlings=" + babies.size());
        babies.forEach(Entity::discard);
        set(pos, Blocks.AIR.defaultBlockState());
    }

    private void checkCopperStatue(BlockPos pos) throws Exception {
        Method toStatue = declared(net.minecraft.world.entity.animal.golem.CopperGolem.class, "turnToStatue", ServerLevel.class);
        set(pos, Blocks.AIR.defaultBlockState());
        net.minecraft.world.entity.animal.golem.CopperGolem golem = create(EntityTypes.COPPER_GOLEM, pos);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.CopperGolemStatueEvent.class, canceled, event -> event.golem() == golem);
        toStatue.invoke(golem, level);
        proof.check(canceled.get() == 1 && !golem.isRemoved() && level.getBlockState(pos).isAir(),
                "CopperGolemStatueEvent canceled=" + canceled.get() + " still a golem=" + !golem.isRemoved());
        proof.clearListeners();
        List<String> kinds = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.living.CopperGolemStatueEvent.class, event -> event.pos().equals(pos)
                || event.golem() == golem, event -> kinds.add(event.kind().name()));
        toStatue.invoke(golem, level);
        boolean statue = level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.CopperGolemStatueBlock;
        proof.check(kinds.equals(List.of("TO_STATUE")) && golem.isRemoved() && statue,
                "CopperGolemStatueEvent " + kinds + " golem gone=" + golem.isRemoved() + " statue placed=" + statue);
        proof.clearListeners();
        // reviving an unaffected statue with an axe
        BlockPos other = pos.east(2);
        set(other, Blocks.COPPER_GOLEM_STATUE.weathering().unaffected().defaultBlockState());
        ServerPlayer player = detachedPlayer(other.north());
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(other), Direction.NORTH, other, false);
        AtomicInteger kept = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.CopperGolemStatueEvent.class, kept,
                event -> event.pos().equals(other) && event.kind() == net.weaver.api.game.event.living.CopperGolemStatueEvent.Kind.REVIVE);
        level.getBlockState(other).useItemOn(new ItemStack(Items.IRON_AXE), level, player, InteractionHand.MAIN_HAND, hit);
        boolean stillStatue = level.getBlockState(other).is(Blocks.COPPER_GOLEM_STATUE.weathering().unaffected());
        proof.check(kept.get() == 1 && stillStatue, "CopperGolemStatueEvent revive canceled=" + kept.get() + " statue stays=" + stillStatue);
        proof.clearListeners();
        AtomicReference<ServerPlayer> reviver = new AtomicReference<>();
        listenWhile(net.weaver.api.game.event.living.CopperGolemStatueEvent.class, event -> event.pos().equals(other),
                event -> reviver.set((ServerPlayer) event.player()));
        level.getBlockState(other).useItemOn(new ItemStack(Items.IRON_AXE), level, player, InteractionHand.MAIN_HAND, hit);
        AABB area = new AABB(other).inflate(3.0);
        List<net.minecraft.world.entity.animal.golem.CopperGolem> revived =
                level.getEntitiesOfClass(net.minecraft.world.entity.animal.golem.CopperGolem.class, area);
        proof.check(reviver.get() == player && !revived.isEmpty() && !level.getBlockState(other).is(Blocks.COPPER_GOLEM_STATUE.weathering().unaffected()),
                "CopperGolemStatueEvent REVIVE by the player=" + (reviver.get() == player) + " golems=" + revived.size());
        revived.forEach(Entity::discard);
        set(pos, Blocks.AIR.defaultBlockState());
        set(other, Blocks.AIR.defaultBlockState());
    }

    private void checkShelf(BlockPos pos) throws Exception {
        set(pos, Blocks.OAK_SHELF.defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ShelfBlockEntity shelf)) {
            proof.check(false, "ShelfSwapEvent no shelf block entity");
            return;
        }
        Method single = declared(net.minecraft.world.level.block.ShelfBlock.class, "swapSingleItem", ItemStack.class,
                net.minecraft.world.entity.player.Player.class, net.minecraft.world.level.block.entity.ShelfBlockEntity.class,
                int.class, net.minecraft.world.entity.player.Inventory.class);
        Method hotbar = declared(net.minecraft.world.level.block.ShelfBlock.class, "swapHotbar",
                net.minecraft.world.level.Level.class, BlockPos.class, net.minecraft.world.entity.player.Inventory.class);
        ServerPlayer player = detachedPlayer(pos.north());
        player.getInventory().setItem(player.getInventory().getSelectedSlot(), new ItemStack(Items.DIAMOND));
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.block.ShelfSwapEvent.class, event -> event.pos().equals(pos),
                event -> seen.add(event.kind() + "/" + event.slot() + "/" + event.held().getItem()));
        single.invoke(null, player.getInventory().getSelectedItem(), player, shelf, 0, player.getInventory());
        hotbar.invoke(Blocks.OAK_SHELF, level, pos, player.getInventory());
        boolean placed = shelf.getItem(0).is(Items.DIAMOND);
        proof.check(seen.size() == 2 && seen.get(0).startsWith("SINGLE/0/") && seen.get(1).startsWith("HOTBAR/-1/") && placed,
                "ShelfSwapEvent " + seen + " diamond on the shelf=" + placed);
        proof.clearListeners();
        player.getInventory().setItem(player.getInventory().getSelectedSlot(), new ItemStack(Items.EMERALD));
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.block.ShelfSwapEvent.class, canceled, event -> event.pos().equals(pos));
        Object swapped = single.invoke(null, player.getInventory().getSelectedItem(), player, shelf, 1, player.getInventory());
        Object swappedRow = hotbar.invoke(Blocks.OAK_SHELF, level, pos, player.getInventory());
        boolean untouched = shelf.getItem(1).isEmpty() && player.getInventory().getSelectedItem().is(Items.EMERALD);
        proof.check(canceled.get() == 2 && Boolean.FALSE.equals(swapped) && Boolean.FALSE.equals(swappedRow) && untouched,
                "ShelfSwapEvent canceled=" + canceled.get() + " nothing moved=" + untouched);
        shelf.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
    }

    private void checkSpear(BlockPos pos) {
        Zombie attacker = create(EntityTypes.ZOMBIE, pos);
        attacker.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SPEAR));
        attacker.setYRot(-90.0F);
        attacker.setYHeadRot(-90.0F);
        attacker.setXRot(0.0F);
        net.minecraft.world.item.component.PiercingWeapon jab =
                attacker.getMainHandItem().get(DataComponents.PIERCING_WEAPON);
        if (jab == null) {
            proof.check(false, "SpearStabEvent the iron spear has no piercing weapon component");
            return;
        }
        net.minecraft.world.item.component.AttackRange range = attacker.getAttackRangeWith(attacker.getMainHandItem());
        double reach = (range.effectiveMinRange(attacker) + range.effectiveMaxRange(attacker)) / 2.0;
        Zombie first = create(EntityTypes.ZOMBIE, pos);
        first.snapTo(attacker.getX() + reach, attacker.getY(), attacker.getZ(), 0.0F, 0.0F);
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.living.SpearStabEvent.class, event -> event.attacker() == attacker, event -> {
            seen.add(event.kind() + "/" + (event.target() == first));
            event.setDamage(100.0F);
        });
        jab.attack(attacker, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        proof.check(seen.equals(List.of("JAB/true")) && first.isDeadOrDying(),
                "SpearStabEvent " + seen + " damage raised to kill=" + first.isDeadOrDying() + " reach=" + reach);
        proof.clearListeners();
        first.discard();
        Zombie second = create(EntityTypes.ZOMBIE, pos);
        second.snapTo(attacker.getX() + reach, attacker.getY(), attacker.getZ(), 0.0F, 0.0F);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.SpearStabEvent.class, canceled, event -> event.attacker() == attacker);
        jab.attack(attacker, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        proof.check(canceled.get() == 1 && second.getHealth() == second.getMaxHealth(),
                "SpearStabEvent canceled=" + canceled.get() + " unhurt=" + (second.getHealth() == second.getMaxHealth()));
    }

    private void checkImpulse(BlockPos pos) {
        Zombie zombie = create(EntityTypes.ZOMBIE, pos);
        net.minecraft.world.item.enchantment.effects.ApplyEntityImpulse lunge =
                new net.minecraft.world.item.enchantment.effects.ApplyEntityImpulse(new Vec3(0, 0, 1), new Vec3(1, 1, 1),
                        net.minecraft.world.item.enchantment.LevelBasedValue.constant(1.0F));
        net.minecraft.world.item.enchantment.EnchantedItemInUse spear = new net.minecraft.world.item.enchantment.EnchantedItemInUse(
                new ItemStack(Items.IRON_SPEAR), net.minecraft.world.entity.EquipmentSlot.MAINHAND, zombie);
        zombie.setDeltaMovement(Vec3.ZERO);
        AtomicInteger fired = new AtomicInteger();
        listenWhile(net.weaver.api.game.event.living.EnchantmentImpulseEvent.class, event -> event.entity() == zombie, event -> {
            fired.incrementAndGet();
            event.setImpulse(new Vec3(0, 7, 0));
        });
        lunge.apply(level, 2, spear, zombie, zombie.position());
        Vec3 moved = zombie.getDeltaMovement();
        proof.check(fired.get() == 1 && Math.abs(moved.y - 7.0) < 1.0E-6 && Math.abs(moved.z) < 1.0E-6,
                "EnchantmentImpulseEvent fired=" + fired.get() + " push changed to " + moved);
        proof.clearListeners();
        zombie.setDeltaMovement(Vec3.ZERO);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.EnchantmentImpulseEvent.class, canceled, event -> event.entity() == zombie);
        lunge.apply(level, 2, spear, zombie, zombie.position());
        proof.check(canceled.get() == 1 && zombie.getDeltaMovement().lengthSqr() == 0.0,
                "EnchantmentImpulseEvent canceled=" + canceled.get() + " not pushed=" + (zombie.getDeltaMovement().lengthSqr() == 0.0));
    }

    private void checkLeash(BlockPos pos) {
        AABB area = new AABB(pos).inflate(30.0);
        net.minecraft.world.entity.animal.pig.Pig pig = create(EntityTypes.PIG, pos);
        Zombie holder = create(EntityTypes.ZOMBIE, pos.east(2));
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.living.EntityLeashEvent.class, event -> event.entity() == pig,
                event -> seen.add(event.kind() + "/" + (event.holder() == holder) + "/" + event.dropsLead()));
        pig.setLeashedTo(holder, true);
        boolean tied = pig.isLeashed() && pig.getLeashHolder() == holder;
        holder.snapTo(pos.getX() + 25.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        net.minecraft.world.entity.Leashable.tickLeash(level, pig);
        boolean snapped = !pig.isLeashed();
        proof.check(tied && snapped && seen.size() == 2 && seen.get(0).equals("ATTACH/true/false")
                        && seen.get(1).startsWith("BREAK/true/"),
                "EntityLeashEvent " + seen + " tied=" + tied + " snapped=" + snapped);
        proof.clearListeners();
        discardLoose(area);
        holder.snapTo(pos.getX() + 2.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        net.minecraft.world.entity.animal.pig.Pig other = create(EntityTypes.PIG, pos.south(2));
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.EntityLeashEvent.class, canceled,
                event -> event.entity() == other && event.kind() == net.weaver.api.game.event.living.EntityLeashEvent.Kind.ATTACH);
        other.setLeashedTo(holder, true);
        boolean notTied = !other.isLeashed();
        proof.clearListeners();
        pig.setLeashedTo(holder, true);
        cancelWhile(net.weaver.api.game.event.living.EntityLeashEvent.class, canceled,
                event -> event.entity() == pig && event.kind() == net.weaver.api.game.event.living.EntityLeashEvent.Kind.DETACH);
        pig.dropLeash();
        boolean holds = pig.isLeashed();
        proof.check(canceled.get() == 2 && notTied && holds,
                "EntityLeashEvent canceled=" + canceled.get() + " not tied=" + notTied + " leash holds=" + holds);
        proof.clearListeners();
        pig.removeLeash();
        discardLoose(area);
    }

    private void checkAging(BlockPos pos) {
        net.minecraft.world.entity.animal.pig.Pig baby = create(EntityTypes.PIG, pos);
        baby.setAge(-100);
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.living.BabyGrowUpEvent.class, event -> event.mob() == baby,
                event -> seen.add(event.oldAge() + "->" + event.newAge()));
        baby.setAge(0);
        proof.check(seen.equals(List.of("-100->0")) && !baby.isBaby(), "BabyGrowUpEvent " + seen + " grown=" + !baby.isBaby());
        proof.clearListeners();
        net.minecraft.world.entity.animal.pig.Pig stays = create(EntityTypes.PIG, pos.east(2));
        stays.setAge(-100);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.BabyGrowUpEvent.class, canceled, event -> event.mob() == stays);
        stays.setAge(0);
        proof.check(canceled.get() == 1 && stays.isBaby() && stays.getAge() == -100,
                "BabyGrowUpEvent canceled=" + canceled.get() + " still a baby=" + stays.isBaby());
        proof.clearListeners();
        // golden dandelion
        ServerPlayer player = detachedPlayer(pos.north());
        ItemStack dandelion = new ItemStack(Items.GOLDEN_DANDELION, 2);
        AtomicInteger toggled = new AtomicInteger();
        List<Boolean> locks = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.living.AgeLockEvent.class, event -> event.mob() == stays,
                event -> locks.add(event.lock()));
        net.minecraft.world.entity.AgeableMob.setAgeLocked(stays, () -> false, player, dandelion, mob -> toggled.incrementAndGet());
        proof.check(locks.equals(List.of(true)) && toggled.get() == 1 && dandelion.getCount() == 1,
                "AgeLockEvent locks=" + locks + " toggled=" + toggled.get() + " dandelion used=" + (dandelion.getCount() == 1));
        proof.clearListeners();
        AtomicInteger kept = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.AgeLockEvent.class, kept, event -> event.mob() == stays);
        net.minecraft.world.entity.AgeableMob.setAgeLocked(stays, () -> true, player, dandelion, mob -> toggled.incrementAndGet());
        proof.check(kept.get() == 1 && toggled.get() == 1 && dandelion.getCount() == 1,
                "AgeLockEvent canceled=" + kept.get() + " nothing changed, dandelion kept=" + (dandelion.getCount() == 1));
    }

    private void checkVariant(BlockPos pos) {
        var cold = level.registryAccess().lookupOrThrow(Registries.COW_VARIANT)
                .getOrThrow(net.minecraft.world.entity.animal.cow.CowVariants.COLD);
        net.minecraft.world.entity.animal.cow.Cow cow = EntityTypes.COW.create(level, EntitySpawnReason.NATURAL);
        cow.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        List<String> registries = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.living.MobVariantEvent.class, event -> event.mob() == cow, event -> {
            registries.add(event.registry().identifier().getPath());
            event.setVariant(cold);
        });
        cow.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
        proof.check(registries.equals(List.of("cow_variant")) && cow.getVariant().is(net.minecraft.world.entity.animal.cow.CowVariants.COLD),
                "MobVariantEvent " + registries + " cow made cold=" + cow.getVariant().is(net.minecraft.world.entity.animal.cow.CowVariants.COLD));
        proof.clearListeners();
        net.minecraft.world.entity.animal.cow.Cow other = EntityTypes.COW.create(level, EntitySpawnReason.NATURAL);
        other.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        Holder<net.minecraft.world.entity.animal.cow.CowVariant> before = other.getVariant();
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.MobVariantEvent.class, canceled, event -> event.mob() == other);
        other.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
        proof.check(canceled.get() == 1 && other.getVariant().equals(before),
                "MobVariantEvent canceled=" + canceled.get() + " default kept=" + other.getVariant().equals(before));
        cow.discard();
        other.discard();
    }

    private void checkDeflect(BlockPos pos) {
        Arrow arrow = create(EntityTypes.ARROW, pos);
        Zombie wall = create(EntityTypes.ZOMBIE, pos.east(2));
        arrow.setDeltaMovement(new Vec3(1.0, 0.0, 0.0));
        List<Boolean> byAttack = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.world.ProjectileDeflectEvent.class, event -> event.projectile() == arrow
                && event.deflector() == wall, event -> byAttack.add(event.byAttack()));
        boolean turned = arrow.deflect(net.minecraft.world.entity.projectile.ProjectileDeflection.REVERSE, wall, null, false,
                arrow.getDeltaMovement());
        proof.check(byAttack.equals(List.of(false)) && turned && arrow.getDeltaMovement().x < 0,
                "ProjectileDeflectEvent fired=" + byAttack + " turned back=" + (arrow.getDeltaMovement().x < 0));
        proof.clearListeners();
        arrow.setDeltaMovement(new Vec3(1.0, 0.0, 0.0));
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.ProjectileDeflectEvent.class, canceled, event -> event.projectile() == arrow);
        boolean again = arrow.deflect(net.minecraft.world.entity.projectile.ProjectileDeflection.REVERSE, wall, null, false,
                arrow.getDeltaMovement());
        proof.check(canceled.get() == 1 && !again && arrow.getDeltaMovement().x > 0,
                "ProjectileDeflectEvent canceled=" + canceled.get() + " flies on=" + (arrow.getDeltaMovement().x > 0));
    }

    private void checkConduit(BlockPos pos) throws Exception {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int edge = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
                    BlockState state = edge == 2 ? Blocks.PRISMARINE.defaultBlockState()
                            : edge == 0 ? Blocks.CONDUIT.defaultBlockState() : Blocks.WATER.defaultBlockState();
                    set(pos.offset(dx, dy, dz), state);
                }
            }
        }
        if (!(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ConduitBlockEntity conduit)) {
            proof.check(false, "ConduitActivateEvent no conduit block entity");
            return;
        }
        BlockState state = level.getBlockState(pos);
        net.minecraft.world.level.storage.ServerLevelData data =
                (net.minecraft.world.level.storage.ServerLevelData) level.getLevelData();
        long saved = level.getGameTime();
        AtomicInteger off = new AtomicInteger();
        List<String> seen = new ArrayList<>();
        try {
            data.setGameTime(saved - saved % 40L);
            cancelWhile(net.weaver.api.game.event.block.ConduitActivateEvent.class, off, event -> event.pos().equals(pos));
            net.minecraft.world.level.block.entity.ConduitBlockEntity.serverTick(level, pos, state, conduit);
            boolean stayedOff = !conduit.isActive();
            proof.check(off.get() == 1 && stayedOff, "ConduitActivateEvent canceled=" + off.get() + " stays off=" + stayedOff);
            proof.clearListeners();
            listenWhile(net.weaver.api.game.event.block.ConduitActivateEvent.class, event -> event.pos().equals(pos),
                    event -> seen.add(event.active() + "/" + (event.frameBlocks() >= 16)));
            net.minecraft.world.level.block.entity.ConduitBlockEntity.serverTick(level, pos, state, conduit);
        } finally {
            data.setGameTime(saved);
            proof.clearListeners();
        }
        proof.check(seen.equals(List.of("true/true")) && conduit.isActive(),
                "ConduitActivateEvent " + seen + " active=" + conduit.isActive());
        // attacking a hostile mob in the water
        Method attack = declared(net.minecraft.world.level.block.entity.ConduitBlockEntity.class, "updateAndAttackTarget",
                ServerLevel.class, BlockPos.class, BlockState.class,
                net.minecraft.world.level.block.entity.ConduitBlockEntity.class, boolean.class);
        Field wet = Entity.class.getDeclaredField("wasTouchingWater");
        wet.setAccessible(true);
        Zombie target = create(EntityTypes.ZOMBIE, pos.east(4));
        wet.setBoolean(target, true);
        AtomicInteger spared = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.block.ConduitAttackEvent.class, spared, event -> event.target() == target);
        attack.invoke(null, level, pos, state, conduit, true);
        proof.check(spared.get() == 1 && target.getHealth() == target.getMaxHealth(),
                "ConduitAttackEvent canceled=" + spared.get() + " unhurt=" + (target.getHealth() == target.getMaxHealth()));
        proof.clearListeners();
        AtomicReference<Float> damage = new AtomicReference<>();
        listenWhile(net.weaver.api.game.event.block.ConduitAttackEvent.class, event -> event.target() == target, event -> {
            damage.set(event.damage());
            event.setDamage(100.0F);
        });
        attack.invoke(null, level, pos, state, conduit, true);
        proof.check(damage.get() != null && damage.get() > 0 && target.isDeadOrDying(),
                "ConduitAttackEvent vanilla damage=" + damage.get() + " raised to kill=" + target.isDeadOrDying());
        proof.clearListeners();
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))) < 2) {
                        level.setBlock(pos.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.setBlock(pos.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private void checkInstrument(BlockPos pos) {
        var ponder = level.registryAccess().lookupOrThrow(Registries.INSTRUMENT)
                .getOrThrow(net.minecraft.world.item.Instruments.PONDER_GOAT_HORN);
        ServerPlayer player = detachedPlayer(pos);
        ItemStack horn = net.minecraft.world.item.InstrumentItem.create(Items.GOAT_HORN, ponder);
        player.setItemInHand(InteractionHand.MAIN_HAND, horn);
        List<Boolean> played = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.player.InstrumentPlayEvent.class, event -> event.player() == player,
                event -> played.add(event.instrument().is(net.minecraft.world.item.Instruments.PONDER_GOAT_HORN)));
        try {
            horn.use(level, player, InteractionHand.MAIN_HAND);
        } catch (NullPointerException noConnection) {
            // vanilla went on to send the cooldown packet, which a detached player has no connection for
        }
        boolean playing = player.isUsingItem();
        proof.check(played.equals(List.of(true)) && playing, "InstrumentPlayEvent ponder=" + played + " horn played=" + playing);
        proof.clearListeners();
        ServerPlayer quiet = detachedPlayer(pos);
        ItemStack second = net.minecraft.world.item.InstrumentItem.create(Items.GOAT_HORN, ponder);
        quiet.setItemInHand(InteractionHand.MAIN_HAND, second);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.player.InstrumentPlayEvent.class, canceled, event -> event.player() == quiet);
        net.minecraft.world.InteractionResult result = second.use(level, quiet, InteractionHand.MAIN_HAND);
        proof.check(canceled.get() == 1 && !result.consumesAction() && !quiet.isUsingItem(),
                "InstrumentPlayEvent canceled=" + canceled.get() + " result=" + result + " not played=" + !quiet.isUsingItem());
    }

    private void checkBulb(BlockPos pos) {
        set(pos, Blocks.COPPER_BULB.weathering().unaffected().defaultBlockState());
        List<Boolean> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.block.CopperBulbToggleEvent.class, event -> event.pos().equals(pos),
                event -> seen.add(event.lit()));
        set(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        boolean lit = level.getBlockState(pos).getValue(net.minecraft.world.level.block.CopperBulbBlock.LIT);
        proof.check(seen.equals(List.of(true)) && lit, "CopperBulbToggleEvent " + seen + " lit=" + lit);
        proof.clearListeners();
        set(pos.east(), Blocks.AIR.defaultBlockState());
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.block.CopperBulbToggleEvent.class, canceled, event -> event.pos().equals(pos));
        set(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        BlockState after = level.getBlockState(pos);
        boolean stillLit = after.getValue(net.minecraft.world.level.block.CopperBulbBlock.LIT);
        boolean powered = after.getValue(net.minecraft.world.level.block.CopperBulbBlock.POWERED);
        proof.check(canceled.get() == 1 && stillLit && powered,
                "CopperBulbToggleEvent canceled=" + canceled.get() + " light unchanged=" + stillLit + " signal recorded=" + powered);
        proof.clearListeners();
        set(pos.east(), Blocks.AIR.defaultBlockState());
        set(pos, Blocks.AIR.defaultBlockState());
    }

    private void checkDripleaf(BlockPos pos) throws Exception {
        set(pos.below(), Blocks.MOSS_BLOCK.defaultBlockState());
        set(pos, Blocks.BIG_DRIPLEAF.defaultBlockState());
        Method tilt = declared(net.minecraft.world.level.block.BigDripleafBlock.class, "setTiltAndScheduleTick", BlockState.class,
                net.minecraft.world.level.Level.class, BlockPos.class, net.minecraft.world.level.block.state.properties.Tilt.class,
                net.minecraft.sounds.SoundEvent.class);
        Method reset = declared(net.minecraft.world.level.block.BigDripleafBlock.class, "resetTilt", BlockState.class,
                net.minecraft.world.level.Level.class, BlockPos.class);
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.block.BigDripleafTiltEvent.class, event -> event.pos().equals(pos),
                event -> seen.add(event.from() + "->" + event.to()));
        tilt.invoke(Blocks.BIG_DRIPLEAF, level.getBlockState(pos), level, pos,
                net.minecraft.world.level.block.state.properties.Tilt.UNSTABLE, net.minecraft.sounds.SoundEvents.BIG_DRIPLEAF_TILT_DOWN);
        var now = level.getBlockState(pos).getValue(BlockStateProperties.TILT);
        proof.check(seen.equals(List.of("NONE->UNSTABLE")) && now == net.minecraft.world.level.block.state.properties.Tilt.UNSTABLE,
                "BigDripleafTiltEvent " + seen + " tilt=" + now);
        proof.clearListeners();
        set(pos, Blocks.BIG_DRIPLEAF.defaultBlockState().setValue(BlockStateProperties.TILT,
                net.minecraft.world.level.block.state.properties.Tilt.FULL));
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.block.BigDripleafTiltEvent.class, canceled, event -> event.pos().equals(pos));
        reset.invoke(null, level.getBlockState(pos), level, pos);
        var kept = level.getBlockState(pos).getValue(BlockStateProperties.TILT);
        proof.check(canceled.get() == 1 && kept == net.minecraft.world.level.block.state.properties.Tilt.FULL,
                "BigDripleafTiltEvent spring-back canceled=" + canceled.get() + " tilt=" + kept);
        proof.clearListeners();
        set(pos, Blocks.AIR.defaultBlockState());
        set(pos.below(), Blocks.AIR.defaultBlockState());
    }

    private void checkPanda(BlockPos pos) throws Exception {
        Method sneeze = declared(net.minecraft.world.entity.animal.panda.Panda.class, "afterSneeze");
        net.minecraft.world.entity.animal.panda.Panda panda = create(EntityTypes.PANDA, pos);
        net.minecraft.world.entity.animal.panda.Panda friend = create(EntityTypes.PANDA, pos.east(2));
        friend.setOnGround(true);
        friend.setDeltaMovement(Vec3.ZERO);
        AtomicInteger fired = new AtomicInteger();
        listenWhile(net.weaver.api.game.event.living.PandaSneezeEvent.class, event -> event.panda() == panda,
                event -> fired.incrementAndGet());
        sneeze.invoke(panda);
        boolean jumped = friend.getDeltaMovement().y > 0;
        proof.check(fired.get() == 1 && jumped, "PandaSneezeEvent fired=" + fired.get() + " friend jumped=" + jumped);
        proof.clearListeners();
        friend.setOnGround(true);
        friend.setDeltaMovement(Vec3.ZERO);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.PandaSneezeEvent.class, canceled, event -> event.panda() == panda);
        sneeze.invoke(panda);
        boolean still = friend.getDeltaMovement().y == 0;
        proof.check(canceled.get() == 1 && still, "PandaSneezeEvent canceled=" + canceled.get() + " friend stays put=" + still);
        discardLoose(new AABB(pos).inflate(4.0));
    }

    private void checkMobEquip(BlockPos pos) {
        ServerPlayer player = detachedPlayer(pos.north());
        net.minecraft.world.entity.animal.happyghast.HappyGhast ghast = create(EntityTypes.HAPPY_GHAST, pos.above(2));
        ItemStack harness = new ItemStack(Items.HARNESS.pick(net.minecraft.world.item.DyeColor.WHITE));
        List<String> seen = new ArrayList<>();
        listenWhile(net.weaver.api.game.event.living.MobEquipEvent.class, event -> event.mob() == ghast,
                event -> seen.add(event.slot() + "/" + event.item().getItem()));
        harness.get(DataComponents.EQUIPPABLE).equipOnTarget(player, ghast, harness);
        boolean wearing = ghast.isWearingBodyArmor();
        proof.check(seen.size() == 1 && seen.get(0).startsWith("BODY/") && wearing,
                "MobEquipEvent " + seen + " harness on the happy ghast=" + wearing);
        proof.clearListeners();
        net.minecraft.world.entity.animal.pig.Pig pig = create(EntityTypes.PIG, pos.east(3));
        ItemStack saddle = new ItemStack(Items.SADDLE);
        AtomicInteger canceled = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.MobEquipEvent.class, canceled, event -> event.mob() == pig);
        net.minecraft.world.InteractionResult result = saddle.get(DataComponents.EQUIPPABLE).equipOnTarget(player, pig, saddle);
        boolean bare = !pig.hasItemInSlot(net.minecraft.world.entity.EquipmentSlot.SADDLE) && saddle.getCount() == 1;
        proof.check(canceled.get() == 1 && !result.consumesAction() && bare,
                "MobEquipEvent canceled=" + canceled.get() + " saddle kept, pig bare=" + bare);
    }

    private <E extends Event> void cancelWhile(Class<E> type, AtomicInteger fired, Predicate<E> mine) {
        proof.listen(type, event -> {
            if (mine.test(event)) {
                fired.incrementAndGet();
                event.setCanceled(true);
            }
        });
    }

    private <E extends Event> void listenWhile(Class<E> type, Predicate<E> mine, Consumer<E> action) {
        proof.listen(type, event -> {
            if (mine.test(event)) {
                action.accept(event);
            }
        });
    }

    private ServerPlayer detachedPlayer(BlockPos pos) {
        UUID id = UUID.nameUUIDFromBytes("weaver-proof:more".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(id, "WeaverMore"),
                ClientInformation.createDefault());
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        return player;
    }

    private <T extends Entity> T create(net.minecraft.world.entity.EntityType<T> type, BlockPos pos) {
        T entity = type.create(level, EntitySpawnReason.COMMAND);
        if (entity == null) {
            throw new IllegalStateException("could not create " + type);
        }
        entity.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        entity.setNoGravity(true);
        level.addFreshEntity(entity);
        spawned.add(entity);
        return entity;
    }

    private void discardLoose(AABB area) {
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(Entity::discard);
        level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, area).forEach(Entity::discard);
    }

    private void set(BlockPos pos, BlockState state) {
        touched.add(pos.immutable());
        level.setBlock(pos, state, Block.UPDATE_ALL);
    }

    private static Method declared(Class<?> owner, String name, Class<?>... parameters) throws NoSuchMethodException {
        for (Class<?> type = owner; type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(name, parameters);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // look in the superclass
            }
        }
        throw new NoSuchMethodException(owner.getName() + "#" + name);
    }

    private void guard(String name, ThrowingCheck check) {
        try {
            check.run();
        } catch (Throwable failure) {
            Throwable cause = failure instanceof java.lang.reflect.InvocationTargetException wrapped
                    && wrapped.getCause() != null ? wrapped.getCause() : failure;
            proof.check(false, name + " unexpected " + cause);
        } finally {
            proof.clearListeners();
        }
    }

    private interface ThrowingCheck {
        void run() throws Exception;
    }
}
