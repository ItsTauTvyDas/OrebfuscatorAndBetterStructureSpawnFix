# OrebfuscatorAndBetterStructureSpawnFix

Fixes fake [Orebfuscator](https://github.com/Imprex-Development/orebfuscator) ores inside [BetterStructures](https://nightbreak.io/plugin/betterstructures/) structures.

When BetterStructures finishes pasting a structure, this plugin passes the blocks in the structure's area to Orebfuscator for deobfuscation, so players see the real blocks.

## Requirements

- Spigot or Paper 1.21+
- Orebfuscator 5.2.0+
- BetterStructures

## Configuration

`/plugins/OrebfuscatorAndBetterStructureSpawnFix/config.yml`:

```yaml
# Logs deobfuscated and skipped block counts for each pasted structure
debug: false
```

## Building

```
gradle build
```

