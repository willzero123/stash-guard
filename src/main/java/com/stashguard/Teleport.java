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

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.runelite.api.Client;
import net.runelite.api.ItemComposition;
import net.runelite.api.MenuEntry;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.client.game.ItemVariationMapping;
import net.runelite.client.util.Text;

final class Teleport
{
	private static final Set<String> SPELL_SETTINGS = Set.of("configure", "animation", "warnings", "cancel", "examine", "hide", "unhide");

	private static final Set<Integer> RUB_TELEPORTS = Set.of(
		ItemID.AMULET_OF_GLORY,
		ItemID.AMULET_OF_GLORY_INF,
		ItemID.RING_OF_DUELING_8,
		ItemID.RING_OF_WEALTH,
		ItemID.NECKLACE_OF_MINIGAMES_8,
		ItemID.CAMULET,
		ItemID.JEWL_NECKLACE_OF_SKILLS_4,
		ItemID.JEWL_BRACELET_OF_COMBAT_4,
		ItemID.NECKLACE_OF_DIGSITE_1,
		ItemID.RING_OF_RETURNING_5,
		ItemID.NECKLACE_OF_PASSAGE_5,
		ItemID.BURNING_AMULET_5,
		ItemVariationMapping.map(ItemID.XERIC_TALISMAN),
		ItemVariationMapping.map(ItemID.RING_OF_ELEMENTS),
		ItemVariationMapping.map(ItemID.PENDANT_OF_ATES),
		ItemVariationMapping.map(ItemID.GIANTSOUL_AMULET_CHARGED)
	);

	private static final Set<String> TELEPORT_ACTIONS = Set.of(
		"teleport", "teleports", "last-teleport", "tele to poh", "last destination",
		"last-destination", "teleport-back", "teleport-to-clue"
	);

	private static final Map<Integer, Set<String>> DIRECT = new HashMap<>();

	static
	{
		add(ItemID.POH_TABLET_VARROCKTELEPORT, "varrock", "grand exchange");
		add(ItemID.POH_TABLET_CAMELOTTELEPORT, "camelot", "seers' village");
		add(ItemID.POH_TABLET_WATCHTOWERTELEPORT, "watchtower", "yanille");
		add(ItemID.POH_TABLET_TELEPORTTOHOUSE, "inside", "outside", "group");
		add(ItemID.POH_TABLET_TELEPORTMETOBOAT, "last boat");
		add(ItemID.MOURNING_TELEPORT_CRYSTAL_4, "lletya", "prifddinas", "activate");
		add(ItemID.PRIF_TELEPORT_CRYSTAL, "lletya", "prifddinas");
		add(ItemID.GAUNTLET_TELEPORT_CRYSTAL_HM, "activate");
		add(ItemID.GAUNTLET_ESCAPE_CRYSTAL_HM, "activate");
		add(ItemID.TOB_TELEPORT, "activate");
		add(ItemID.BREW_RED_RUM, "drink");
		add(ItemID.MAGIC_WHISTLE, "blow");
		add(ItemID.DISCOFRETURNING, "activate");
		add(ItemID.ECTOPHIAL, "empty");
		add(ItemID.SOS_SKULL_SCEPTRE, "invoke");
		add(ItemID.ALUFT_SEED_POD, "squash", "launch");
		add(ItemID.MM2_ROYAL_SEED_POD, "commune");
		add(ItemID.WEISS_TELEPORT_BASALT, "weiss");
		add(ItemID.STRONGHOLD_TELEPORT_BASALT, "troll stronghold", "troll stronghold entrance", "troll stronghold roof");
		add(ItemID.VARLAMORE_MINING_TELEPORT, "crush");
		add(ItemID.DOM_TELEPORT_ITEM, "channel");
		add(ItemID.SIGIL_OF_LAST_RECALL_ATTUNED, "activate");
		add(ItemID.HG_QUETZALWHISTLE_BASIC, "signal");
		add(ItemID.HG_QUETZALWHISTLE_ENHANCED, "signal");
		add(ItemID.HG_QUETZALWHISTLE_PERFECTED, "signal");
		add(ItemID.RING_OF_SHADOWS, "ancient vault");
		add(ItemID.SKILLCAPE_STRENGTH, "warriors' guild");
		add(ItemID.SKILLCAPE_FISHING, "fishing guild", "otto's grotto");
		add(ItemID.SKILLCAPE_MAX, "home", "crafting guild", "boat", "last boat");
		add(ItemID.MORYTANIA_LEGS_EASY, "ecto teleport", "burgh teleport", "ectofuntus pit", "burgh de rott");
		add(ItemID.DESERT_AMULET_ELITE, "nardah", "kalphite cave");
		add(ItemID.ATJUN_GLOVES_HARD, "gem mine", "slayer master");
		add(ItemID.ZEAH_BLESSING_EASY, "kourend woodland", "mount karuulm");
		add(ItemID.CA_OFFHAND_EASY, "trollheim", "mor ul rek");
		add(ItemID.INFERNAL_DEFENDER_GHOMMAL_5, "destinations", "trollheim", "mor ul rek");

		String[] ardougne = {"monastery teleport", "farm teleport", "kandarin monastery", "ardougne farm"};
		add(ItemID.ARDY_CAPE_EASY, ardougne);
		add(ItemID.SKILLCAPE_MAX_ARDY, ardougne);
	}

	private Teleport()
	{
	}

	static boolean isTeleport(Client client, MenuEntry entry)
	{
		int component = entry.getParam1();
		int group = WidgetUtil.componentToInterface(component);
		String option = normalize(entry.getOption());
		switch (group)
		{
			case InterfaceID.MAGIC_SPELLBOOK:
				Widget spell = client.getWidget(component);
				return spell != null && isSpellTeleport(normalize(spell.getName())) && !SPELL_SETTINGS.contains(option);
			case InterfaceID.GROUPING:
				return component == InterfaceID.Grouping.TELEPORT
					|| component == InterfaceID.Grouping.TELEPORT_GRAPHIC0
					|| component == InterfaceID.Grouping.TELEPORT_TEXT1;
			case InterfaceID.MINIGAMES:
				return component >= InterfaceID.Minigames.MINIGAME_21 && component <= InterfaceID.Minigames.MINIGAME_1
					&& !option.equals("close");
			case InterfaceID.BOOKOFSCROLLS:
				return option.equals("activate") || option.equals("teleport");
			case InterfaceID.QUETZALWHISTLE_MENU:
				return component == InterfaceID.QuetzalwhistleMenu.ICONS;
			case InterfaceID.INVENTORY:
			case InterfaceID.WORNITEMS:
				// Look up the widget from the params because submenu entries may not have one.
				Widget widget = client.getWidget(component);
				Widget itemWidget = widget == null ? null : widget.getChild(group == InterfaceID.WORNITEMS ? 1 : entry.getParam0());
				if (itemWidget == null || itemWidget.getItemId() == -1)
				{
					return false;
				}

				int itemId = itemWidget.getItemId();
				ItemComposition item = client.getItemDefinition(itemId);
				return isItemTeleport(itemId, item.getName(), option, item.getInventoryActions(), item.getSubops())
					|| isItemTeleport(itemId, item.getName(), option, widget.getActions(), widget.getSubOps());
			default:
				return false;
		}
	}

	private static void add(int itemId, String... options)
	{
		DIRECT.put(ItemVariationMapping.map(itemId), Set.of(options));
	}

	static boolean isSpellTeleport(String spell)
	{
		return spell.contains("teleport") || spell.startsWith("tele group");
	}

	static boolean isItemTeleport(int itemId, String itemName, String option, @Nullable String[] actions, @Nullable String[][] subops)
	{
		if (option.isEmpty() || option.equals("teleport boat to the pandemonium"))
		{
			return false;
		}

		if (option.equals("break"))
		{
			// Teleport tablets and the Dorgesh-Kaan, Goblin Village and Plain of Mud spheres.
			String name = normalize(itemName);
			return name.contains("teleport") || name.endsWith(" sphere");
		}

		int family = ItemVariationMapping.map(itemId);
		Set<String> direct = DIRECT.get(family);
		if (isTeleportGroup(family, option) || direct != null && direct.contains(option))
		{
			return true;
		}

		// Menu Entry Swapper can promote a submenu destination to a top level click.
		if (actions != null && subops != null)
		{
			for (int i = 0; i < Math.min(actions.length, subops.length); i++)
			{
				if (subops[i] == null || !isTeleportGroup(family, normalize(actions[i])))
				{
					continue;
				}
				for (String destination : subops[i])
				{
					if (destination != null && option.equals(normalize(destination)))
					{
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean isTeleportGroup(int family, String action)
	{
		switch (action)
		{
			case "rub":
				return RUB_TELEPORTS.contains(family);
			case "play":
				return family == ItemID.VIKING_ENCHANTED_STRUNG_LYRE;
			case "reminisce":
				return family == ItemID.VEOS_KHAREDSTS_MEMOIRS || family == ItemID.BOOK_OF_THE_DEAD;
			case "guild teleports":
			case "skilling areas":
			case "poh portals":
				return family == ItemID.SKILLCAPE_MAX;
			default:
				return TELEPORT_ACTIONS.contains(action);
		}
	}

	static String normalize(@Nullable String text)
	{
		return text == null ? "" : Text.standardize(text);
	}
}
