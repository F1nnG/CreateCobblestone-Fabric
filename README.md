# Create Fly: Create Cobblestone

> [!IMPORTANT]
> **Unofficial port, written by AI.** This is [Create Cobblestone](https://github.com/StickyPiston-development/CreateCobblestone) by
> [MrStickyPiston](https://github.com/MrStickyPiston) and contributors, ported to Fabric so it works with
> [Create Fly](https://github.com/ZurrTum/Create-Fly). The port was written and tested by Claude.
> Don't report problems with this port to the original authors.

Create Cobblestone is a Create addon that reduces the lag of cobblestone generators. It adds one block, the mechanical generator, that
turns rotation into cobblestone, stone, basalt, limestone or scoria. Other blocks can be added with a data pack.

## Requirements

| | Version | |
|---|---|---|
| Minecraft | 26.3 | Java 25 or newer |
| Fabric Loader | 0.20.1 or newer | [download](https://fabricmc.net/use/installer/) |
| Fabric API | for 26.3 (tested with 0.170.0) | [Modrinth](https://modrinth.com/mod/fabric-api) |
| Create Fly | 6.0.9 for 26.3 (tested with 6.0.9-3) | [Modrinth](https://modrinth.com/mod/create-fly) |

The mod has to be installed on both the server and the client.

## Building

Needs JDK 25.

```sh
./gradlew build
```

The mod is `build/libs/createcobblestone-1.0.0+fabric-26.3.jar`.

## Differences from the original

- **Config:** `config/createcobblestone-common.json` instead of `createcobblestone-common.toml`. The settings have the same names, but an old
  file is not converted. Changes apply after `/reload` or a restart, and there is no config screen.
- **Items can't be put into a generator.** In the original, hoppers and funnels could push items in, where they were destroyed.
- **Changing the type** updates the stress on the network and what other players see right away.
- **`/reload`** also updates generators that are already placed.
- **Unset generators** always stack with each other, however they were obtained.
- A generator type for a block that does not exist is skipped, with an error in the log.

Generator types, data packs, and the data of generators and items use the same format as the original.

### Technical changes

- Registrate, NeoForge events, capabilities and data generation are replaced by Fabric API and plain JSON files.
- The renderer is rewritten for the new render state system, and the goggle tooltip is a separate class as Create Fly requires.
- Loaded generator types are swapped in one go. In singleplayer the client and server share them, and clearing the list first could reset generators.
- The data pack website and Nix files are not included, see the original repository.

## Original links
[![Modrinth](https://img.shields.io/badge/Modrinth-1a1a1a?style=for-the-badge&logo=modrinth&color=1BD96A&logoColor=white)](https://modrinth.com/mod/create-cobblestone)
[![CurseForge](https://img.shields.io/badge/CurseForge-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/create-cobblestone)
[![Source code](https://img.shields.io/badge/Source%20code-333333?style=for-the-badge&logo=github&logoColor=white)](https://github.com/StickyPiston-development/CreateCobblestone)

## Crafting
### Mechanical generator
The mechanical generator can be crafted as follows:
![Crafting recipe](https://github.com/user-attachments/assets/63416683-45ea-4152-a5ab-3c5e716631f4)  

### Generator types
When the generator is clicked with a valid item, the generator type will be changed to that item.
By default, Create Cobblestone offers the following generator types:
- Cobblestone
- Stone
- Basalt
- Limestone
- Scoria

The [deepslate generators datapack](https://modrinth.com/datapack/create-cobblestone-deepslate-generators) adds the following generators:
- Deepslate
- Cobbled deepslate

All the generators above can be enabled and disabled using the config. Disabling a generator while it is being used in the world will replace the generator with an empty one.

## Custom generators
Custom generators can be added by installing a datapack. Custom generator types can have a custom stress, ratio and storage amount set. For an example pack check out the [deepslate generators datapack](https://modrinth.com/datapack/create-cobblestone-deepslate-generators).
An easy way to create a custom generators datapack is using the [online generator](https://create-cobblestone.vercel.app/), which will generate a datapack for the specified block id's.

### Technical details
Custom generator files are json files located in the datapack folder data/MOD/generator_types/TYPE.json with the following required content:
```json
{
  "block": "minecraft:BLOCK_ID"
}
```
The file can be expanded to contain the following extra configuration (inside the existing brackets):
```json
  "stress": STRESS_AMOUNT,
  "outputPerSecondPerRpm": OUTPUT_AMOUNT,
  "storage": GENERATOR_STORAGE
```
The older `"ratio"` setting still works, and is converted to `outputPerSecondPerRpm` (20 / ratio).
Please check the configuration for what those values do. The default config will be overridden by the per generator config.

## Stress Units to cobblestone ratio
The amount of cobblestone per tick is scaled with the rpm, and the rpm is scaled with stress units. With the default configuration each 8 rpm gives one additional cobblestone per tick, and each rpm increases the stress with 8. In other words: one piece of cobblestone/tick costs 64SU.
![8 rpm = 1 cobblestone/tick = 64 SU](https://cdn.modrinth.com/data/ihpnEd80/images/0c623573f25a99f5174a479514ff925d19738073.png)

## Config
### rates
The stress per rpm and the rpm per cobblestone per tick are configurable.
![https://cdn.modrinth.com/data/ihpnEd80/images/bf91b89821370226ebeb5894b755e7f9a1f97ace.png](https://cdn.modrinth.com/data/ihpnEd80/images/bf91b89821370226ebeb5894b755e7f9a1f97ace.png)
### Generator types
The generator types are also configurable. By default are all enabled, except for deepslate and cobbled deepslate. Those generator types also require a datapack to be installed.
![https://cdn.modrinth.com/data/ihpnEd80/images/6fcd51448bd9df885a6428a22fd7999026556cb7.png](https://cdn.modrinth.com/data/ihpnEd80/images/6fcd51448bd9df885a6428a22fd7999026556cb7.png)

## Example usage
### Minimal
![Minimal example](https://cdn.modrinth.com/data/ihpnEd80/images/27c5c58c6673c8d46ad795858555eb6c61111962.png)

### Extended drawers:
![Extended drawers example](https://cdn.modrinth.com/data/ihpnEd80/images/fa56da691ea4b4d751673104748f16f8eb75de7a.png)

## Balancing
Do note that this mod makes it far more easy to generate cobblestone. If you feel its unbalanced, change the recipe for the cobblestone generator to something more difficult using a datapack or KubeJS. Or change the config to make the generators generate less cobblestone.

## Contributors
<a href="https://github.com/StickyPiston-development/CreateCobblestone/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=StickyPiston-development/CreateCobblestone" />
</a>
<a href="https://github.com/F1nnG/CreateCobblestone-Fabric/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=F1nnG/CreateCobblestone-Fabric" />
</a>
