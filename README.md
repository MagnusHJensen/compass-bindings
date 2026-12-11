# Compass Bindings

The lodestone compass, generalized. Shift-right-click a tamed pet, a bed or a teammate with a compass, and the compass points to them.

Solves "where did my dog go?" with nothing new to learn. Server-side only: players don't need the mod installed. Fabric also needs Fabric API and Forge Config API Port.

## How it works

Hold a compass, sneak and right-click:

- **A tamed pet you own** (wolves, cats, parrots, horses, llamas and anything else that has an owner). The compass follows the pet as it moves. If the pet is in an unloaded chunk, the compass points to where it was last seen. If the pet dies, the needle spins.
- **A bed.** The compass points to the bed. If the bed is broken, the needle spins, just like a lodestone compass whose lodestone is gone.
- **A teammate** (a player on your scoreboard `/team`). The compass follows them. While they're offline it points to where they were last seen. If they leave your team, the needle spins.

Like a lodestone, a single compass is bound in place. From a stack, one compass is split off. The compass is renamed after its target (unless you already named it in an anvil). Sneak-right-click the same target again to turn it back into a plain compass. Using a bound compass on a lodestone turns it into a normal lodestone compass.

As with any lodestone compass, the needle spins when the target is in another dimension.

The binding is stored on the compass itself (`minecraft:custom_data`, or NBT on 1.20.1), and the needle uses the vanilla lodestone tracker. That's why it works on unmodded clients.

## Config

A TOML file in the `config/` folder, loaded with the game, using NeoForge's config system ([Forge Config API Port](https://modrinth.com/mod/forge-config-api-port) on Fabric). It's `compassbindings-common.toml`, or `compassbindings-local.toml` on NeoForge 26.3 and later. It's never synced to clients.

| Option | Default | |
|---|---|---|
| `allowPets` | `true` | Allow binding to your own tamed pets |
| `allowBeds` | `true` | Allow binding to beds |
| `allowPlayers` | `true` | Allow binding to other players |
| `allowAnyPlayer` | `false` | Allow binding to any player, not only teammates |
| `updateIntervalTicks` | `20` | How often bound compasses update, in ticks |

## Versions

| Minecraft | Loaders |
|---|---|
| 1.20.1 | Fabric, Forge |
| 1.21.1 | Fabric, NeoForge |
| 26.1 | Fabric, NeoForge |
| 26.2 | Fabric, NeoForge |
| 26.3 | Fabric, NeoForge |

Each Minecraft version lives on its own branch.

## Releasing

Pushing a tag (e.g. `1.0.0-26.3`) on a version branch runs the release workflow, which builds and uploads to Modrinth and CurseForge. Set `modrinth_id` and `curseforge_id` in `gradle.properties`, and the `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` repository secrets, first.

## Links

Join my [Discord](https://discord.gg/PHu8k32M3q) for support and updates!

## Thanks to

- [jaredlll08](https://github.com/jaredlll08) for creating [`MultiLoader-Template`](https://github.com/jaredlll08/MultiLoader-Template)
