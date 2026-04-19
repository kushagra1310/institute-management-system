package com.ims.app.ui.components

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.zIndex

internal class DragDropState {
    var isDragging by mutableStateOf(false)
    var dragPosition by mutableStateOf(Offset.Zero)
    var dragOffset by mutableStateOf(Offset.Zero)
    var draggedItem by mutableStateOf<Any?>(null)
    
    // Bounds tracking
    var rootBounds by mutableStateOf(Rect.Zero)
    
    // List of registered targets and their local bounds
    val dropTargets = mutableMapOf<Int, DropTargetInfo>()

    fun registerDropTarget(key: Int, info: DropTargetInfo) {
        dropTargets[key] = info
    }

    fun unregisterDropTarget(key: Int) {
        dropTargets.remove(key)
    }
}

internal data class DropTargetInfo(
    val bounds: Rect,
    val onDropped: (Any?) -> Unit
)

internal val LocalDragDropState = compositionLocalOf { DragDropState() }

@Composable
fun DragDropContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val state = remember { DragDropState() }
    CompositionLocalProvider(
        LocalDragDropState provides state
    ) {
        Box(modifier = modifier.onGloballyPositioned {
            state.rootBounds = it.boundsInWindow()
        }) {
            content()
        }
    }
}

@Composable
fun <T> DragTarget(
    dataToDrop: T,
    modifier: Modifier = Modifier,
    content: @Composable (() -> Unit)
) {
    var currentPosition by remember { mutableStateOf(Offset.Zero) }
    val state = LocalDragDropState.current
    var isCurrentDragSource by remember { mutableStateOf(false) }

    Box(modifier = modifier
        .onGloballyPositioned {
            currentPosition = it.localToWindow(Offset.Zero)
        }
        .pointerInput(Unit) {
            detectDragGesturesAfterLongPress(
                onDragStart = { offset ->
                    state.isDragging = true
                    state.dragPosition = currentPosition + offset
                    state.draggedItem = dataToDrop
                    isCurrentDragSource = true
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    state.dragOffset += Offset(dragAmount.x, dragAmount.y)
                },
                onDragEnd = {
                    val dropPos = state.dragPosition + state.dragOffset
                    // Find target
                    val matchedTarget = state.dropTargets.values.firstOrNull { it.bounds.contains(dropPos) }
                    matchedTarget?.onDropped?.invoke(state.draggedItem)

                    state.isDragging = false
                    state.dragOffset = Offset.Zero
                    state.draggedItem = null
                    isCurrentDragSource = false
                },
                onDragCancel = {
                    state.isDragging = false
                    state.dragOffset = Offset.Zero
                    state.draggedItem = null
                    isCurrentDragSource = false
                }
            )
        }
    ) {
        if (isCurrentDragSource) {
            Box(Modifier
                .zIndex(100f)
                .graphicsLayer {
                    translationX = state.dragOffset.x
                    translationY = state.dragOffset.y
                    alpha = 0.8f
                    scaleX = 1.05f
                    scaleY = 1.05f
                }
            ) {
                content()
            }
        } else {
            content()
        }
    }
}

@Composable
fun <T> DropTarget(
    key: Int,
    modifier: Modifier = Modifier,
    onDropped: (T) -> Unit,
    content: @Composable (isHovering: Boolean) -> Unit
) {
    val state = LocalDragDropState.current
    var isHovering by remember { mutableStateOf(false) }
    
    // Update hovering status dynamically if currently dragging
    if (state.isDragging) {
        val dropPos = state.dragPosition + state.dragOffset
        val targetInfo = state.dropTargets[key]
        isHovering = targetInfo?.bounds?.contains(dropPos) == true
    } else {
        isHovering = false
    }

    Box(
        modifier = modifier.onGloballyPositioned { layoutCoordinates ->
            val bounds = layoutCoordinates.boundsInWindow()
            state.registerDropTarget(key, DropTargetInfo(bounds) { item ->
                @Suppress("UNCHECKED_CAST")
                onDropped(item as T)
            })
        }
    ) {
        content(isHovering)
    }

    DisposableEffect(key) {
        onDispose {
            state.unregisterDropTarget(key)
        }
    }
}
