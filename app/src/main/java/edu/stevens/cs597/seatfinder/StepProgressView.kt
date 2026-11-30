package edu.stevens.cs597.seatfinder

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

// Horizontal step tracker

class StepProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var labels: List<String> = listOf("Preferences", "Buildings", "Matches", "Floor map", "Directions")
        set(value) { field = value; updateDescription(); requestLayout(); invalidate() }

    var currentStep: Int = 1
        set(value) { field = value.coerceIn(1, labels.size); updateDescription(); invalidate() }

    private val density = resources.displayMetrics.density
    private val radius = 11f * density
    private val strokeW = 2f * density
    private val gap = 6f * density

    private val activeColor = ContextCompat.getColor(context, R.color.light_blue_600)
    private val inactiveColor = ContextCompat.getColor(context, R.color.gray_400)
    private val labelInactive = ContextCompat.getColor(context, R.color.gray_600)
    private val white = ContextCompat.getColor(context, R.color.white)

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = strokeW
    }
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = strokeW }
    private val check = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = strokeW
        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND; color = white
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 11f * resources.displayMetrics.scaledDensity
    }

    init {
        attrs?.let {
            val a = context.obtainStyledAttributes(it, R.styleable.StepProgressView)
            currentStep = a.getInt(R.styleable.StepProgressView_currentStep, 1)
            a.recycle()
        }
        updateDescription()
    }

    private fun updateDescription() {
        // Screen readers announce e.g. "Step 3 of 5: Matches"
        contentDescription = "Step $currentStep of ${labels.size}: ${labels[currentStep - 1]}"
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val textH = text.fontMetrics.let { it.descent - it.ascent }
        val h = (paddingTop + 2 * radius + gap + textH + paddingBottom + strokeW).toInt()
        setMeasuredDimension(resolveSize(suggestedMinimumWidth, widthSpec), h)
    }

    override fun onDraw(canvas: Canvas) {
        val n = labels.size
        val colW = (width - paddingLeft - paddingRight).toFloat() / n
        val cy = paddingTop + radius + strokeW / 2

        for (i in 0 until n) {
            val step = i + 1
            val cx = paddingLeft + colW * (i + 0.5f)

            // connector to the NEXT circle (blue if that step has been reached)
            if (i < n - 1) {
                line.color = if (step < currentStep) activeColor else inactiveColor
                canvas.drawLine(cx + radius, cy, cx + colW - radius, cy, line)
            }

            when {
                step < currentStep -> {            // completed: filled blue + check
                    fill.color = activeColor
                    canvas.drawCircle(cx, cy, radius, fill)
                    val p = Path().apply {
                        moveTo(cx - radius * 0.40f, cy)
                        lineTo(cx - radius * 0.10f, cy + radius * 0.30f)
                        lineTo(cx + radius * 0.45f, cy - radius * 0.30f)
                    }
                    canvas.drawPath(p, check)
                }
                step == currentStep -> {           // current: ring + dot
                    stroke.color = activeColor
                    canvas.drawCircle(cx, cy, radius, stroke)
                    fill.color = activeColor
                    canvas.drawCircle(cx, cy, radius * 0.28f, fill)
                }
                else -> {                          // upcoming: gray ring
                    stroke.color = inactiveColor
                    canvas.drawCircle(cx, cy, radius, stroke)
                }
            }

            text.color = if (step <= currentStep) activeColor else labelInactive
            text.typeface = if (step == currentStep) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            canvas.drawText(labels[i], cx, cy + radius + gap - text.fontMetrics.ascent, text)
        }
    }
}
