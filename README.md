# STASH Guard

Prevents accidentally teleporting away with STASH gear

![The reminder above the chatbox and the message for a blocked teleport](overlay.png)

## How it works

- Withdrawing gear immediately blocks teleports. You can teleport again after you return the gear or leave the area.
- If you still have the gear five seconds after talking to Uri, a reminder appears above the chatbox.
- Hold **Ctrl** while clicking a blocked action to do it anyway.
- You can still teleport in the Wilderness by default.
- On Entrana, carrying or wearing black dragonhide armour also blocks teleports, the monk boat, the hot air balloon and the sailing gangplank, even without a STASH withdrawal.
- Shift + right click a STASH unit to toggle **Ignore STASH** or **Unignore STASH**. Resetting the plugin's settings clears all ignored units.

## Configuration

### Blocked actions
- **Teleports** blocks teleports outside the Wilderness. On by default.
- **Wilderness teleports** blocks teleports in the Wilderness. Off by default.
- **Entrana travel** blocks the monk boat, hot air balloon and sailing gangplank while you have black dragonhide armour. On by default.
- **Clue tiers** sets which STASH tiers to block actions for, from beginner to master. All tiers are on by default. Ctrl + click a tier to turn it on or off.
- **Bypass hotkey** defaults to Ctrl. You can rebind it or clear it to disable bypassing.

### Warning
- **Warning overlay** reminds you to return your gear and shows the STASH location and clue tier. On by default.
- **Reminder delay** sets how many seconds to wait after talking to Uri (0 to 60, default 5).
- **Overlay color** sets the color of the reminder title.
- **Chat message** explains why STASH Guard blocked an action you tried. On by default.
