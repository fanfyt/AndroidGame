package com.liang.myskiing

import android.content.Context
import com.liang.myskiing.R
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.core.content.ContextCompat
import kotlin.math.abs
import kotlin.random.Random

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    private val TAG = "SkiingGame"
    private var gameThread: GameThread? = null
    private val player = Player()
    private val obstacles = mutableListOf<Obstacle>()
    private val background = Background()
    private val ground = Ground()
    private var score = 0
    private var gameSpeed = 5f
    private var isGameRunning = true
    private var isInitialized = false
    
    // 控制区域
    private var leftControlArea = RectF()
    private var rightControlArea = RectF()
    private var jumpButton = RectF()
    private var crouchButton = RectF()
    private var frontFlipButton = RectF()
    private var backFlipButton = RectF()
    
    // 触摸状态
    private var isLeftPressed = false
    private var isRightPressed = false
    private var isUpPressed = false
    private var isDownPressed = false
    private var isJumpPressed = false
    private var isCrouchPressed = false
    private var isFrontFlipPressed = false
    private var isBackFlipPressed = false
    
    private val paint = Paint()
    
    init {
        Log.d(TAG, "GameView initialization started")
        try {
            holder.addCallback(this)
            setupControlAreas()
            isInitialized = true
            Log.d(TAG, "GameView initialization completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error during GameView initialization: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun setupControlAreas() {
        try {
            // 确保View已经测量完成
            if (width == 0 || height == 0) {
                Log.w(TAG, "View not measured yet, skipping control area setup")
                return
            }
            
            val screenWidth = width.toFloat()
            val screenHeight = height.toFloat()
            
            // 添加屏幕尺寸有效性检查
            if (screenWidth <= 0 || screenHeight <= 0) {
                Log.e(TAG, "Invalid screen dimensions: width=$screenWidth, height=$screenHeight")
                return
            }
            
            // 左侧控制区域（移动控制）
            leftControlArea = RectF(0f, screenHeight * 0.3f, screenWidth * 0.3f, screenHeight * 0.9f)
            
            // 右侧控制区域（动作控制）
            rightControlArea = RectF(screenWidth * 0.7f, screenHeight * 0.3f, screenWidth, screenHeight * 0.9f)
            
            // 动作按钮
            val buttonWidth = screenWidth * 0.12f
            val buttonHeight = screenHeight * 0.15f
            val buttonSpacing = screenWidth * 0.03f
            val rightX = screenWidth * 0.75f
            
            jumpButton = RectF(rightX, screenHeight * 0.35f, rightX + buttonWidth, screenHeight * 0.35f + buttonHeight)
            crouchButton = RectF(rightX, screenHeight * 0.55f, rightX + buttonWidth, screenHeight * 0.55f + buttonHeight)
            frontFlipButton = RectF(rightX + buttonWidth + buttonSpacing, screenHeight * 0.35f, rightX + buttonWidth + buttonSpacing + buttonWidth, screenHeight * 0.35f + buttonHeight)
            backFlipButton = RectF(rightX + buttonWidth + buttonSpacing, screenHeight * 0.55f, rightX + buttonWidth + buttonSpacing + buttonWidth, screenHeight * 0.55f + buttonHeight)
            
            Log.d(TAG, "Control areas setup completed")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up control areas: ${e.message}")
            e.printStackTrace()
        }
    }
    
    override fun surfaceCreated(holder: SurfaceHolder) {
        Log.d(TAG, "Surface created")
        try {
            if (gameThread == null) {
                gameThread = GameThread(holder, this)
                gameThread?.setRunning(true)
                gameThread?.start()
            } else {
                gameThread?.setRunning(true)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error creating game thread: ${e.message}")
            e.printStackTrace()
        }
    }
    
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        Log.d(TAG, "Surface changed: width=$width, height=$height")
        try {
            setupControlAreas()
        } catch (e: Exception) {
            Log.e(TAG, "Error handling surface change: ${e.message}")
            e.printStackTrace()
        }
    }
    
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        Log.d(TAG, "Surface destroyed")
        var retry = true
        gameThread?.setRunning(false)
        
        // 添加超时机制，防止无限等待
        val timeoutMillis = 3000L
        val startTime = System.currentTimeMillis()
        
        while (retry && (System.currentTimeMillis() - startTime) < timeoutMillis) {
            try {
                gameThread?.join(1000)
                retry = false
                Log.d(TAG, "GameThread stopped successfully")
            } catch (e: InterruptedException) {
                Log.w(TAG, "Thread join interrupted")
                // 继续尝试
            }
        }
        
        if (retry) {
            Log.e(TAG, "Timeout waiting for game thread to stop, forcing interrupt")
            gameThread?.interrupt()
        }
        
        gameThread = null
        Log.d(TAG, "Surface destroyed cleanup completed")
    }
    
    fun update() {
        if (!isInitialized || !isGameRunning) return
        
        try {
            // 更新玩家位置
            updatePlayer()
            
            // 更新背景和地面
            background.update(gameSpeed)
            ground.update(gameSpeed)
            
            // 更新障碍物
            updateObstacles()
            
            // 检测碰撞
            checkCollisions()
            
            // 更新分数
            score += 1
            
            // 逐渐增加游戏速度
            if (score % 500 == 0) {
                gameSpeed += 0.5f
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating game state: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun updatePlayer() {
        try {
            // 确保View已经测量完成
            if (width == 0 || height == 0) {
                Log.w(TAG, "View not measured yet, skipping player update")
                return
            }
            
            val screenWidth = width.toFloat()
            
            // 处理移动控制
            if (isLeftPressed) {
                player.moveLeft()
            }
            if (isRightPressed) {
                player.moveRight(screenWidth)
            }
            if (isUpPressed) {
                player.moveUp()
            }
            if (isDownPressed) {
                player.moveDown()
            }
            
            // 处理动作控制
            if (isJumpPressed && !player.isJumping) {
                player.jump()
            }
            if (isCrouchPressed && !player.isCrouching) {
                player.crouch()
            } else if (!isCrouchPressed && player.isCrouching) {
                player.standUp()
            }
            if (isFrontFlipPressed && player.isJumping) {
                player.frontFlip()
            }
            if (isBackFlipPressed && player.isJumping) {
                player.backFlip()
            }
            
            // 更新玩家状态
            player.update()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating player: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun updateObstacles() {
        try {
            // 确保View已经测量完成
            if (width == 0 || height == 0) {
                Log.w(TAG, "View not measured yet, skipping obstacle update")
                return
            }
            
            // 生成新障碍物
            if (Random.nextInt(100) < 2) { // 2%的概率生成新障碍物
                obstacles.add(Obstacle(width.toFloat()))
            }
            
            // 更新现有障碍物位置
            val iterator = obstacles.iterator()
            while (iterator.hasNext()) {
                val obstacle = iterator.next()
                obstacle.update(gameSpeed)
                
                // 移除屏幕外的障碍物
                if (obstacle.x + obstacle.width < 0) {
                    iterator.remove()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating obstacles: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun checkCollisions() {
        try {
            val playerRect = player.getCollisionRect()
            
            for (obstacle in obstacles) {
                val obstacleRect = obstacle.getCollisionRect()
                
                if (RectF.intersects(playerRect, obstacleRect)) {
                    // 碰撞发生，游戏结束
                    isGameRunning = false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking collisions: ${e.message}")
            e.printStackTrace()
        }
    }
    
    override fun draw(canvas: Canvas) {
        if (!isInitialized) return
        
        try {
            super.draw(canvas)
            
            // 绘制背景
            background.draw(canvas, paint)
            
            // 绘制地面
            ground.draw(canvas, paint)
            
            // 绘制障碍物
            for (obstacle in obstacles) {
                obstacle.draw(canvas, paint)
            }
            
            // 绘制玩家
            player.draw(canvas, paint)
            
            // 绘制UI元素
            drawUI(canvas)
            
            // 绘制控制区域
            drawControls(canvas)
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing game: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun drawUI(canvas: Canvas) {
        try {
            // 绘制分数
            paint.color = Color.WHITE
            paint.textSize = 60f
            val scoreText = context.getString(R.string.score) + ": $score"
            canvas.drawText(scoreText, 50f, 80f, paint)
            
            // 如果游戏结束，显示游戏结束信息
            if (!isGameRunning) {
                paint.color = Color.RED
                paint.textSize = 120f
                val gameOverText = context.getString(R.string.game_over)
                val textWidth = paint.measureText(gameOverText)
                canvas.drawText(gameOverText, (width - textWidth) / 2, height / 2f, paint)
                
                paint.textSize = 60f
                val restartText = context.getString(R.string.restart)
                val restartTextWidth = paint.measureText(restartText)
                canvas.drawText(restartText, (width - restartTextWidth) / 2, height / 2f + 80f, paint)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing UI: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun drawControls(canvas: Canvas) {
        try {
            // 绘制左侧控制区域
            paint.color = Color.argb(100, 255, 255, 255)
            canvas.drawRect(leftControlArea, paint)
            
            // 绘制右侧控制区域
            canvas.drawRect(rightControlArea, paint)
            
            // 绘制动作按钮
            paint.color = Color.argb(150, 100, 200, 255)
            canvas.drawRect(jumpButton, paint)
            canvas.drawRect(crouchButton, paint)
            canvas.drawRect(frontFlipButton, paint)
            canvas.drawRect(backFlipButton, paint)
            
            // 绘制按钮标签
            paint.color = Color.WHITE
            paint.textSize = 30f
            
            val jumpText = context.getString(R.string.jump)
            canvas.drawText(jumpText, jumpButton.centerX() - paint.measureText(jumpText)/2, jumpButton.centerY() + 10f, paint)
            
            val crouchText = context.getString(R.string.crouch)
            canvas.drawText(crouchText, crouchButton.centerX() - paint.measureText(crouchText)/2, crouchButton.centerY() + 10f, paint)
            
            val frontText = context.getString(R.string.front)
            canvas.drawText(frontText, frontFlipButton.centerX() - paint.measureText(frontText)/2, frontFlipButton.centerY() + 10f, paint)
            
            val backText = context.getString(R.string.back)
            canvas.drawText(backText, backFlipButton.centerX() - paint.measureText(backText)/2, backFlipButton.centerY() + 10f, paint)
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing controls: ${e.message}")
            e.printStackTrace()
        }
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        try {
            val x = event.x
            val y = event.y
            
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                    handleTouchDown(x, y)
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    handleTouchUp(x, y)
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    // 可以在这里处理滑动操作
                    return true
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling touch event: ${e.message}")
            e.printStackTrace()
        }
        return super.onTouchEvent(event)
    }
    
    private fun handleTouchDown(x: Float, y: Float) {
        try {
            // 检查是否点击了左侧控制区域
            if (leftControlArea.contains(x, y)) {
                val centerX = leftControlArea.centerX()
                val centerY = leftControlArea.centerY()
                
                if (abs(x - centerX) > abs(y - centerY)) {
                    // 水平移动
                    if (x < centerX) {
                        isLeftPressed = true
                    } else {
                        isRightPressed = true
                    }
                } else {
                    // 垂直移动
                    if (y < centerY) {
                        isUpPressed = true
                    } else {
                        isDownPressed = true
                    }
                }
            }
            
            // 检查是否点击了右侧控制按钮
            if (jumpButton.contains(x, y)) {
                isJumpPressed = true
            }
            if (crouchButton.contains(x, y)) {
                isCrouchPressed = true
            }
            if (frontFlipButton.contains(x, y)) {
                isFrontFlipPressed = true
            }
            if (backFlipButton.contains(x, y)) {
                isBackFlipPressed = true
            }
            
            // 如果游戏结束，点击任意位置重新开始
            if (!isGameRunning) {
                resetGame()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling touch down: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun handleTouchUp(x: Float, y: Float) {
        try {
            // 释放所有控制
            isLeftPressed = false
            isRightPressed = false
            isUpPressed = false
            isDownPressed = false
            isJumpPressed = false
            isCrouchPressed = false
            isFrontFlipPressed = false
            isBackFlipPressed = false
        } catch (e: Exception) {
            Log.e(TAG, "Error handling touch up: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun resetGame() {
        try {
            Log.d(TAG, "Resetting game")
            isGameRunning = true
            score = 0
            gameSpeed = 5f
            obstacles.clear()
            player.reset()
            
            // 重置所有控制状态
            isLeftPressed = false
            isRightPressed = false
            isUpPressed = false
            isDownPressed = false
            isJumpPressed = false
            isCrouchPressed = false
            isFrontFlipPressed = false
            isBackFlipPressed = false
            
            Log.d(TAG, "Game reset completed")
        } catch (e: Exception) {
            Log.e(TAG, "Error resetting game: ${e.message}")
            e.printStackTrace()
        }
    }
    
    fun resume() {
        Log.d(TAG, "GameView resume called")
        try {
            if (gameThread?.state == Thread.State.TERMINATED) {
                gameThread = GameThread(holder, this)
                gameThread?.setRunning(true)
                gameThread?.start()
            } else {
                gameThread?.setRunning(true)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error resuming game: ${e.message}")
            e.printStackTrace()
        }
    }
    
    fun pause() {
        Log.d(TAG, "GameView pause called")
        try {
            gameThread?.setRunning(false)
        } catch (e: Exception) {
            Log.e(TAG, "Error pausing game: ${e.message}")
            e.printStackTrace()
        }
    }
}