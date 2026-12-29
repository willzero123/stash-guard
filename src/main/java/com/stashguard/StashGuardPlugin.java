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

import com.google.inject.Provides;
import java.time.Instant;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.KeyCode;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.HotkeyListener;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "STASH Guard",
	description = "Prevents accidentally teleporting away with STASH gear",
	tags = {"stash", "clue", "emote", "teleport", "entrana"}
)
public class StashGuardPlugin extends Plugin
{
	private static final String ACTIVE_STASH = "activeStash";
	private static final int DOUBLE_CLICK_TICKS = 3;
	private static final Set<MenuAction> OBJECT_ACTIONS = EnumSet.of(
		MenuAction.GAME_OBJECT_FIRST_OPTION, MenuAction.GAME_OBJECT_SECOND_OPTION, MenuAction.GAME_OBJECT_THIRD_OPTION,
		MenuAction.GAME_OBJECT_FOURTH_OPTION, MenuAction.GAME_OBJECT_FIFTH_OPTION
	);
	private static final Set<Integer> ENTRANA_NPCS = Set.of(
		NpcID.SHIPMONK2, NpcID.SHIPMONK2_B, NpcID.SHIPMONK2_C, NpcID.ZEP_PICCARD
	);
	private static final Set<Integer> ENTRANA_EXITS = Set.of(
		ObjectID.SHIP_FROM_ENTRANA_ON, ObjectID.ZEP_MULTI_BASKET_ENTRANA, ObjectID.SAILING_GANGPLANK_ENTRANA
	);

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private StashGuardConfig config;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private StashGuardOverlay overlay;

	@Inject
	private KeyManager keyManager;

	private final HotkeyListener bypassHotkeyListener = new HotkeyListener(() -> config.bypassHotkey())
	{
		@Override
		public void hotkeyPressed()
		{
			bypassHeld = true;
		}

		@Override
		public void hotkeyReleased()
		{
			bypassHeld = false;
		}
	};

	private Map<Integer, StashUnit> units = Collections.emptyMap();
	private Set<String> ignored = Collections.emptySet();
	private StashUnit clickedStash;
	private StashUnit activeStash;
	private StashUnit lastDepositedStash;
	private int depositTick;
	private boolean loginFlag = true;
	private boolean hasBlackDhide;
	private Instant reminderTime;
	private boolean bypassHeld;

	@Provides
	StashGuardConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(StashGuardConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		keyManager.registerKeyListener(bypassHotkeyListener);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		keyManager.unregisterKeyListener(bypassHotkeyListener);
		reset();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		switch (event.getGameState())
		{
			case LOGIN_SCREEN:
			case LOGGING_IN:
			case HOPPING:
			case CONNECTION_LOST:
				reset();
				break;
		}
	}

	private void load()
	{
		if (units.isEmpty())
		{
			units = StashUnit.load(client);
		}
		loadIgnored();
		hasBlackDhide = hasBlackDhide();
		restoreStash();
	}

	private void loadIgnored()
	{
		ignored = new LinkedHashSet<>(Text.fromCSV(config.ignoredStashIds()));
	}

	private void reset()
	{
		setActiveStash(null);
		clickedStash = null;
		lastDepositedStash = null;
		loginFlag = true;
		hasBlackDhide = false;
		bypassHeld = false;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (StashGuardConfig.GROUP.equals(event.getGroup()) && "ignoredStashIds".equals(event.getKey()))
		{
			clientThread.invokeLater(this::loadIgnored);
		}
	}

	@Subscribe
	public void onMenuOpened(MenuOpened event)
	{
		if (!client.isKeyPressed(KeyCode.KC_SHIFT))
		{
			return;
		}

		MenuEntry[] entries = event.getMenuEntries();
		for (int i = entries.length - 1; i >= 0; i--)
		{
			MenuEntry entry = entries[i];
			StashUnit unit = getStash(entry);
			if (unit == null)
			{
				continue;
			}

			String id = Integer.toString(unit.getObjectId());
			boolean ignore = !ignored.contains(id);
			client.getMenu().createMenuEntry(i)
				.setOption(ignore ? "Ignore STASH" : "Unignore STASH")
				.setTarget(entry.getTarget())
				.setType(MenuAction.RUNELITE)
				.onClick(e -> toggleIgnored(unit));
			return;
		}
	}

	@Nullable
	private StashUnit getStash(MenuEntry entry)
	{
		return OBJECT_ACTIONS.contains(entry.getType()) ? units.get(entry.getIdentifier()) : null;
	}

	private void toggleIgnored(StashUnit unit)
	{
		String id = Integer.toString(unit.getObjectId());
		boolean removed = ignored.remove(id);
		if (!removed)
		{
			ignored.add(id);
		}
		config.setIgnoredStashIds(Text.toCSV(ignored));
		message((removed ? "No longer ignoring " : "Ignored ") + unit.getName() + ".");
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		switch (event.getType())
		{
			case GAMEMESSAGE:
			case SPAM:
				if (event.getMessage().equals("You withdraw your items from the STASH unit.") && clickedStash != null)
				{
					setActiveStash(clickedStash);
					configManager.setRSProfileConfiguration(StashGuardConfig.GROUP, ACTIVE_STASH, activeStash.getObjectId());
				}
				else if (event.getMessage().equals("You deposit your items into the STASH unit."))
				{
					lastDepositedStash = clickedStash;
					depositTick = client.getTickCount();
					clearStash();
				}
				break;
			case DIALOG:
				// Every emote clue step ends by talking to Uri.
				String[] senderAndMessage = event.getMessage().split("\\|", 2);
				if (reminderTime == null && senderAndMessage[0].equals("Uri")
					&& !Text.sanitizeMultilineText(senderAndMessage[1]).contains("I do not believe we have any business")
					&& getGuardedStash() != null)
				{
					reminderTime = Instant.now().plusSeconds(config.reminderDelay());
				}
				break;
		}
	}

	private void setActiveStash(@Nullable StashUnit unit)
	{
		activeStash = unit;
		// Double clicking the STASH can deposit the gear and withdraw it again.
		boolean doubleClicked = unit != null && unit == lastDepositedStash && client.getTickCount() - depositTick <= DOUBLE_CLICK_TICKS;
		reminderTime = doubleClicked ? Instant.now() : null;
	}

	private void clearStash()
	{
		setActiveStash(null);
		configManager.unsetRSProfileConfiguration(StashGuardConfig.GROUP, ACTIVE_STASH);
	}

	private void restoreStash()
	{
		Integer id = configManager.getRSProfileConfiguration(StashGuardConfig.GROUP, ACTIVE_STASH, int.class);
		if (id != null)
		{
			activeStash = units.get(id);
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = client.getLocalPlayer();
		if (client.getGameState() != GameState.LOGGED_IN || player == null)
		{
			return;
		}
		if (loginFlag)
		{
			loginFlag = false;
			load();
		}

		if (activeStash != null
			&& (!player.getWorldView().isTopLevel() || !activeStash.isNearby(player.getWorldLocation())))
		{
			clearStash();
		}
		if (reminderTime != null && getGuardedStash() == null)
		{
			reminderTime = null;
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int id = event.getContainerId();
		if (id == InventoryID.INV || id == InventoryID.WORN)
		{
			hasBlackDhide = hasBlackDhide();
		}
	}

	private boolean hasBlackDhide()
	{
		return hasBlackDhide(client.getItemContainer(InventoryID.INV))
			|| hasBlackDhide(client.getItemContainer(InventoryID.WORN));
	}

	private static boolean hasBlackDhide(@Nullable ItemContainer container)
	{
		return container != null && (container.contains(ItemID.BLACK_DRAGONHIDE_BODY)
			|| container.contains(ItemID.BLACK_DRAGONHIDE_CHAPS) || container.contains(ItemID.BLACK_DRAGON_VAMBRACES));
	}

	@Nullable
	StashUnit getGuardedStash()
	{
		if (activeStash == null && !hasBlackDhide)
		{
			return null;
		}
		Player player = client.getLocalPlayer();
		if (client.getGameState() != GameState.LOGGED_IN || player == null || !player.getWorldView().isTopLevel())
		{
			return null;
		}

		WorldPoint point = player.getWorldLocation();
		StashUnit unit = hasBlackDhide && StashUnit.ENTRANA.contains2D(point) ? units.get(ObjectID.HH_MASTER009) : activeStash;
		if (unit == null || !unit.isNearby(point) || ignored.contains(Integer.toString(unit.getObjectId())))
		{
			return null;
		}

		return config.clueTiers().contains(unit.getTier()) ? unit : null;
	}

	@Nullable
	StashUnit getReminderStash()
	{
		return reminderTime != null && !Instant.now().isBefore(reminderTime) ? getGuardedStash() : null;
	}

	private boolean blockTeleports()
	{
		return client.getVarbitValue(VarbitID.INSIDE_WILDERNESS) == 1
			? config.blockWildernessTeleports()
			: config.blockTeleports();
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		MenuEntry entry = event.getMenuEntry();
		if ("Search".equals(entry.getOption()))
		{
			StashUnit searched = getStash(entry);
			if (searched != null)
			{
				clickedStash = searched;
			}
		}

		StashUnit unit = getGuardedStash();
		if (unit == null || bypassHeld)
		{
			return;
		}

		if (blockTeleports() && Teleport.isTeleport(client, entry)
			|| config.blockEntranaTravel() && unit.isEntrana() && isEntranaTravel(entry))
		{
			event.consume();
			warn(unit);
		}
	}

	private boolean isEntranaTravel(MenuEntry entry)
	{
		switch (entry.getType())
		{
			case NPC_FIRST_OPTION:
			case NPC_SECOND_OPTION:
			case NPC_THIRD_OPTION:
			case NPC_FOURTH_OPTION:
			case NPC_FIFTH_OPTION:
				NPC npc = entry.getNpc();
				return npc != null && ENTRANA_NPCS.contains(npc.getId());
			default:
				return OBJECT_ACTIONS.contains(entry.getType()) && ENTRANA_EXITS.contains(entry.getIdentifier());
		}
	}

	private void warn(StashUnit unit)
	{
		reminderTime = Instant.now();
		if (config.chatMessage())
		{
			message(unit.isEntrana()
				? "Return your black d'hide to the church STASH before leaving Entrana."
				: "Teleport blocked. Return your STASH gear at " + unit.getName() + ".");
		}
	}

	private void message(String text)
	{
		String formatted = new ChatMessageBuilder()
			.append(ChatColorType.HIGHLIGHT)
			.append("STASH Guard: ")
			.append(ChatColorType.NORMAL)
			.append(text)
			.build();
		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.CONSOLE)
			.runeLiteFormattedMessage(formatted)
			.build());
	}
}
