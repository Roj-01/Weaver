package net.weaver.proof;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.game.event.block.BellRingEvent;
import net.weaver.api.game.event.block.BlockBurnEvent;
import net.weaver.api.game.event.block.BlockFadeEvent;
import net.weaver.api.game.event.block.BlockFallEvent;
import net.weaver.api.game.event.block.DispenseItemEvent;
import net.weaver.api.game.event.block.HopperTransferEvent;
import net.weaver.api.game.event.block.LeavesDecayEvent;
import net.weaver.api.game.event.block.SignChangeEvent;
import net.weaver.api.game.event.block.SpongeAbsorbEvent;
import net.weaver.api.game.event.block.TntPrimeEvent;
import net.weaver.api.game.event.living.AnimalLoveEvent;
import net.weaver.api.game.event.living.CreeperChargeEvent;
import net.weaver.api.game.event.living.MobPickupItemEvent;
import net.weaver.api.game.event.living.PiglinBarterEvent;
import net.weaver.api.game.event.living.SheepRegrowWoolEvent;
import net.weaver.api.game.event.living.VillagerAcquireTradeEvent;
import net.weaver.api.game.event.player.ItemDurabilityChangeEvent;
import net.weaver.api.game.event.player.PlayerExhaustionEvent;
import net.weaver.api.game.event.player.PlayerFoodGainEvent;
import net.weaver.api.game.event.world.EggHatchEvent;
import net.weaver.api.game.event.world.EntityIgniteEvent;
import net.weaver.api.game.event.world.FireworkExplodeEvent;
import net.weaver.api.game.event.world.HangingBreakEvent;
import net.weaver.api.game.event.world.ItemMergeEvent;
import net.weaver.api.game.event.world.ServerStatusEvent;
import net.weaver.api.game.event.world.VehicleDamageEvent;
import net.weaver.api.game.event.world.VehicleDestroyEvent;
import net.weaver.api.game.event.world.WeatherChangeEvent;

/**
 * The events Weaver has and NeoForge does not ("beyond NeoForge", batch 8). Each check drives the
 * vanilla code path once with a canceling or changing listener and once without, and restores what
 * it touched. Fire spreading, grass spreading, snow melting, weather forming ice and snow, falling
 * blocks landing, hopper pulls and hanging entities losing their support depend on randomness,
 * light, biome or 100-tick checks; they are covered by the mixin-applied check.
 */
final class GameEventsBeyondProof {
    private final ServerLevel level;
    private final BlockPos base;
    private final GameEventsProof proof;
    private final List<BlockPos> touched = new ArrayList<>();
    private final List<Entity> spawned = new ArrayList<>();

    GameEventsBeyondProof(ServerLevel level, BlockPos base, GameEventsProof proof) {
        this.level = level;
        this.base = base;
        this.proof = proof;
    }

    void run() {
        try {
            guard("leaves decay", () -> checkLeaves(base));
            guard("block burn", () -> checkBurn(base.east(3)));
            guard("ice melt", () -> checkIce(base.east(6)));
            guard("grass decay", () -> checkGrass(base.east(9)));
            guard("farmland dry", () -> checkFarmland(base.east(12)));
            guard("sponge absorb", () -> checkSponge(base.east(15)));
            guard("dispense item", () -> checkDispense(base.east(18)));
            guard("hopper transfer", () -> checkHopper(base.east(21)));
            guard("tnt prime", () -> checkTnt(base.east(24)));
            guard("bell ring", () -> checkBell(base.east(27)));
            guard("block fall", () -> checkFall(base.east(30)));
            guard("sign change", () -> checkSign(base.east(33)));
            guard("weather change", this::checkWeather);
            guard("server status", this::checkStatus);
            guard("entity ignite", () -> checkIgnite(base.south(4)));
            guard("firework explode", () -> checkFirework(base.south(4).east(4)));
            guard("item merge", () -> checkItemMerge(base.south(4).east(8)));
            guard("vehicle damage", () -> checkVehicle(base.south(4).east(12)));
            guard("hanging break", () -> checkHanging(base.south(4).east(16)));
            guard("egg hatch", () -> checkEgg(base.south(4).east(20)));
            guard("mob pickup", () -> checkMobPickup(base.south(4).east(24)));
            guard("animal love", () -> checkLove(base.south(8)));
            guard("sheep wool", () -> checkSheep(base.south(8).east(4)));
            guard("creeper charge", () -> checkCreeper(base.south(8).east(8)));
            guard("piglin barter", () -> checkPiglin(base.south(8).east(12)));
            guard("villager trade", () -> checkTrades(base.south(8).east(16)));
            guard("food gain", this::checkFood);
            guard("exhaustion", this::checkExhaustion);
            guard("item durability", this::checkDurability);
            // batch 8b
            guard("composter fill", () -> checkComposter(base.east(36)));
            guard("furnace burn", () -> checkFurnace(base.east(39)));
            guard("raid finish", () -> checkRaidStop(base.east(42)));
            guard("experience bottle", () -> checkExperienceBottle(base.south(12)));
            guard("villager career and restock", () -> checkVillager(base.south(12).east(6)));
            guard("allay duplicate", () -> checkAllay(base.south(12).east(12)));
            guard("elytra glide", this::checkGlide);
            guard("item mend", () -> checkMend(base.south(12).east(18)));
            guard("recipe discover", this::checkRecipes);
            // batch 8c
            guard("entity shear", () -> checkShear(base.south(16)));
            guard("cauldron level", () -> checkCauldron(base.east(45)));
            guard("furnace cook", () -> checkCook(base.east(48)));
            guard("item frame change", () -> checkFrame(base.south(16).east(6)));
            // batch 8d
            guard("brewing fuel", () -> checkBrewingFuel(base.east(51)));
            guard("furnace cook time", () -> checkCookTime(base.east(54)));
            guard("harvest loot", () -> checkHarvest(base.south(20)));
            guard("crafter craft", () -> checkCrafter(base.south(20).east(6)));
            guard("beehive enter", () -> checkBeehive(base.south(20).east(12)));
            guard("container loot fill", () -> checkLootFill(base.south(20).east(18)));
            guard("hanging place", () -> checkHangingPlace(base.south(28)));
            guard("splash potion", () -> checkSplash(base.south(24)));
            guard("lingering potion", () -> checkLingering(base.south(24).east(6)));
            guard("sheep dye", () -> checkSheepDye(base.south(24).east(12)));
            guard("creeper ignite", () -> checkCreeperIgnite(base.south(24).east(18)));
            guard("armor stand", () -> checkArmorStand(base.south(24).east(24)));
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

    // ---- blocks ---------------------------------------------------------------------------

    private void checkLeaves(BlockPos pos) {
        BlockState decaying = Blocks.OAK_LEAVES.defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, false).setValue(LeavesBlock.DISTANCE, 7);
        set(pos, decaying);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(LeavesDecayEvent.class, fired, event -> event.pos().equals(pos));
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        boolean kept = level.getBlockState(pos).is(Blocks.OAK_LEAVES);
        proof.clearListeners();
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        proof.check(fired.get() == 1 && kept && level.getBlockState(pos).isAir(),
                "leaves decay canceled fired=" + fired.get() + " kept=" + kept + " after=" + level.getBlockState(pos));
    }

    private void checkBurn(BlockPos pos) throws Exception {
        set(pos, Blocks.OAK_PLANKS.defaultBlockState());
        Method checkBurnOut = declared(Blocks.FIRE.getClass(), "checkBurnOut", net.minecraft.world.level.Level.class,
                BlockPos.class, int.class, net.minecraft.util.RandomSource.class, int.class);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockBurnEvent.class, fired, event -> event.pos().equals(pos));
        // chance 1: nextInt(1) is 0, below the planks' burn odds, so the block always burns
        checkBurnOut.invoke(Blocks.FIRE, level, pos, 1, level.getRandom(), 0);
        boolean kept = level.getBlockState(pos).is(Blocks.OAK_PLANKS);
        proof.clearListeners();
        checkBurnOut.invoke(Blocks.FIRE, level, pos, 1, level.getRandom(), 0);
        boolean burnt = !level.getBlockState(pos).is(Blocks.OAK_PLANKS);
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && kept && burnt, "block burn canceled fired=" + fired.get() + " kept=" + kept
                + " burnt=" + burnt);
    }

    private void checkIce(BlockPos pos) throws Exception {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.ICE.defaultBlockState());
        Method melt = declared(net.minecraft.world.level.block.IceBlock.class, "melt", BlockState.class,
                net.minecraft.world.level.Level.class, BlockPos.class);
        AtomicReference<BlockFadeEvent.Cause> cause = new AtomicReference<>();
        AtomicInteger fired = new AtomicInteger();
        proof.listen(BlockFadeEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                cause.set(event.cause());
                event.setCanceled(true);
            }
        });
        melt.invoke(Blocks.ICE, Blocks.ICE.defaultBlockState(), level, pos);
        boolean kept = level.getBlockState(pos).is(Blocks.ICE);
        proof.clearListeners();
        melt.invoke(Blocks.ICE, Blocks.ICE.defaultBlockState(), level, pos);
        boolean melted = !level.getBlockState(pos).is(Blocks.ICE);
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && cause.get() == BlockFadeEvent.Cause.ICE_MELT && kept && melted,
                "ice melt canceled fired=" + fired.get() + " cause=" + cause.get() + " kept=" + kept + " melted=" + melted);
    }

    private void checkGrass(BlockPos pos) {
        set(pos, Blocks.GRASS_BLOCK.defaultBlockState());
        set(pos.above(), Blocks.STONE.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<BlockFadeEvent.Cause> cause = new AtomicReference<>();
        proof.listen(BlockFadeEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                cause.set(event.cause());
                event.setCanceled(true);
            }
        });
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        boolean kept = level.getBlockState(pos).is(Blocks.GRASS_BLOCK);
        proof.clearListeners();
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        boolean dirt = level.getBlockState(pos).is(Blocks.DIRT);
        proof.check(fired.get() == 1 && cause.get() == BlockFadeEvent.Cause.GRASS_DECAY && kept && dirt,
                "grass decay canceled fired=" + fired.get() + " cause=" + cause.get() + " kept=" + kept + " dirt=" + dirt);
    }

    private void checkFarmland(BlockPos pos) {
        BlockState dry = Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 0);
        set(pos, dry);
        touched.add(pos.above().immutable());
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<BlockFadeEvent.Cause> cause = new AtomicReference<>();
        proof.listen(BlockFadeEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                cause.set(event.cause());
                event.setCanceled(true);
            }
        });
        boolean raining = level.isRainingAt(pos.above());
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        boolean kept = level.getBlockState(pos).is(Blocks.FARMLAND);
        proof.clearListeners();
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        boolean dirt = level.getBlockState(pos).is(Blocks.DIRT);
        proof.check(raining || (fired.get() == 1 && cause.get() == BlockFadeEvent.Cause.FARMLAND_DRY && kept && dirt),
                "farmland dry canceled fired=" + fired.get() + " cause=" + cause.get() + " kept=" + kept
                        + " dirt=" + dirt + " raining=" + raining);
    }

    private void checkSponge(BlockPos pos) throws Exception {
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(SpongeAbsorbEvent.class, fired, event -> event.pos().equals(pos));
        set(pos.east(), Blocks.WATER.defaultBlockState());
        // placing the sponge runs onPlace -> tryAbsorbWater: canceled here
        set(pos, Blocks.SPONGE.defaultBlockState());
        boolean wetAfterCancel = !level.getBlockState(pos).is(Blocks.SPONGE)
                || !level.getFluidState(pos.east()).isSource();
        proof.clearListeners();
        Method absorb = declared(net.minecraft.world.level.block.SpongeBlock.class, "tryAbsorbWater",
                net.minecraft.world.level.Level.class, BlockPos.class);
        absorb.invoke(Blocks.SPONGE, level, pos);
        boolean soaked = level.getBlockState(pos).is(Blocks.WET_SPONGE) && level.getFluidState(pos.east()).isEmpty();
        set(pos.east(), Blocks.AIR.defaultBlockState());
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() >= 1 && !wetAfterCancel && soaked,
                "sponge absorb canceled fired=" + fired.get() + " dryAfterCancel=" + !wetAfterCancel + " soaked=" + soaked);
    }

    private void checkDispense(BlockPos pos) throws Exception {
        set(pos, Blocks.DISPENSER.defaultBlockState().setValue(net.minecraft.world.level.block.DispenserBlock.FACING,
                Direction.UP));
        touched.add(pos.above().immutable());
        DispenserBlockEntity dispenser = (DispenserBlockEntity) level.getBlockEntity(pos);
        dispenser.setItem(0, new ItemStack(Items.STICK));
        Method dispenseFrom = declared(net.minecraft.world.level.block.DispenserBlock.class, "dispenseFrom",
                ServerLevel.class, BlockState.class, BlockPos.class);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<ItemStack> seen = new AtomicReference<>(ItemStack.EMPTY);
        proof.listen(DispenseItemEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                seen.set(event.item());
                event.setCanceled(true);
            }
        });
        dispenseFrom.invoke(Blocks.DISPENSER, level, level.getBlockState(pos), pos);
        boolean kept = dispenser.getItem(0).is(Items.STICK) && itemsAt(pos.above(), 2.0).isEmpty();
        proof.clearListeners();
        dispenseFrom.invoke(Blocks.DISPENSER, level, level.getBlockState(pos), pos);
        boolean dispensed = dispenser.getItem(0).isEmpty() && !itemsAt(pos.above(), 2.0).isEmpty();
        dispenser.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && seen.get().is(Items.STICK) && kept && dispensed,
                "dispense item canceled fired=" + fired.get() + " kept=" + kept + " dispensed=" + dispensed);
    }

    private void checkHopper(BlockPos pos) throws Exception {
        set(pos.below(), Blocks.CHEST.defaultBlockState());
        set(pos, Blocks.HOPPER.defaultBlockState());
        touched.add(pos.above().immutable());
        HopperBlockEntity hopper = (HopperBlockEntity) level.getBlockEntity(pos);
        net.minecraft.world.Container chest = (net.minecraft.world.Container) level.getBlockEntity(pos.below());
        hopper.setItem(0, new ItemStack(Items.DIRT));
        Method eject = declared(HopperBlockEntity.class, "ejectItems", net.minecraft.world.level.Level.class,
                BlockPos.class, HopperBlockEntity.class);
        AtomicInteger push = new AtomicInteger();
        AtomicInteger pickup = new AtomicInteger();
        proof.listen(HopperTransferEvent.class, event -> {
            if (event.destination() == chest && event.kind() == HopperTransferEvent.Kind.PUSH) {
                push.incrementAndGet();
                event.setCanceled(true);
            } else if (event.destination() == hopper && event.kind() == HopperTransferEvent.Kind.PICKUP) {
                pickup.incrementAndGet();
                event.setCanceled(true);
            }
        });
        eject.invoke(null, level, pos, hopper);
        boolean keptPush = hopper.getItem(0).is(Items.DIRT) && chest.getItem(0).isEmpty();
        hopper.clearContent();
        ItemEntity lying = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                new ItemStack(Items.APPLE));
        lying.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(lying);
        spawned.add(lying);
        HopperBlockEntity.suckInItems(level, hopper);
        boolean keptPickup = !lying.isRemoved() && hopper.getItem(0).isEmpty();
        proof.clearListeners();
        HopperBlockEntity.suckInItems(level, hopper);
        boolean picked = lying.isRemoved() && hopper.getItem(0).is(Items.APPLE);
        hopper.clearContent();
        hopper.setItem(0, new ItemStack(Items.DIRT));
        eject.invoke(null, level, pos, hopper);
        boolean pushed = chest.getItem(0).is(Items.DIRT) && hopper.getItem(0).isEmpty();
        hopper.clearContent();
        chest.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        set(pos.below(), Blocks.AIR.defaultBlockState());
        proof.check(push.get() == 1 && pickup.get() == 1 && keptPush && keptPickup && picked && pushed,
                "hopper transfer canceled push=" + push.get() + " pickup=" + pickup.get() + " keptPush=" + keptPush
                        + " keptPickup=" + keptPickup + " picked=" + picked + " pushed=" + pushed);
    }

    private void checkTnt(BlockPos pos) {
        set(pos, Blocks.TNT.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(TntPrimeEvent.class, fired, event -> event.pos().equals(pos));
        boolean primedWhileCanceled = TntBlock.prime(level, pos);
        boolean noTnt = level.getEntitiesOfClass(PrimedTnt.class, new AABB(pos).inflate(2.0)).isEmpty();
        proof.clearListeners();
        boolean primed = TntBlock.prime(level, pos);
        List<PrimedTnt> lit = level.getEntitiesOfClass(PrimedTnt.class, new AABB(pos).inflate(2.0));
        lit.forEach(Entity::discard);
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && !primedWhileCanceled && noTnt && primed && !lit.isEmpty(),
                "tnt prime canceled fired=" + fired.get() + " primedWhileCanceled=" + primedWhileCanceled
                        + " primed=" + primed + " entities=" + lit.size());
    }

    private void checkBell(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.BELL.defaultBlockState());
        BellBlock bell = (BellBlock) Blocks.BELL;
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BellRingEvent.class, fired, event -> event.pos().equals(pos));
        boolean rangWhileCanceled = bell.attemptToRing(level, pos, null);
        proof.clearListeners();
        boolean rang = bell.attemptToRing(level, pos, null);
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && !rangWhileCanceled && rang,
                "bell ring canceled fired=" + fired.get() + " rangWhileCanceled=" + rangWhileCanceled + " rang=" + rang);
    }

    private void checkFall(BlockPos pos) {
        touched.add(pos.below().immutable());
        set(pos, Blocks.SAND.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(BlockFallEvent.class, fired, event -> event.pos().equals(pos));
        level.getBlockState(pos).tick(level, pos, level.getRandom());
        boolean kept = level.getBlockState(pos).is(Blocks.SAND)
                && level.getEntitiesOfClass(FallingBlockEntity.class, new AABB(pos).inflate(2.0)).isEmpty();
        proof.clearListeners();
        level.getBlockState(pos).tick(level, pos, level.getRandom());
        List<FallingBlockEntity> falling = level.getEntitiesOfClass(FallingBlockEntity.class,
                new AABB(pos).inflate(2.0));
        boolean fell = level.getBlockState(pos).isAir() && !falling.isEmpty();
        falling.forEach(Entity::discard);
        proof.check(fired.get() == 1 && kept && fell, "block fall canceled fired=" + fired.get() + " kept=" + kept
                + " fell=" + fell);
    }

    private void checkSign(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        set(pos, Blocks.OAK_SIGN.defaultBlockState());
        SignBlockEntity sign = (SignBlockEntity) level.getBlockEntity(pos);
        ServerPlayer player = detachedPlayer(pos);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(false);
        proof.listen(SignChangeEvent.class, event -> {
            if (event.pos().equals(pos) && event.player() == player) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.lines().set(0, "weaver " + event.originalLines().get(0));
                }
            }
        });
        sign.setAllowedPlayerEditor(player.getUUID());
        sign.updateSignText(player, SignTextSlot.FRONT, lines("one", "two", "three", "four"));
        String first = sign.getText(SignTextSlot.FRONT).getMessages(false).get(0).getString();
        String second = sign.getText(SignTextSlot.FRONT).getMessages(false).get(1).getString();
        cancel.set(true);
        sign.setAllowedPlayerEditor(player.getUUID());
        sign.updateSignText(player, SignTextSlot.FRONT, lines("x", "x", "x", "x"));
        String afterCancel = sign.getText(SignTextSlot.FRONT).getMessages(false).get(0).getString();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 2 && "weaver one".equals(first) && "two".equals(second)
                        && "weaver one".equals(afterCancel),
                "sign change fired=" + fired.get() + " first=" + first + " second=" + second + " afterCancel=" + afterCancel);
    }

    private static List<FilteredText> lines(String... lines) {
        List<FilteredText> out = new ArrayList<>();
        for (String line : lines) {
            out.add(FilteredText.passThrough(line));
        }
        return out;
    }

    // ---- world and server ---------------------------------------------------------------------

    private void checkWeather() {
        var server = level.getServer();
        var weather = level.getWeatherData();
        boolean wasRaining = weather.isRaining();
        boolean wasThundering = weather.isThundering();
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<WeatherChangeEvent.Cause> cause = new AtomicReference<>();
        proof.listen(WeatherChangeEvent.class, event -> {
            if (event.kind() == WeatherChangeEvent.Kind.RAIN) {
                fired.incrementAndGet();
                cause.set(event.cause());
                if (event.starting() != wasRaining) {
                    event.setCanceled(true);
                }
            }
        });
        server.setWeatherParameters(wasRaining ? 6000 : 0, wasRaining ? 0 : 6000, !wasRaining, false);
        boolean kept = weather.isRaining() == wasRaining;
        proof.clearListeners();
        server.setWeatherParameters(wasRaining ? 6000 : 0, wasRaining ? 0 : 6000, !wasRaining, false);
        boolean changed = weather.isRaining() != wasRaining;
        // back to what it was
        server.setWeatherParameters(wasRaining ? 0 : 6000, wasRaining ? 6000 : 0, wasRaining, wasThundering);
        proof.check(fired.get() == 1 && cause.get() == WeatherChangeEvent.Cause.COMMAND && kept && changed
                        && weather.isRaining() == wasRaining,
                "weather change canceled fired=" + fired.get() + " cause=" + cause.get() + " kept=" + kept
                        + " changed=" + changed);
    }

    private void checkStatus() throws Exception {
        var server = level.getServer();
        AtomicInteger fired = new AtomicInteger();
        proof.listen(ServerStatusEvent.class, event -> {
            fired.incrementAndGet();
            event.setDescription(Component.literal("weaver status"));
        });
        // The server rebuilds its status on a tick; the proof builds it once directly.
        Method build = declared(net.minecraft.server.MinecraftServer.class, "buildServerStatus");
        ServerStatus status = (ServerStatus) build.invoke(server);
        String motd = status == null ? null : status.description().getString();
        proof.clearListeners();
        server.invalidateStatus();
        proof.check(fired.get() >= 1 && "weaver status".equals(motd),
                "server status fired=" + fired.get() + " motd=" + motd);
    }

    // ---- entities -----------------------------------------------------------------------------

    private void checkIgnite(BlockPos pos) {
        Zombie zombie = create(EntityTypes.ZOMBIE, pos);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(EntityIgniteEvent.class, event -> {
            if (event.entity() == zombie) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setSeconds(2.0F);
                }
            }
        });
        zombie.igniteForSeconds(5.0F);
        boolean notBurning = zombie.getRemainingFireTicks() <= 0;
        cancel.set(false);
        zombie.igniteForSeconds(5.0F);
        int ticks = zombie.getRemainingFireTicks();
        zombie.clearFire();
        proof.check(fired.get() == 2 && notBurning && ticks == 40,
                "entity ignite fired=" + fired.get() + " notBurning=" + notBurning + " ticks=" + ticks);
    }

    private void checkFirework(BlockPos pos) throws Exception {
        FireworkRocketEntity rocket = new FireworkRocketEntity(level, pos.getX() + 0.5, pos.getY() + 0.5,
                pos.getZ() + 0.5, new ItemStack(Items.FIREWORK_ROCKET));
        level.addFreshEntity(rocket);
        spawned.add(rocket);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(FireworkExplodeEvent.class, fired, event -> event.rocket() == rocket);
        Method explode = declared(FireworkRocketEntity.class, "explode", ServerLevel.class);
        explode.invoke(rocket, level);
        proof.check(fired.get() == 1 && rocket.isRemoved(),
                "firework explode canceled fired=" + fired.get() + " removed=" + rocket.isRemoved());
    }

    private void checkItemMerge(BlockPos pos) throws Exception {
        ItemEntity first = item(pos, new ItemStack(Items.DIRT));
        ItemEntity second = item(pos, new ItemStack(Items.DIRT));
        Method tryToMerge = declared(ItemEntity.class, "tryToMerge", ItemEntity.class);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(ItemMergeEvent.class, fired, event -> event.entity() == first && event.other() == second);
        tryToMerge.invoke(first, second);
        boolean apart = !first.isRemoved() && !second.isRemoved()
                && first.getItem().getCount() == 1 && second.getItem().getCount() == 1;
        proof.clearListeners();
        tryToMerge.invoke(first, second);
        boolean merged = first.isRemoved() != second.isRemoved()
                && (first.isRemoved() ? second : first).getItem().getCount() == 2;
        proof.check(fired.get() == 1 && apart && merged,
                "item merge canceled fired=" + fired.get() + " apart=" + apart + " merged=" + merged);
    }

    private void checkVehicle(BlockPos pos) {
        Minecart changed = create(EntityTypes.MINECART, pos);
        Minecart control = create(EntityTypes.MINECART, pos.east(2));
        Minecart canceled = create(EntityTypes.MINECART, pos.south(2));
        var source = level.damageSources().generic();
        AtomicInteger damage = new AtomicInteger();
        AtomicInteger destroy = new AtomicInteger();
        proof.listen(VehicleDamageEvent.class, event -> {
            if (event.vehicle() == changed && event.originalAmount() == 1.0F) {
                damage.incrementAndGet();
                event.setAmount(3.0F);
            } else if (event.vehicle() == canceled && event.originalAmount() == 1.0F) {
                damage.incrementAndGet();
                event.setCanceled(true);
            }
        });
        proof.listen(VehicleDestroyEvent.class, event -> {
            if (event.vehicle() == changed) {
                destroy.incrementAndGet();
                event.setCanceled(true);
            }
        });
        changed.hurtServer(level, source, 1.0F);
        control.hurtServer(level, source, 3.0F);
        boolean hurtCanceled = !canceled.hurtServer(level, source, 1.0F);
        boolean amountChanged = changed.getDamage() > 0.0F && changed.getDamage() == control.getDamage();
        boolean noDamage = canceled.getDamage() == 0.0F;
        changed.hurtServer(level, source, 1000.0F);
        boolean survived = !changed.isRemoved();
        proof.clearListeners();
        changed.hurtServer(level, source, 1000.0F);
        boolean destroyed = changed.isRemoved();
        proof.check(damage.get() == 2 && destroy.get() == 1 && hurtCanceled && amountChanged && noDamage
                        && survived && destroyed,
                "vehicle damage fired=" + damage.get() + " destroyFired=" + destroy.get() + " amountChanged="
                        + amountChanged + " (" + changed.getDamage() + "/" + control.getDamage() + ") noDamage="
                        + noDamage + " survived=" + survived + " destroyed=" + destroyed);
    }

    private void checkHanging(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        ItemFrame frame = new ItemFrame(level, pos, Direction.UP);
        level.addFreshEntity(frame);
        spawned.add(frame);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<HangingBreakEvent.Cause> cause = new AtomicReference<>();
        proof.listen(HangingBreakEvent.class, event -> {
            if (event.entity() == frame) {
                fired.incrementAndGet();
                cause.set(event.cause());
                event.setCanceled(true);
            }
        });
        frame.hurtServer(level, level.damageSources().generic(), 1.0F);
        boolean kept = !frame.isRemoved();
        proof.clearListeners();
        frame.hurtServer(level, level.damageSources().generic(), 1.0F);
        boolean broken = frame.isRemoved();
        proof.check(fired.get() == 1 && cause.get() == HangingBreakEvent.Cause.DAMAGE && kept && broken,
                "hanging break canceled fired=" + fired.get() + " cause=" + cause.get() + " kept=" + kept
                        + " broken=" + broken);
    }

    private void checkEgg(BlockPos pos) throws Exception {
        Method onHit = declared(ThrownEgg.class, "onHit", net.minecraft.world.phys.HitResult.class);
        AtomicReference<Boolean> hatch = new AtomicReference<>(true);
        AtomicInteger fired = new AtomicInteger();
        proof.listen(EggHatchEvent.class, event -> {
            fired.incrementAndGet();
            event.setHatching(hatch.get());
            event.setChicks(3);
        });
        int forced = throwEgg(onHit, pos);
        hatch.set(false);
        int prevented = throwEgg(onHit, pos);
        proof.check(fired.get() == 2 && forced == 3 && prevented == 0,
                "egg hatch fired=" + fired.get() + " forced=" + forced + " prevented=" + prevented);
    }

    private int throwEgg(Method onHit, BlockPos pos) throws Exception {
        ThrownEgg egg = new ThrownEgg(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                new ItemStack(Items.EGG));
        spawned.add(egg);
        Vec3 at = egg.position();
        onHit.invoke(egg, BlockHitResult.miss(at, Direction.UP, pos));
        List<Chicken> chicks = level.getEntitiesOfClass(Chicken.class, new AABB(pos).inflate(2.0));
        chicks.forEach(Entity::discard);
        return chicks.size();
    }

    private void checkMobPickup(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        Zombie zombie = create(EntityTypes.ZOMBIE, pos);
        zombie.setBaby(false);
        zombie.setCanPickUpLoot(true);
        zombie.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        ItemEntity sword = item(pos, new ItemStack(Items.IRON_SWORD));
        sword.setNoPickUpDelay();
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(MobPickupItemEvent.class, fired, event -> event.mob() == zombie && event.item() == sword);
        zombie.aiStep();
        boolean kept = !sword.isRemoved() && zombie.getMainHandItem().isEmpty();
        proof.clearListeners();
        zombie.aiStep();
        boolean picked = zombie.getMainHandItem().is(Items.IRON_SWORD);
        zombie.clearFire();
        proof.check(fired.get() == 1 && kept && picked,
                "mob pickup canceled fired=" + fired.get() + " kept=" + kept + " picked=" + picked);
    }

    private void checkLove(BlockPos pos) {
        Cow cow = create(EntityTypes.COW, pos);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(AnimalLoveEvent.class, fired, event -> event.animal() == cow);
        cow.setInLove(null);
        boolean notInLove = !cow.isInLove();
        proof.clearListeners();
        cow.setInLove(null);
        proof.check(fired.get() == 1 && notInLove && cow.isInLove(),
                "animal love canceled fired=" + fired.get() + " notInLove=" + notInLove + " inLove=" + cow.isInLove());
    }

    private void checkSheep(BlockPos pos) {
        Sheep sheep = create(EntityTypes.SHEEP, pos);
        sheep.setSheared(true);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(SheepRegrowWoolEvent.class, fired, event -> event.sheep() == sheep);
        sheep.ate();
        boolean stillSheared = sheep.isSheared();
        proof.clearListeners();
        sheep.ate();
        proof.check(fired.get() == 1 && stillSheared && !sheep.isSheared(),
                "sheep wool canceled fired=" + fired.get() + " stillSheared=" + stillSheared
                        + " regrown=" + !sheep.isSheared());
    }

    private void checkCreeper(BlockPos pos) {
        Creeper creeper = create(EntityTypes.CREEPER, pos);
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.COMMAND);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(CreeperChargeEvent.class, fired, event -> event.creeper() == creeper);
        creeper.thunderHit(level, bolt);
        boolean uncharged = !creeper.isPowered();
        proof.clearListeners();
        creeper.thunderHit(level, bolt);
        creeper.clearFire();
        proof.check(fired.get() == 1 && uncharged && creeper.isPowered(),
                "creeper charge canceled fired=" + fired.get() + " uncharged=" + uncharged + " charged="
                        + creeper.isPowered());
    }

    private void checkPiglin(BlockPos pos) throws Exception {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        Method stopHolding = declared(PiglinAi.class, "stopHoldingOffHandItem", ServerLevel.class, Piglin.class,
                boolean.class);
        // drops left by the vehicle, frame and merge checks nearby would be counted as thrown
        discardLoose(new AABB(pos).inflate(10.0));
        Piglin piglin = create(EntityTypes.PIGLIN, pos);
        piglin.setBaby(false);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(false);
        AtomicReference<ItemStack> given = new AtomicReference<>(ItemStack.EMPTY);
        proof.listen(PiglinBarterEvent.class, event -> {
            if (event.piglin() == piglin) {
                fired.incrementAndGet();
                given.set(event.input());
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.outcome().clear();
                    event.outcome().add(new ItemStack(Items.DIAMOND, 2));
                }
            }
        });
        piglin.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GOLD_INGOT));
        stopHolding.invoke(null, level, piglin, true);
        List<ItemEntity> thrown = itemsAt(pos, 6.0);
        String thrownNames = thrown.stream().map(e -> e.getItem() + "@" + e.blockPosition().toShortString())
                .toList().toString();
        boolean diamonds = thrown.size() == 1 && thrown.get(0).getItem().is(Items.DIAMOND)
                && thrown.get(0).getItem().getCount() == 2;
        thrown.forEach(Entity::discard);
        cancel.set(true);
        piglin.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GOLD_INGOT));
        stopHolding.invoke(null, level, piglin, true);
        List<ItemEntity> none = itemsAt(pos, 6.0);
        none.forEach(Entity::discard);
        proof.check(fired.get() == 2 && given.get().is(Items.GOLD_INGOT) && diamonds && none.isEmpty(),
                "piglin barter fired=" + fired.get() + " given=" + given.get() + " diamonds=" + diamonds
                        + " thrown=" + thrownNames
                        + " thrownWhileCanceled=" + none.size());
    }

    private void checkTrades(BlockPos pos) {
        WanderingTrader trader = create(EntityTypes.WANDERING_TRADER, pos);
        AtomicInteger fired = new AtomicInteger();
        AtomicInteger skipped = new AtomicInteger();
        proof.listen(VillagerAcquireTradeEvent.class, event -> {
            if (event.merchant() == trader) {
                if (fired.incrementAndGet() == 1) {
                    skipped.incrementAndGet();
                    event.setOffer(null);
                } else {
                    event.setOffer(new MerchantOffer(new ItemCost(Items.DIRT), new ItemStack(Items.DIAMOND), 1, 1,
                            0.0F));
                }
            }
        });
        MerchantOffers offers = trader.getOffers();
        boolean allDiamonds = !offers.isEmpty();
        for (MerchantOffer offer : offers) {
            allDiamonds &= offer.getResult().is(Items.DIAMOND) && offer.getBaseCostA().is(Items.DIRT);
        }
        proof.check(fired.get() >= 2 && skipped.get() == 1 && allDiamonds,
                "villager trade fired=" + fired.get() + " offers=" + offers.size() + " allReplaced=" + allDiamonds);
    }

    // ---- player state ---------------------------------------------------------------------------

    private void checkFood() {
        ServerPlayer player = detachedPlayer(base);
        FoodData food = player.getFoodData();
        food.setFoodLevel(10);
        food.setSaturation(0.0F);
        ItemStack bread = new ItemStack(Items.BREAD);
        FoodProperties props = bread.get(DataComponents.FOOD);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(false);
        AtomicReference<PlayerFoodGainEvent.Source> source = new AtomicReference<>();
        proof.listen(PlayerFoodGainEvent.class, event -> {
            if (event.player() == player) {
                fired.incrementAndGet();
                source.set(event.source());
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setNutrition(1);
                    event.setSaturation(0.5F);
                }
            }
        });
        props.onConsume(level, player, bread, bread.get(DataComponents.CONSUMABLE));
        int afterChanged = food.getFoodLevel();
        float saturation = food.getSaturationLevel();
        cancel.set(true);
        props.onConsume(level, player, bread, bread.get(DataComponents.CONSUMABLE));
        int afterCanceled = food.getFoodLevel();
        proof.check(fired.get() == 2 && source.get() == PlayerFoodGainEvent.Source.ITEM && afterChanged == 11
                        && saturation == 0.5F && afterCanceled == 11,
                "food gain fired=" + fired.get() + " food=" + afterChanged + " saturation=" + saturation
                        + " afterCanceled=" + afterCanceled);
    }

    private void checkExhaustion() throws Exception {
        ServerPlayer player = detachedPlayer(base);
        Field level = FoodData.class.getDeclaredField("exhaustionLevel");
        level.setAccessible(true);
        level.setFloat(player.getFoodData(), 0.0F);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(false);
        proof.listen(PlayerExhaustionEvent.class, event -> {
            if (event.player() == player) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setAmount(2.0F);
                }
            }
        });
        player.causeFoodExhaustion(0.5F);
        float changed = level.getFloat(player.getFoodData());
        cancel.set(true);
        player.causeFoodExhaustion(0.5F);
        float afterCanceled = level.getFloat(player.getFoodData());
        proof.check(fired.get() == 2 && changed == 2.0F && afterCanceled == 2.0F,
                "exhaustion fired=" + fired.get() + " changed=" + changed + " afterCanceled=" + afterCanceled);
    }

    private void checkDurability() {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(false);
        proof.listen(ItemDurabilityChangeEvent.class, event -> {
            if (event.stack() == sword) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setAmount(5);
                }
            }
        });
        sword.hurtAndBreak(1, level, (ServerPlayer) null, item -> { });
        int changed = sword.getDamageValue();
        cancel.set(true);
        sword.hurtAndBreak(1, level, (ServerPlayer) null, item -> { });
        int afterCanceled = sword.getDamageValue();
        proof.check(fired.get() == 2 && changed == 5 && afterCanceled == 5,
                "item durability fired=" + fired.get() + " changed=" + changed + " afterCanceled=" + afterCanceled);
    }


    // ---- batch 8b -------------------------------------------------------------------------------

    private void checkComposter(BlockPos pos) {
        set(pos, Blocks.COMPOSTER.defaultBlockState());
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(net.weaver.api.game.event.block.ComposterFillEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setLayers(3);
                }
            }
        });
        ItemStack seeds = new ItemStack(Items.WHEAT_SEEDS, 4);
        BlockState after = net.minecraft.world.level.block.ComposterBlock.insertItem(null, level.getBlockState(pos),
                level, seeds, pos);
        int canceledLevel = after.getValue(net.minecraft.world.level.block.ComposterBlock.LEVEL);
        cancel.set(false);
        after = net.minecraft.world.level.block.ComposterBlock.insertItem(null, level.getBlockState(pos), level,
                seeds, pos);
        int filledLevel = after.getValue(net.minecraft.world.level.block.ComposterBlock.LEVEL);
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 2 && canceledLevel == 0 && filledLevel == 3,
                "composter fill fired=" + fired.get() + " canceledLevel=" + canceledLevel + " filledLevel=" + filledLevel);
    }

    private void checkFurnace(BlockPos pos) throws Exception {
        set(pos, Blocks.FURNACE.defaultBlockState());
        var furnace = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
        Field lit = net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.class
                .getDeclaredField("litTimeRemaining");
        lit.setAccessible(true);
        furnace.setItem(0, new ItemStack(Items.RAW_IRON));
        furnace.setItem(1, new ItemStack(Items.COAL, 2));
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(net.weaver.api.game.event.block.FurnaceBurnEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setBurnTime(123);
                }
            }
        });
        net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.serverTick(level, pos,
                level.getBlockState(pos), furnace);
        int canceledLit = lit.getInt(furnace);
        int fuelKept = furnace.getItem(1).getCount();
        cancel.set(false);
        net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.serverTick(level, pos,
                level.getBlockState(pos), furnace);
        int burnTime = lit.getInt(furnace);
        int fuelLeft = furnace.getItem(1).getCount();
        furnace.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 2 && canceledLit == 0 && fuelKept == 2 && burnTime == 123 && fuelLeft == 1,
                "furnace burn fired=" + fired.get() + " canceledLit=" + canceledLit + " fuelKept=" + fuelKept
                        + " burnTime=" + burnTime + " fuelLeft=" + fuelLeft);
    }

    private void checkRaidStop(BlockPos pos) {
        net.minecraft.world.entity.raid.Raid raid = new net.minecraft.world.entity.raid.Raid(pos,
                net.minecraft.world.Difficulty.NORMAL);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<net.weaver.api.game.event.world.RaidFinishEvent.Outcome> outcome = new AtomicReference<>();
        proof.listen(net.weaver.api.game.event.world.RaidFinishEvent.class, event -> {
            if (event.raid() == raid) {
                fired.incrementAndGet();
                outcome.set(event.outcome());
            }
        });
        raid.stop();
        raid.stop();
        proof.check(fired.get() == 1 && outcome.get() == net.weaver.api.game.event.world.RaidFinishEvent.Outcome.STOPPED,
                "raid finish fired=" + fired.get() + " outcome=" + outcome.get());
    }

    private void checkExperienceBottle(BlockPos pos) throws Exception {
        Method onHit = declared(net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle.class,
                "onHit", net.minecraft.world.phys.HitResult.class);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(false);
        proof.listen(net.weaver.api.game.event.world.ExperienceBottleEvent.class, event -> {
            fired.incrementAndGet();
            if (cancel.get()) {
                event.setCanceled(true);
            } else {
                event.setExperience(50);
            }
        });
        int changed = throwBottle(onHit, pos);
        cancel.set(true);
        int canceled = throwBottle(onHit, pos);
        proof.check(fired.get() == 2 && changed == 50 && canceled == 0,
                "experience bottle fired=" + fired.get() + " changed=" + changed + " canceled=" + canceled);
    }

    private int throwBottle(Method onHit, BlockPos pos) throws Exception {
        var bottle = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle(level,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(Items.EXPERIENCE_BOTTLE));
        spawned.add(bottle);
        onHit.invoke(bottle, BlockHitResult.miss(bottle.position(), Direction.UP, pos));
        List<net.minecraft.world.entity.ExperienceOrb> orbs = level.getEntitiesOfClass(
                net.minecraft.world.entity.ExperienceOrb.class, new AABB(pos).inflate(3.0));
        // vanilla merges an orb of the same value into a nearby one by raising its count
        Field count = net.minecraft.world.entity.ExperienceOrb.class.getDeclaredField("count");
        count.setAccessible(true);
        int total = 0;
        for (net.minecraft.world.entity.ExperienceOrb orb : orbs) {
            total += orb.getValue() * count.getInt(orb);
            orb.discard();
        }
        return total;
    }

    private void checkVillager(BlockPos pos) {
        var villager = create(EntityTypes.VILLAGER, pos);
        var farmer = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.VILLAGER_PROFESSION)
                .getOrThrow(net.minecraft.world.entity.npc.villager.VillagerProfession.FARMER);
        AtomicInteger career = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(net.weaver.api.game.event.living.VillagerCareerChangeEvent.class, event -> {
            if (event.villager() == villager) {
                career.incrementAndGet();
                event.setCanceled(cancel.get());
            }
        });
        villager.setVillagerData(villager.getVillagerData().withProfession(farmer));
        boolean kept = !villager.getVillagerData().profession().equals(farmer);
        cancel.set(false);
        villager.setVillagerData(villager.getVillagerData().withProfession(farmer));
        boolean changed = villager.getVillagerData().profession().equals(farmer);

        MerchantOffers offers = villager.getOffers();
        boolean hasOffers = !offers.isEmpty();
        if (hasOffers) {
            offers.get(0).increaseUses();
        }
        AtomicInteger restock = new AtomicInteger();
        proof.listen(net.weaver.api.game.event.living.VillagerRestockEvent.class, event -> {
            if (event.villager() == villager) {
                restock.incrementAndGet();
                event.setCanceled(true);
            }
        });
        villager.restock();
        boolean stillUsed = hasOffers && offers.get(0).getUses() == 1;
        proof.clearListeners();
        villager.restock();
        boolean restocked = hasOffers && offers.get(0).getUses() == 0;
        proof.check(career.get() == 2 && kept && changed && restock.get() == 1 && stillUsed && restocked,
                "villager career fired=" + career.get() + " kept=" + kept + " changed=" + changed + " restockFired="
                        + restock.get() + " offers=" + offers.size() + " stillUsed=" + stillUsed + " restocked=" + restocked);
    }

    private void checkAllay(BlockPos pos) throws Exception {
        var allay = create(EntityTypes.ALLAY, pos);
        Method duplicate = declared(net.minecraft.world.entity.animal.allay.Allay.class, "duplicateAllay");
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.AllayDuplicateEvent.class, fired, event -> event.allay() == allay);
        duplicate.invoke(allay);
        int afterCancel = level.getEntitiesOfClass(net.minecraft.world.entity.animal.allay.Allay.class,
                new AABB(pos).inflate(3.0)).size();
        proof.clearListeners();
        duplicate.invoke(allay);
        List<net.minecraft.world.entity.animal.allay.Allay> allays = level.getEntitiesOfClass(
                net.minecraft.world.entity.animal.allay.Allay.class, new AABB(pos).inflate(3.0));
        int afterAllow = allays.size();
        allays.forEach(Entity::discard);
        proof.check(fired.get() == 1 && afterCancel == 1 && afterAllow == 2,
                "allay duplicate fired=" + fired.get() + " afterCancel=" + afterCancel + " afterAllow=" + afterAllow);
    }

    private void checkGlide() {
        ServerPlayer player = detachedPlayer(base.above(20));
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
        player.setOnGround(false);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.player.ElytraGlideEvent.class, fired, event -> event.player() == player);
        boolean startedWhileCanceled = player.tryToStartFallFlying();
        proof.clearListeners();
        boolean started = player.tryToStartFallFlying();
        boolean flying = player.isFallFlying();
        player.stopFallFlying();
        proof.check(fired.get() == 1 && !startedWhileCanceled && started && flying,
                "elytra glide fired=" + fired.get() + " startedWhileCanceled=" + startedWhileCanceled
                        + " started=" + started + " flying=" + flying);
    }

    private void checkMend(BlockPos pos) throws Exception {
        ServerPlayer player = detachedPlayer(pos);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        var mending = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING);
        sword.enchant(mending, 1);
        sword.setDamageValue(100);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, sword);
        var orb = new net.minecraft.world.entity.ExperienceOrb(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 10);
        spawned.add(orb);
        Method repair = declared(net.minecraft.world.entity.ExperienceOrb.class, "repairPlayerItems",
                ServerPlayer.class, int.class);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(false);
        proof.listen(net.weaver.api.game.event.player.ItemMendEvent.class, event -> {
            if (event.player() == player) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setRepair(7);
                }
            }
        });
        int left = (int) repair.invoke(orb, player, 10);
        int damageAfter = sword.getDamageValue();
        cancel.set(true);
        int leftCanceled = (int) repair.invoke(orb, player, 10);
        int damageCanceled = sword.getDamageValue();
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        // the changed repair ran once: 7 points, then the rest of the experience repaired again (another 7)
        proof.check(fired.get() >= 2 && damageAfter < 100 && (100 - damageAfter) % 7 == 0 && leftCanceled == 10
                        && damageCanceled == damageAfter,
                "item mend fired=" + fired.get() + " damageAfter=" + damageAfter + " left=" + left
                        + " leftCanceled=" + leftCanceled + " damageCanceled=" + damageCanceled);
    }

    private void checkRecipes() {
        ServerPlayer player = detachedPlayer(base);
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                net.minecraft.resources.Identifier.withDefaultNamespace("crafting_table"));
        var recipe = level.getServer().getRecipeManager().byKey(key).orElseThrow();
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.player.RecipeDiscoverEvent.class, fired, event -> event.player() == player);
        // every new recipe refused: nothing is unlocked and nothing is sent to the (absent) connection
        int added = player.getRecipeBook().addRecipes(List.of(recipe), player);
        boolean locked = !player.getRecipeBook().contains(key);
        proof.check(fired.get() == 1 && added == 0 && locked,
                "recipe discover canceled fired=" + fired.get() + " added=" + added + " locked=" + locked);
    }


    // ---- batch 8c -------------------------------------------------------------------------------

    private void checkShear(BlockPos pos) {
        Sheep sheep = create(EntityTypes.SHEEP, pos);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.EntityShearEvent.class, fired, event -> event.entity() == sheep);
        sheep.shear(level, net.minecraft.sounds.SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
        boolean woolly = !sheep.isSheared();
        proof.clearListeners();
        sheep.shear(level, net.minecraft.sounds.SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
        discardLoose(new AABB(pos).inflate(4.0));
        proof.check(fired.get() == 1 && woolly && sheep.isSheared(),
                "entity shear canceled fired=" + fired.get() + " woolly=" + woolly + " sheared=" + sheep.isSheared());
    }

    private void checkCauldron(BlockPos pos) {
        BlockState full = Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3);
        set(pos, full);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<net.weaver.api.game.event.block.CauldronLevelChangeEvent.Cause> cause = new AtomicReference<>();
        proof.listen(net.weaver.api.game.event.block.CauldronLevelChangeEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                cause.set(event.cause());
                event.setCanceled(true);
            }
        });
        net.minecraft.world.level.block.LayeredCauldronBlock.lowerFillLevel(level.getBlockState(pos), level, pos);
        int kept = level.getBlockState(pos).getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL);
        proof.clearListeners();
        net.minecraft.world.level.block.LayeredCauldronBlock.lowerFillLevel(level.getBlockState(pos), level, pos);
        int lowered = level.getBlockState(pos).getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL);
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && cause.get() == net.weaver.api.game.event.block.CauldronLevelChangeEvent.Cause.USE
                        && kept == 3 && lowered == 2,
                "cauldron level canceled fired=" + fired.get() + " cause=" + cause.get() + " kept=" + kept
                        + " lowered=" + lowered);
    }

    private void checkCook(BlockPos pos) throws Exception {
        set(pos, Blocks.FURNACE.defaultBlockState());
        var furnace = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
        Class<?> type = net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.class;
        Field lit = type.getDeclaredField("litTimeRemaining");
        Field timer = type.getDeclaredField("cookingTimer");
        Field total = type.getDeclaredField("cookingTotalTime");
        lit.setAccessible(true);
        timer.setAccessible(true);
        total.setAccessible(true);
        furnace.setItem(0, new ItemStack(Items.RAW_IRON, 2));
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        AtomicReference<ItemStack> seen = new AtomicReference<>(ItemStack.EMPTY);
        proof.listen(net.weaver.api.game.event.block.ItemCookEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                seen.set(event.originalResult());
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setResult(new ItemStack(Items.GOLD_INGOT));
                }
            }
        });
        for (boolean canceling : new boolean[] {true, false}) {
            cancel.set(canceling);
            lit.setInt(furnace, 100);
            total.setInt(furnace, 200);
            timer.setInt(furnace, 199);
            net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.serverTick(level, pos,
                    level.getBlockState(pos), furnace);
            if (canceling && !(furnace.getItem(0).getCount() == 2 && furnace.getItem(2).isEmpty())) {
                break;
            }
        }
        boolean gold = furnace.getItem(2).is(Items.GOLD_INGOT) && furnace.getItem(0).getCount() == 1;
        furnace.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 2 && seen.get().is(Items.IRON_INGOT) && gold,
                "furnace cook fired=" + fired.get() + " original=" + seen.get() + " gold=" + gold);
    }

    private void checkFrame(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        ItemFrame frame = new ItemFrame(level, pos, Direction.UP);
        level.addFreshEntity(frame);
        spawned.add(frame);
        ServerPlayer player = detachedPlayer(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 2));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.ItemFrameChangeEvent.class, fired, event -> event.frame() == frame);
        frame.interact(player, InteractionHand.MAIN_HAND, frame.position());
        boolean emptyAfterCancel = frame.getItem().isEmpty() && player.getMainHandItem().getCount() == 2;
        proof.clearListeners();
        frame.interact(player, InteractionHand.MAIN_HAND, frame.position());
        boolean placed = frame.getItem().is(Items.DIAMOND);
        cancelWhile(net.weaver.api.game.event.world.ItemFrameChangeEvent.class, fired, event -> event.frame() == frame);
        frame.interact(player, InteractionHand.MAIN_HAND, frame.position());
        int rotationAfterCancel = frame.getRotation();
        proof.clearListeners();
        frame.interact(player, InteractionHand.MAIN_HAND, frame.position());
        int rotation = frame.getRotation();
        proof.check(fired.get() == 2 && emptyAfterCancel && placed && rotationAfterCancel == 0 && rotation == 1,
                "item frame change fired=" + fired.get() + " emptyAfterCancel=" + emptyAfterCancel + " placed=" + placed
                        + " rotationAfterCancel=" + rotationAfterCancel + " rotation=" + rotation);
    }


    // ---- batch 8d -------------------------------------------------------------------------------

    private void checkBrewingFuel(BlockPos pos) throws Exception {
        set(pos, Blocks.BREWING_STAND.defaultBlockState());
        var stand = (net.minecraft.world.level.block.entity.BrewingStandBlockEntity) level.getBlockEntity(pos);
        stand.setItem(4, new ItemStack(Items.BLAZE_POWDER));
        AtomicInteger fired = new AtomicInteger();
        proof.listen(net.weaver.api.game.event.block.BrewingFuelEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                event.setUses(5);
            }
        });
        net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(level, pos, level.getBlockState(pos), stand);
        Field fuel = net.minecraft.world.level.block.entity.BrewingStandBlockEntity.class.getDeclaredField("fuel");
        fuel.setAccessible(true);
        int uses = fuel.getInt(stand);
        stand.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && uses == 5, "brewing fuel fired=" + fired.get() + " uses=" + uses);
    }

    private void checkCookTime(BlockPos pos) throws Exception {
        set(pos, Blocks.FURNACE.defaultBlockState());
        var furnace = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
        AtomicInteger fired = new AtomicInteger();
        proof.listen(net.weaver.api.game.event.block.FurnaceCookTimeEvent.class, event -> {
            if (event.furnace() == furnace) {
                fired.incrementAndGet();
                event.setCookTime(7);
            }
        });
        furnace.setItem(0, new ItemStack(Items.RAW_IRON));
        Field total = net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.class
                .getDeclaredField("cookingTotalTime");
        total.setAccessible(true);
        int time = total.getInt(furnace);
        furnace.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() >= 1 && time == 7, "furnace cook time fired=" + fired.get() + " time=" + time);
    }

    private void checkHarvest(BlockPos pos) {
        set(pos.below(), Blocks.GRASS_BLOCK.defaultBlockState());
        BlockState ripe = Blocks.SWEET_BERRY_BUSH.defaultBlockState()
                .setValue(net.minecraft.world.level.block.SweetBerryBushBlock.AGE, 3);
        set(pos, ripe);
        ServerPlayer player = detachedPlayer(pos);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(net.weaver.api.game.event.block.BlockHarvestLootEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.drops().clear();
                    event.drops().add(new ItemStack(Items.DIAMOND));
                }
            }
        });
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        level.getBlockState(pos).useWithoutItem(level, player, hit);
        boolean nothing = itemsAt(pos, 2.0).isEmpty();
        cancel.set(false);
        set(pos, ripe);
        level.getBlockState(pos).useWithoutItem(level, player, hit);
        List<ItemEntity> drops = itemsAt(pos, 2.0);
        boolean diamond = drops.size() == 1 && drops.get(0).getItem().is(Items.DIAMOND);
        drops.forEach(Entity::discard);
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 2 && nothing && diamond,
                "harvest loot fired=" + fired.get() + " nothingWhileCanceled=" + nothing + " diamond=" + diamond);
    }

    private void checkCrafter(BlockPos pos) throws Exception {
        set(pos, Blocks.CRAFTER.defaultBlockState());
        var crafter = (net.minecraft.world.level.block.entity.CrafterBlockEntity) level.getBlockEntity(pos);
        Method dispense = declared(net.minecraft.world.level.block.CrafterBlock.class, "dispenseFrom", BlockState.class,
                ServerLevel.class, BlockPos.class);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        AtomicReference<ItemStack> original = new AtomicReference<>(ItemStack.EMPTY);
        proof.listen(net.weaver.api.game.event.block.CrafterCraftEvent.class, event -> {
            if (event.pos().equals(pos)) {
                fired.incrementAndGet();
                original.set(event.result().copy());
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setResult(new ItemStack(Items.DIAMOND));
                }
            }
        });
        crafter.setItem(0, new ItemStack(Items.OAK_LOG));
        dispense.invoke(Blocks.CRAFTER, level.getBlockState(pos), level, pos);
        boolean kept = crafter.getItem(0).is(Items.OAK_LOG) && itemsAt(pos, 3.0).isEmpty();
        cancel.set(false);
        dispense.invoke(Blocks.CRAFTER, level.getBlockState(pos), level, pos);
        List<ItemEntity> out = itemsAt(pos, 3.0);
        boolean diamond = out.stream().anyMatch(item -> item.getItem().is(Items.DIAMOND));
        out.forEach(Entity::discard);
        crafter.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 2 && original.get().is(Items.OAK_PLANKS) && kept && diamond,
                "crafter craft fired=" + fired.get() + " original=" + original.get() + " kept=" + kept + " diamond=" + diamond);
    }

    private void checkBeehive(BlockPos pos) {
        set(pos, Blocks.BEEHIVE.defaultBlockState());
        var hive = (net.minecraft.world.level.block.entity.BeehiveBlockEntity) level.getBlockEntity(pos);
        var bee = create(EntityTypes.BEE, pos.east(2));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.block.BeehiveEnterEvent.class, fired, event -> event.bee() == bee);
        hive.addOccupant(bee);
        boolean outside = !bee.isRemoved() && hive.getOccupantCount() == 0;
        proof.clearListeners();
        hive.addOccupant(bee);
        boolean inside = bee.isRemoved() && hive.getOccupantCount() == 1;
        set(pos, Blocks.AIR.defaultBlockState());
        discardLoose(new AABB(pos).inflate(3.0));
        level.getEntitiesOfClass(net.minecraft.world.entity.animal.bee.Bee.class, new AABB(pos).inflate(4.0))
                .forEach(Entity::discard);
        proof.check(fired.get() == 1 && outside && inside,
                "beehive enter fired=" + fired.get() + " outside=" + outside + " inside=" + inside);
    }

    private void checkLootFill(BlockPos pos) {
        set(pos, Blocks.CHEST.defaultBlockState());
        set(pos.east(2), Blocks.CHEST.defaultBlockState());
        var canceled = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(pos);
        var filled = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(pos.east(2));
        canceled.setLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.SIMPLE_DUNGEON, 42L);
        filled.setLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.SIMPLE_DUNGEON, 42L);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.ContainerLootFillEvent.class, fired,
                event -> event.container() == canceled);
        AtomicInteger seen = new AtomicInteger();
        proof.listen(net.weaver.api.game.event.world.ContainerLootFillEvent.class, event -> {
            if (event.container() == filled) {
                seen.incrementAndGet();
            }
        });
        canceled.unpackLootTable(null);
        filled.unpackLootTable(null);
        boolean empty = canceled.isEmpty();
        boolean full = !filled.isEmpty();
        canceled.clearContent();
        filled.clearContent();
        set(pos, Blocks.AIR.defaultBlockState());
        set(pos.east(2), Blocks.AIR.defaultBlockState());
        proof.check(fired.get() == 1 && seen.get() == 1 && empty && full,
                "container loot fill fired=" + fired.get() + " seen=" + seen.get() + " empty=" + empty + " full=" + full);
    }

    private void checkHangingPlace(BlockPos pos) {
        set(pos, Blocks.STONE.defaultBlockState());
        touched.add(pos.above().immutable());
        ServerPlayer player = detachedPlayer(pos.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ITEM_FRAME, 2));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.world.HangingPlaceEvent.class, fired, event -> event.player() == player);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        Items.ITEM_FRAME.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        boolean none = level.getEntitiesOfClass(ItemFrame.class, new AABB(pos).inflate(2.0)).isEmpty()
                && player.getMainHandItem().getCount() == 2;
        proof.clearListeners();
        var result = Items.ITEM_FRAME.useOn(new net.minecraft.world.item.context.UseOnContext(player,
                InteractionHand.MAIN_HAND, hit));
        List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class, new AABB(pos).inflate(2.0));
        boolean placed = frames.size() == 1 && player.getMainHandItem().getCount() == 1;
        frames.forEach(Entity::discard);
        proof.check(fired.get() == 1 && none && placed,
                "hanging place fired=" + fired.get() + " noneWhileCanceled=" + none + " placed=" + placed
                        + " result=" + result + " frames=" + frames.size() + " count=" + player.getMainHandItem().getCount());
    }

    private void checkSplash(BlockPos pos) {
        Zombie zombie = create(EntityTypes.ZOMBIE, pos);
        ItemStack potion = net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.SPLASH_POTION,
                net.minecraft.world.item.alchemy.Potions.SLOWNESS);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(net.weaver.api.game.event.world.SplashPotionEffectEvent.class, event -> {
            if (event.target() == zombie) {
                fired.incrementAndGet();
                event.setCanceled(cancel.get());
            }
        });
        for (int i = 0; i < 2; i++) {
            var thrown = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion(level,
                    zombie.getX(), zombie.getY() + 0.5, zombie.getZ(), potion);
            spawned.add(thrown);
            thrown.onHitAsPotion(level, potion, BlockHitResult.miss(thrown.position(), Direction.UP, pos));
            if (i == 0) {
                boolean slowed = zombie.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS);
                if (slowed) {
                    proof.check(false, "splash potion canceled but slowed");
                    return;
                }
                cancel.set(false);
            }
        }
        boolean slowed = zombie.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS);
        proof.check(fired.get() == 2 && slowed, "splash potion fired=" + fired.get() + " slowed=" + slowed);
    }

    private void checkLingering(BlockPos pos) {
        ItemStack potion = net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.LINGERING_POTION,
                net.minecraft.world.item.alchemy.Potions.SLOWNESS);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(net.weaver.api.game.event.world.LingeringPotionEvent.class, event -> {
            fired.incrementAndGet();
            event.setCanceled(cancel.get());
        });
        int clouds = 0;
        for (int i = 0; i < 2; i++) {
            var thrown = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion(level,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, potion);
            spawned.add(thrown);
            thrown.onHitAsPotion(level, potion, BlockHitResult.miss(thrown.position(), Direction.UP, pos));
            List<net.minecraft.world.entity.AreaEffectCloud> found = level.getEntitiesOfClass(
                    net.minecraft.world.entity.AreaEffectCloud.class, new AABB(pos).inflate(3.0));
            if (i == 0) {
                clouds = found.size();
                cancel.set(false);
            } else {
                proof.check(fired.get() == 2 && clouds == 0 && found.size() == 1,
                        "lingering potion fired=" + fired.get() + " cloudsWhileCanceled=" + clouds + " clouds=" + found.size());
                found.forEach(Entity::discard);
            }
        }
    }

    private void checkSheepDye(BlockPos pos) {
        Sheep sheep = create(EntityTypes.SHEEP, pos);
        sheep.setColor(net.minecraft.world.item.DyeColor.WHITE);
        ServerPlayer player = detachedPlayer(pos);
        AtomicInteger fired = new AtomicInteger();
        AtomicReference<Boolean> cancel = new AtomicReference<>(true);
        proof.listen(net.weaver.api.game.event.living.SheepDyeEvent.class, event -> {
            if (event.sheep() == sheep) {
                fired.incrementAndGet();
                if (cancel.get()) {
                    event.setCanceled(true);
                } else {
                    event.setColor(net.minecraft.world.item.DyeColor.BLUE);
                }
            }
        });
        net.minecraft.world.item.Item redDye = Items.DYE.red();
        ItemStack dye = new ItemStack(redDye, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, dye);
        redDye.interactLivingEntity(dye, player, sheep, InteractionHand.MAIN_HAND);
        boolean white = sheep.getColor() == net.minecraft.world.item.DyeColor.WHITE && dye.getCount() == 2;
        cancel.set(false);
        redDye.interactLivingEntity(dye, player, sheep, InteractionHand.MAIN_HAND);
        boolean blue = sheep.getColor() == net.minecraft.world.item.DyeColor.BLUE;
        proof.check(fired.get() == 2 && white && blue,
                "sheep dye fired=" + fired.get() + " keptWhite=" + white + " blue=" + blue + " color=" + sheep.getColor());
    }

    private void checkCreeperIgnite(BlockPos pos) {
        Creeper creeper = create(EntityTypes.CREEPER, pos);
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.living.CreeperIgniteEvent.class, fired, event -> event.creeper() == creeper);
        creeper.ignite();
        boolean unlit = !creeper.isIgnited();
        proof.clearListeners();
        creeper.ignite();
        boolean lit = creeper.isIgnited();
        creeper.discard();
        proof.check(fired.get() == 1 && unlit && lit,
                "creeper ignite fired=" + fired.get() + " unlit=" + unlit + " lit=" + lit);
    }

    private void checkArmorStand(BlockPos pos) {
        set(pos.below(), Blocks.STONE.defaultBlockState());
        var stand = create(EntityTypes.ARMOR_STAND, pos);
        ServerPlayer player = detachedPlayer(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_HELMET));
        AtomicInteger fired = new AtomicInteger();
        cancelWhile(net.weaver.api.game.event.player.ArmorStandManipulateEvent.class, fired, event -> event.stand() == stand);
        stand.interact(player, InteractionHand.MAIN_HAND, new Vec3(0.0, 1.8, 0.0));
        boolean bare = stand.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty()
                && player.getMainHandItem().is(Items.DIAMOND_HELMET);
        proof.clearListeners();
        stand.interact(player, InteractionHand.MAIN_HAND, new Vec3(0.0, 1.8, 0.0));
        boolean helmet = stand.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET);
        proof.check(fired.get() == 1 && bare && helmet,
                "armor stand fired=" + fired.get() + " bareWhileCanceled=" + bare + " helmet=" + helmet);
    }

    // ---- helpers --------------------------------------------------------------------------------

    private <E extends net.weaver.api.event.Event> void cancelWhile(Class<E> type, AtomicInteger fired,
                                                                    java.util.function.Predicate<E> mine) {
        proof.listen(type, event -> {
            if (mine.test(event)) {
                fired.incrementAndGet();
                event.setCanceled(true);
            }
        });
    }

    private ServerPlayer detachedPlayer(BlockPos pos) {
        UUID id = UUID.nameUUIDFromBytes("weaver-proof:beyond".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(id, "WeaverBeyond"),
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

    private ItemEntity item(BlockPos pos, ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, stack);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setNoGravity(true);
        level.addFreshEntity(entity);
        spawned.add(entity);
        return entity;
    }

    private List<ItemEntity> itemsAt(BlockPos pos, double radius) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(radius), entity -> !entity.isRemoved());
    }

    private void discardLoose(AABB area) {
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(Entity::discard);
        level.getEntitiesOfClass(Chicken.class, area).forEach(Entity::discard);
        level.getEntitiesOfClass(FallingBlockEntity.class, area).forEach(Entity::discard);
        level.getEntitiesOfClass(PrimedTnt.class, area).forEach(Entity::discard);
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
