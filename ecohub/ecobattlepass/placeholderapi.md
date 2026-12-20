---
title: "PlaceholderAPI"
sidebar_position: 4
---

These are the EcoBattlepass placeholders you can use anywhere PlaceholderAPI is supported, e.g. scoreboards, chat, and other plugins. Replace `<battlepass>`, `<id>`, `<tier>`, and `<line>` with real values. For placeholders used inside EcoBattlepass GUIs, see [Internal placeholders](internalplaceholders) instead.

| Placeholder                                        | Description                                     | Options                     |
|----------------------------------------------------|-------------------------------------------------|-----------------------------|
| `%ecobattlepass_category_<id>_start_date%`         | The start date of the quest category.           |                             |
| `%ecobattlepass_category_<id>_end_date%`           | The end date of the quest category.             |                             |
| `%ecobattlepass_category_<id>_start_timer%`        | The time until the category starts.             |                             |
| `%ecobattlepass_category_<id>_end_timer%`          | The time until the category ends.               |                             |
| `%ecobattlepass_category_<id>_reset_timer%`        | The time until the category resets.             |                             |
| `%ecobattlepass_claimable_<battlepass>%`           | The amount of claimable tiers/rewards.          |                             |
| `%ecobattlepass_tier_<battlepass>%`                | The player's current Battlepass tier.           | add `_numeral` for numerals |
| `%ecobattlepass_xp_<battlepass>%`                  | The player's current tier xp.                   | add `_formatted` for commas |
| `%ecobattlepass_xp_required_<battlepass>%`         | The amount of xp needed for the tier.           | add `_formatted` for commas |
| `%ecobattlepass_<battlepass>_percentage_progress%` | The % progress through the battlepass tier.     |                             |
| `%ecobattlepass_<battlepass>_max_tiers%`           | The max tiers of the battlepass.                | add `_numeral` for numerals |
| `%ecobattlepass_<battlepass>_name%` | The battlepass's name. | |
| `%ecobattlepass_completed_quests_<battlepass>%` | How many quests the player has completed, across every category of the pass. | |
| `%ecobattlepass_quest_amount_<battlepass>%` | How many quests the pass has, across every category. | |
| `%ecobattlepass_week_<battlepass>%` | The current week of the season, or the not started or finished text from your language file. | |
| `%ecobattlepass_time_to_next_week_<battlepass>%` | The time until the next week of the season starts. | |
| `%ecobattlepass_time_to_season_end_<battlepass>%` | The time until the season ends. | |
| `%ecobattlepass_has_unclaimed_rewards_<battlepass>%` | The `yes` or `no` text from your language file, depending on whether the player has rewards to claim. | |
| `%ecobattlepass_tier_state_<battlepass>_<tier>%` | Which rewards of the tier the player has claimed: `RECEIVED`, `RECEIVED_FREE`, `RECEIVED_PREMIUM` or `NOT_RECEIVED`. | |
| `%ecobattlepass_category_completed_quests_<id>%` | How many quests in the category the player has completed. | |
| `%ecobattlepass_category_quest_amount_<id>%` | How many quests the category has. | |
| `%ecobattlepass_<battlepass>_pass_type%`           | The type of pass the player has (Free/Premium). |                             |
| `%ecobattlepass_tier_free_reward_<battlepass>_<tier>_<line>%`         | A specific line of the free rewards for a tier (0-indexed). Returns empty if out of bounds.    | |
| `%ecobattlepass_tier_premium_reward_<battlepass>_<tier>_<line>%`      | A specific line of the premium rewards for a tier (0-indexed). Returns empty if out of bounds. | |
| `%ecobattlepass_tier_claimed_free_reward_<battlepass>_<tier>_<line>%` | A specific line of the claimed free rewards for a tier (0-indexed).                            | |
| `%ecobattlepass_tier_claimed_premium_reward_<battlepass>_<tier>_<line>%` | A specific line of the claimed premium rewards for a tier (0-indexed).                      | |

## Tier reward line placeholders example

Given a reward defined as:
```yaml
display:
  name: "Iron Sword" # Line 0.
  reward-lore:
    - "&7Sharpness II" # Line 1.
    # Requesting line 2 returns an empty string (out of bounds).

effects:
  - id: give_item
    args:
      item: iron_sword 1 sharpness:2
```

For this reward in Tier 7 (free track) of a battlepass with ID `battlepass`:

```
%ecobattlepass_tier_free_reward_battlepass_7_0% → Iron Sword      (Line 0 - Name)
%ecobattlepass_tier_free_reward_battlepass_7_1% → &7Sharpness II  (Line 1 - Lore)
```

<hr/>

## Where to go next

- **GUI placeholders:** [Internal placeholders](internalplaceholders) covers the placeholders used inside EcoBattlepass menus.
- **Build a pass:** [How to make a battlepass](how-to-make-a-battlepass) sets up the tiers and rewards these placeholders read.
