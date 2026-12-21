---
title: "Commands and Permissions"
sidebar_position: 6
---

Every command and permission EcoBattlepass registers, for looking up what each one does and which node it needs. `<pass_id>` is the ID of a pass (its file name), and `<command>` is the command set in that pass's config.

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/<command>` | Open the battlepass GUI. `<command>` is the pass's `battlepass.command` value | `ecobattlepass.command.<command>` |
| `/<command> tiers` | Open the Tiers GUI | `ecobattlepass.command.<command>` |
| `/<command> quests <category_id>` | Open the Quests GUI for one category | `ecobattlepass.command.<command>` |
| `/<command> claim <tier\|all> [free\|premium]` | Claim rewards for a specific tier or all available tiers. Optionally restrict to `free` or `premium` rewards only | `ecobattlepass.command.<command>` |
| `/ecobattlepass` | The base command | `ecobattlepass.command.ecobattlepass` |
| `/ecobattlepass reload` | Reloads the plugin | `ecobattlepass.command.reload` |
| `/ecobattlepass quests <pass_id> [category_id]` | Opens the Quests GUI | `ecobattlepass.command.quests` |
| `/ecobattlepass tiers <pass_id>` | Opens the Tiers GUI | `ecobattlepass.command.tier` |
| `/ecobattlepass setpremium <player> <pass_id> [true\|false] [silent]` | Set the player's premium pass. `yes` and `1` also mean true, and `no` and `0` false. Leaving out the value grants premium, and `silent` can take its place to grant premium without a message. Any other value shows the usage. Premium set this way is saved, so it lasts through relogs and restarts | `ecobattlepass.command.setpremium` |
| `/ecobattlepass complete_task <player/all> <pass_id> <category_id> <quest_id> <task_id>` | Complete the player's battlepass task | `ecobattlepass.command.completetask` |
| `/ecobattlepass reset battlepass <player/all> <pass_id>` | Reset the player's battlepass progress | `ecobattlepass.command.reset` and `ecobattlepass.command.reset.battlepass` |
| `/ecobattlepass reset task <player/all> <pass_id> <category_id> <quest_id> <task_id>` | Reset the player's task experience | `ecobattlepass.command.reset` and `ecobattlepass.command.reset.task` |
| `/ecobattlepass give xp <player/all> <pass_id> <amount>` | Give the player battlepass experience | `ecobattlepass.command.give` and `ecobattlepass.command.give.xp` |
| `/ecobattlepass give tiers <player/all> <pass_id> <amount>` | Give the player battlepass tiers | `ecobattlepass.command.give` and `ecobattlepass.command.give.tiers` |
| `/ecobattlepass give taskxp <player/all> <pass_id> <category_id> <quest_id> <task_id> <amount>` | Give the player task experience | `ecobattlepass.command.give` and `ecobattlepass.command.give.taskxp` |

`all` targets every online player.

The `/<command>` commands, `/ecobattlepass`, `/ecobattlepass quests` and `/ecobattlepass tiers` are for everyone by default, and the rest are for operators. To hide a pass from a group, negate `ecobattlepass.command.<command>` for it. `ecobattlepass.command.*` grants every command, and `ecobattlepass.*` grants the same.

## Additional permissions

| Permission                               | Description                                                                                                |
|------------------------------------------|------------------------------------------------------------------------------------------------------------|
| `ecobattlepass.xpmultiplier.<%increase>` | Multiply battlepass XP gain. The math is `1 + (<%increase> / 100)`. Example: `200` = 3x XP, `50` = 1.5x XP |
| `ecobattlepass.xpmultiplier.50percent`   | Gives 50% more battlepass XP (1.5x multiplier)                                                             |
| `ecobattlepass.xpmultiplier.double`      | Gives double battlepass XP (2x multiplier)                                                                 |
| `ecobattlepass.xpmultiplier.triple`      | Gives triple battlepass XP (3x multiplier)                                                                 |
| `ecobattlepass.xpmultiplier.quadruple`   | Gives quadruple battlepass XP (4x multiplier)                                                              |

<hr/>

## Where to go next

- **Build a pass:** [How to make a battlepass](how-to-make-a-battlepass) sets the `command` these permissions gate.
- **Placeholders:** [Internal placeholders](internalplaceholders) and [PlaceholderAPI](placeholderapi) cover what you can show in GUIs and chat.
