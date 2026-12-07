package dev.cabr.batchplanner

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.max

class MainActivity : Activity() {
    private val cream = Color.rgb(247, 245, 239)
    private val ink = Color.rgb(20, 34, 47)
    private val muted = Color.rgb(73, 89, 102)
    private val green = Color.rgb(20, 107, 96)
    private val mint = Color.rgb(135, 227, 207)
    private val preferences by lazy { getSharedPreferences("batch_plan", MODE_PRIVATE) }

    private lateinit var plan: BatchPlan
    private lateinit var totals: TextView
    private lateinit var progress: ProgressBar
    private lateinit var reset: Button
    private val checkboxes = mutableMapOf<String, CheckBox>()
    private var resetting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        plan = BatchPlan(sampleTasks, preferences.getStringSet(COMPLETED, emptySet()).orEmpty())
        setContentView(buildScreen())
        renderProgress()
    }

    private fun buildScreen(): View {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(cream)
            clipToPadding = false
            setOnApplyWindowInsetsListener { view, insets ->
                if (Build.VERSION.SDK_INT >= 30) {
                    val safe = insets.getInsets(
                        WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                    )
                    view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
                } else {
                    @Suppress("DEPRECATION")
                    view.setPadding(
                        insets.systemWindowInsetLeft,
                        insets.systemWindowInsetTop,
                        insets.systemWindowInsetRight,
                        insets.systemWindowInsetBottom
                    )
                }
                insets
            }
        }
        val content = column(20)
        scroll.addView(content, android.widget.FrameLayout.LayoutParams(-1, -2))
        content.addView(card(ink, 22).apply {
            addView(copy("BAKERY WORKFLOW  /  DEMO", 12, mint, true).apply { letterSpacing = 0.12f })
            addSpaced(copy("Batch Planner", 31, Color.WHITE, true), 10)
            addSpaced(copy("Butter rolls · 12 pieces", 16, Color.rgb(204, 219, 229)), 5)
            totals = copy("", 15, Color.WHITE, true).apply {
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            }
            addSpaced(totals, 22)
            progress = ProgressBar(this@MainActivity, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100
                progressTintList = ColorStateList.valueOf(mint)
                progressBackgroundTintList = ColorStateList.valueOf(Color.rgb(67, 91, 105))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            addView(progress, LinearLayout.LayoutParams(-1, dp(13)).apply { topMargin = dp(8) })
        })

        content.addSpaced(copy("Production checklist", 21, ink, true), 23)
        for (task in plan.tasks) {
            val taskView = CheckBox(this).apply {
                text = "${task.title}\n${task.detail}"
                textSize = 16f
                setTextColor(ink)
                setPadding(dp(13), dp(9), dp(12), dp(9))
                compoundDrawablePadding = dp(12)
                minimumHeight = dp(64)
                gravity = Gravity.CENTER_VERTICAL
                background = tile(Color.WHITE, 16, Color.rgb(231, 232, 225))
                buttonTintList = ColorStateList.valueOf(green)
                isChecked = task.id in plan.completedIds
                setOnCheckedChangeListener { _, checked ->
                    if (!resetting) {
                        plan.setCompleted(task.id, checked)
                        persist()
                        renderProgress()
                    }
                }
            }
            checkboxes[task.id] = taskView
            content.addSpaced(taskView, 8)
        }
        reset = Button(this).apply {
            text = "Reset checklist"
            isAllCaps = false
            setTextColor(ink)
            setOnClickListener { confirmReset() }
        }
        content.addSpaced(reset, 12)
        content.addSpaced(copy("Progress is saved on this device.", 13, muted), 8)
        return scroll
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle("Start a new batch?")
            .setMessage("This clears the completed tasks for this sample batch.")
            .setNegativeButton("Keep progress", null)
            .setPositiveButton("Reset") { _, _ ->
                plan.reset()
                resetting = true
                checkboxes.values.forEach { it.isChecked = false }
                resetting = false
                persist()
                renderProgress()
            }
            .show()
    }

    private fun renderProgress() {
        val completed = plan.completedIds.size
        val total = plan.tasks.size
        totals.text = if (plan.remainingCount == 0) "Batch complete · $completed of $total tasks"
        else "$completed of $total tasks complete"
        progress.progress = plan.progressPercent
        reset.isEnabled = completed > 0
        reset.alpha = if (reset.isEnabled) 1f else 0.5f
    }

    private fun persist() {
        preferences.edit().putStringSet(COMPLETED, plan.completedIds.toSet()).apply()
    }

    private fun copy(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun column(padding: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val p = dp(padding)
        setPadding(p, p, p, p)
    }

    private fun LinearLayout.addSpaced(child: View, gap: Int) {
        addView(child, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(gap) })
    }

    private fun card(color: Int, radius: Int) = column(19).apply {
        background = tile(color, radius)
    }

    private fun tile(color: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        stroke?.let { setStroke(max(1, dp(1)), it) }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()

    private companion object {
        const val COMPLETED = "completed_ids"
    }
}
