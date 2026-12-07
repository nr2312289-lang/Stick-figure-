package com.example.game

import com.example.audio.SoundEffect
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object FightEngine {

    fun startNewMatch(isSoundEnabled: Boolean): GameState {
        return GameState(
            phase = MatchPhase.ROUND_INTRO,
            roundNumber = 1,
            roundTimer = ArenaConfig.ROUND_TIME_SECONDS,
            phaseTimer = 1.35f,
            p1 = FighterState(id = PlayerId.P1, x = 330f, facingRight = true),
            p2 = FighterState(id = PlayerId.P2, x = 870f, facingRight = false),
            bannerText = "ROUND 1",
            bannerSubtext = "GET READY",
            isSoundEnabled = isSoundEnabled
        )
    }

    fun startNextRound(prev: GameState): GameState {
        val nextRound = prev.roundNumber + 1
        val title = if (prev.p1.roundWins == 1 && prev.p2.roundWins == 1) {
            "FINAL ROUND"
        } else {
            "ROUND $nextRound"
        }
        return prev.copy(
            phase = MatchPhase.ROUND_INTRO,
            roundNumber = nextRound,
            roundTimer = ArenaConfig.ROUND_TIME_SECONDS,
            phaseTimer = 1.35f,
            p1 = FighterState(
                id = PlayerId.P1,
                x = 330f,
                facingRight = true,
                roundWins = prev.p1.roundWins,
                hitsLanded = prev.p1.hitsLanded,
                blocksLanded = prev.p1.blocksLanded
            ),
            p2 = FighterState(
                id = PlayerId.P2,
                x = 870f,
                facingRight = false,
                roundWins = prev.p2.roundWins,
                hitsLanded = prev.p2.hitsLanded,
                blocksLanded = prev.p2.blocksLanded
            ),
            particles = emptyList(),
            callouts = emptyList(),
            screenShake = 0f,
            hitStopTimer = 0f,
            bannerText = title,
            bannerSubtext = "FIGHT!"
        )
    }

    fun step(
        state: GameState,
        p1Input: FighterInput,
        p2Input: FighterInput,
        dtRaw: Float,
        onSound: (SoundEffect) -> Unit
    ): GameState {
        if (state.isPaused) return state
        val dt = dtRaw.coerceIn(0f, 0.05f)

        val nextParticles = updateParticles(state.particles, dt)
        val nextCallouts = updateCallouts(state.callouts, dt)
        val nextShake = (state.screenShake - dt * 36f).coerceAtLeast(0f)

        if (state.hitStopTimer > 0f) {
            return state.copy(
                hitStopTimer = (state.hitStopTimer - dt).coerceAtLeast(0f),
                particles = nextParticles,
                callouts = nextCallouts,
                screenShake = nextShake
            )
        }

        return when (state.phase) {
            MatchPhase.START, MatchPhase.HOW_TO_PLAY, MatchPhase.MATCH_OVER -> {
                state.copy(
                    p1 = state.p1.copy(animTime = state.p1.animTime + dt),
                    p2 = state.p2.copy(animTime = state.p2.animTime + dt),
                    particles = nextParticles,
                    callouts = nextCallouts,
                    screenShake = nextShake
                )
            }

            MatchPhase.ROUND_INTRO -> {
                val remaining = state.phaseTimer - dt
                val p1Idle = state.p1.copy(animTime = state.p1.animTime + dt)
                val p2Idle = state.p2.copy(animTime = state.p2.animTime + dt)
                if (remaining <= 0f) {
                    onSound(SoundEffect.ROUND_BELL)
                    state.copy(
                        phase = MatchPhase.FIGHTING,
                        phaseTimer = 0f,
                        bannerText = "",
                        bannerSubtext = "",
                        p1 = p1Idle,
                        p2 = p2Idle,
                        particles = nextParticles,
                        callouts = nextCallouts,
                        screenShake = nextShake
                    )
                } else {
                    val sub = if (remaining < 0.45f) "FIGHT!" else "GET READY"
                    state.copy(
                        phaseTimer = remaining,
                        bannerSubtext = sub,
                        p1 = p1Idle,
                        p2 = p2Idle,
                        particles = nextParticles,
                        callouts = nextCallouts,
                        screenShake = nextShake
                    )
                }
            }

            MatchPhase.ROUND_OVER -> {
                val remaining = state.phaseTimer - dt
                val p1Updated = stepPassiveFighter(state.p1, dt)
                val p2Updated = stepPassiveFighter(state.p2, dt)
                if (remaining <= 0f) {
                    val winner = when {
                        p1Updated.roundWins >= ArenaConfig.ROUNDS_TO_WIN -> PlayerId.P1
                        p2Updated.roundWins >= ArenaConfig.ROUNDS_TO_WIN -> PlayerId.P2
                        else -> null
                    }
                    if (winner != null) {
                        onSound(SoundEffect.VICTORY_CHIME)
                        state.copy(
                            phase = MatchPhase.MATCH_OVER,
                            matchWinner = winner,
                            p1 = p1Updated,
                            p2 = p2Updated,
                            bannerText = if (winner == PlayerId.P1) "PLAYER 1 WINS!" else "PLAYER 2 WINS!",
                            bannerSubtext = "${p1Updated.roundWins} - ${p2Updated.roundWins}",
                            particles = nextParticles,
                            callouts = nextCallouts,
                            screenShake = nextShake
                        )
                    } else {
                        startNextRound(
                            state.copy(
                                p1 = p1Updated,
                                p2 = p2Updated
                            )
                        )
                    }
                } else {
                    state.copy(
                        phaseTimer = remaining,
                        p1 = p1Updated,
                        p2 = p2Updated,
                        particles = nextParticles,
                        callouts = nextCallouts,
                        screenShake = nextShake
                    )
                }
            }

            MatchPhase.FIGHTING -> {
                stepFighting(
                    state = state,
                    p1Input = p1Input,
                    p2Input = p2Input,
                    dt = dt,
                    particles = nextParticles,
                    callouts = nextCallouts,
                    screenShake = nextShake,
                    onSound = onSound
                )
            }
        }
    }

    private fun stepFighting(
        state: GameState,
        p1Input: FighterInput,
        p2Input: FighterInput,
        dt: Float,
        particles: List<HitParticle>,
        callouts: List<FloatingCallout>,
        screenShake: Float,
        onSound: (SoundEffect) -> Unit
    ): GameState {
        var p1 = updateFighter(state.p1, state.p2, p1Input, dt, onSound)
        var p2 = updateFighter(state.p2, state.p1, p2Input, dt, onSound)

        // Prevent grounded overlap so fighters keep crisp spacing
        if (p1.isGrounded && p2.isGrounded) {
            val dx = p2.x - p1.x
            val dist = abs(dx)
            if (dist < ArenaConfig.BODY_SEPARATION) {
                val push = (ArenaConfig.BODY_SEPARATION - dist) * 0.5f
                val dir = if (dx >= 0f) 1f else -1f
                p1 = p1.copy(x = (p1.x - dir * push).coerceIn(ArenaConfig.LEFT_WALL, ArenaConfig.RIGHT_WALL))
                p2 = p2.copy(x = (p2.x + dir * push).coerceIn(ArenaConfig.LEFT_WALL, ArenaConfig.RIGHT_WALL))
            }
        }

        val mutableParticles = particles.toMutableList()
        val mutableCallouts = callouts.toMutableList()
        var shake = screenShake
        var hitStop = 0f

        // Evaluate P1 attack on P2
        val p1AttackResult = resolveAttack(
            attacker = p1,
            defender = p2,
            particles = mutableParticles,
            callouts = mutableCallouts,
            onSound = onSound
        )
        p1 = p1AttackResult.attacker
        p2 = p1AttackResult.defender
        if (p1AttackResult.didConnect) {
            shake = maxOf(shake, p1AttackResult.shakeAmount)
            hitStop = maxOf(hitStop, p1AttackResult.hitStop)
        }

        // Evaluate P2 attack on P1
        val p2AttackResult = resolveAttack(
            attacker = p2,
            defender = p1,
            particles = mutableParticles,
            callouts = mutableCallouts,
            onSound = onSound
        )
        p2 = p2AttackResult.attacker
        p1 = p2AttackResult.defender
        if (p2AttackResult.didConnect) {
            shake = maxOf(shake, p2AttackResult.shakeAmount)
            hitStop = maxOf(hitStop, p2AttackResult.hitStop)
        }

        val nextTimer = (state.roundTimer - dt).coerceAtLeast(0f)

        // Check K.O. or Time Up
        val p1Dead = p1.hp <= 0f
        val p2Dead = p2.hp <= 0f
        if (p1Dead || p2Dead || nextTimer <= 0f) {
            val roundWinner = when {
                p1Dead && p2Dead -> null
                p2Dead -> PlayerId.P1
                p1Dead -> PlayerId.P2
                p1.hp > p2.hp -> PlayerId.P1
                p2.hp > p1.hp -> PlayerId.P2
                else -> null
            }

            if (p1Dead || p2Dead) {
                onSound(SoundEffect.KO_BOOM)
                shake = 22f
                hitStop = 0.09f
            } else {
                onSound(SoundEffect.ROUND_BELL)
            }

            val finalP1 = p1.copy(
                action = if (p1Dead) FighterAction.KO else FighterAction.IDLE,
                actionTimer = 0f,
                vx = if (p1Dead) (if (p1.facingRight) -240f else 240f) else 0f,
                roundWins = p1.roundWins + if (roundWinner == PlayerId.P1) 1 else 0
            )
            val finalP2 = p2.copy(
                action = if (p2Dead) FighterAction.KO else FighterAction.IDLE,
                actionTimer = 0f,
                vx = if (p2Dead) (if (p2.facingRight) -240f else 240f) else 0f,
                roundWins = p2.roundWins + if (roundWinner == PlayerId.P2) 1 else 0
            )

            val banner = if (p1Dead || p2Dead) "K.O.!" else "TIME UP!"
            val subBanner = when (roundWinner) {
                PlayerId.P1 -> "PLAYER 1 TAKES THE ROUND"
                PlayerId.P2 -> "PLAYER 2 TAKES THE ROUND"
                null -> "DRAW ROUND"
            }

            return state.copy(
                phase = MatchPhase.ROUND_OVER,
                roundTimer = nextTimer,
                phaseTimer = 2.1f,
                p1 = finalP1,
                p2 = finalP2,
                particles = mutableParticles,
                callouts = mutableCallouts,
                screenShake = shake,
                hitStopTimer = hitStop,
                bannerText = banner,
                bannerSubtext = subBanner
            )
        }

        return state.copy(
            roundTimer = nextTimer,
            p1 = p1,
            p2 = p2,
            particles = mutableParticles,
            callouts = mutableCallouts,
            screenShake = shake,
            hitStopTimer = hitStop
        )
    }

    private fun stepPassiveFighter(fighter: FighterState, dt: Float): FighterState {
        var x = fighter.x + fighter.vx * dt
        var y = fighter.y + fighter.vy * dt
        var vy = fighter.vy
        var vx = fighter.vx * 0.88f
        if (!fighter.isGrounded || vy < 0f) {
            vy += ArenaConfig.GRAVITY * dt
        }
        if (y >= ArenaConfig.GROUND_Y) {
            y = ArenaConfig.GROUND_Y
            vy = 0f
        }
        x = x.coerceIn(ArenaConfig.LEFT_WALL, ArenaConfig.RIGHT_WALL)
        val trailing = (fighter.trailingHp - dt * 55f).coerceAtLeast(fighter.hp)
        return fighter.copy(
            x = x,
            y = y,
            vx = vx,
            vy = vy,
            trailingHp = trailing,
            animTime = fighter.animTime + dt,
            actionTimer = fighter.actionTimer + dt,
            flashTimer = (fighter.flashTimer - dt).coerceAtLeast(0f)
        )
    }

    private fun updateFighter(
        fighter: FighterState,
        opponent: FighterState,
        input: FighterInput,
        dt: Float,
        onSound: (SoundEffect) -> Unit
    ): FighterState {
        val jumpPressed = input.jump && !fighter.prevJump
        val punchPressed = input.punch && !fighter.prevPunch
        val kickPressed = input.kick && !fighter.prevKick

        var action = fighter.action
        var actionTimer = fighter.actionTimer + dt
        var actionDuration = fighter.actionDuration
        var hasHit = fighter.hasHitThisSwing
        var punchVariant = fighter.punchVariant
        var vx = fighter.vx
        var vy = fighter.vy
        var facingRight = fighter.facingRight

        // Auto-face opponent when not locked in an attack or hitstun
        if (action != FighterAction.PUNCH &&
            action != FighterAction.KICK &&
            action != FighterAction.HITSTUN
        ) {
            if (abs(opponent.x - fighter.x) > 8f) {
                facingRight = opponent.x >= fighter.x
            }
        }

        // End timed actions when finished
        if ((action == FighterAction.PUNCH ||
                action == FighterAction.KICK ||
                action == FighterAction.HITSTUN) &&
            actionTimer >= actionDuration
        ) {
            action = if (fighter.isGrounded) FighterAction.IDLE else FighterAction.JUMP
            actionTimer = 0f
            actionDuration = 0f
            hasHit = false
        }

        val canAct = action != FighterAction.HITSTUN &&
            action != FighterAction.KO &&
            action != FighterAction.PUNCH &&
            action != FighterAction.KICK

        if (canAct) {
            // Movement
            val moveDir = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)
            val blocking = input.block && fighter.isGrounded

            if (blocking) {
                action = FighterAction.BLOCK
                vx = moveDir * ArenaConfig.BLOCK_MOVE_SPEED
            } else {
                vx = moveDir * ArenaConfig.MOVE_SPEED
                if (jumpPressed && fighter.isGrounded) {
                    vy = ArenaConfig.JUMP_VELOCITY
                    action = FighterAction.JUMP
                    onSound(SoundEffect.JUMP)
                } else if (!fighter.isGrounded) {
                    action = FighterAction.JUMP
                } else if (moveDir != 0f) {
                    action = FighterAction.WALK
                } else {
                    action = FighterAction.IDLE
                }
            }

            // Attacks (kick takes priority if both pressed; punch alternates left/right jab)
            if (kickPressed) {
                action = FighterAction.KICK
                actionTimer = 0f
                actionDuration = ArenaConfig.KICK_DURATION
                hasHit = false
                vx = (if (facingRight) 1f else -1f) * 140f
                onSound(SoundEffect.WHOOSH)
            } else if (punchPressed) {
                action = FighterAction.PUNCH
                actionTimer = 0f
                actionDuration = ArenaConfig.PUNCH_DURATION
                hasHit = false
                punchVariant = (punchVariant + 1) % 2
                vx = (if (facingRight) 1f else -1f) * 110f
                onSound(SoundEffect.WHOOSH)
            }
        } else if (action == FighterAction.HITSTUN) {
            vx *= 0.86f
        } else if (action == FighterAction.PUNCH || action == FighterAction.KICK) {
            vx *= 0.90f
        }

        // Apply gravity & integration
        if (!fighter.isGrounded || vy < 0f) {
            vy += ArenaConfig.GRAVITY * dt
        }

        var nextX = (fighter.x + vx * dt).coerceIn(ArenaConfig.LEFT_WALL, ArenaConfig.RIGHT_WALL)
        var nextY = fighter.y + vy * dt
        if (nextY >= ArenaConfig.GROUND_Y) {
            nextY = ArenaConfig.GROUND_Y
            vy = 0f
            if (action == FighterAction.JUMP) {
                action = FighterAction.IDLE
            }
        }

        val walkAdvance = if (action == FighterAction.WALK) dt * 11f else 0f
        val nextTrailingHp = if (fighter.trailingHp > fighter.hp) {
            (fighter.trailingHp - dt * 42f).coerceAtLeast(fighter.hp)
        } else {
            fighter.hp
        }

        return fighter.copy(
            x = nextX,
            y = nextY,
            vx = vx,
            vy = vy,
            facingRight = facingRight,
            trailingHp = nextTrailingHp,
            action = action,
            actionTimer = actionTimer,
            actionDuration = actionDuration,
            hasHitThisSwing = hasHit,
            punchVariant = punchVariant,
            walkCycle = fighter.walkCycle + walkAdvance,
            animTime = fighter.animTime + dt,
            flashTimer = (fighter.flashTimer - dt).coerceAtLeast(0f),
            prevJump = input.jump,
            prevPunch = input.punch,
            prevKick = input.kick
        )
    }

    private data class AttackResult(
        val attacker: FighterState,
        val defender: FighterState,
        val didConnect: Boolean,
        val shakeAmount: Float = 0f,
        val hitStop: Float = 0f
    )

    private fun resolveAttack(
        attacker: FighterState,
        defender: FighterState,
        particles: MutableList<HitParticle>,
        callouts: MutableList<FloatingCallout>,
        onSound: (SoundEffect) -> Unit
    ): AttackResult {
        if (attacker.hasHitThisSwing) return AttackResult(attacker, defender, false)

        val isPunch = attacker.action == FighterAction.PUNCH
        val isKick = attacker.action == FighterAction.KICK
        if (!isPunch && !isKick) return AttackResult(attacker, defender, false)

        val activeStart = if (isPunch) ArenaConfig.PUNCH_ACTIVE_START else ArenaConfig.KICK_ACTIVE_START
        val activeEnd = if (isPunch) ArenaConfig.PUNCH_ACTIVE_END else ArenaConfig.KICK_ACTIVE_END
        if (attacker.actionTimer < activeStart || attacker.actionTimer > activeEnd) {
            return AttackResult(attacker, defender, false)
        }

        val range = if (isPunch) ArenaConfig.PUNCH_RANGE else ArenaConfig.KICK_RANGE
        val dx = defender.x - attacker.x
        val inFront = if (attacker.facingRight) dx > -16f else dx < 16f
        val horizontalOk = abs(dx) <= range
        val verticalOk = abs(defender.y - attacker.y) <= 95f

        if (!inFront || !horizontalOk || !verticalOk) {
            return AttackResult(attacker, defender, false)
        }

        val isBlocked = defender.action == FighterAction.BLOCK
        val rawDamage = if (isPunch) ArenaConfig.PUNCH_DAMAGE else ArenaConfig.KICK_DAMAGE
        val damage = if (isBlocked) rawDamage * ArenaConfig.BLOCK_DAMAGE_MULTIPLIER else rawDamage
        val nextHp = (defender.hp - damage).coerceAtLeast(0f)

        val dir = if (attacker.facingRight) 1f else -1f
        val knockback = when {
            isBlocked -> 120f
            isKick -> 420f
            else -> 250f
        }

        val impactX = (attacker.x + defender.x) * 0.5f + dir * 12f
        val impactY = defender.y - (if (isKick) 78f else 98f)

        spawnImpactParticles(
            target = particles,
            x = impactX,
            y = impactY,
            isBlock = isBlocked,
            isP1Source = attacker.id == PlayerId.P1,
            count = if (isKick) 14 else 9
        )

        if (isBlocked) {
            onSound(SoundEffect.BLOCK_HIT)
            callouts.add(
                FloatingCallout(
                    text = "BLOCKED",
                    x = impactX,
                    y = impactY - 24f,
                    life = 0.55f,
                    maxLife = 0.55f,
                    isBlock = true
                )
            )
        } else {
            onSound(if (isKick) SoundEffect.KICK_HIT else SoundEffect.PUNCH_HIT)
            callouts.add(
                FloatingCallout(
                    text = if (isKick) "SMASH! -${damage.toInt()}" else "-${damage.toInt()}",
                    x = impactX,
                    y = impactY - 28f,
                    life = 0.65f,
                    maxLife = 0.65f
                )
            )
        }

        val nextDefender = defender.copy(
            hp = nextHp,
            vx = dir * knockback,
            vy = if (!isBlocked && isKick && defender.isGrounded) -210f else defender.vy,
            action = if (isBlocked) FighterAction.BLOCK else FighterAction.HITSTUN,
            actionTimer = if (isBlocked) defender.actionTimer else 0f,
            actionDuration = if (isBlocked) defender.actionDuration else ArenaConfig.HITSTUN_DURATION,
            flashTimer = if (isBlocked) 0.05f else 0.14f,
            blocksLanded = defender.blocksLanded + if (isBlocked) 1 else 0
        )

        val nextAttacker = attacker.copy(
            hasHitThisSwing = true,
            hitsLanded = attacker.hitsLanded + if (isBlocked) 0 else 1
        )

        return AttackResult(
            attacker = nextAttacker,
            defender = nextDefender,
            didConnect = true,
            shakeAmount = when {
                isBlocked -> 4f
                isKick -> 14f
                else -> 8f
            },
            hitStop = when {
                isBlocked -> 0.02f
                isKick -> 0.055f
                else -> 0.03f
            }
        )
    }

    private fun spawnImpactParticles(
        target: MutableList<HitParticle>,
        x: Float,
        y: Float,
        isBlock: Boolean,
        isP1Source: Boolean,
        count: Int
    ) {
        repeat(count) { i ->
            val angle = (i.toFloat() / count) * (2f * Math.PI.toFloat()) + Random.nextFloat() * 0.45f
            val speed = 160f + Random.nextFloat() * 340f
            target.add(
                HitParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 60f,
                    life = 0.28f + Random.nextFloat() * 0.16f,
                    maxLife = 0.44f,
                    size = 4f + Random.nextFloat() * 6f,
                    isBlockSpark = isBlock,
                    isPlayerOneSource = isP1Source
                )
            )
        }
    }

    private fun updateParticles(particles: List<HitParticle>, dt: Float): List<HitParticle> {
        if (particles.isEmpty()) return particles
        return particles.mapNotNull { p ->
            val remaining = p.life - dt
            if (remaining <= 0f) null
            else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                vy = p.vy + 780f * dt,
                life = remaining
            )
        }
    }

    private fun updateCallouts(callouts: List<FloatingCallout>, dt: Float): List<FloatingCallout> {
        if (callouts.isEmpty()) return callouts
        return callouts.mapNotNull { c ->
            val remaining = c.life - dt
            if (remaining <= 0f) null
            else c.copy(
                y = c.y - 52f * dt,
                life = remaining
            )
        }
    }
}
