DoubleDoorSync synchronizes paired wooden and copper double doors so opening or closing one door updates the matching adjacent door. It also supports optional syncing for adjacent trapdoors and fence gates.

## Features

- Syncs paired wooden and copper double doors with the same material, facing direction, and opposite hinge.
- Optionally syncs adjacent matching trapdoors and fence gates facing the same direction.
- Ignores iron doors and iron trapdoors.
- Allows opening a single door while sneaking (`ignore-while-sneaking: true`).
- Per-player toggle command and `/doubledoorsync reload`.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/doubledoorsync toggle` | Toggle syncing for yourself | `doubledoorsync.use` | `true` |
| `/doubledoorsync reload` | Reload plugin configuration | `doubledoorsync.admin` | `op` |

Alias: `/dds`

## Default Configuration

```yaml
ignore-while-sneaking: true
sync-doors: true
sync-trapdoors: true
sync-fence-gates: true

messages:
  prefix: "<gray>[<gold>DoubleDoorSync<gray>] "
  toggled-on: "<green>Double door syncing enabled."
  toggled-off: "<yellow>Double door syncing disabled."
  reloaded: "<green>Configuration reloaded."
  no-permission: "<red>You do not have permission to use this command."
  players-only: "<red>This command can only be used by players."
  usage: "<yellow>Usage: /doubledoorsync <toggle|reload>"
```

## Requirements

- Paper / Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
