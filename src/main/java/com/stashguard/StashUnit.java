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
import javax.annotation.Nullable;
import lombok.Value;
import net.runelite.api.Client;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.DBTableID.CluehelperClueEmote;
import net.runelite.api.gameval.DBTableID.CluehelperTargetCoord;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.util.Text;

@Value
class StashUnit
{
	static final WorldArea ENTRANA = new WorldArea(2798, 3325, 82, 70, 0);
	private static final int RADIUS = 48;

	int objectId;
	String name;
	ClueTier tier;
	WorldPoint location;
	WorldPoint emote;
	@Nullable
	WorldPoint alternate;

	static Map<Integer, StashUnit> load(Client client)
	{
		Map<Integer, StashUnit> units = new HashMap<>();
		for (int row : client.getDBTableRows(CluehelperClueEmote.ID))
		{
			Object[] object = client.getDBTableField(row, CluehelperClueEmote.COL_HIDEY_HOLE_LOC, 0);
			if (object.length == 0)
			{
				// Some emote clues don't have a STASH unit.
				continue;
			}

			int id = (int) object[0];
			int location = (int) client.getDBTableField(row, CluehelperClueEmote.COL_HIDEY_HOLE_COORD, 0)[0];
			int difficulty = (int) client.getDBTableField(row, CluehelperClueEmote.COL_DIFFICULTY, 0)[0];
			int target = (int) client.getDBTableField(row, CluehelperClueEmote.COL_TARGET, 0)[0];
			int emote = (int) client.getDBTableField(target, CluehelperTargetCoord.COL_COORD, 0)[0];
			String name = (String) client.getDBTableField(target, CluehelperTargetCoord.COL_DESCRIPTION, 0)[0];
			if (name.endsWith("."))
			{
				name = name.substring(0, name.length() - 1);
			}

			// These caves have a second copy which isn't in the clue table.
			WorldPoint alternate = null;
			if (id == ObjectID.HH_MEDIUM_EXP1)
			{
				alternate = new WorldPoint(3222, 9584, 0);
			}
			else if (id == ObjectID.HH_ELITE_EXP11)
			{
				alternate = new WorldPoint(1636, 5367, 1);
			}

			ClueTier tier = ClueTier.values()[difficulty];
			units.put(id, new StashUnit(id, name + " (" + Text.titleCase(tier) + ")", tier,
				WorldPoint.fromCoord(location), WorldPoint.fromCoord(emote), alternate));
		}
		return units;
	}

	boolean isEntrana()
	{
		return objectId == ObjectID.HH_MASTER009;
	}

	boolean isNearby(WorldPoint point)
	{
		if (isEntrana())
		{
			return ENTRANA.contains2D(point);
		}

		return location.distanceTo2D(point) <= RADIUS
			|| emote.distanceTo2D(point) <= RADIUS
			|| alternate != null && alternate.distanceTo2D(point) <= RADIUS;
	}
}
