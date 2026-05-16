package com.vidyavahini.app.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.vidyavahini.app.data.model.Stop

/**
 * Custom view that draws a horizontal route line showing bus stops and current position.
 *
 * Visual layout:
 *   ●─────●─────●─────◉─────○─────○
 *   S1    S2    S3    Bus   S5    S6
 *   (completed stops are green, current is orange, pending are gray)
 */
class RouteLineView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var stops: List<Stop> = emptyList()
    private var currentStopIndex: Int = -1 // Index of the bus's last known position
    private var userStopIndex: Int = -1    // Index of the user's home stop

    // Paints
    private val linePaintInactive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A3654")
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val linePaintActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00C853")
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val stopPaintCompleted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00C853")
        style = Paint.Style.FILL
    }

    private val stopPaintPending = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5E6A82")
        style = Paint.Style.FILL
    }

    private val stopPaintCurrent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B35")
        style = Paint.Style.FILL
    }

    private val stopPaintUser = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40C4FF")
        style = Paint.Style.FILL
    }

    private val busPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B35")
        style = Paint.Style.FILL
    }

    private val busGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40FF6B35")
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9BA4B8")
        textSize = 28f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }

    private val labelBusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B35")
        textSize = 26f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val labelUserPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40C4FF")
        textSize = 26f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    /**
     * Set the route data for this view.
     * @param routeStops List of stops
     * @param busStopIndex Index of the bus's current/last known stop (-1 for unknown)
     * @param userHomeStopIndex Index of the user's home stop (-1 for unknown)
     */
    fun setRouteData(routeStops: List<Stop>, busStopIndex: Int, userHomeStopIndex: Int) {
        stops = routeStops
        currentStopIndex = busStopIndex
        userStopIndex = userHomeStopIndex
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (stops.isEmpty()) return

        val padding = 48f
        val lineY = height * 0.42f
        val startX = padding
        val endX = width - padding
        val totalWidth = endX - startX

        val stopCount = stops.size
        if (stopCount < 2) return

        val spacing = totalWidth / (stopCount - 1)

        // Draw lines between stops
        for (i in 0 until stopCount - 1) {
            val x1 = startX + i * spacing
            val x2 = startX + (i + 1) * spacing

            val paint = if (currentStopIndex >= 0 && i < currentStopIndex) {
                linePaintActive
            } else {
                linePaintInactive
            }

            canvas.drawLine(x1, lineY, x2, lineY, paint)
        }

        // Draw stops
        for (i in 0 until stopCount) {
            val cx = startX + i * spacing

            val dotRadius: Float
            val dotPaint: Paint

            when {
                i == currentStopIndex -> {
                    // Current bus position — draw glow + large dot
                    canvas.drawCircle(cx, lineY, 20f, busGlowPaint)
                    dotRadius = 14f
                    dotPaint = stopPaintCurrent
                }
                i == userStopIndex -> {
                    dotRadius = 12f
                    dotPaint = stopPaintUser
                }
                currentStopIndex >= 0 && i < currentStopIndex -> {
                    dotRadius = 8f
                    dotPaint = stopPaintCompleted
                }
                else -> {
                    dotRadius = 8f
                    dotPaint = stopPaintPending
                }
            }

            canvas.drawCircle(cx, lineY, dotRadius, dotPaint)

            // Draw stop name below
            val stopName = if (stops[i].name.length > 10) {
                stops[i].name.substring(0, 9) + "…"
            } else {
                stops[i].name
            }
            canvas.drawText(stopName, cx, lineY + 35f, textPaint)

            // Draw labels for bus and user stops
            if (i == currentStopIndex) {
                canvas.drawText("🚌", cx, lineY - 25f, labelBusPaint)
            }
            if (i == userStopIndex && i != currentStopIndex) {
                canvas.drawText("📍 You", cx, lineY - 22f, labelUserPaint)
            }
        }
    }
}
