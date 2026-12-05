package com.example.puffinai.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val PuffinSettings: ImageVector
    get() {
        if (_settings != null) return _settings!!
        _settings = ImageVector.Builder(
            name = "puffin_settings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Center circle: cx=12 cy=12 r=3
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 12f)
                curveTo(15f, 13.66f, 13.66f, 15f, 12f, 15f)
                curveTo(10.34f, 15f, 9f, 13.66f, 9f, 12f)
                curveTo(9f, 10.34f, 10.34f, 9f, 12f, 9f)
                curveTo(13.66f, 9f, 15f, 10.34f, 15f, 12f)
                close()
            }
            // The gear outline — approximated with straight segments between
            // the SVG's key coordinates for simplicity and fidelity
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19.4f, 15f)
                curveTo(19.28f, 15.61f, 19.4f, 16.24f, 19.73f, 16.82f)
                lineTo(19.79f, 16.88f)
                curveTo(20.5f, 17.59f, 20.5f, 18.75f, 19.79f, 19.46f)
                curveTo(19.08f, 20.17f, 17.92f, 20.17f, 17.21f, 19.46f)
                lineTo(17.15f, 19.4f)
                curveTo(16.57f, 19.07f, 15.94f, 18.95f, 15.33f, 19.07f)
                curveTo(14.73f, 19.18f, 14.19f, 19.53f, 13.83f, 20.09f)
                lineTo(13.83f, 21f)
                curveTo(13.83f, 22.1f, 12.93f, 23f, 11.83f, 23f)
                curveTo(10.73f, 23f, 9.83f, 22.1f, 9.83f, 21f)
                lineTo(9.83f, 20.91f)
                curveTo(9.81f, 20.28f, 9.42f, 19.72f, 8.83f, 19.4f)
                curveTo(8.24f, 19.07f, 7.51f, 19.07f, 6.93f, 19.4f)
                lineTo(6.87f, 19.46f)
                curveTo(6.16f, 20.17f, 5f, 20.17f, 4.29f, 19.46f)
                curveTo(3.58f, 18.75f, 3.58f, 17.59f, 4.29f, 16.88f)
                lineTo(4.35f, 16.82f)
                curveTo(4.68f, 16.24f, 4.8f, 15.61f, 4.68f, 15f)
                curveTo(4.57f, 14.4f, 4.22f, 13.86f, 3.66f, 13.5f)
                lineTo(2.75f, 13.5f)
                curveTo(1.65f, 13.5f, 0.75f, 12.6f, 0.75f, 11.5f)
                curveTo(0.75f, 10.4f, 1.65f, 9.5f, 2.75f, 9.5f)
                lineTo(2.84f, 9.5f)
                curveTo(3.47f, 9.48f, 4.03f, 9.09f, 4.35f, 8.5f)
                curveTo(4.68f, 7.91f, 4.68f, 7.18f, 4.35f, 6.6f)
                lineTo(4.29f, 6.54f)
                curveTo(3.58f, 5.83f, 3.58f, 4.67f, 4.29f, 3.96f)
                curveTo(5f, 3.25f, 6.16f, 3.25f, 6.87f, 3.96f)
                lineTo(6.93f, 4.02f)
                curveTo(7.51f, 4.35f, 8.24f, 4.35f, 8.83f, 4.02f)
                curveTo(9.42f, 3.7f, 9.81f, 3.14f, 9.83f, 2.51f)
                lineTo(9.83f, 2f)
                curveTo(9.83f, 0.9f, 10.73f, 0f, 11.83f, 0f)
                curveTo(12.93f, 0f, 13.83f, 0.9f, 13.83f, 2f)
                lineTo(13.83f, 2.09f)
                curveTo(13.85f, 2.72f, 14.24f, 3.28f, 14.83f, 3.6f)
                curveTo(15.42f, 3.93f, 16.15f, 3.93f, 16.73f, 3.6f)
                lineTo(16.79f, 3.54f)
                curveTo(17.5f, 2.83f, 18.66f, 2.83f, 19.37f, 3.54f)
                curveTo(20.08f, 4.25f, 20.08f, 5.41f, 19.37f, 6.12f)
                lineTo(19.31f, 6.18f)
                curveTo(18.98f, 6.76f, 18.86f, 7.49f, 18.98f, 8.1f)
                curveTo(19.09f, 8.7f, 19.44f, 9.24f, 20f, 9.56f)
                lineTo(21f, 9.56f)
                curveTo(22.1f, 9.56f, 23f, 10.46f, 23f, 11.56f)
                curveTo(23f, 12.66f, 22.1f, 13.56f, 21f, 13.56f)
                lineTo(20.91f, 13.56f)
                curveTo(20.28f, 13.58f, 19.72f, 13.97f, 19.4f, 14.56f)
                close()
            }
        }.build()
        return _settings!!
    }

private var _settings: ImageVector? = null