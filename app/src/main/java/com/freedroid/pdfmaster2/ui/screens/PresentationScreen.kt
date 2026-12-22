package com.freedroid.pdfmaster2.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import com.freedroid.pdfmaster2.data.model.PresentationState
import com.freedroid.pdfmaster2.data.prefs.PageTransition
import com.freedroid.pdfmaster2.ui.components.LaserPointerOverlay
import com.freedroid.pdfmaster2.ui.components.PresentationControlsOverlay
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.PureBlack

@Composable
fun PresentationScreen(
    state: PresentationState,
    pageTransition: PageTransition,
    onNextPage: () -> Unit,
    onPrevPage: () -> Unit,
    onJumpToPage: (Int) -> Unit,
    onToggleControls: () -> Unit,
    onToggleBlackout: () -> Unit,
    onToggleWhiteout: () -> Unit,
    onToggleInvert: () -> Unit,
    onToggleLaser: () -> Unit,
    onLaserMoved: (Float, Float) -> Unit,
    onLaserDeactivated: () -> Unit,
    onExitPresentation: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Invert ColorMatrix: inverts RGB components for night viewing
    val invertColorMatrix = ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .pointerInput(state.isLaserActive) {
                if (!state.isLaserActive) {
                    detectTapGestures(
                        onTap = { offset ->
                            val width = size.width
                            when {
                                offset.x < width * 0.25f -> onPrevPage()
                                offset.x > width * 0.75f -> onNextPage()
                                else -> onToggleControls()
                            }
                        }
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Slide Content with Optional Transition
        if (state.currentBitmap != null && !state.currentBitmap.isRecycled) {
            val bitmap = state.currentBitmap
            if (pageTransition == PageTransition.SUBTLE_FADE) {
                AnimatedContent(
                    targetState = state.currentPage,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith
                            fadeOut(animationSpec = tween(220))
                    },
                    label = "slide_transition"
                ) { _ ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Slide ${state.currentPage + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        colorFilter = if (state.isInverted) ColorFilter.colorMatrix(invertColorMatrix) else null
                    )
                }
            } else {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Slide ${state.currentPage + 1}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    colorFilter = if (state.isInverted) ColorFilter.colorMatrix(invertColorMatrix) else null
                )
            }
        } else if (state.isLoading) {
            CircularProgressIndicator(
                color = EmeraldPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Stage Blackout Screen
        if (state.isBlackout) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureBlack)
            )
        }

        // Stage Whiteout Screen
        if (state.isWhiteout) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        }

        // Laser Pointer Layer
        if (state.isLaserActive) {
            LaserPointerOverlay(
                isActive = true,
                onLaserMoved = onLaserMoved,
                onLaserDeactivated = onLaserDeactivated
            )
        }

        // Presentation Floating HUD
        PresentationControlsOverlay(
            isVisible = state.areControlsVisible,
            currentPage = state.currentPage,
            pageCount = state.pageCount,
            elapsedSeconds = state.sessionElapsedSeconds,
            isBlackout = state.isBlackout,
            isWhiteout = state.isWhiteout,
            isInverted = state.isInverted,
            isLaserActive = state.isLaserActive,
            onPrevPage = onPrevPage,
            onNextPage = onNextPage,
            onPageSelected = onJumpToPage,
            onToggleBlackout = onToggleBlackout,
            onToggleWhiteout = onToggleWhiteout,
            onToggleInvert = onToggleInvert,
            onToggleLaser = onToggleLaser,
            onExitPresentation = onExitPresentation
        )
    }
}
