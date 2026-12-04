package com.muvusoft.agentfarm.core.contract

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// The `data` of every event type in contract/remote-contract.v1.json. EVENT_TYPES maps each type to its
// model; an event type missing here is caught by test/test_contract_models.js and the JVM contract test.

sealed interface FarmEventData

@Serializable
data class AskOption(val label: String)

/** What the farm's own reader says for an event: text cleaned for a voice, lang its BCP-47 primary tag. */
@Serializable
data class Spoken(val text: String, val lang: String)

/**
 * The farm's alert gate silences this event right now: `reasons` are fleet (the mute), session (that
 * session muted) or quiet-hours; `detail` is the farm's own sentence.
 */
@Serializable
data class Quiet(val reasons: List<String> = emptyList(), val detail: String = "")

@Serializable
data class NeedsChanged(val count: Long, val top: JsonObject? = null) : FarmEventData

@Serializable
data class AskOpened(
    val session: String,
    val agent: String,
    val askId: String,
    val question: String,
    val options: List<AskOption>,
    val spoken: Spoken? = null,
    val quiet: Quiet? = null,
) : FarmEventData

/** A question that answers itself at `dueAt` unless somebody answers it first. */
@Serializable
data class AskAnswersSoon(
    val session: String,
    val agent: String,
    val askId: String,
    val dueAt: Long,
    val minutes: Long,
    val spoken: Spoken? = null,
    val quiet: Quiet? = null,
) : FarmEventData

@Serializable
data class PermissionOpened(
    val session: String,
    val agent: String,
    val permId: String,
    val tool: String,
    val summary: String,
    /** The Needs You row key: answered with needs.act { key, action }; never built on the phone. */
    val key: String,
    val spoken: Spoken? = null,
    val quiet: Quiet? = null,
) : FarmEventData

@Serializable
data class TurnFinished(
    val session: String,
    val agent: String,
    val title: String,
    val summary: String,
    val spoken: Spoken? = null,
    val quiet: Quiet? = null,
) : FarmEventData

/** A turn that failed on the engine, by the farm's own error verdict; `said` is the fault in its own words. */
@Serializable
data class TurnFailed(
    val session: String,
    val agent: String,
    val title: String,
    val summary: String,
    val outcome: String,
    val said: String,
    val spoken: Spoken? = null,
    val quiet: Quiet? = null,
) : FarmEventData

@Serializable
data class NoticePosted(val id: String, val title: String, val level: Long, val agent: String, val spoken: Spoken? = null, val quiet: Quiet? = null) : FarmEventData

/** A Notices question card stopped waiting (answered, declined, resolved, removed), wherever that happened: its alert and its reminder leave the phone. */
@Serializable
data class NoticeClosed(val id: String) : FarmEventData

@Serializable
data class QuotaWarn(val engine: String, val percent: Double, val window: String, val quiet: Quiet? = null) : FarmEventData

@Serializable
data class SessionEnded(val session: String, val agent: String) : FarmEventData

/** A question was answered or withdrawn, wherever that happened: its alert leaves the phone. */
@Serializable
data class AskClosed(val session: String, val askId: String) : FarmEventData

/** A permission was answered or withdrawn, wherever that happened: its alert leaves the phone. */
@Serializable
data class PermissionClosed(val session: String, val permId: String) : FarmEventData

/** A workflow's supervisor waits on a person (its human gate): answered with workflows.answer { id, option | answer }. */
@Serializable
data class GateOpened(
    val gateId: String,
    val run: String,
    val workflow: String,
    val question: String,
    val options: List<String>,
    val spoken: Spoken? = null,
    val quiet: Quiet? = null,
) : FarmEventData

/** A gate was answered, wherever that happened, or went with a reload: its alert leaves the phone. */
@Serializable
data class GateClosed(val gateId: String) : FarmEventData

/** A mission ran to its end; `outcome` is done or failed. */
@Serializable
data class MissionEnded(val mission: String, val title: String, val outcome: String, val spoken: Spoken? = null, val quiet: Quiet? = null) : FarmEventData

/** The farm's language setting changed while the phone was linked: its pages are drawn in [lang] now (core/lang/AppLanguage). */
@Serializable
data class FarmLanguage(val lang: String) : FarmEventData

val EVENT_TYPES: Map<String, KSerializer<out FarmEventData>> = mapOf(
    "needs.changed" to NeedsChanged.serializer(),
    "ask.opened" to AskOpened.serializer(),
    "ask.answersSoon" to AskAnswersSoon.serializer(),
    "permission.opened" to PermissionOpened.serializer(),
    "turn.finished" to TurnFinished.serializer(),
    "turn.failed" to TurnFailed.serializer(),
    "notice.posted" to NoticePosted.serializer(),
    "notice.closed" to NoticeClosed.serializer(),
    "quota.warn" to QuotaWarn.serializer(),
    "session.ended" to SessionEnded.serializer(),
    "ask.closed" to AskClosed.serializer(),
    "permission.closed" to PermissionClosed.serializer(),
    "gate.opened" to GateOpened.serializer(),
    "gate.closed" to GateClosed.serializer(),
    "mission.ended" to MissionEnded.serializer(),
    "farm.language" to FarmLanguage.serializer(),
)
