package com.liang.myskiing

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.Log
import kotlin.math.min

class Player {
    companion object {
        private const val TAG = "SkiingGame.Player"
    }
    
    // 初始化状态标记
    var isInitialized = false
        private set
    // 玩家位置和尺寸
    var x = 200f
    var y = 400f
    private val width = 60f
    private val height = 80f
    
    // 玩家状态
    var isJumping = false
    var isCrouching = false
    var isFrontFlipping = false
    var isBackFlipping = false
    
    // 物理属性
    private var velocityY = 0f
    private val jumpPower = -15f
    private val gravity = 0.5f
    private val moveSpeed = 8f
    
    // 动画相关
    private var animationFrame = 0
    private var animationCounter = 0
    private val animationSpeed = 3
    
    // 玩家颜色
    private val normalColor = Color.rgb(50, 100, 200) // 蓝色滑雪服
    private val crouchColor = Color.rgb(40, 80, 160) // 下蹲时颜色稍深
    private val jumpColor = Color.rgb(60, 120, 220) // 跳跃时颜色稍亮
    
    init {
        try {
            Log.d(TAG, "Player initializing...")
            // 验证初始值
            if (width <= 0 || height <= 0) {
                throw IllegalArgumentException("Invalid player dimensions: width=$width, height=$height")
            }
            isInitialized = true
            Log.d(TAG, "Player initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Player", e)
            throw e
        }
    }
    
    fun reset() {
        x = 200f
        y = 400f
        isJumping = false
        isCrouching = false
        isFrontFlipping = false
        isBackFlipping = false
        velocityY = 0f
        animationFrame = 0
        animationCounter = 0
    }
    
    fun update() {
        try {
            if (!isInitialized) {
                Log.w(TAG, "Player not initialized, skipping update")
                return
            }
            
            // 处理跳跃物理
            if (isJumping) {
                y += velocityY
                velocityY += gravity
                
                // 落地检测
                if (y >= 400f) {
                    y = 400f
                    isJumping = false
                    velocityY = 0f
                    isFrontFlipping = false
                    isBackFlipping = false
                }
            }
            
            // 更新动画帧
            animationCounter++
            if (animationCounter >= animationSpeed) {
                animationCounter = 0
                animationFrame = (animationFrame + 1) % 4
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in Player.update()", e)
            // 重置玩家状态以避免进一步错误
            reset()
        }
    }
    
    fun moveLeft() {
        x -= moveSpeed
        // 确保玩家不会移出屏幕左侧
        if (x < 50) x = 50f
    }
    
    fun moveRight(screenWidth: Float) {
        x += moveSpeed
        // 确保玩家不会移出屏幕右侧
        if (x > screenWidth - width - 50) x = screenWidth - width - 50
    }
    
    fun moveUp() {
        if (!isJumping) {
            y -= moveSpeed
            // 确保玩家不会移出屏幕上方
            if (y < 100) y = 100f
        }
    }
    
    fun moveDown() {
        if (!isJumping) {
            y += moveSpeed
            // 确保玩家不会移出屏幕下方
            if (y > 500) y = 500f
        }
    }
    
    fun jump() {
        if (!isJumping) {
            isJumping = true
            velocityY = jumpPower
        }
    }
    
    fun crouch() {
        if (!isJumping) {
            isCrouching = true
        }
    }
    
    fun standUp() {
        isCrouching = false
    }
    
    fun frontFlip() {
        if (isJumping && !isFrontFlipping && !isBackFlipping) {
            isFrontFlipping = true
        }
    }
    
    fun backFlip() {
        if (isJumping && !isFrontFlipping && !isBackFlipping) {
            isBackFlipping = true
        }
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        try {
            if (!isInitialized) {
                Log.w(TAG, "Player not initialized, skipping draw")
                return
            }
            
            if (canvas == null || paint == null) {
                Log.w(TAG, "Invalid canvas or paint object")
                return
            }
            
            // 根据状态设置颜色
            when {
                isCrouching -> paint.color = crouchColor
                isJumping -> paint.color = jumpColor
                else -> paint.color = normalColor
            }
            
            // 根据状态绘制不同形状的玩家
            when {
                isCrouching -> drawCrouchingPlayer(canvas, paint)
                isJumping && isFrontFlipping -> drawFrontFlippingPlayer(canvas, paint)
                isJumping && isBackFlipping -> drawBackFlippingPlayer(canvas, paint)
                isJumping -> drawJumpingPlayer(canvas, paint)
                else -> drawNormalPlayer(canvas, paint)
            }
            
            // 绘制滑雪板
            drawSnowboard(canvas, paint)
        } catch (e: Exception) {
            Log.e(TAG, "Error in Player.draw()", e)
        }
    }
    
    private fun drawNormalPlayer(canvas: Canvas, paint: Paint) {
        // 绘制身体
        val bodyHeight = height * 0.6f
        val bodyWidth = width * 0.5f
        val bodyLeft = x + (width - bodyWidth) / 2
        val bodyTop = y
        canvas.drawRect(bodyLeft, bodyTop, bodyLeft + bodyWidth, bodyTop + bodyHeight, paint)
        
        // 绘制头部
        val headRadius = width * 0.2f
        val headCenterX = x + width / 2
        val headCenterY = y - headRadius
        canvas.drawCircle(headCenterX, headCenterY, headRadius, paint)
        
        // 绘制手臂（简单线条）
        paint.strokeWidth = 5f
        canvas.drawLine(bodyLeft, bodyTop + 10f, bodyLeft - 10f, bodyTop + 30f, paint)
        canvas.drawLine(bodyLeft + bodyWidth, bodyTop + 10f, bodyLeft + bodyWidth + 10f, bodyTop + 30f, paint)
        paint.strokeWidth = 0f
    }
    
    private fun drawCrouchingPlayer(canvas: Canvas, paint: Paint) {
        // 下蹲时身体更低更宽
        val bodyHeight = height * 0.4f
        val bodyWidth = width * 0.7f
        val bodyLeft = x + (width - bodyWidth) / 2
        val bodyTop = y + height * 0.2f
        canvas.drawRect(bodyLeft, bodyTop, bodyLeft + bodyWidth, bodyTop + bodyHeight, paint)
        
        // 绘制头部（部分隐藏在身体后）
        val headRadius = width * 0.15f
        val headCenterX = x + width / 2
        val headCenterY = bodyTop - headRadius / 2
        canvas.drawCircle(headCenterX, headCenterY, headRadius, paint)
    }
    
    private fun drawJumpingPlayer(canvas: Canvas, paint: Paint) {
        // 跳跃时身体稍微伸展
        val bodyHeight = height * 0.7f
        val bodyWidth = width * 0.4f
        val bodyLeft = x + (width - bodyWidth) / 2
        val bodyTop = y
        canvas.drawRect(bodyLeft, bodyTop, bodyLeft + bodyWidth, bodyTop + bodyHeight, paint)
        
        // 绘制头部
        val headRadius = width * 0.2f
        val headCenterX = x + width / 2
        val headCenterY = y - headRadius
        canvas.drawCircle(headCenterX, headCenterY, headRadius, paint)
        
        // 绘制伸展的手臂
        paint.strokeWidth = 5f
        canvas.drawLine(bodyLeft, bodyTop + 10f, bodyLeft - 15f, bodyTop - 5f, paint)
        canvas.drawLine(bodyLeft + bodyWidth, bodyTop + 10f, bodyLeft + bodyWidth + 15f, bodyTop - 5f, paint)
        paint.strokeWidth = 0f
    }
    
    private fun drawFrontFlippingPlayer(canvas: Canvas, paint: Paint) {
        // 前滚翻动画 - 使用旋转的椭圆表示
        val rotation = (animationFrame * 90) % 360
        canvas.save()
        canvas.rotate(rotation.toFloat(), x + width/2, y + height/2)
        
        // 绘制旋转的身体
        val bodyHeight = height * 0.6f
        val bodyWidth = width * 0.8f
        val bodyLeft = x + (width - bodyWidth) / 2
        val bodyTop = y + (height - bodyHeight) / 2
        canvas.drawOval(bodyLeft, bodyTop, bodyLeft + bodyWidth, bodyTop + bodyHeight, paint)
        
        canvas.restore()
    }
    
    private fun drawBackFlippingPlayer(canvas: Canvas, paint: Paint) {
        // 后滚翻动画 - 使用反向旋转的椭圆表示
        val rotation = (360 - (animationFrame * 90) % 360)
        canvas.save()
        canvas.rotate(rotation.toFloat(), x + width/2, y + height/2)
        
        // 绘制旋转的身体
        val bodyHeight = height * 0.6f
        val bodyWidth = width * 0.8f
        val bodyLeft = x + (width - bodyWidth) / 2
        val bodyTop = y + (height - bodyHeight) / 2
        canvas.drawOval(bodyLeft, bodyTop, bodyLeft + bodyWidth, bodyTop + bodyHeight, paint)
        
        canvas.restore()
    }
    
    private fun drawSnowboard(canvas: Canvas, paint: Paint) {
        // 绘制滑雪板
        paint.color = Color.rgb(200, 50, 50) // 红色滑雪板
        val boardWidth = width * 1.2f
        val boardHeight = height * 0.1f
        val boardLeft = x + (width - boardWidth) / 2
        val boardTop = y + height - 10f
        
        // 如果是跳跃状态，滑雪板稍微倾斜
        if (isJumping) {
            canvas.save()
            canvas.rotate(-10f, x + width/2, y + height)
            canvas.drawRect(boardLeft, boardTop, boardLeft + boardWidth, boardTop + boardHeight, paint)
            canvas.restore()
        } else {
            canvas.drawRect(boardLeft, boardTop, boardLeft + boardWidth, boardTop + boardHeight, paint)
        }
    }
    
    fun getCollisionRect(): RectF {
        // 根据状态返回不同的碰撞矩形
        return when {
            isCrouching -> RectF(x, y + height * 0.2f, x + width, y + height)
            else -> RectF(x, y, x + width, y + height)
        }
    }
}