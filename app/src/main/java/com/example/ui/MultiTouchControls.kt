package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.FighterInput
import com.example.game.PlayerId
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.CyanShield
import com.example.ui.theme.P1Blue
import com.example.ui.theme.P1BlueBright
import com.example.ui.theme.P2Red
import com.example.ui.theme.P2RedBright

private enum class PadButton {
    LEFT,
    RIGHT,
    JUMP,
    PUNCH,
    KICK,
    BLOCK
}

@Composable
fun DualTouchControlsOverlay(
    onP1Input: (FighterInput) -> Unit,
    onP2Input: (FighterInput) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        PlayerTouchPad(
            player = PlayerId.P1,
            accentColor = P1Blue,
            highlightColor = P1BlueBright,
            onInputChanged = onP1Input,
            modifier = Modifier.align(Alignment.BottomStart)
        )

        PlayerTouchPad(
            player = PlayerId.P2,
            accentColor = P2Red,
            highlightColor = P2RedBright,
            onInputChanged = onP2Input,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Composable
private fun PlayerTouchPad(
    player: PlayerId,
    accentColor: Color,
    highlightColor: Color,
    onInputChanged: (FighterInput) -> Unit,
    modifier: Modifier = Modifier
) {
    var padCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val buttonBounds = remember { mutableStateMapOf<PadButton, Rect>() }
    var activeInput by remember { mutableStateOf(FighterInput()) }

    val prefix = if (player == PlayerId.P1) "p1" else "p2"

    fun updateBounds(button: PadButton, coords: LayoutCoordinates) {
        val parent = padCoords ?: return
        if (parent.isAttached && coords.isAttached) {
            buttonBounds[button] = parent.localBoundingBoxOf(coords, clipBounds = false)
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { padCoords = it }
            .pointerInput(player) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        var left = false
                        var right = false
                        var jump = false
                        var punch = false
                        var kick = false
                        var block = false

                        for (change in event.changes) {
                            if (change.pressed) {
                                val pos = change.position
                                for ((btn, rect) in buttonBounds) {
                                    // Slightly generous hit padding around each arcade button
                                    val expanded = rect.inflate(8f)
                                    if (expanded.contains(pos)) {
                                        when (btn) {
                                            PadButton.LEFT -> left = true
                                            PadButton.RIGHT -> right = true
                                            PadButton.JUMP -> jump = true
                                            PadButton.PUNCH -> punch = true
                                            PadButton.KICK -> kick = true
                                            PadButton.BLOCK -> block = true
                                        }
                                    }
                                }
                                change.consume()
                            }
                        }

                        val next = FighterInput(
                            left = left,
                            right = right,
                            jump = jump,
                            punch = punch,
                            kick = kick,
                            block = block
                        )
                        if (next != activeInput) {
                            activeInput = next
                            onInputChanged(next)
                        }
                    }
                }
            }
    ) {
        if (player == PlayerId.P1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                MovementCluster(
                    prefix = prefix,
                    isP1 = true,
                    accentColor = accentColor,
                    highlightColor = highlightColor,
                    activeInput = activeInput,
                    onBounds = ::updateBounds
                )
                ActionCluster(
                    prefix = prefix,
                    isP1 = true,
                    accentColor = accentColor,
                    highlightColor = highlightColor,
                    activeInput = activeInput,
                    onBounds = ::updateBounds
                )
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                ActionCluster(
                    prefix = prefix,
                    isP1 = false,
                    accentColor = accentColor,
                    highlightColor = highlightColor,
                    activeInput = activeInput,
                    onBounds = ::updateBounds
                )
                MovementCluster(
                    prefix = prefix,
                    isP1 = false,
                    accentColor = accentColor,
                    highlightColor = highlightColor,
                    activeInput = activeInput,
                    onBounds = ::updateBounds
                )
            }
        }
    }
}

@Composable
private fun MovementCluster(
    prefix: String,
    isP1: Boolean,
    accentColor: Color,
    highlightColor: Color,
    activeInput: FighterInput,
    onBounds: (PadButton, LayoutCoordinates) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ArcadePadButton(
            icon = Icons.Rounded.ArrowUpward,
            label = "JUMP",
            contentDesc = stringResource(if (isP1) R.string.cd_p1_jump else R.string.cd_p2_jump),
            testTag = "${prefix}_btn_jump",
            pressed = activeInput.jump,
            baseColor = accentColor,
            activeColor = highlightColor,
            isCircular = true,
            modifier = Modifier
                .size(50.dp)
                .onGloballyPositioned { onBounds(PadButton.JUMP, it) }
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcadePadButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                label = null,
                contentDesc = stringResource(if (isP1) R.string.cd_p1_left else R.string.cd_p2_left),
                testTag = "${prefix}_btn_left",
                pressed = activeInput.left,
                baseColor = accentColor,
                activeColor = highlightColor,
                isCircular = false,
                modifier = Modifier
                    .size(54.dp)
                    .onGloballyPositioned { onBounds(PadButton.LEFT, it) }
            )
            ArcadePadButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                label = null,
                contentDesc = stringResource(if (isP1) R.string.cd_p1_right else R.string.cd_p2_right),
                testTag = "${prefix}_btn_right",
                pressed = activeInput.right,
                baseColor = accentColor,
                activeColor = highlightColor,
                isCircular = false,
                modifier = Modifier
                    .size(54.dp)
                    .onGloballyPositioned { onBounds(PadButton.RIGHT, it) }
            )
        }
    }
}

@Composable
private fun ActionCluster(
    prefix: String,
    isP1: Boolean,
    accentColor: Color,
    highlightColor: Color,
    activeInput: FighterInput,
    onBounds: (PadButton, LayoutCoordinates) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ArcadePadButton(
            icon = Icons.Rounded.Shield,
            label = "BLK",
            contentDesc = stringResource(if (isP1) R.string.cd_p1_block else R.string.cd_p2_block),
            testTag = "${prefix}_btn_block",
            pressed = activeInput.block,
            baseColor = CyanShield,
            activeColor = CyanShield,
            isCircular = true,
            modifier = Modifier
                .size(50.dp)
                .onGloballyPositioned { onBounds(PadButton.BLOCK, it) }
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcadePadButton(
                icon = Icons.Rounded.SportsMma,
                label = "PUNCH",
                contentDesc = stringResource(if (isP1) R.string.cd_p1_punch else R.string.cd_p2_punch),
                testTag = "${prefix}_btn_punch",
                pressed = activeInput.punch,
                baseColor = accentColor,
                activeColor = highlightColor,
                isCircular = true,
                modifier = Modifier
                    .size(56.dp)
                    .onGloballyPositioned { onBounds(PadButton.PUNCH, it) }
            )
            ArcadePadButton(
                icon = Icons.Rounded.Bolt,
                label = "KICK",
                contentDesc = stringResource(if (isP1) R.string.cd_p1_kick else R.string.cd_p2_kick),
                testTag = "${prefix}_btn_kick",
                pressed = activeInput.kick,
                baseColor = ArcadeGold,
                activeColor = ArcadeGold,
                isCircular = true,
                modifier = Modifier
                    .size(56.dp)
                    .onGloballyPositioned { onBounds(PadButton.KICK, it) }
            )
        }
    }
}

@Composable
private fun ArcadePadButton(
    icon: ImageVector,
    label: String?,
    contentDesc: String,
    testTag: String,
    pressed: Boolean,
    baseColor: Color,
    activeColor: Color,
    isCircular: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = if (isCircular) CircleShape else RoundedCornerShape(14.dp)
    val bgAlpha = if (pressed) 0.58f else 0.22f
    val borderAlpha = if (pressed) 0.95f else 0.55f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background((if (pressed) activeColor else baseColor).copy(alpha = bgAlpha))
            .border(
                width = if (pressed) 2.5.dp else 1.5.dp,
                color = (if (pressed) Color.White else baseColor).copy(alpha = borderAlpha),
                shape = shape
            )
            .testTag(testTag)
            .semantics { this.contentDescription = contentDesc }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = if (pressed) 1f else 0.9f),
                modifier = Modifier.size(if (label == null) 26.dp else 20.dp)
            )
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 9.sp),
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}
