package com.medpuba6.gupmol.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medpuba6.gupmol.core.config.GameConfig
import com.medpuba6.gupmol.domain.model.Lane
import com.medpuba6.gupmol.domain.model.ObjectKind
import com.medpuba6.gupmol.domain.model.RunEnding
import com.medpuba6.gupmol.domain.model.RunResult
import com.medpuba6.gupmol.domain.model.SpeedCurve
import com.medpuba6.gupmol.domain.model.SprintSettings
import com.medpuba6.gupmol.domain.model.TrackObject
import com.medpuba6.gupmol.domain.repository.SettingsRepository
import com.medpuba6.gupmol.domain.repository.SprintRepository
import com.medpuba6.gupmol.domain.usecase.GenerateSprintUseCase
import com.medpuba6.gupmol.domain.usecase.ScoreRunUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val VISIBLE_AHEAD_DP = 720f
private const val VISIBLE_BEHIND_DP = 90f

private class RuntimeObject(val source: TrackObject) {
    var lane: Lane? = source.lane
    var spawned: Boolean = false
    var resolved: Boolean = false
}

class GameViewModel(
    private val sprintRepository: SprintRepository,
    private val settingsRepository: SettingsRepository,
    private val generateSprint: GenerateSprintUseCase,
    private val scoreRun: ScoreRunUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _results = Channel<RunResult>(Channel.BUFFERED)
    val results: Flow<RunResult> = _results.receiveAsFlow()

    private var loop: Job? = null
    private var activeToken = -1

    private var settings = SprintSettings()
    private var track: List<RuntimeObject> = emptyList()
    private var spawnCursor = 0
    private var resolveCursor = 0

    private var phase = GamePhase.READY
    private var elapsedMs = 0L
    private var distanceDp = 0f
    private var parallaxDp = 0f
    private var eventScore = 0
    private var streak = 0
    private var topCombo = 1
    private var flagsCaught = 0
    private var feathers = GameConfig.START_FEATHERS
    private var dashCharges = GameConfig.START_DASH_CHARGES
    private var laneFrom = 0
    private var laneTarget = 0
    private var laneSwitchStart = -1L
    private var dashUntil = -1L
    private var perfectArmed = false
    private var stunUntil = -1L
    private var banner = Banner.READY
    private var bannerUntil = GameConfig.BANNER_MS
    private var hintUntil = GameConfig.HINT_START_MS
    private var comboPulse = 0
    private var ending: RunEnding? = null
    private var endAt = -1L
    private var concluded = false
    private var paused = false
    private var lastPublish = -10000L

    fun beginRun(token: Int) {
        if (activeToken == token) return
        activeToken = token
        loop?.cancel()
        loop = null

        settings = settingsRepository.settings()
        val schedule = generateSprint(sprintRepository.nextRunIndex(), settings.pace)
        track = schedule.objects.map { RuntimeObject(it) }
        spawnCursor = 0
        resolveCursor = 0

        phase = GamePhase.READY
        elapsedMs = 0L
        distanceDp = 0f
        parallaxDp = 0f
        eventScore = 0
        streak = 0
        topCombo = 1
        flagsCaught = 0
        feathers = GameConfig.START_FEATHERS
        dashCharges = GameConfig.START_DASH_CHARGES
        laneFrom = 0
        laneTarget = 0
        laneSwitchStart = -1L
        dashUntil = -1L
        perfectArmed = false
        stunUntil = -1L
        banner = Banner.READY
        bannerUntil = GameConfig.READY_MS
        hintUntil = GameConfig.HINT_START_MS
        comboPulse = 0
        ending = null
        endAt = -1L
        concluded = false
        paused = false
        lastPublish = -10000L

        publish(force = true)
        startLoop()
    }

    fun onTrackTouch() {
        if (!acceptsInput()) return
        leaveReady()
        setLane(1 - laneTarget)
    }

    fun onLaneSelected(laneIndex: Int) {
        if (!acceptsInput()) return
        leaveReady()
        setLane(laneIndex)
    }

    fun onDash() {
        if (!acceptsInput() || dashCharges <= 0 || elapsedMs < dashUntil) return
        leaveReady()
        dashCharges--
        dashUntil = elapsedMs + GameConfig.DASH_MS
        perfectArmed = nextGateDistance()?.let { it - distanceDp <= GameConfig.PERFECT_WINDOW_DP } ?: false
        publish(force = true)
    }

    fun pause() {
        if (paused || concluded) return
        paused = true
        loop?.cancel()
        loop = null
        publish(force = true)
    }

    fun resume() {
        if (!paused || concluded) return
        paused = false
        publish(force = true)
        startLoop()
    }

    fun quitRun() {
        if (concluded) return
        ending = RunEnding.ABORTED
        concludeRun(emit = false)
    }

    private fun startLoop() {
        if (loop != null || concluded) return
        loop = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                tick()
            }
        }
    }

    private fun acceptsInput(): Boolean =
        !paused && !concluded && ending == null

    private fun leaveReady() {
        if (phase == GamePhase.READY) {
            phase = GamePhase.RUNNING
            banner = Banner.NONE
        }
    }

    private fun tick() {
        if (paused || concluded) return
        elapsedMs += GameConfig.TICK_MS

        if (phase == GamePhase.READY) {
            if (elapsedMs >= GameConfig.READY_MS) {
                phase = GamePhase.RUNNING
                banner = Banner.NONE
            } else {
                return
            }
        }

        val dashing = elapsedMs < dashUntil
        val baseSpeed = SpeedCurve.speedAt(elapsedMs, settings.pace)
        val speed = if (dashing) baseSpeed * GameConfig.DASH_SPEED_MULT else baseSpeed
        val advance = speed * GameConfig.TICK_MS / 1000f
        distanceDp += advance
        parallaxDp += advance * 0.35f

        spawn()
        resolve(dashing)

        if (banner != Banner.NONE && elapsedMs >= bannerUntil) {
            banner = Banner.NONE
        }

        if (ending == null && elapsedMs >= GameConfig.SPRINT_DURATION_MS) {
            endRun(RunEnding.TIMER_EXPIRED)
        }
        if (ending != null && elapsedMs >= endAt) {
            concludeRun(emit = true)
            return
        }

        publish(force = false)
    }

    private fun spawn() {
        while (spawnCursor < track.size) {
            val candidate = track[spawnCursor]
            if (candidate.source.distanceDp - distanceDp > VISIBLE_AHEAD_DP) break
            if (candidate.source.kind == ObjectKind.BARRIER && candidate.lane == null) {
                candidate.lane = currentLane().opposite()
            }
            candidate.spawned = true
            spawnCursor++
        }
    }

    private fun resolve(dashing: Boolean) {
        while (resolveCursor < track.size) {
            val item = track[resolveCursor]
            if (distanceDp < item.source.distanceDp) break
            item.resolved = true
            resolveCursor++
            when (item.source.kind) {
                ObjectKind.FLAG -> {
                    if (item.lane?.index() == laneTarget) collectFlag() else streak = 0
                }

                ObjectKind.DASH_CELL -> {
                    if (item.lane?.index() == laneTarget) {
                        dashCharges = minOf(GameConfig.MAX_DASH_CHARGES, dashCharges + 1)
                    }
                }

                ObjectKind.BARRIER -> {
                    val lane = item.lane
                    if (lane != null && occupies(lane)) takeHit()
                }

                ObjectKind.GATE -> {
                    if (dashing) clearGate() else takeHit()
                }

                ObjectKind.BEACON -> Unit
            }
        }
    }

    private fun collectFlag() {
        flagsCaught++
        eventScore += scoreRun.flagValue(streak)
        val before = scoreRun.multiplierFor(streak)
        streak++
        val after = scoreRun.multiplierFor(streak)
        if (after > before) comboPulse++
        topCombo = maxOf(topCombo, after)
        if (flagsCaught % GameConfig.FLAGS_PER_CHARGE == 0) {
            dashCharges = minOf(GameConfig.MAX_DASH_CHARGES, dashCharges + 1)
        }
    }

    private fun clearGate() {
        if (perfectArmed) {
            eventScore += scoreRun.perfectDashValue(streak)
            streak++
            topCombo = maxOf(topCombo, scoreRun.multiplierFor(streak))
            banner = Banner.PERFECT
        } else {
            eventScore += scoreRun.plainDashValue()
            banner = Banner.DASH
        }
        perfectArmed = false
        bannerUntil = elapsedMs + GameConfig.BANNER_MS
    }

    private fun takeHit() {
        if (elapsedMs < stunUntil || ending != null) return
        streak = 0
        stunUntil = elapsedMs + GameConfig.STUN_MS
        hintUntil = elapsedMs + GameConfig.HINT_REPEAT_MS
        if (feathers <= 1 && elapsedMs < GameConfig.LAST_FEATHER_GRACE_MS) {
            banner = Banner.SHIELD_HOLD
            bannerUntil = elapsedMs + GameConfig.BANNER_MS
            return
        }
        feathers--
        if (feathers <= 0) {
            feathers = 0
            endRun(RunEnding.FEATHERS_SPENT)
        }
    }

    private fun endRun(reason: RunEnding) {
        if (ending != null) return
        ending = reason
        phase = GamePhase.ENDING
        endAt = elapsedMs + if (reason == RunEnding.FEATHERS_SPENT) {
            GameConfig.END_TUMBLE_MS
        } else {
            GameConfig.END_FLASH_MS
        }
        publish(force = true)
    }

    private fun concludeRun(emit: Boolean) {
        if (concluded) return
        concluded = true
        loop?.cancel()
        loop = null
        val reason = ending ?: RunEnding.TIMER_EXPIRED
        val metres = scoreRun.metres(distanceDp)
        val total = scoreRun.finalScore(eventScore, distanceDp, dashCharges)
        val best = sprintRepository.record().bestScore
        val result = RunResult(
            score = total,
            topCombo = topCombo,
            flags = flagsCaught,
            distanceMetres = metres,
            dashBanked = dashCharges,
            ending = reason,
            pace = settings.pace,
            newBest = total > best
        )
        sprintRepository.saveRun(result)
        if (emit) {
            _results.trySend(result)
        }
    }

    private fun setLane(target: Int) {
        if (target == laneTarget) return
        laneFrom = laneTarget
        laneTarget = target
        laneSwitchStart = elapsedMs
        publish(force = true)
    }

    private fun currentLane(): Lane = if (laneTarget == 0) Lane.LEFT else Lane.RIGHT

    private fun switchProgress(): Float {
        if (laneSwitchStart < 0L) return 1f
        val raw = (elapsedMs - laneSwitchStart).toFloat() / GameConfig.LANE_SWITCH_MS
        return raw.coerceIn(0f, 1f)
    }

    private fun occupies(lane: Lane): Boolean {
        val progress = switchProgress()
        if (progress < 1f) {
            return lane.index() == laneTarget || lane.index() == laneFrom
        }
        return lane.index() == laneTarget
    }

    private fun nextGateDistance(): Float? {
        var index = resolveCursor
        while (index < track.size) {
            val item = track[index]
            if (item.source.kind == ObjectKind.GATE) return item.source.distanceDp
            index++
        }
        return null
    }

    private fun visibleItems(): List<TrackItem> {
        if (phase == GamePhase.READY) return emptyList()
        val items = ArrayList<TrackItem>()
        var index = resolveCursor
        while (index < spawnCursor && index < track.size) {
            val item = track[index]
            val ahead = item.source.distanceDp - distanceDp
            if (ahead >= -VISIBLE_BEHIND_DP && ahead <= VISIBLE_AHEAD_DP) {
                val lane = item.lane?.index() ?: -1
                items.add(
                    TrackItem(
                        id = item.source.id,
                        kind = item.source.kind,
                        laneIndex = lane,
                        aheadDp = ahead,
                        clusterSize = item.source.clusterSize
                    )
                )
            }
            index++
        }
        return items
    }

    private fun publish(force: Boolean) {
        if (!force && elapsedMs - lastPublish < GameConfig.PUBLISH_INTERVAL_MS) return
        lastPublish = elapsedMs
        val progress = switchProgress()
        val eased = progress * progress * (3f - 2f * progress)
        val birdLane = laneFrom + (laneTarget - laneFrom) * eased
        val dashing = elapsedMs < dashUntil
        val multiplier = scoreRun.multiplierFor(streak)
        val stepBase = (multiplier - 1) * GameConfig.STREAK_PER_STEP
        val stepProgress = if (multiplier >= GameConfig.MAX_MULTIPLIER) {
            1f
        } else {
            ((streak - stepBase).toFloat() / GameConfig.STREAK_PER_STEP).coerceIn(0f, 1f)
        }
        _state.value = GameUiState(
            phase = phase,
            score = eventScore,
            multiplier = multiplier,
            streakProgress = stepProgress,
            feathers = feathers,
            maxFeathers = GameConfig.START_FEATHERS,
            dashCharges = dashCharges,
            dashEnabled = acceptsInput() && dashCharges > 0 && !dashing,
            birdLane = birdLane,
            stunned = elapsedMs < stunUntil,
            dashing = dashing,
            paused = paused,
            hintVisible = elapsedMs < hintUntil,
            banner = banner,
            items = visibleItems(),
            parallaxDp = parallaxDp,
            control = settings.control,
            laneHints = settings.laneHints,
            comboPulse = comboPulse
        )
    }

    override fun onCleared() {
        loop?.cancel()
        loop = null
        super.onCleared()
    }
}
