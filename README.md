# Better with Roles

Chat and tab list roles for [Better than Adventure](https://betterthanadventure.net/) servers.

Requires [Melib](https://github.com/MelonMojito/Melib).

Each role is a tag with its own color, style, and border. Granting a role to a player prefixes their chat messages and tab list entry, and can restyle their username and message text.

## Commands

All of `/role` requires admin.

| Command                                   | Description                                               |
|-------------------------------------------|-----------------------------------------------------------|
| `/role create <roleID> <priority>`        | Create a role. Priority 0-99, where 0 is highest.         |
| `/role delete <role>`                     | Delete a role.                                            |
| `/role grant <role> <player>`             | Grant a role to a player.                                 |
| `/role revoke <role> <player>`            | Revoke a role from a player.                              |
| `/role list`                              | List every role with its priority and a live preview.     |
| `/role reload`                            | Reload roles and config from disk.                        |
| `/role set defaultrole <role>` \| `none`  | Set (or clear) the role shown to every player.            |
| `/role set displaymode multi` \| `single` | Show all granted roles, or only the highest priority one. |

### Editing a role

`/role edit <role> priority <0-99>`

`/role edit <role> display …`

| Subcommand                                  | Description                         |
|---------------------------------------------|-------------------------------------|
| `name <text>`                               | The text shown inside the role tag. |
| `color <color\|hex>`                        | Tag colour, by name or hex.         |
| `underline\|bold\|italics <bool>`           | Tag styling.                        |
| `border color <color\|hex>`                 | Border color.                       |
| `border style none\|bracket\|curly\|caret`  | Border style.                       |
| `border style custom prefix\|suffix <text>` | Custom border affixes.              |

`/role edit <role> username border …` - same `color` and `style` options, applied to the brackets around the player's name.

`/role edit <role> text color\|underline\|bold\|italics …` - styling applied to the player's chat message body.

## Notes

- Roles live in `config/betterwithroles/roles/<roleID>.json`, one file per role; the default role and display mode live in `config/betterwithroles/config.json`.
- Role files from MelonUtilities can be copied into `config/betterwithroles/roles/` unchanged - both the current format and the older prose-key format are read. The `defaultRole` and `displayMode` values previously lived in MelonUtilities' `config.json`; set them again with `/role set`.
- Colors accept a name (`red`, `light_blue`, `lime`, …) or a hex value.
- The mod is server-side; clients do not need it installed.
