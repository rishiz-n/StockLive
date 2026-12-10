package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rishiz.stocklive.presentation.theme.LocalAccent
import com.rishiz.stocklive.presentation.theme.LocalMotion
import com.rishiz.stocklive.presentation.theme.MotionSpec
import com.rishiz.stocklive.presentation.watchlist.PriceDirection
import com.rishiz.stocklive.presentation.watchlist.PriceSeries
import kotlin.math.exp
import kotlin.random.Random

private const val WINDOW_MS = 30_000f
private val TagStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum")

private class Ripple(val startMs: Long, val color: Color)

private class Particle(
    val startMs: Long,
    val color: Color,
    val vx: Float,
    val vy: Float,
    val lifeMs: Float,
    val radiusDp: Float,
)

/** Mutable per-chart scratch state. Only touched from the UI thread (effects + draw). */
private class ChartState {
    var ready = false
    var yMin = 0.0
    var yMax = 1.0
    var lastFrameMs = 0L
    var lastTickMs = 0L
    var lastTickColor = Color.White
    val ripples = ArrayList<Ripple>()
    val particles = ArrayList<Particle>()
    val line = Path()
    val fill = Path()
    var xs = FloatArray(512)
    var ys = FloatArray(512)
    var dash: PathEffect? = null
}

/**
 * A price chart that keeps moving between ticks: the x axis is wall-clock time, so the line
 * scrolls left continuously and always ends at "now". A frame loop updates one state read only
 * by the draw lambda, so this redraws at display rate without recomposing.
 *
 * The loop is driven by withFrameMillis, so it suspends on its own when the window is not
 * visible (app backgrounded) and costs nothing there.
 */
@Composable
fun LiveChart(
    series: PriceSeries,
    priceTag: String,
    symbol: String,
    tickId: Long,
    direction: PriceDirection,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAccent.current.accent
    val motion = LocalMotion.current
    val st = remember { ChartState() }
    val now = remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) withFrameMillis { now.longValue = System.currentTimeMillis() }
    }
    // A new symbol gets a fresh vertical range and no leftover bursts.
    LaunchedEffect(symbol) {
        st.ready = false
        st.ripples.clear()
        st.particles.clear()
    }
    // Every tick of the focused symbol: soft ring (and, in Lively, particles).
    LaunchedEffect(tickId) {
        if (direction == PriceDirection.NONE) return@LaunchedEffect
        val t = System.currentTimeMillis()
        val color = direction.color()
        st.lastTickMs = t
        st.lastTickColor = color
        st.ripples.add(Ripple(t, color))
        while (st.ripples.size > motion.rippleCount) st.ripples.removeAt(0)
        repeat(motion.particlesPerTick) {
            st.particles.add(
                Particle(
                    startMs = t,
                    color = color,
                    vx = -(25f + Random.nextFloat() * 55f),
                    vy = (if (direction == PriceDirection.UP) -1f else 1f) * (15f + Random.nextFloat() * 60f),
                    lifeMs = 700f + Random.nextFloat() * 500f,
                    radiusDp = 1.2f + Random.nextFloat() * 1.6f,
                ),
            )
        }
        while (st.particles.size > 60) st.particles.removeAt(0)
    }

    val measurer = rememberTextMeasurer()
    val tag = remember(priceTag) { measurer.measure(priceTag, TagStyle) }

    Spacer(
        modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                // Fade the oldest part of the line into the panel on the left edge.
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.Black),
                        startX = 0f,
                        endX = 56.dp.toPx(),
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
            .drawBehind { drawChart(now.longValue, series, st, accent, motion, tag) },
    )
}

private fun DrawScope.drawChart(
    t: Long,
    series: PriceSeries,
    st: ChartState,
    accent: Color,
    motion: MotionSpec,
    tag: TextLayoutResult,
) {
    val n = series.size
    if (n == 0) return
    val w = size.width
    val h = size.height
    val padR = 64.dp.toPx()
    val padT = 14.dp.toPx()
    val padB = 12.dp.toPx()
    val cw = w - padR
    val headX = cw
    val last = series.prices[n - 1]

    // Vertical range, eased so the chart glides instead of jumping when new extremes arrive.
    var mn = last
    var mx = last
    for (i in 0 until n) {
        if (t - series.times[i] <= WINDOW_MS + 2_000) {
            val p = series.prices[i]
            if (p < mn) mn = p
            if (p > mx) mx = p
        }
    }
    val pad = if (mx > mn) (mx - mn) * 0.2 else last * 0.0005
    mn -= pad
    mx += pad
    val dt = (t - st.lastFrameMs).coerceIn(0L, 100L)
    st.lastFrameMs = t
    if (!st.ready) {
        st.yMin = mn; st.yMax = mx; st.ready = true
    } else {
        val k = 1.0 - exp(-dt / 300.0)
        st.yMin += (mn - st.yMin) * k
        st.yMax += (mx - st.yMax) * k
    }
    val span = (st.yMax - st.yMin).takeIf { it > 0.0 } ?: 1.0
    val plotH = h - padT - padB

    // Visible points + the live head at "now".
    if (st.xs.size < n + 1) {
        st.xs = FloatArray(n + 64)
        st.ys = FloatArray(n + 64)
    }
    var m = 0
    for (i in 0 until n) {
        val time = series.times[i]
        if (t - time <= WINDOW_MS + 2_000) {
            st.xs[m] = cw - (t - time) / WINDOW_MS * cw
            st.ys[m] = padT + plotH * (1f - ((series.prices[i] - st.yMin) / span).toFloat())
            m++
        }
    }
    st.xs[m] = headX
    st.ys[m] = padT + plotH * (1f - ((last - st.yMin) / span).toFloat())
    m++
    val headY = st.ys[m - 1]
    val headC = Offset(headX, headY)

    // Grid: three fixed rows, plus vertical lines that scroll with time.
    val grid = Color.White.copy(alpha = 0.045f)
    val hair = 1.dp.toPx()
    for (i in 1..3) {
        val y = padT + plotH * i / 4f
        drawLine(grid, Offset(0f, y), Offset(cw, y), hair)
    }
    val step = cw / (WINDOW_MS / 5_000f)
    var gx = cw - (t % 5_000L) / 5_000f * step
    while (gx > 0f) {
        drawLine(grid, Offset(gx, padT), Offset(gx, h - padB), hair)
        gx -= step
    }

    clipRect(0f, 0f, w, h) {
        if (m >= 2) {
            st.line.reset()
            st.line.catmullRom(st.xs, st.ys, m)
            st.fill.reset()
            st.fill.addPath(st.line)
            st.fill.lineTo(headX, h)
            st.fill.lineTo(st.xs[0], h)
            st.fill.close()
            drawPath(
                st.fill,
                Brush.verticalGradient(listOf(accent.copy(alpha = 0.2f), Color.Transparent), startY = padT, endY = h),
            )
            // Neon glow = a few wide, faint strokes under the line (works on every API level).
            for (pass in motion.glow) {
                drawPath(
                    st.line,
                    accent.copy(alpha = pass.alpha),
                    style = Stroke(pass.widthDp.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
            drawPath(
                st.line,
                accent.copy(alpha = motion.lineAlpha),
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawPath(
                st.line,
                Color.White.copy(alpha = motion.coreAlpha),
                style = Stroke(0.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }

    // Dotted guide from the head to the price tag.
    val dash = st.dash ?: PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx())).also { st.dash = it }
    drawLine(accent.copy(alpha = 0.22f), headC, Offset(w - 58.dp.toPx(), headY), hair, pathEffect = dash)

    // Idle breathing ring.
    val breath = (t % 2_000L) / 2_000f
    drawCircle(
        accent.copy(alpha = motion.idleRingAlpha * (1f - breath)),
        radius = (4f + breath * 12f).dp.toPx(),
        center = headC,
        style = Stroke(1.2.dp.toPx()),
    )

    // Tick rings: ease-out expansion, fading as they grow.
    st.ripples.removeAll { t - it.startMs >= motion.rippleMs }
    for (r in st.ripples) {
        val k = (t - r.startMs).toFloat() / motion.rippleMs
        val eased = 1f - (1f - k) * (1f - k) * (1f - k)
        drawCircle(
            r.color.copy(alpha = (1f - k) * motion.rippleAlpha),
            radius = (5f + eased * motion.rippleRadiusDp).dp.toPx(),
            center = headC,
            style = Stroke(1.4.dp.toPx()),
        )
    }

    // Lively only: sparks drifting off the head.
    if (st.particles.isNotEmpty()) {
        st.particles.removeAll { t - it.startMs >= it.lifeMs }
        for (p in st.particles) {
            val age = t - p.startMs
            val s = age / 1_000f
            drawCircle(
                p.color.copy(alpha = (1f - age / p.lifeMs) * 0.9f),
                radius = p.radiusDp.dp.toPx(),
                center = Offset(headX + p.vx.dp.toPx() * s, headY + p.vy.dp.toPx() * s),
            )
        }
    }

    // Live head: tints toward the tick colour briefly.
    val hot = t - st.lastTickMs < motion.headHotMs
    val headColor = if (hot) st.lastTickColor else Color.White
    drawCircle(headColor.copy(alpha = 0.28f), radius = 8.dp.toPx(), center = headC)
    drawCircle(headColor, radius = (if (hot) 4.2f else 3.6f).dp.toPx(), center = headC)

    // Price tag riding the live price.
    val tagW = tag.size.width + 12.dp.toPx()
    val tagH = 18.dp.toPx()
    val tagY = headY.coerceIn(tagH / 2f + 1f, h - tagH / 2f - 1f)
    val tagTopLeft = Offset(w - tagW - 1f, tagY - tagH / 2f)
    drawRoundRect(accent.copy(alpha = 0.13f), tagTopLeft, Size(tagW, tagH), CornerRadius(6.dp.toPx()))
    drawRoundRect(
        accent.copy(alpha = 0.45f), tagTopLeft, Size(tagW, tagH), CornerRadius(6.dp.toPx()),
        style = Stroke(1.dp.toPx()),
    )
    drawText(tag, color = accent, topLeft = Offset(tagTopLeft.x + 6.dp.toPx(), tagY - tag.size.height / 2f))
}
