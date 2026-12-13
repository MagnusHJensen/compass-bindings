# Compass Bindings

A mod that lets you bind a compass to a tamed pet, a bed or a teammate, like a lodestone compass.

## How it works

Hold a compass, sneak and right-click:
- **A tamed pet you own.** The compass follows it, and points to where it was last seen if it's in an unloaded chunk.
- **A bed.** The compass points to the bed, and spins if the bed is broken.
- **A teammate** (on your scoreboard `/team`). The compass follows them, and points to where they were last seen while they're offline.

Sneak and right-click the same target again to turn it back into a plain compass.

Server-side only: players don't need the mod installed.

## Config

`config/compassbindings-common.toml` (`compassbindings-local.toml` on NeoForge 26.3 and later):

| Option | Default | |
|---|---|---|
| `allowPets` | `true` | Allow binding to your own tamed pets |
| `allowBeds` | `true` | Allow binding to beds |
| `allowPlayers` | `true` | Allow binding to other players |
| `allowAnyPlayer` | `false` | Allow binding to any player, not only teammates |
| `updateIntervalTicks` | `20` | How often bound compasses update, in ticks |

## Links

Join my [Discord](https://discord.gg/PHu8k32M3q) for support and updates!
- [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/compass-bindings)
- [Modrinth page](https://modrinth.com/project/compass-bindings)

## Thanks to

- [jaredlll08](https://github.com/jaredlll08) for creating [`Multiloader-Template`](https://github.com/jaredlll08/MultiLoader-Template)
