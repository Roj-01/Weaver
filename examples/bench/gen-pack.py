#!/usr/bin/env python3
"""Writes the same synthetic mod pack for Weaver and for NeoForge.

Each of the N mods registers 8 items, 4 blocks with their block items, a
listener on every entity tick that counts calls, and listeners on block break
and player join. The Weaver and NeoForge versions do the same work through each
loader's own API, so a difference in boot time, memory or tick time comes from
the loader, not from the content.

    python3 gen-pack.py OUT_DIR [COUNT]
"""
import os
import sys

ITEMS = 8
BLOCKS = 4

WEAVER_MAIN = """package bench.m{n:03d};

import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.weaver.api.ModContext;
import net.weaver.api.game.GameWeaverMod;
import net.weaver.api.game.event.BlockBreakEvent;
import net.weaver.api.game.event.EntityTickEvent;
import net.weaver.api.game.event.PlayerJoinEvent;
import net.weaver.api.game.event.ServerStoppingEvent;

public final class BenchMod implements GameWeaverMod {{
    public static final String ID = "bench_m{n:03d}";
    public static final AtomicLong TICKS = new AtomicLong();

    private static Identifier id(String path) {{
        return Identifier.fromNamespaceAndPath(ID, path);
    }}

    @Override
    public void onInitialize(ModContext context) {{
        for (int i = 0; i < {items}; i++) {{
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id("item_" + i));
            Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
        }}
        for (int i = 0; i < {blocks}; i++) {{
            ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id("block_" + i));
            Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                    new Block(BlockBehaviour.Properties.of().setId(blockKey)));
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id("block_" + i));
            Registry.register(BuiltInRegistries.ITEM, itemKey,
                    new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        }}
        context.events().addListener(EntityTickEvent.class, event -> TICKS.incrementAndGet());
        context.events().addListener(BlockBreakEvent.class, event -> TICKS.incrementAndGet());
        context.events().addListener(PlayerJoinEvent.class, event -> TICKS.incrementAndGet());
        if ({n} == 1) {{
            context.events().addListener(ServerStoppingEvent.class,
                    event -> System.out.println("BENCH LISTENER CALLS mod=" + ID + " calls=" + TICKS.get()));
        }}
    }}
}}
"""

WEAVER_JSON = """{{
  "schemaVersion": 2,
  "id": "bench_m{n:03d}",
  "name": "Bench mod {n}",
  "version": "1.0.0",
  "mainClass": "bench.m{n:03d}.BenchMod",
  "minecraft": "26.3",
  "side": "both"
}}
"""

NEOFORGE_MAIN = """package bench.m{n:03d};

import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(BenchMod.ID)
public final class BenchMod {{
    public static final String ID = "bench_m{n:03d}";
    public static final AtomicLong TICKS = new AtomicLong();
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);

    public BenchMod(IEventBus modBus) {{
        for (int i = 0; i < {items}; i++) {{
            ITEMS.registerSimpleItem("item_" + i);
        }}
        for (int i = 0; i < {blocks}; i++) {{
            DeferredBlock<Block> block = BLOCKS.registerSimpleBlock("block_" + i);
            ITEMS.registerSimpleBlockItem(block);
        }}
        ITEMS.register(modBus);
        BLOCKS.register(modBus);
        NeoForge.EVENT_BUS.addListener((EntityTickEvent.Pre event) -> TICKS.incrementAndGet());
        NeoForge.EVENT_BUS.addListener((BreakBlockEvent event) -> TICKS.incrementAndGet());
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> TICKS.incrementAndGet());
        if ({n} == 1) {{
            NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) ->
                    System.out.println("BENCH LISTENER CALLS mod=" + ID + " calls=" + TICKS.get()));
        }}
    }}
}}
"""

NEOFORGE_TOML = """modLoader = "javafml"
loaderVersion = "[1,)"
license = "LGPL-2.1-only"

[[mods]]
modId = "bench_m{n:03d}"
version = "1.0.0"
displayName = "Bench mod {n}"
"""


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as out:
        out.write(text)


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    out = sys.argv[1]
    count = int(sys.argv[2]) if len(sys.argv) > 2 else 120
    for n in range(1, count + 1):
        values = {"n": n, "items": ITEMS, "blocks": BLOCKS}
        weaver = os.path.join(out, "weaver", f"m{n:03d}")
        write(os.path.join(weaver, "src", "bench", f"m{n:03d}", "BenchMod.java"), WEAVER_MAIN.format(**values))
        write(os.path.join(weaver, "res", "weaver.mod.json"), WEAVER_JSON.format(**values))
        neoforge = os.path.join(out, "neoforge", f"m{n:03d}")
        write(os.path.join(neoforge, "src", "bench", f"m{n:03d}", "BenchMod.java"), NEOFORGE_MAIN.format(**values))
        write(os.path.join(neoforge, "res", "META-INF", "neoforge.mods.toml"), NEOFORGE_TOML.format(**values))
    print(f"BENCH PACK mods={count} items={count * (ITEMS + BLOCKS)} blocks={count * BLOCKS} out={out}")


if __name__ == "__main__":
    main()
