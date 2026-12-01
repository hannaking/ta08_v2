package com.example.ta08_v2

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class DrawStroke(
    val points: SnapshotStateList<Offset>,
    val color: Color,
    val strokeWidth: Float
)
