package dora.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.annotation.ColorInt
import androidx.core.content.withStyledAttributes
import androidx.core.graphics.toColorInt
import dora.widget.stepview.R
import kotlin.math.max

/**
 * 步骤进度条控件。
 *
 * 支持两种显示样式：
 *
 * 1. NODE：节点 + 连线
 *
 *     1       2       3
 *     ●───────●───────○
 *
 * 2. BOX：矩形格子
 *
 *     ┌────┐  ┌────┐  ┌────┐
 *     │ 1  │  │ 2  │  │ 3  │
 *     └────┘  └────┘  └────┘
 *
 * currentStep 表示已经完成的步骤数量。
 *
 * 例如 totalStep = 3：
 *
 * currentStep = 0
 * ○ ○ ○
 *
 * currentStep = 1
 * ● ○ ○
 *
 * currentStep = 2
 * ● ● ○
 *
 * currentStep = 3
 * ● ● ●
 *
 * BOX 模式：
 *
 * currentStep = 2
 *
 * ┌────┐  ┌────┐  ┌────┐
 * │ 1  │  │ 2  │  │ 3  │
 * └────┘  └────┘  └────┘
 *
 * 前两个格子使用完成颜色，最后一个使用未完成颜色。
 */
class DoraStepView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    /**
     * 显示样式。
     */
    enum class Style {

        /**
         * 节点 + 连线。
         */
        NODE,

        /**
         * 矩形格子。
         */
        BOX
    }

    companion object {

        private const val DEFAULT_TOTAL_STEP = 3
        private const val DEFAULT_CURRENT_STEP = 0

        private const val DEFAULT_STEP_SPACING_DP = 4f
        private const val DEFAULT_STEP_HEIGHT_DP = 6f
        private const val DEFAULT_CORNER_RADIUS_DP = 3f

        private const val DEFAULT_NODE_RADIUS_DP = 5f
        private const val DEFAULT_NODE_LINE_WIDTH_DP = 2f
        private const val DEFAULT_NODE_NUMBER_SPACING_DP = 4f

        private const val DEFAULT_STEP_NUMBER_TEXT_SIZE_SP = 12f

        private const val DEFAULT_PROGRESS_COLOR = "#FF5722"
        private const val DEFAULT_UN_PROGRESS_COLOR = "#E0E0E0"

        private const val DEFAULT_PROGRESS_TEXT_COLOR = "#FFFFFF"
        private const val DEFAULT_UN_PROGRESS_TEXT_COLOR = "#999999"

        /**
         * NODE 样式。
         */
        const val STYLE_NODE = 0

        /**
         * BOX 样式。
         */
        const val STYLE_BOX = 1
    }

    /**
     * 总步骤数。
     */
    internal var totalStep: Int = DEFAULT_TOTAL_STEP
        set(value) {
            field = max(1, value)
            currentStep = currentStep.coerceIn(0, field)
            requestLayout()
            invalidate()
        }

    /**
     * 已完成步骤数。
     */
    internal var currentStep: Int = DEFAULT_CURRENT_STEP
        set(value) {
            field = value.coerceIn(0, totalStep)
            invalidate()
        }

    /**
     * 当前显示样式。
     */
    internal var style: Style = Style.BOX
        set(value) {
            field = value
            requestLayout()
            invalidate()
        }

    /**
     * 是否显示步骤数字。
     */
    internal var showStepNumber: Boolean = true
        set(value) {
            field = value
            requestLayout()
            invalidate()
        }

    /**
     * 已完成步骤颜色。
     */
    @ColorInt
    internal var progressColor: Int =
        DEFAULT_PROGRESS_COLOR.toColorInt()
        set(value) {
            field = value
            updatePaintColors()
            invalidate()
        }

    /**
     * 未完成步骤颜色。
     */
    @ColorInt
    internal var unProgressColor: Int =
        DEFAULT_UN_PROGRESS_COLOR.toColorInt()
        set(value) {
            field = value
            updatePaintColors()
            invalidate()
        }

    /**
     * 已完成步骤数字颜色。
     */
    @ColorInt
    internal var stepNumberProgressColor: Int =
        DEFAULT_PROGRESS_TEXT_COLOR.toColorInt()
        set(value) {
            field = value
            progressTextPaint.color = value
            invalidate()
        }

    /**
     * 未完成步骤数字颜色。
     */
    @ColorInt
    internal var stepNumberUnProgressColor: Int =
        DEFAULT_UN_PROGRESS_TEXT_COLOR.toColorInt()
        set(value) {
            field = value
            unProgressTextPaint.color = value
            invalidate()
        }

    /**
     * 每个步骤之间的间距。
     *
     * BOX：
     * 表示两个矩形之间的距离。
     *
     * NODE：
     * 表示两个节点中心之间的距离。
     */
    internal var stepSpacing: Float =
        dp(DEFAULT_STEP_SPACING_DP)
        set(value) {
            field = max(0f, value)
            requestLayout()
            invalidate()
        }

    /**
     * BOX 模式下矩形高度。
     */
    internal var stepHeight: Float =
        dp(DEFAULT_STEP_HEIGHT_DP)
        set(value) {
            field = max(0f, value)
            requestLayout()
            invalidate()
        }

    /**
     * BOX 模式下矩形圆角半径。
     */
    var cornerRadius: Float =
        dp(DEFAULT_CORNER_RADIUS_DP)
        set(value) {
            field = max(0f, value)
            invalidate()
        }

    /**
     * NODE 模式下节点半径。
     */
    var nodeRadius: Float =
        dp(DEFAULT_NODE_RADIUS_DP)
        set(value) {
            field = max(0f, value)
            requestLayout()
            invalidate()
        }

    /**
     * NODE 模式下连接线宽度。
     */
    var nodeLineWidth: Float =
        dp(DEFAULT_NODE_LINE_WIDTH_DP)
        set(value) {
            field = max(0f, value)
            nodeProgressPaint.strokeWidth = value
            nodeUnProgressPaint.strokeWidth = value
            invalidate()
        }

    /**
     * NODE 模式下数字与节点之间的距离。
     */
    var nodeNumberSpacing: Float =
        dp(DEFAULT_NODE_NUMBER_SPACING_DP)
        set(value) {
            field = max(0f, value)
            requestLayout()
            invalidate()
        }

    /**
     * 步骤数字文字大小。
     *
     * 单位：px。
     */
    var stepNumberTextSize: Float =
        sp(DEFAULT_STEP_NUMBER_TEXT_SIZE_SP)
        set(value) {
            field = max(0f, value)

            progressTextPaint.textSize = value
            unProgressTextPaint.textSize = value

            requestLayout()
            invalidate()
        }

    /**
     * 数字是否加粗。
     */
    internal var stepNumberBold: Boolean = false
        set(value) {
            field = value

            progressTextPaint.isFakeBoldText = value
            unProgressTextPaint.isFakeBoldText = value

            invalidate()
        }

    /**
     * 完成状态背景 Paint。
     */
    private val progressPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.FILL
        color = DEFAULT_PROGRESS_COLOR.toColorInt()
    }

    /**
     * 未完成状态背景 Paint。
     */
    private val unProgressPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.FILL
        color = DEFAULT_UN_PROGRESS_COLOR.toColorInt()
    }

    /**
     * 完成状态数字 Paint。
     */
    private val progressTextPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.FILL
        color = DEFAULT_PROGRESS_TEXT_COLOR.toColorInt()
        textSize = sp(DEFAULT_STEP_NUMBER_TEXT_SIZE_SP)
        textAlign = Paint.Align.CENTER
    }

    /**
     * 未完成状态数字 Paint。
     */
    private val unProgressTextPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.FILL
        color = DEFAULT_UN_PROGRESS_TEXT_COLOR.toColorInt()
        textSize = sp(DEFAULT_STEP_NUMBER_TEXT_SIZE_SP)
        textAlign = Paint.Align.CENTER
    }

    /**
     * NODE 模式完成状态连接线 Paint。
     */
    private val nodeProgressPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(DEFAULT_NODE_LINE_WIDTH_DP)
        strokeCap = Paint.Cap.ROUND
        color = DEFAULT_PROGRESS_COLOR.toColorInt()
    }

    /**
     * NODE 模式未完成状态连接线 Paint。
     */
    private val nodeUnProgressPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(DEFAULT_NODE_LINE_WIDTH_DP)
        strokeCap = Paint.Cap.ROUND
        color = DEFAULT_UN_PROGRESS_COLOR.toColorInt()
    }

    /**
     * NODE 模式完成节点 Paint。
     */
    private val nodeProgressFillPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.FILL
        color = DEFAULT_PROGRESS_COLOR.toColorInt()
    }

    /**
     * NODE 模式未完成节点 Paint。
     *
     * 使用 STROKE 绘制空心圆。
     */
    private val nodeUnProgressFillPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(DEFAULT_NODE_LINE_WIDTH_DP)
        color = DEFAULT_UN_PROGRESS_COLOR.toColorInt()
    }

    /**
     * BOX 绘制区域。
     */
    private val stepRect = RectF()

    init {
        loadAttributes(
            context,
            attrs,
            defStyleAttr
        )

        updatePaintColors()
        updatePaintProperties()
    }

    /**
     * 读取 XML 属性。
     */
    private fun loadAttributes(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int
    ) {
        context.withStyledAttributes(
            attrs,
            R.styleable.DoraStepView,
            defStyleAttr,
            0
        ) {

            totalStep = getInt(
                R.styleable.DoraStepView_dview_sv_totalStep,
                DEFAULT_TOTAL_STEP
            )

            currentStep = getInt(
                R.styleable.DoraStepView_dview_sv_currentStep,
                DEFAULT_CURRENT_STEP
            )

            style = when (
                getInt(
                    R.styleable.DoraStepView_dview_sv_style,
                    STYLE_BOX
                )
            ) {
                STYLE_NODE -> Style.NODE
                else -> Style.BOX
            }

            showStepNumber = getBoolean(
                R.styleable.DoraStepView_dview_sv_showStepNumber,
                true
            )

            progressColor = getColor(
                R.styleable.DoraStepView_dview_sv_progressColor,
                progressColor
            )

            unProgressColor = getColor(
                R.styleable.DoraStepView_dview_sv_unProgressColor,
                unProgressColor
            )

            stepNumberProgressColor = getColor(
                R.styleable.DoraStepView_dview_sv_stepNumberProgressColor,
                stepNumberProgressColor
            )

            stepNumberUnProgressColor = getColor(
                R.styleable.DoraStepView_dview_sv_stepNumberUnProgressColor,
                stepNumberUnProgressColor
            )

            stepSpacing = getDimension(
                R.styleable.DoraStepView_dview_sv_stepSpacing,
                stepSpacing
            )

            stepHeight = getDimension(
                R.styleable.DoraStepView_dview_sv_stepHeight,
                stepHeight
            )

            cornerRadius = getDimension(
                R.styleable.DoraStepView_dview_sv_cornerRadius,
                cornerRadius
            )

            nodeRadius = getDimension(
                R.styleable.DoraStepView_dview_sv_nodeRadius,
                nodeRadius
            )

            nodeLineWidth = getDimension(
                R.styleable.DoraStepView_dview_sv_nodeLineWidth,
                nodeLineWidth
            )

            nodeNumberSpacing = getDimension(
                R.styleable.DoraStepView_dview_sv_nodeNumberSpacing,
                nodeNumberSpacing
            )

            stepNumberTextSize = getDimension(
                R.styleable.DoraStepView_dview_sv_stepNumberTextSize,
                stepNumberTextSize
            )

            stepNumberBold = getBoolean(
                R.styleable.DoraStepView_dview_sv_stepNumberBold,
                false
            )
        }
    }

    override fun onMeasure(
        widthMeasureSpec: Int,
        heightMeasureSpec: Int
    ) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredWidth = dp(120f).toInt()

        val desiredHeight = when (style) {

            Style.BOX -> {
                if (showStepNumber) {
                    (
                            stepHeight +
                                    dp(4f)
                            ).toInt()
                } else {
                    stepHeight.toInt()
                }
            }

            Style.NODE -> {
                val nodeHeight = nodeRadius * 2f

                if (showStepNumber) {
                    (
                            stepNumberTextSize +
                                    nodeNumberSpacing +
                                    nodeHeight
                            ).toInt()
                } else {
                    nodeHeight.toInt()
                }
            }
        }

        val measuredWidth = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(
                desiredWidth,
                widthSize
            )

            else -> desiredWidth
        }

        val measuredHeight = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(
                desiredHeight,
                heightSize
            )

            else -> desiredHeight
        }

        setMeasuredDimension(
            resolveSize(
                measuredWidth,
                widthMeasureSpec
            ),
            resolveSize(
                measuredHeight,
                heightMeasureSpec
            )
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (totalStep <= 0) {
            return
        }

        when (style) {
            Style.NODE -> drawNodeStyle(canvas)
            Style.BOX -> drawBoxStyle(canvas)
        }
    }

    /**
     * 绘制 NODE 样式。
     *
     *     1       2       3
     *     ●───────●───────○
     */
    private fun drawNodeStyle(canvas: Canvas) {
        val contentLeft = paddingLeft.toFloat()
        val contentRight = (
                width - paddingRight
                ).toFloat()

        val contentWidth =
            contentRight - contentLeft

        if (contentWidth <= 0f) {
            return
        }

        val nodeDiameter = nodeRadius * 2f

        /*
         * 节点中心之间的距离。
         *
         * stepSpacing 表示节点之间的实际空白距离，
         * 所以中心距离 = 节点直径 + 间距。
         */
        val centerSpacing =
            nodeDiameter + stepSpacing

        val requiredWidth =
            if (totalStep == 1) {
                nodeDiameter
            } else {
                nodeDiameter +
                        centerSpacing *
                        (totalStep - 1)
            }

        /*
         * 如果控件宽度足够，则按照 stepSpacing 绘制；
         * 如果空间不足，则自动压缩节点间距，避免绘制到控件外部。
         */
        val actualCenterSpacing =
            if (totalStep <= 1) {
                0f
            } else {
                minOf(
                    centerSpacing,
                    (contentWidth - nodeDiameter) /
                            (totalStep - 1)
                )
            }

        val actualSpacing = max(
            0f,
            actualCenterSpacing - nodeDiameter
        )

        val actualWidth =
            if (totalStep == 1) {
                nodeDiameter
            } else {
                nodeDiameter +
                        actualCenterSpacing *
                        (totalStep - 1)
            }

        val startX =
            contentLeft +
                    (contentWidth - actualWidth) / 2f +
                    nodeRadius

        val centerY = if (showStepNumber) {
            paddingTop +
                    stepNumberTextSize +
                    nodeNumberSpacing +
                    nodeRadius
        } else {
            paddingTop + nodeRadius
        }

        /*
         * 绘制连接线。
         */
        for (index in 0 until totalStep - 1) {
            val startNodeX =
                startX +
                        actualCenterSpacing * index

            val endNodeX =
                startX +
                        actualCenterSpacing * (index + 1)

            /*
             * 当前线段只有在两端节点都已经完成时，
             * 才显示完成颜色。
             */
            val completed =
                index + 1 < currentStep

            val paint = if (completed) {
                nodeProgressPaint
            } else {
                nodeUnProgressPaint
            }

            canvas.drawLine(
                startNodeX,
                centerY,
                endNodeX,
                centerY,
                paint
            )
        }

        /*
         * 绘制节点和数字。
         */
        for (index in 0 until totalStep) {

            val x =
                startX +
                        actualCenterSpacing * index

            val completed =
                index < currentStep

            if (completed) {

                // 完成节点：实心圆。
                canvas.drawCircle(
                    x,
                    centerY,
                    nodeRadius,
                    nodeProgressFillPaint
                )

            } else {

                // 未完成节点：空心圆。
                canvas.drawCircle(
                    x,
                    centerY,
                    nodeRadius,
                    nodeUnProgressFillPaint
                )
            }

            if (showStepNumber) {

                val textPaint =
                    if (completed) {
                        progressTextPaint
                    } else {
                        unProgressTextPaint
                    }

                val number =
                    (index + 1).toString()

                val baseline =
                    centerY -
                            nodeRadius -
                            nodeNumberSpacing -
                            textPaint.descent()

                canvas.drawText(
                    number,
                    x,
                    baseline,
                    textPaint
                )
            }
        }
    }

    /**
     * 绘制 BOX 样式。
     *
     *     ┌────┐  ┌────┐  ┌────┐
     *     │ 1  │  │ 2  │  │ 3  │
     *     └────┘  └────┘  └────┘
     */
    private fun drawBoxStyle(canvas: Canvas) {
        val contentLeft =
            paddingLeft.toFloat()

        val contentRight =
            (width - paddingRight).toFloat()

        val contentTop =
            paddingTop.toFloat()

        val contentWidth =
            contentRight - contentLeft

        if (contentWidth <= 0f) {
            return
        }

        /*
         * 所有矩形之间的总间距。
         */
        val totalSpacing =
            stepSpacing * (totalStep - 1)

        /*
         * 根据控件可用宽度，
         * 自动计算每个矩形的宽度。
         */
        val stepWidth =
            (contentWidth - totalSpacing) /
                    totalStep

        if (stepWidth <= 0f) {
            return
        }

        val top = contentTop
        val bottom = top + stepHeight

        for (index in 0 until totalStep) {

            val left =
                contentLeft +
                        index *
                        (stepWidth + stepSpacing)

            val right =
                left + stepWidth

            stepRect.set(
                left,
                top,
                right,
                bottom
            )

            val completed =
                index < currentStep

            val backgroundPaint =
                if (completed) {
                    progressPaint
                } else {
                    unProgressPaint
                }

            /*
             * 绘制矩形。
             */
            canvas.drawRoundRect(
                stepRect,
                cornerRadius,
                cornerRadius,
                backgroundPaint
            )

            /*
             * 数字绘制在矩形内部。
             */
            if (showStepNumber) {

                val textPaint =
                    if (completed) {
                        progressTextPaint
                    } else {
                        unProgressTextPaint
                    }

                val number =
                    (index + 1).toString()

                val centerX =
                    stepRect.centerX()

                val centerY =
                    stepRect.centerY() -
                            (
                                    textPaint.ascent() +
                                            textPaint.descent()
                                    ) / 2f

                canvas.drawText(
                    number,
                    centerX,
                    centerY,
                    textPaint
                )
            }
        }
    }

    /**
     * 设置总步骤数。
     */
    fun setTotalStep(totalStep: Int) {
        this.totalStep = max(
            1,
            totalStep
        )
    }

    /**
     * 设置已完成步骤数。
     */
    fun setCurrentStep(currentStep: Int) {
        this.currentStep =
            currentStep.coerceIn(
                0,
                totalStep
            )
    }

    /**
     * 同时设置当前完成步骤和总步骤数。
     *
     * 例如：
     *
     * setProgress(2, 3)
     */
    fun setProgress(
        currentStep: Int,
        totalStep: Int
    ) {
        require(totalStep > 0) {
            "totalStep must be greater than 0!"
        }

        this.totalStep = totalStep
        this.currentStep =
            currentStep.coerceIn(
                0,
                totalStep
            )

        requestLayout()
        invalidate()
    }

    /**
     * 获取总步骤数。
     */
    fun getTotalStep(): Int {
        return totalStep
    }

    /**
     * 获取已完成步骤数。
     */
    fun getCurrentStep(): Int {
        return currentStep
    }

    /**
     * 设置显示样式。
     */
    fun setStyle(style: Style) {
        this.style = style
    }

    /**
     * 设置显示样式。
     *
     * @param style STYLE_NODE 或 STYLE_BOX
     */
    fun setStyle(style: Int) {
        this.style =
            if (style == STYLE_NODE) {
                Style.NODE
            } else {
                Style.BOX
            }
    }

    /**
     * 获取当前样式。
     */
    fun getStyle(): Style {
        return style
    }

    /**
     * 设置是否显示数字。
     */
    fun setShowStepNumber(show: Boolean) {
        showStepNumber = show
    }

    /**
     * 设置步骤之间的间距。
     *
     * 单位：px。
     */
    fun setStepSpacing(spacing: Float) {
        stepSpacing = spacing
    }

    /**
     * 设置步骤之间的间距。
     *
     * 单位：dp。
     */
    fun setStepSpacingDp(spacing: Float) {
        stepSpacing = dp(spacing)
    }

    /**
     * 获取步骤间距。
     *
     * 单位：px。
     */
    fun getStepSpacing(): Float {
        return stepSpacing
    }

    /**
     * 设置格子高度。
     *
     * 单位：px。
     */
    fun setStepHeight(height: Float) {
        stepHeight = height
    }

    /**
     * 设置格子高度。
     *
     * 单位：dp。
     */
    fun setStepHeightDp(height: Float) {
        stepHeight = dp(height)
    }

    /**
     * 获取格子高度。
     *
     * 单位：px。
     */
    fun getStepHeight(): Float {
        return stepHeight
    }

    /**
     * 设置完成颜色。
     */
    fun setProgressColor(
        @ColorInt color: Int
    ) {
        progressColor = color
    }

    /**
     * 设置未完成颜色。
     */
    fun setUnProgressColor(
        @ColorInt color: Int
    ) {
        unProgressColor = color
    }

    /**
     * 设置完成状态数字颜色。
     */
    fun setStepNumberProgressColor(
        @ColorInt color: Int
    ) {
        stepNumberProgressColor = color
    }

    /**
     * 设置未完成状态数字颜色。
     */
    fun setStepNumberUnProgressColor(
        @ColorInt color: Int
    ) {
        stepNumberUnProgressColor = color
    }

    /**
     * 设置数字文字大小。
     *
     * 单位：sp。
     */
    fun setStepNumberTextSizeSp(
        size: Float
    ) {
        stepNumberTextSize = sp(size)
    }

    /**
     * 设置数字是否加粗。
     */
    fun setStepNumberBold(
        bold: Boolean
    ) {
        stepNumberBold = bold
    }

    /**
     * 设置格子圆角。
     *
     * 单位：dp。
     */
    fun setCornerRadiusDp(
        radius: Float
    ) {
        cornerRadius = dp(radius)
    }

    /**
     * 设置节点半径。
     *
     * 单位：dp。
     */
    fun setNodeRadiusDp(
        radius: Float
    ) {
        nodeRadius = dp(radius)
    }

    /**
     * 设置节点连线宽度。
     *
     * 单位：dp。
     */
    fun setNodeLineWidthDp(
        width: Float
    ) {
        nodeLineWidth = dp(width)
    }

    /**
     * 设置数字与节点之间的距离。
     *
     * 单位：dp。
     */
    fun setNodeNumberSpacingDp(
        spacing: Float
    ) {
        nodeNumberSpacing = dp(spacing)
    }

    /**
     * 更新 Paint 颜色。
     */
    private fun updatePaintColors() {

        progressPaint.color =
            progressColor

        unProgressPaint.color =
            unProgressColor

        nodeProgressPaint.color =
            progressColor

        nodeUnProgressPaint.color =
            unProgressColor

        nodeProgressFillPaint.color =
            progressColor

        nodeUnProgressFillPaint.color =
            unProgressColor

        progressTextPaint.color =
            stepNumberProgressColor

        unProgressTextPaint.color =
            stepNumberUnProgressColor
    }

    /**
     * 更新 Paint 属性。
     */
    private fun updatePaintProperties() {

        nodeProgressPaint.strokeWidth =
            nodeLineWidth

        nodeUnProgressPaint.strokeWidth =
            nodeLineWidth

        nodeUnProgressFillPaint.strokeWidth =
            nodeLineWidth

        progressTextPaint.textSize =
            stepNumberTextSize

        unProgressTextPaint.textSize =
            stepNumberTextSize

        progressTextPaint.isFakeBoldText =
            stepNumberBold

        unProgressTextPaint.isFakeBoldText =
            stepNumberBold
    }

    /**
     * dp 转 px。
     */
    private fun dp(value: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            resources.displayMetrics
        )
    }

    /**
     * sp 转 px。
     */
    private fun sp(value: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            value,
            resources.displayMetrics
        )
    }
}