---
title: "Plugin Config"
sidebar_position: 7
---

The main config file is `config.yml`, found at `/plugins/EcoBattlepass/config.yml`. It controls the plugin-wide GUIs (the battlepass, tiers, categories, and quests menus), the quest icon, time and date formats, and sounds. After editing, run `/ecobattlepass reload` to apply your changes.

## Default config.yml

```yaml
# Worlds that EcoBattlepass should be disabled in.
disabled-in-worlds: []

# The amount of time (in milliseconds) that the GUI icons should be cached for
# Prevents spamming the GUI to cause lag
gui-cache-ttl: 1000

# Date format patterns (case-sensitive):
# d = day, M = month, y = year, H = hour (0-23), m = minute, s = second
# Example: "dd/MM/yyyy HH:mm:ss" → 31/05/2025 14:07:30
date-format: "yyyy-MM-dd HH:mm"

time-format:
  split: " "
  days: "&6%value%&fd"
  hours: "&6%value%&fh"
  minutes: "&6%value%&fm"
  seconds: "&6%value%&fs"

# GUI Configuration for the Battlepass GUI (/battlepass).
battlepass-gui:
  title: "EcoBattlepass"
  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.
    materials:
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "111010111"
      - "111111111"

  buttons:
    tiers:
      # Supports PlaceholderAPI placeholders, resolved per-player at display time. Examples:
      # item: player_head head:%player_name%         # Player's own head
      # item: diamond_sword                          # A simple item
      item: lime_stained_glass_pane
      name: "&aTiers"
      lore:
        - ""
        - "&aLeft click &7to see your"
        - "&7battlepass progression"
        - "&7and claim rewards"
        - ""
        - "&7Tier: &a%tier%"
        - "&7XP: &a%current_bp_xp%&8/&a%required_bp_xp%"
        - "&7Progress: &a%percentage_progress%%"
        - "&7Claimable Tiers: &a%claimable_tiers%"
      location:
        row: 2
        column: 4
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    # List of available placeholders:
    # https://hub.auxilor.io/wiki/ecobattlepass/internalplaceholders#battlepass-and-category-gui

    quests:
      item: orange_stained_glass_pane
      name: "&6Quests"
      lore:
        - ""
        - "&6Left click &7to see"
        - "&7all available quests"
        - "&7and your progression"
        - ""
      location:
        row: 2
        column: 6
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    close:
      enabled: true
      item: barrier
      name: "&cClose"
      location:
        row: 3
        column: 5
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
    custom-slots: []

# GUI Configuration for the Tiers GUI (/battlepass tiers).
tiers-gui:
  # Supports %page% and %max_page% placeholders.
  title: "EcoBattlepass: Tiers (%page%/%max_page%)"

  # Whether to open the tiers GUI at the player's current tier page.
  # Set to false to always open at page 1.
  open-at-current-tier: true

  # How to display tiers with no rewards:
  # "normal"              - Empty tiers show with their real state (original behavior)
  # "hidden"              - All empty tiers are invisible
  # "hidden-behind-level" - Empty tiers at or below the player's level are hidden; others show normal
  # "behind-level"        - Empty tiers at or below the player's level show as claimed; others show normal
  # "all"                 - All empty tiers show as claimed regardless of level
  # "icon"                - All empty tiers show the no-reward button
  empty-tier-display-mode: "normal"

  # Layout mode: "combined" (default, original behavior) or "split" (free on one row, premium on another).
  layout: "combined"

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.
    materials:
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"

  # Tier-slot layouts. Which one is used depends on the "layout" option above.
  # All patterns use the 1-9 then a-z system (a goes after 9) to set tier order.
  layouts:
    # Used when layout: "combined" (default).
    combined:
      pattern:
        - "109ab0jkl"
        - "2080c0i0m"
        - "3070d0h0n"
        - "4560efg0o"
        - "00000000p"
        - "00000000q"

    # Used when layout: "split".
    # free-pattern / premium-pattern define where tiers appear on each row.
    split:
      free-pattern:
        - "000000000"
        - "123456789"
        - "000000000"
        - "000000000"
        - "000000000"
        - "000000000"
      premium-pattern:
        - "000000000"
        - "000000000"
        - "000000000"
        - "123456789"
        - "000000000"
        - "000000000"
      # Optional tier markers showing the player's progress, one per tier (all zeros = off).
      # For example, "123456789" on the third row puts a marker between the two tracks.
      # It must have as many slots as free-pattern, or the markers are hidden.
      marker-pattern:
        - "000000000"
        - "000000000"
        - "000000000"
        - "000000000"
        - "000000000"
        - "000000000"

  buttons:
    # The amount of the item as a function of the level.
    item-amount: "%level%"
    # For example, increasing every 10 levels would be "ceil((%level% + 1) / 10)"
    # The value is always rounded down.

    # Maximum item stack size for tier items (1-99).
    # Values above 64 require Paper 1.20.5+ (uses setMaxStackSize).
    # Invalid values will default to 64 with a console warning.
    max-item-amount: 64

    prev-page:
      item:
        active: orange_stained_glass_pane
        inactive: gray_stained_glass_pane
      name:
        active: "&aPrevious page"
        inactive: "&7No more pages"
      lore:
        active: []
        inactive: []
      location:
        row: 6
        column: 4
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    next-page:
      item:
        active: orange_stained_glass_pane
        inactive: gray_stained_glass_pane
      name:
        active: "&aNext Page"
        inactive: "&7No more pages"
      lore:
        active: []
        inactive: []
      location:
        row: 6
        column: 6
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    close:
      enabled: true
      # The item is set with the "item" key.
      # The name is set with the separate "name" key.
      item: barrier
      name: "&cClose"
      location:
        row: 6
        column: 5
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    # Reward placeholders documentation:
    # These placeholders are used in tier button lore to display rewards
    #
    # %free-rewards% - Shows unclaimed free rewards (one per line)
    # %premium-rewards% - Shows unclaimed premium rewards (one per line)
    # %claimed-free-rewards% - Shows claimed free rewards (one per line)
    # %claimed-premium-rewards% - Shows claimed premium rewards (one per line)
    #
    # IMPORTANT: These placeholders will show blank lines if there are no rewards of that type
    # For example, if a tier has no free rewards, %free-rewards% will show nothing
    # This is intentional - it allows you to conditionally show reward sections

    empty-rewards-format: "&8&oNo rewards for this tier!"
    free-rewards-format: "&8»&r &9%reward%"
    premium-rewards-format: "&8»&r &6%reward%"
    missing-premium-rewards-format: "&c&l✘ &6%reward%"
    claimed-free-rewards-format: "&a&l✔ &9%reward%"
    claimed-premium-rewards-format: "&a&l✔ &6%reward%"

    # List of available placeholders:
    # https://hub.auxilor.io/wiki/ecobattlepass/internalplaceholders#battlepass-tiers-gui

    # The different states a tier can be in
    # When only the free rewards are claimable.
    unlocked-free:
      item: lime_stained_glass_pane
      name: "&aTier %tier_numeral%"
      lore:
        - "&7Rewards:"
        - "&7Free Tier:"
        - "%free-rewards%"
        - "&7Premium Tier:"
        - "%premium-rewards%"
        - ""
        - "&aCLAIM"

    # When both the free and premium rewards are claimable.
    unlocked:
      item: lime_stained_glass_pane
      name: "&aTier %tier_numeral%"
      lore:
        - "&7Rewards:"
        - "&7Free Tier:"
        - "%free-rewards%"
        - "&7Premium Tier:"
        - "%premium-rewards%"
        - ""
        - "&aCLAIM"

    # When the free rewards have been claimed, but the premium rewards are not claimable due to missing premium.
    premium-required:
      item: orange_stained_glass_pane
      name: "&aTier %tier_numeral%"
      lore:
        - "&7Rewards:"
        - "&7Free Tier:"
        - "%claimed-free-rewards%"
        - "&7Premium Tier:"
        - "%premium-rewards%"
        - ""
        - "&6PURCHASE THE BATTLEPASS TO CLAIM PREMIUM REWARDS"

    # When the tier is not claimable yet, but is the next tier to be claimed.
    in-progress:
      item: yellow_stained_glass_pane
      name: "&eTier %tier_numeral%"
      lore:
        - "&7Rewards:"
        - "&7Free Tier:"
        - "%free-rewards%"
        - "&7Premium Tier:"
        - "%premium-rewards%"
        - ""
        - "&fProgress:"
        - "&8» &e%percentage_progress%%"
        - "&8» &e%current_bp_xp%&8/&7%required_bp_xp% &fXP"

    # When the tier is not claimable yet, and is not the next tier to be claimed.
    locked:
      item: red_stained_glass_pane
      name: "&cTier %tier_numeral%"
      lore:
        - "&7Rewards:"
        - "&7Free Tier:"
        - "%free-rewards%"
        - "&7Premium Tier:"
        - "%premium-rewards%"
        - ""
        - "&cLOCKED"

    # When all rewards have been claimed.
    claimed:
      item: green_stained_glass_pane glint
      name: "&aTier %tier_numeral%"
      lore:
        - "&7Rewards:"
        - "&7Free Tier:"
        - "%claimed-free-rewards%"
        - "&7Premium Tier:"
        - "%claimed-premium-rewards%"
        - ""
        - "&aCLAIMED"

    # Tier markers in split layout (only used when layouts.split.marker-pattern has markers).
    marker:
      # The amount of the marker as a function of the level, like item-amount above.
      # For example, set item-amount to "1" to show the tier number only on the markers.
      item-amount: "%level%"
      unlocked:
        item: lime_stained_glass_pane
        name: "&aTier %tier_numeral%"
        lore:
          - "&aREACHED"
      in-progress:
        item: yellow_stained_glass_pane
        name: "&eTier %tier_numeral%"
        lore:
          - "&fProgress:"
          - "&8» &e%percentage_progress%%"
      locked:
        item: red_stained_glass_pane
        name: "&cTier %tier_numeral%"
        lore:
          - "&cLOCKED"

    # When a tier has no rewards (only used with empty-tier-display-mode: "icon").
    # free-track and premium-track have their own no-reward for split layout.
    no-reward:
      item: gray_stained_glass_pane
      name: "&7Tier %tier_numeral%"
      lore:
        - "&7No rewards"

    # Split mode button configurations (only used when layout: split)
    # These override the default buttons for their respective tracks
    free-track:
      unlocked:
        item: lime_stained_glass_pane
        name: "&aFree Tier %tier_numeral%"
        lore:
          - "&7Free Rewards:"
          - "%free-rewards%"
          - ""
          - "&aCLAIM"
      locked:
        item: red_stained_glass_pane
        name: "&cFree Tier %tier_numeral%"
        lore:
          - "&7Free Rewards:"
          - "%free-rewards%"
          - ""
          - "&cLOCKED"
      in-progress:
        item: yellow_stained_glass_pane
        name: "&eFree Tier %tier_numeral%"
        lore:
          - "&7Free Rewards:"
          - "%free-rewards%"
          - ""
          - "&fProgress:"
          - "&8» &e%percentage_progress%%"
      claimed:
        item: green_stained_glass_pane glint
        name: "&aFree Tier %tier_numeral%"
        lore:
          - "&7Free Rewards:"
          - "%claimed-free-rewards%"
          - ""
          - "&aCLAIMED"
      no-reward:
        item: gray_stained_glass_pane
        name: "&7Free Tier %tier_numeral%"
        lore:
          - "&7No rewards"

    premium-track:
      unlocked:
        item: cyan_stained_glass_pane
        name: "&bPremium Tier %tier_numeral%"
        lore:
          - "&7Premium Rewards:"
          - "%premium-rewards%"
          - ""
          - "&aCLAIM"
      premium-required:
        item: orange_stained_glass_pane
        name: "&6Premium Tier %tier_numeral%"
        lore:
          - "&7Premium Rewards:"
          - "%premium-rewards%"
          - ""
          - "&6PURCHASE THE BATTLEPASS TO CLAIM"
      locked:
        item: red_stained_glass_pane
        name: "&cPremium Tier %tier_numeral%"
        lore:
          - "&7Premium Rewards:"
          - "%premium-rewards%"
          - ""
          - "&cLOCKED"
      in-progress:
        item: yellow_stained_glass_pane
        name: "&ePremium Tier %tier_numeral%"
        lore:
          - "&7Premium Rewards:"
          - "%premium-rewards%"
          - ""
          - "&fProgress:"
          - "&8» &e%percentage_progress%%"
      claimed:
        item: green_stained_glass_pane glint
        name: "&aPremium Tier %tier_numeral%"
        lore:
          - "&7Premium Rewards:"
          - "%claimed-premium-rewards%"
          - ""
          - "&aCLAIMED"
      no-reward:
        item: gray_stained_glass_pane
        name: "&7Premium Tier %tier_numeral%"
        lore:
          - "&7No rewards"

    # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
    custom-slots: []

# GUI Configuration for the Categories GUI (/battlepass quests).
categories-gui:
  # Supports %page% and %max_page% placeholders.
  title: "&8Categories: %page%/%max_page%"
  # The text of the %timer% placeholder in category names and lore, by category state.
  timer-format:
    start: "&cLocked, unlocks in %time%"
    end: "Ends in %time%"
    reset: "Resets in %time%"
    none: "Always open"
  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.
    materials:
      - black_stained_glass_pane
    pattern:
      # For this GUI, "c" represents a slot for a category.
      # Categories are sorted in the order they are in the categories.yml file.
      - "111111111"
      - "1c1c1c1c1"
      - "1111c1111"
      - "111111111"
      - "111111111"

  buttons:
    next-page:
      item:
        active: orange_stained_glass_pane
        inactive: gray_stained_glass_pane
      name:
        active: "&aNext page"
        inactive: ""
      lore:
        active: []
        inactive: []
      location:
        row: 5
        column: 6
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    prev-page:
      item:
        active: orange_stained_glass_pane
        inactive: gray_stained_glass_pane
      name:
        active: "&aPrevious page"
        inactive: ""
      lore:
        active: []
        inactive: []
      location:
        row: 5
        column: 4
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    close:
      enabled: true
      item: barrier
      name: "&cClose"
      location:
        row: 5
        column: 5
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    # List of available placeholders:
    # https://hub.auxilor.io/wiki/ecobattlepass/internalplaceholders#battlepass-and-category-gui

    # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
    custom-slots: []

# GUI Configuration for the Quests GUI.
quests-gui:
  # Supports %category%, %page% and %max_page% placeholders.
  title: "&8%category%: %page%/%max_page%"
  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.
    materials:
      - black_stained_glass_pane
    pattern:
      # For this GUI, "q" represents a slot for a quest.
      # Quests are sorted in the order they are in the categories.yml file.
      - "111111111"
      - "1q1q1q1q1"
      - "11q1q1q11"
      - "111111111"
      - "111111111"

  buttons:
    next-page:
      item:
        active: orange_stained_glass_pane
        inactive: black_stained_glass_pane
      name:
        active: "&aNext page"
        inactive: " "
      lore:
        active: []
        inactive: []
      location:
        row: 5
        column: 6
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    prev-page:
      item:
        active: orange_stained_glass_pane
        inactive: black_stained_glass_pane
      name:
        active: "&aPrevious page"
        inactive: " "
      lore:
        active: []
        inactive: []
      location:
        row: 5
        column: 4
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    close:
      enabled: true
      item: barrier
      name: "&cClose"
      location:
        row: 5
        column: 5
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    # List of available placeholders:
    # https://hub.auxilor.io/wiki/ecobattlepass/internalplaceholders#quest-gui

    # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
    custom-slots: []

# GUI Configuration for the Quest Icon.
quests-icon:
  timer-format:
    start: "Starts in %time%"
    end: "Ends in %time%"
    reset: "Resets in %time%"
    none: "One-Time quest (does not end or reset)"
  tasks-format:
    - "&a%task%"
    - " %task_lore%"
  tasks-separator: []
  name: "&6%quest_name%" # The name of the quest.
  lore:
    - "&7%quest_description%" # This shows the description of the quest.
    - ""
    - "&a%quest_tasks%" # This shows the tasks and their progress.
    - ""
    - "&7%quest_tier%" # Premium or Both.
    - "&7%quest_timer%" # This shows either: When it unlocks, when it started, or the time until it resets.

sound:
  tier-up:
    enabled: true # Whether the sound is enabled.
    sound: block.anvil.use # The sound to play.
    volume: 1 # The volume of the sound.
    pitch: 1 # The pitch of the sound.
  reward-claim:
    enabled: true
    sound: block.anvil.use
    volume: 1
    pitch: 1
  reward-locked:
    enabled: true
    sound: entity.villager.no
    volume: 1
    pitch: 1
  premium-required:
    enabled: true
    sound: entity.villager.no
    volume: 1
    pitch: 1
  premium-unlocked:
    enabled: true
    sound: ui_toast_challenge_complete
    volume: 1
    pitch: 1
  quest-complete:
    enabled: true
    sound: block.anvil.use
    volume: 1
    pitch: 1
  gui-click-sound:
    enabled: true
    sound: ui_button_click
    volume: 1
    pitch: 1
  page-turn:
    enabled: true
    sound: ui_button_click
    volume: 1
    pitch: 1
```

<hr/>

## Where to go next

- **Placeholders:** [Internal placeholders](internalplaceholders) lists everything usable in the GUI lore and names above.
- **Build a pass:** [How to make a battlepass](how-to-make-a-battlepass) covers the per-pass configs these GUIs display.
- **Custom GUI slots:** the [custom GUI slots](https://hub.auxilor.io/wiki/eco/pages) guide covers the `custom-slots` option.

