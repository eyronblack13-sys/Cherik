package com.example

import com.example.data.AppLanguage
import com.example.engine.BotDifficulty
import com.example.engine.OfflineMatchEngine
import com.example.engine.PracticeRolePref
import com.example.model.CharacterLoadout
import com.example.model.CosmeticsCatalog
import com.example.model.GameMapId
import com.example.model.GameMapsCatalog
import com.example.model.PlayerRole
import com.example.model.RoomStatus
import com.example.model.SabotageType
import com.example.model.WinnerTeam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalog_has_at_least_20_original_presets_and_distinct_ids() {
        assertTrue(CosmeticsCatalog.presets.size >= 24)
        assertEquals(CosmeticsCatalog.presets.size, CosmeticsCatalog.presets.map { it.id }.distinct().size)
        CosmeticsCatalog.presets.forEach { preset ->
            assertTrue(preset.nameEn.isNotBlank())
            assertTrue(preset.nameFa.isNotBlank())
            assertTrue(preset.titleEn.isNotBlank())
            assertTrue(preset.titleFa.isNotBlank())
        }
    }

    @Test
    fun all_three_maps_have_rooms_tasks_vents_and_walkable_spawns() {
        assertEquals(3, GameMapsCatalog.all.size)
        GameMapsCatalog.all.forEach { map ->
            assertTrue(map.rooms.size >= 6)
            assertTrue(map.tasks.size >= 6)
            assertTrue(map.vents.size >= 4)
            assertTrue(map.isWalkable(map.spawnX, map.spawnY))
            assertTrue(map.isWalkable(map.meetingButtonX, map.meetingButtonY))
        }
    }

    @Test
    fun offline_engine_assigns_roles_and_resolves_tasks_and_meetings() {
        val engine = OfflineMatchEngine(
            localUid = "local_human",
            playerName = "آرش",
            loadout = CharacterLoadout(),
            mapId = GameMapId.SPACE_STATION,
            totalPlayers = 8,
            impostorCount = 2,
            difficulty = BotDifficulty.NORMAL,
            rolePref = PracticeRolePref.CREWMATE,
            matchDurationSec = 300,
            votingDurationSec = 45,
            language = AppLanguage.PERSIAN
        )

        val initial = engine.state.value
        assertEquals(8, initial.players.size)
        assertEquals(2, initial.players.count { it.role == PlayerRole.IMPOSTOR.key })
        assertEquals(6, initial.players.count { it.role == PlayerRole.CREWMATE.key })
        assertEquals(RoomStatus.PLAYING.key, initial.room.status)

        val firstTask = initial.assignedTaskIds.first()
        engine.completeLocalTask(firstTask)
        assertEquals(1L, engine.state.value.room.tasksCompletedTotal)

        engine.triggerLocalSabotage(SabotageType.LIGHTS)
        assertEquals(SabotageType.LIGHTS.key, engine.state.value.room.activeSabotage)
        engine.repairLocalSabotage()
        assertEquals(SabotageType.NONE.key, engine.state.value.room.activeSabotage)

        engine.callMeeting("EMERGENCY")
        assertEquals(RoomStatus.MEETING.key, engine.state.value.room.status)
        engine.sendLocalChatMessage("سلام بچه‌ها، نزدیک راکتور کی بود؟")
        assertEquals(1, engine.state.value.messages.size)
        engine.castLocalVote("SKIP")
        assertEquals("SKIP", engine.state.value.players.first { it.uid == "local_human" }.votedForUid)
    }

    @Test
    fun offline_engine_impostor_win_condition_triggers_on_parity() {
        val engine = OfflineMatchEngine(
            localUid = "local_human",
            playerName = "Commander",
            loadout = CharacterLoadout(),
            mapId = GameMapId.RESEARCH_LAB,
            totalPlayers = 4,
            impostorCount = 1,
            difficulty = BotDifficulty.EASY,
            rolePref = PracticeRolePref.IMPOSTOR,
            matchDurationSec = 300,
            votingDurationSec = 45,
            language = AppLanguage.ENGLISH
        )
        val crew = engine.state.value.players.filter { it.role == PlayerRole.CREWMATE.key }
        engine.eliminateTarget(crew[0].uid)
        assertEquals(RoomStatus.PLAYING.key, engine.state.value.room.status)
        engine.eliminateTarget(crew[1].uid)
        assertEquals(RoomStatus.FINISHED.key, engine.state.value.room.status)
        assertEquals(WinnerTeam.IMPOSTORS.key, engine.state.value.room.winnerTeam)
    }

    @Test
    fun language_codes_map_correctly() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.PERSIAN, AppLanguage.fromCode("fa"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
        assertNotEquals(AppLanguage.ENGLISH, AppLanguage.PERSIAN)
    }
}
