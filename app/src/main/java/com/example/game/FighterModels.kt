package com.example.game

object ArenaConfig {
    const val ARENA_WIDTH = 1200f
    const val ARENA_HEIGHT = 640f
    const val GROUND_Y = 536f
    const val LEFT_WALL = 76f
    const val RIGHT_WALL = 1124f

    const val MAX_HP = 100f
    const val ROUND_TIME_SECONDS = 60f
    const val ROUNDS_TO_WIN = 2

    const val MOVE_SPEED = 430f
    const val BLOCK_MOVE_SPEED = 150f
    const val JUMP_VELOCITY = -820f
    const val GRAVITY = 2250f

    const val PUNCH_DURATION = 0.28f
    const val PUNCH_ACTIVE_START = 0.05f
    const val PUNCH_ACTIVE_END = 0.17f
    const val PUNCH_RANGE = 116f
    const val PUNCH_DAMAGE = 10f

    const val KICK_DURATION = 0.38f
    const val KICK_ACTIVE_START = 0.09f
    const val KICK_ACTIVE_END = 0.24f
    const val KICK_RANGE = 148f
    const val KICK_DAMAGE = 16f

    const val BLOCK_DAMAGE_MULTIPLIER = 0.2f
    const val HITSTUN_DURATION = 0.22f
    const val BODY_SEPARATION = 64f
}

enum class PlayerId {
    P1,
    P2
}

enum class FighterAction {
    IDLE,
    WALK,
    JUMP,
    PUNCH,
    KICK,
    BLOCK,
    HITSTUN,
    KO
}

enum class MatchPhase {
    START,
    HOW_TO_PLAY,
    ROUND_INTRO,
    FIGHTING,
    ROUND_OVER,
    MATCH_OVER
}

data class FighterInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val jump: Boolean = false,
    val punch: Boolean = false,
    val kick: Boolean = false,
    val block: Boolean = false
) {
    operator fun plus(other: FighterInput): FighterInput = FighterInput(
        left = left || other.left,
        right = right || other.right,
        jump = jump || other.jump,
        punch = punch || other.punch,
        kick = kick || other.kick,
        block = block || other.block
    )
}

data class FighterState(
    val id: PlayerId,
    val x: Float,
    val y: Float = ArenaConfig.GROUND_Y,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingRight: Boolean,
    val hp: Float = ArenaConfig.MAX_HP,
    val trailingHp: Float = ArenaConfig.MAX_HP,
    val action: FighterAction = FighterAction.IDLE,
    val actionTimer: Float = 0f,
    val actionDuration: Float = 0f,
    val hasHitThisSwing: Boolean = false,
    val punchVariant: Int = 0,
    val walkCycle: Float = 0f,
    val animTime: Float = 0f,
    val roundWins: Int = 0,
    val hitsLanded: Int = 0,
    val blocksLanded: Int = 0,
    val flashTimer: Float = 0f,
    val prevJump: Boolean = false,
    val prevPunch: Boolean = false,
    val prevKick: Boolean = false
) {
    val isGrounded: Boolean
        get() = y >= ArenaConfig.GROUND_Y - 0.5f

    val attackProgress: Float
        get() = if (actionDuration > 0f) (actionTimer / actionDuration).coerceIn(0f, 1f) else 0f
}

data class HitParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val size: Float,
    val isBlockSpark: Boolean = false,
    val isPlayerOneSource: Boolean = true
)

data class FloatingCallout(
    val text: String,
    val x: Float,
    val y: Float,
    val life: Float,
    val maxLife: Float,
    val isBlock: Boolean = false,
    val isKo: Boolean = false
)

data class GameState(
    val phase: MatchPhase = MatchPhase.START,
    val roundNumber: Int = 1,
    val roundTimer: Float = ArenaConfig.ROUND_TIME_SECONDS,
    val phaseTimer: Float = 0f,
    val p1: FighterState = FighterState(id = PlayerId.P1, x = 330f, facingRight = true),
    val p2: FighterState = FighterState(id = PlayerId.P2, x = 870f, facingRight = false),
    val particles: List<HitParticle> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val screenShake: Float = 0f,
    val hitStopTimer: Float = 0f,
    val bannerText: String = "",
    val bannerSubtext: String = "",
    val matchWinner: PlayerId? = null,
    val isPaused: Boolean = false,
    val isSoundEnabled: Boolean = true
)
