package com.example.puffinai.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val Sparkle: ImageVector
    get() {
        if (_sparkle != null) {
            return _sparkle!!
        }
        _sparkle =
            ImageVector.Builder(
                name = "sparkle",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    // Vertical line: 12,3 -> 12,7
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(12f, 3f)
                        verticalLineTo(7f)
                    }
                    // Vertical line: 12,17 -> 12,21
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(12f, 17f)
                        verticalLineTo(21f)
                    }
                    // Horizontal line: 3,12 -> 7,12
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(3f, 12f)
                        horizontalLineTo(7f)
                    }
                    // Horizontal line: 17,12 -> 21,12
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(17f, 12f)
                        horizontalLineTo(21f)
                    }
                    // Diagonal: 5.6,5.6 -> 8.4,8.4
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(5.6f, 5.6f)
                        lineTo(8.4f, 8.4f)
                    }
                    // Diagonal: 15.6,15.6 -> 18.4,18.4
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(15.6f, 15.6f)
                        lineTo(18.4f, 18.4f)
                    }
                    // Diagonal: 18.4,5.6 -> 15.6,8.4
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(18.4f, 5.6f)
                        lineTo(15.6f, 8.4f)
                    }
                    // Diagonal: 8.4,15.6 -> 5.6,18.4
                    path(
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = 1.8f,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    ) {
                        moveTo(8.4f, 15.6f)
                        lineTo(5.6f, 18.4f)
                    }
                }
                .build()
        return _sparkle!!
    }

private var _sparkle: ImageVector? = null