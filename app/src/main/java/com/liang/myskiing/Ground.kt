package com.liang.myskiing

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log

class Ground {
    companion object {
        private const val TAG = "SkiingGame.Ground"
    }
    
    // 地面元素位置
    private var groundX = 0f
    private var snowBumpX1 = 0f
    private var snowBumpX2 = 400f
    private var snowBumpX3 = 800f
    
    // 默认屏幕尺寸，用于防止空指针异常
    private var screenWidth = 1280f
    private var screenHeight = 720f
    
    fun update(gameSpeed: Float) {
        try {
            // 更新地面位置
            groundX -= gameSpeed
            if (groundX < -100) {
                groundX = 0f
            }
            
            // 更新雪堆位置
            snowBumpX1 -= gameSpeed
            if (snowBumpX1 < -100) {
                snowBumpX1 = screenWidth
            }
            
            snowBumpX2 -= gameSpeed
            if (snowBumpX2 < -100) {
                snowBumpX2 = screenWidth
            }
            
            snowBumpX3 -= gameSpeed
            if (snowBumpX3 < -100) {
                snowBumpX3 = screenWidth
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating ground", e)
        }
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        try {
            // 检查canvas和paint是否有效
            if (canvas == null || paint == null) {
                Log.e(TAG, "Canvas or Paint is null in Ground.draw()")
                return
            }
            
            // 更新屏幕尺寸
            if (canvas.width > 0 && canvas.height > 0) {
                screenWidth = canvas.width.toFloat()
                screenHeight = canvas.height.toFloat()
            } else {
                Log.w(TAG, "Canvas dimensions are invalid, using defaults")
            }
            
            // 绘制雪地基础
            paint.color = Color.WHITE
            canvas.drawRect(0f, screenHeight * 0.6f, screenWidth, screenHeight, paint)
            
            // 绘制雪地纹理（简单的线条）
            paint.color = Color.rgb(240, 240, 255) // 淡蓝色阴影
            paint.strokeWidth = 2f
            
            // 绘制雪地线条
            for (i in 0 until 20) {
                val y = screenHeight * 0.6f + i * 20f
                val startX = (groundX + i * 50) % screenWidth
                canvas.drawLine(startX, y, startX + 30, y + 5f, paint)
            }
            
            // 绘制雪堆
            drawSnowBump(canvas, paint, snowBumpX1, screenHeight * 0.65f)
            drawSnowBump(canvas, paint, snowBumpX2, screenHeight * 0.68f)
            drawSnowBump(canvas, paint, snowBumpX3, screenHeight * 0.66f)
            
            paint.strokeWidth = 0f
            
            // 绘制斜坡效果（从左高到右低）
            val slopeGradient = android.graphics.LinearGradient(
                0f, screenHeight * 0.6f, screenWidth, screenHeight,
                Color.argb(50, 200, 200, 255), // 淡蓝色
                Color.argb(50, 255, 255, 255), // 白色
                android.graphics.Shader.TileMode.CLAMP
            )
            paint.shader = slopeGradient
            canvas.drawRect(0f, screenHeight * 0.6f, screenWidth, screenHeight, paint)
            paint.shader = null
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing ground", e)
        }
    }
    
    private fun drawSnowBump(canvas: Canvas, paint: Paint, x: Float, y: Float) {
        try {
            if (canvas == null || paint == null) return
            
            // 绘制雪堆（椭圆形）
            paint.color = Color.rgb(250, 250, 255) // 稍亮的白色
            canvas.drawOval(x, y, x + 100f, y + 30f, paint)
            
            // 添加阴影效果
            paint.color = Color.argb(100, 220, 220, 240) // 淡蓝色阴影
            canvas.drawOval(x + 10f, y + 10f, x + 90f, y + 25f, paint)
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing snow bump", e)
        }
    }
}