# DoubleDoorSync

A Paper plugin that opens and closes paired double doors together when a player interacts with either door. Also supports optional syncing for adjacent trapdoors and fence gates.

## Features

- Syncs paired wooden and copper double doors with matching material, facing direction, and opposite hinge.
- Optionally syncs adjacent matching trapdoors and fence gates facing the same direction.
- Ignores iron doors and iron trapdoors.
- Lets players open a single door while sneaking when `ignore-while-sneaking` is enabled.
- Per-player toggle command and live configuration reload.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/doubledoorsync toggle` | Toggle double door syncing for yourself | `doubledoorsync.use` | `true` |
| `/doubledoorsync reload` | Reload `config.yml` | `doubledoorsync.admin` | `op` |

Alias: `/dds`

## Default Configuration

```yaml
# Skip syncing when the player is sneaking
ignore-while-sneaking: true

# Sync paired double doors
sync-doors: true

# Sync adjacent matching trapdoors facing the same direction
sync-trapdoors: true

# Sync adjacent matching fence gates facing the same direction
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

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
