package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGoldBright
import com.example.ui.theme.ArenaDeepNight
import com.example.ui.theme.CyanShield
import com.example.ui.theme.P1Blue
import com.example.ui.theme.P1BlueBright
import com.example.ui.theme.P2Red
import com.example.ui.theme.P2RedBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ArenaCanvas(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    val calloutPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, android.graphics.Color.BLACK)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Uniform scale to fit 1200x640 logical arena inside full screen
        val scaleX = w / ArenaConfig.ARENA_WIDTH
        val scaleY = h / ArenaConfig.ARENA_HEIGHT
        val scale = minOf(scaleX, scaleY)

        val offsetX = (w - ArenaConfig.ARENA_WIDTH * scale) * 0.5f
        val offsetY = (h - ArenaConfig.ARENA_HEIGHT * scale) * 0.5f

        val shakeX = if (gameState.screenShake > 0.2f) {
            (Random.nextFloat() * 2f - 1f) * gameState.screenShake * scale
        } else 0f
        val shakeY = if (gameState.screenShake > 0.2f) {
            (Random.nextFloat() * 2f - 1f) * gameState.screenShake * 0.7f * scale
        } else 0f

        // Full-bleed atmospheric sky & arena backdrop
        drawFullBleedBackdrop(w, h, offsetY + ArenaConfig.GROUND_Y * scale)

        withTransform({
            translate(left = offsetX + shakeX, top = offsetY + shakeY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawArenaFloorAndWalls()
            drawFighterShadow(gameState.p1)
            drawFighterShadow(gameState.p2)

            // Draw non-attacking fighter behind attacking fighter for crisp overlapping limbs
            if (gameState.p1.action == FighterAction.PUNCH || gameState.p1.action == FighterAction.KICK) {
                drawStickFighter(gameState.p2)
                drawStickFighter(gameState.p1)
            } else {
                drawStickFighter(gameState.p1)
                drawStickFighter(gameState.p2)
            }

            drawParticles(gameState.particles)
            drawCallouts(gameState.callouts, calloutPaint)
        }
    }
}

private fun DrawScope.drawFullBleedBackdrop(w: Float, h: Float, groundScreenY: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF050811),
                Color(0xFF0C1428),
                Color(0xFF131D36),
                ArenaDeepNight
            )
        ),
        size = Size(w, h)
    )

    // Distant arena moon / spotlight halo
    val haloCenter = Offset(w * 0.5f, groundScreenY * 0.42f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x303B82F6),
                Color(0x18EF4444),
                Color.Transparent
            ),
            center = haloCenter,
            radius = h * 0.52f
        ),
        radius = h * 0.52f,
        center = haloCenter
    )

    // Rooftop / Dojo skyline silhouettes
    val skylineColor = Color(0xFF0A101E)
    val buildingSpecs = floatArrayOf(
        0.02f, 0.08f, 0.24f,
        0.11f, 0.06f, 0.34f,
        0.18f, 0.09f, 0.20f,
        0.29f, 0.07f, 0.28f,
        0.65f, 0.08f, 0.26f,
        0.74f, 0.09f, 0.36f,
        0.84f, 0.07f, 0.22f,
        0.92f, 0.07f, 0.30f
    )
    for (i in buildingSpecs.indices step 3) {
        val bx = buildingSpecs[i] * w
        val bw = buildingSpecs[i + 1] * w
        val bh = buildingSpecs[i + 2] * h
        drawRect(
            color = skylineColor,
            topLeft = Offset(bx, groundScreenY - bh),
            size = Size(bw, bh + (h - groundScreenY).coerceAtLeast(0f))
        )
    }

    // Subtle diagonal spotlight beams
    val beamLeft = Path().apply {
        moveTo(w * 0.20f, 0f)
        lineTo(w * 0.30f, 0f)
        lineTo(w * 0.48f, groundScreenY)
        lineTo(w * 0.14f, groundScreenY)
        close()
    }
    drawPath(beamLeft, color = Color(0x0B60A5FA))

    val beamRight = Path().apply {
        moveTo(w * 0.70f, 0f)
        lineTo(w * 0.80f, 0f)
        lineTo(w * 0.86f, groundScreenY)
        lineTo(w * 0.52f, groundScreenY)
        close()
    }
    drawPath(beamRight, color = Color(0x0BF87171))

    // Lower mat base extending to screen bottom
    if (groundScreenY < h) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF10192D), Color(0xFF060911)),
                startY = groundScreenY,
                endY = h
            ),
            topLeft = Offset(0f, groundScreenY),
            size = Size(w, h - groundScreenY)
        )
    }
}

private fun DrawScope.drawArenaFloorAndWalls() {
    val floorY = ArenaConfig.GROUND_Y

    // Glowing arena boundary pillars (subtle neon corner posts)
    drawLine(
        color = P1Blue.copy(alpha = 0.35f),
        start = Offset(ArenaConfig.LEFT_WALL - 24f, floorY - 220f),
        end = Offset(ArenaConfig.LEFT_WALL - 24f, floorY),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = P2Red.copy(alpha = 0.35f),
        start = Offset(ArenaConfig.RIGHT_WALL + 24f, floorY - 220f),
        end = Offset(ArenaConfig.RIGHT_WALL + 24f, floorY),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )

    // Perspective mat grid lines below floor
    for (i in -6..6) {
        val topX = ArenaConfig.ARENA_WIDTH * 0.5f + i * 95f
        val botX = ArenaConfig.ARENA_WIDTH * 0.5f + i * 145f
        drawLine(
            color = Color(0x22475569),
            start = Offset(topX, floorY),
            end = Offset(botX, ArenaConfig.ARENA_HEIGHT + 30f),
            strokeWidth = 1.5f
        )
    }

    // Center dojo ring line
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                P1BlueBright.copy(alpha = 0.65f),
                ArcadeGold.copy(alpha = 0.75f),
                P2RedBright.copy(alpha = 0.65f),
                Color.Transparent
            )
        ),
        start = Offset(20f, floorY),
        end = Offset(ArenaConfig.ARENA_WIDTH - 20f, floorY),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawFighterShadow(fighter: FighterState) {
    val heightAboveGround = (ArenaConfig.GROUND_Y - fighter.y).coerceAtLeast(0f)
    val shadowScale = (1f - heightAboveGround / 360f).coerceIn(0.35f, 1f)
    val rx = 38f * shadowScale
    val ry = 9f * shadowScale
    drawOval(
        color = Color(0x66000000),
        topLeft = Offset(fighter.x - rx, ArenaConfig.GROUND_Y - ry * 0.4f),
        size = Size(rx * 2f, ry * 2f)
    )
}

private fun DrawScope.drawStickFighter(fighter: FighterState) {
    val dir = if (fighter.facingRight) 1f else -1f
    val isFlash = fighter.flashTimer > 0f
    val mainColor = when {
        isFlash -> Color.White
        fighter.id == PlayerId.P1 -> P1BlueBright
        else -> P2RedBright
    }
    val glowColor = when {
        isFlash -> Color.White.copy(alpha = 0.55f)
        fighter.id == PlayerId.P1 -> P1Blue.copy(alpha = 0.34f)
        else -> P2Red.copy(alpha = 0.34f)
    }
    val headbandColor = if (fighter.id == PlayerId.P1) CyanShield else ArcadeGoldBright

    // KO collapsed pose
    if (fighter.action == FighterAction.KO) {
        val collapseT = (fighter.actionTimer / 0.35f).coerceIn(0f, 1f)
        val angleDeg = -dir * 86f * collapseT
        withTransform({
            rotate(degrees = angleDeg, pivot = Offset(fighter.x, fighter.y - 10f))
        }) {
            drawSkeleton(
                hip = Offset(fighter.x, fighter.y - 54f),
                shoulder = Offset(fighter.x - dir * 6f, fighter.y - 98f),
                head = Offset(fighter.x - dir * 8f, fighter.y - 122f),
                leftHand = Offset(fighter.x + dir * 24f, fighter.y - 76f),
                rightHand = Offset(fighter.x - dir * 26f, fighter.y - 80f),
                leftFoot = Offset(fighter.x - dir * 18f, fighter.y - 4f),
                rightFoot = Offset(fighter.x + dir * 22f, fighter.y - 6f),
                elbowL = Offset(fighter.x + dir * 10f, fighter.y - 86f),
                elbowR = Offset(fighter.x - dir * 16f, fighter.y - 90f),
                kneeL = Offset(fighter.x - dir * 12f, fighter.y - 28f),
                kneeR = Offset(fighter.x + dir * 14f, fighter.y - 30f),
                mainColor = mainColor,
                glowColor = glowColor,
                headbandColor = headbandColor,
                dir = dir,
                animTime = fighter.animTime
            )
        }
        return
    }

    val footY = fighter.y
    val bob = when (fighter.action) {
        FighterAction.IDLE -> sin(fighter.animTime * 5.2f) * 3.5f
        FighterAction.WALK -> kotlin.math.abs(sin(fighter.walkCycle)) * -5f
        FighterAction.BLOCK -> 6f
        else -> 0f
    }

    val torsoLean = when (fighter.action) {
        FighterAction.WALK -> dir * 9f
        FighterAction.PUNCH -> dir * 16f * sin(fighter.attackProgress * PI.toFloat())
        FighterAction.KICK -> -dir * 18f * sin(fighter.attackProgress * PI.toFloat())
        FighterAction.HITSTUN -> -dir * 18f
        FighterAction.BLOCK -> -dir * 5f
        else -> dir * 4f
    }

    val hip = Offset(fighter.x, footY - 56f + bob)
    val shoulder = Offset(fighter.x + torsoLean, footY - 104f + bob)
    val head = Offset(shoulder.x + torsoLean * 0.25f, shoulder.y - 24f)

    // Legs
    val stride = if (fighter.action == FighterAction.WALK) sin(fighter.walkCycle) * 26f else 0f
    val kneeLiftL = if (fighter.action == FighterAction.WALK) (cos(fighter.walkCycle) * 10f).coerceAtMost(0f) else 0f
    val kneeLiftR = if (fighter.action == FighterAction.WALK) (-cos(fighter.walkCycle) * 10f).coerceAtMost(0f) else 0f

    var kneeL = Offset(hip.x - dir * 14f + stride * 0.5f, footY - 28f + kneeLiftL)
    var footL = Offset(hip.x - dir * 22f + stride, footY)
    var kneeR = Offset(hip.x + dir * 16f - stride * 0.5f, footY - 28f + kneeLiftR)
    var footR = Offset(hip.x + dir * 22f - stride, footY)

    if (!fighter.isGrounded) {
        kneeL = Offset(hip.x - dir * 18f, hip.y + 20f)
        footL = Offset(hip.x - dir * 24f, hip.y + 42f)
        kneeR = Offset(hip.x + dir * 22f, hip.y + 14f)
        footR = Offset(hip.x + dir * 14f, hip.y + 38f)
    }

    // Arms default fighting guard
    var elbowL = Offset(shoulder.x - dir * 12f, shoulder.y + 20f)
    var handL = Offset(shoulder.x + dir * 16f, shoulder.y + 8f)
    var elbowR = Offset(shoulder.x + dir * 12f, shoulder.y + 18f)
    var handR = Offset(shoulder.x + dir * 28f, shoulder.y + 2f)

    when (fighter.action) {
        FighterAction.WALK -> {
            val armSwing = sin(fighter.walkCycle) * 16f
            handL = Offset(shoulder.x + dir * 12f - armSwing, shoulder.y + 14f)
            handR = Offset(shoulder.x + dir * 22f + armSwing, shoulder.y + 10f)
        }

        FighterAction.BLOCK -> {
            elbowL = Offset(shoulder.x + dir * 14f, shoulder.y + 16f)
            handL = Offset(shoulder.x + dir * 24f, shoulder.y - 10f)
            elbowR = Offset(shoulder.x + dir * 18f, shoulder.y + 12f)
            handR = Offset(shoulder.x + dir * 28f, shoulder.y - 6f)
        }

        FighterAction.HITSTUN -> {
            elbowL = Offset(shoulder.x - dir * 18f, shoulder.y + 12f)
            handL = Offset(shoulder.x - dir * 30f, shoulder.y - 4f)
            elbowR = Offset(shoulder.x + dir * 8f, shoulder.y + 22f)
            handR = Offset(shoulder.x + dir * 12f, shoulder.y + 38f)
        }

        FighterAction.PUNCH -> {
            val ext = sin(fighter.attackProgress * PI.toFloat()).coerceIn(0f, 1f)
            if (fighter.punchVariant == 0) {
                elbowR = Offset(shoulder.x + dir * (18f + 28f * ext), shoulder.y + 4f)
                handR = Offset(shoulder.x + dir * (30f + 56f * ext), shoulder.y - 2f)
                elbowL = Offset(shoulder.x - dir * 14f, shoulder.y + 16f)
                handL = Offset(shoulder.x - dir * 2f, shoulder.y + 4f)
            } else {
                elbowL = Offset(shoulder.x + dir * (16f + 30f * ext), shoulder.y + 2f)
                handL = Offset(shoulder.x + dir * (28f + 58f * ext), shoulder.y - 6f)
                elbowR = Offset(shoulder.x - dir * 12f, shoulder.y + 18f)
                handR = Offset(shoulder.x + dir * 6f, shoulder.y + 6f)
            }

            // Motion trail arc on active punch
            if (ext > 0.35f) {
                val activeHand = if (fighter.punchVariant == 0) handR else handL
                drawLine(
                    color = mainColor.copy(alpha = 0.55f * ext),
                    start = Offset(shoulder.x + dir * 14f, activeHand.y),
                    end = Offset(activeHand.x + dir * 10f, activeHand.y),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )
            }
        }

        FighterAction.KICK -> {
            val ext = sin(fighter.attackProgress * PI.toFloat()).coerceIn(0f, 1f)
            kneeR = Offset(hip.x + dir * (22f + 26f * ext), hip.y - 16f * ext)
            footR = Offset(hip.x + dir * (28f + 72f * ext), hip.y - 34f * ext)
            kneeL = Offset(hip.x - dir * 12f, footY - 28f)
            footL = Offset(hip.x - dir * 16f, footY)

            elbowL = Offset(shoulder.x - dir * 18f, shoulder.y + 14f)
            handL = Offset(shoulder.x - dir * 32f, shoulder.y + 2f)
            elbowR = Offset(shoulder.x + dir * 10f, shoulder.y + 20f)
            handR = Offset(shoulder.x + dir * 22f, shoulder.y + 14f)

            if (ext > 0.35f) {
                drawArc(
                    color = mainColor.copy(alpha = 0.55f * ext),
                    startAngle = if (dir > 0) -45f else 135f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(hip.x - 86f, hip.y - 72f),
                    size = Size(172f, 130f),
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
            }
        }

        else -> Unit
    }

    drawSkeleton(
        hip = hip,
        shoulder = shoulder,
        head = head,
        leftHand = handL,
        rightHand = handR,
        leftFoot = footL,
        rightFoot = footR,
        elbowL = elbowL,
        elbowR = elbowR,
        kneeL = kneeL,
        kneeR = kneeR,
        mainColor = mainColor,
        glowColor = glowColor,
        headbandColor = headbandColor,
        dir = dir,
        animTime = fighter.animTime
    )

    // Energy block shield arc
    if (fighter.action == FighterAction.BLOCK) {
        val shieldRectTopLeft = Offset(fighter.x + dir * 8f - 48f, shoulder.y - 32f)
        drawArc(
            color = CyanShield.copy(alpha = 0.85f),
            startAngle = if (dir > 0) -65f else 115f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = shieldRectTopLeft,
            size = Size(96f, 136f),
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
        drawArc(
            color = CyanShield.copy(alpha = 0.25f),
            startAngle = if (dir > 0) -65f else 115f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = shieldRectTopLeft,
            size = Size(96f, 136f),
            style = Stroke(width = 16f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawSkeleton(
    hip: Offset,
    shoulder: Offset,
    head: Offset,
    leftHand: Offset,
    rightHand: Offset,
    leftFoot: Offset,
    rightFoot: Offset,
    elbowL: Offset,
    elbowR: Offset,
    kneeL: Offset,
    kneeR: Offset,
    mainColor: Color,
    glowColor: Color,
    headbandColor: Color,
    dir: Float,
    animTime: Float
) {
    fun limb(a: Offset, b: Offset, width: Float) {
        drawLine(color = glowColor, start = a, end = b, strokeWidth = width + 8f, cap = StrokeCap.Round)
        drawLine(color = mainColor, start = a, end = b, strokeWidth = width, cap = StrokeCap.Round)
    }

    // Back limbs
    limb(hip, kneeL, 8.5f)
    limb(kneeL, leftFoot, 8f)
    limb(shoulder, elbowL, 7.5f)
    limb(elbowL, leftHand, 7f)

    // Torso
    limb(hip, shoulder, 10f)

    // Front limbs
    limb(hip, kneeR, 8.5f)
    limb(kneeR, rightFoot, 8f)
    limb(shoulder, elbowR, 7.5f)
    limb(elbowR, rightHand, 7f)

    // Fists accent
    drawCircle(color = mainColor, radius = 6.5f, center = leftHand)
    drawCircle(color = mainColor, radius = 6.5f, center = rightHand)

    // Head glow & outline
    drawCircle(color = glowColor, radius = 21f, center = head)
    drawCircle(color = Color(0xFF0A101E), radius = 16f, center = head)
    drawCircle(color = mainColor, radius = 16f, center = head, style = Stroke(width = 4.5f))

    // Flowing martial-arts headband + trailing ribbon
    val bandY = head.y - 5f
    drawLine(
        color = headbandColor,
        start = Offset(head.x - 14f, bandY),
        end = Offset(head.x + 14f, bandY),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round
    )
    val wave1 = sin(animTime * 9f) * 5f
    val wave2 = cos(animTime * 7f) * 7f
    val tailPath = Path().apply {
        moveTo(head.x - dir * 14f, bandY)
        quadraticTo(
            head.x - dir * 26f, bandY + wave1,
            head.x - dir * 38f, bandY + 6f + wave2
        )
    }
    drawPath(
        path = tailPath,
        color = headbandColor,
        style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawParticles(particles: List<HitParticle>) {
    for (p in particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        val color = when {
            p.isBlockSpark -> CyanShield.copy(alpha = alpha)
            p.isPlayerOneSource -> ArcadeGoldBright.copy(alpha = alpha)
            else -> Color(0xFFFF8A4C).copy(alpha = alpha)
        }
        drawCircle(
            color = color,
            radius = p.size * alpha,
            center = Offset(p.x, p.y)
        )
    }
}

private fun DrawScope.drawCallouts(
    callouts: List<FloatingCallout>,
    paint: Paint
) {
    for (c in callouts) {
        val alpha = ((c.life / c.maxLife) * 255).toInt().coerceIn(0, 255)
        paint.textSize = if (c.isKo) 44f else 24f
        paint.color = when {
            c.isBlock -> android.graphics.Color.argb(alpha, 34, 211, 238)
            else -> android.graphics.Color.argb(alpha, 251, 191, 36)
        }
        drawContext.canvas.nativeCanvas.drawText(c.text, c.x, c.y, paint)
    }
}
