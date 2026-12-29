/*
 * BSD 2-Clause License
 *
 * Copyright (c) 2026, willzero123 <willzerodev@gmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.stashguard;

import java.awt.Color;
import java.util.EnumSet;
import java.util.Set;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(StashGuardConfig.GROUP)
public interface StashGuardConfig extends Config
{
	String GROUP = "stash-guard";

	@ConfigSection(
		name = "Blocked actions",
		description = "Which actions to block after withdrawing from a STASH unit",
		position = 0
	)
	String BLOCKED_ACTIONS_SECTION = "blockedActions";

	@ConfigSection(
		name = "Warning",
		description = "Overlay and chat warning options",
		position = 1
	)
	String WARNING_SECTION = "warning";

	@ConfigItem(
		keyName = "blockTeleports",
		name = "Teleports",
		description = "Block teleports outside the Wilderness while near an emptied STASH unit",
		section = BLOCKED_ACTIONS_SECTION,
		position = 0
	)
	default boolean blockTeleports()
	{
		return true;
	}

	@ConfigItem(
		keyName = "blockWildernessTeleports",
		name = "Wilderness teleports",
		description = "Block teleports in the Wilderness while near an emptied STASH unit",
		section = BLOCKED_ACTIONS_SECTION,
		position = 1
	)
	default boolean blockWildernessTeleports()
	{
		return false;
	}

	@ConfigItem(
		keyName = "blockEntranaTravel",
		name = "Entrana travel",
		description = "Block the monk boat, hot air balloon and sailing gangplank while carrying or wearing black dragonhide armour on Entrana",
		section = BLOCKED_ACTIONS_SECTION,
		position = 2
	)
	default boolean blockEntranaTravel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "clueTiers",
		name = "Clue tiers",
		description = "Which STASH unit clue tiers to block actions for (Shift + right click any STASH unit in game to ignore it). Ctrl + click a tier to turn it on or off.",
		section = BLOCKED_ACTIONS_SECTION,
		position = 3
	)
	default Set<ClueTier> clueTiers()
	{
		return EnumSet.allOf(ClueTier.class);
	}

	@ConfigItem(
		keyName = "bypassHotkey",
		name = "Bypass hotkey",
		description = "Hold this key while clicking a blocked action to allow it",
		section = BLOCKED_ACTIONS_SECTION,
		position = 4
	)
	default Keybind bypassHotkey()
	{
		return Keybind.CTRL;
	}

	@ConfigItem(
		keyName = "ignoredStashIds",
		name = "",
		description = "",
		hidden = true
	)
	default String ignoredStashIds()
	{
		return "";
	}

	@ConfigItem(
		keyName = "ignoredStashIds",
		name = "",
		description = "",
		hidden = true
	)
	void setIgnoredStashIds(String ids);

	@ConfigItem(
		keyName = "warningOverlay",
		name = "Warning overlay",
		description = "Show a reminder to return your gear above the chatbox",
		section = WARNING_SECTION,
		position = 0
	)
	default boolean warningOverlay()
	{
		return true;
	}

	@Range(min = 0, max = 60)
	@Units(Units.SECONDS)
	@ConfigItem(
		keyName = "reminderDelay",
		name = "Reminder delay",
		description = "Seconds to wait after talking to Uri before showing the overlay",
		section = WARNING_SECTION,
		position = 1
	)
	default int reminderDelay()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "overlayColor",
		name = "Overlay color",
		description = "Color of the warning overlay title",
		section = WARNING_SECTION,
		position = 2
	)
	default Color overlayColor()
	{
		return Color.RED;
	}

	@ConfigItem(
		keyName = "chatMessage",
		name = "Chat message",
		description = "Show an explanation in chat when an action is blocked",
		section = WARNING_SECTION,
		position = 3
	)
	default boolean chatMessage()
	{
		return true;
	}
}
