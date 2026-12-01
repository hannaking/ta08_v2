package com.example.ta08_v2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.ta08_v2.DrawStroke
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.Composable

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val strokes = remember {
                mutableStateListOf<DrawStroke>()
            }

            var brushSize by remember {
                mutableStateOf(8f)
            }

            var brushColor by remember {
                mutableStateOf(Color.Black)
            }

            Column(
                modifier = Modifier.fillMaxSize()
            ) {

                ToolPanel(
                    brushSize = brushSize,
                    selectedColor = brushColor,

                    onBrushSizeChange = {
                        brushSize = it
                    },

                    onColorSelected = {
                        brushColor = it
                    },

                    onClearCanvas = {
                        strokes.clear()
                    }
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {

                    DrawingCanvas(
                        strokes = strokes,
                        brushColor = brushColor,
                        brushSize = brushSize
                    )
                }
            }
        }
    }
}


@Composable
fun ToolPanel(
    brushSize: Float,
    selectedColor: Color,
    onBrushSizeChange: (Float) -> Unit,
    onColorSelected: (Color) -> Unit,
    onClearCanvas: () -> Unit
) {

    val colors = listOf(
        Color.Black,
        Color.Red,
        Color.Blue,
        Color.Green,
        Color.Magenta
    )

    Column(
        modifier = Modifier.padding(12.dp)
    ) {

        Text("Brush Size")

        Slider(
            value = brushSize,
            onValueChange = onBrushSizeChange,
            valueRange = 2f..30f
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Brush Color")

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            colors.forEach { color ->

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable {
                            onColorSelected(color)
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onClearCanvas
        ) {
            Text("Clear Canvas")
        }
    }
}

@Composable
fun DrawingCanvas(
    strokes: MutableList<com.example.ta08_v2.DrawStroke>,
    brushColor: Color,
    brushSize: Float
) {

    val currentStroke = remember {
        mutableStateOf<DrawStroke?>(null)
    }
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(brushColor, brushSize) {

                detectDragGestures(
                    onDragStart = { offset ->

                        val stroke = DrawStroke(
                            points = mutableStateListOf(offset),
                            color = brushColor,
                            strokeWidth = brushSize
                        )

                        strokes.add(stroke)
                        currentStroke.value = stroke
                    },

                    onDrag = { change, _ ->

                        currentStroke.value?.points?.add(
                            change.position
                        )
                    }
                )
            }
    ) {

        strokes.forEach { stroke ->

            if (stroke.points.size > 1) {

                val path = Path()

                path.moveTo(
                    stroke.points[0].x,
                    stroke.points[0].y
                )

                for (i in 1 until stroke.points.size) {
                    path.lineTo(
                        stroke.points[i].x,
                        stroke.points[i].y
                    )
                }

                drawPath(
                    path = path,
                    color = stroke.color,
                    style = Stroke(
                        width = stroke.strokeWidth
                    )
                )
            }
        }
    }
}