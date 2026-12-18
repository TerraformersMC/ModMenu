# Configuration file

Mod Menu stores its settings in `config/modmenu.json` inside your Minecraft game directory. The file is created with defaults when it does not exist.

You can edit the JSON while the game is closed. Mod Menu also writes the file when settings are changed through the user interface. If the file contains invalid JSON, Mod Menu logs an error and restores the default configuration.

## Default configuration

The following example shows the keys and defaults used by the current version. Older Minecraft/Mod Menu versions may have fewer options, and unrecognized or missing keys are ignored.

```json
{
  "sorting": "ascending",
  "count_libraries": true,
  "compact_list": false,
  "count_children": true,
  "mods_button_style": "icon",
  "game_menu_button_style": "icon",
  "count_hidden_mods": true,
  "mod_count_location": "title_screen",
  "hide_mod_links": false,
  "show_libraries": "with_config",
  "hide_mod_license": false,
  "hide_badges": false,
  "hide_mod_credits": false,
  "easter_eggs": true,
  "random_java_colors": false,
  "translate_names": true,
  "translate_descriptions": true,
  "update_checker": true,
  "button_update_badge": true,
  "update_channel": "release",
  "quick_configure": true,
  "modify_title_screen": true,
  "modify_game_menu": true,
  "hide_config_buttons": false,
  "config_mode": false,
  "disable_drag_and_drop": false,
  "hidden_mods": [],
  "hidden_configs": [],
  "disable_update_checker": []
}
```

## Enum values

String-valued options accept the following values:

| Option | Accepted values |
| --- | --- |
| `sorting` | `ascending`, `descending`, `has_update` |
| `mods_button_style` | `classic`, `replace_realms`, `shrink`, `icon` |
| `game_menu_button_style` | `insert`, `icon` |
| `mod_count_location` | `title_screen`, `mods_button`, `title_screen_and_mods_button`, `none` |
| `show_libraries` | `false`, `with_config`, `true` |
| `update_channel` | `release`, `beta`, `alpha` |

For `show_libraries`, the JSON values `false` and `true` are strings, not JSON booleans. `with_config` shows library mods only when they provide a configuration screen.

## File-only options

The following settings are not exposed as regular options in the Mod Menu settings screen:

- `modify_title_screen` and `modify_game_menu` control whether Mod Menu changes the respective vanilla screens.
- `hide_config_buttons` hides mod configuration buttons when enabled.
- `config_mode` enables configuration mode.
- `disable_drag_and_drop` disables dragging and dropping mods into the mods list.
- `hidden_mods`, `hidden_configs`, and `disable_update_checker` are string arrays used for hidden content and per-mod update-checker exclusions.
