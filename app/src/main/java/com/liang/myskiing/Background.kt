package com.liang.myskiing

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log

class Background {
    companion object {
        private const val TAG = "SkiingGame.Background"
    }
    
    // 背景元素位置
    private var mountainX = 0f
    private var cloudX1 = 200f
    private var cloudX2 = 600f
    private var cloudX3 = 1000f
    private var treeX1 = 100f
    private var treeX2 = 400f
    private var treeX3 = 800f
    
    // 默认屏幕尺寸，用于防止空指针异常
    private var screenWidth = 1280f
    private var screenHeight = 720f
    
    fun update(gameSpeed: Float) {
        try {
            // 背景元素移动速度比游戏速度慢，创造视差效果
            val parallaxSpeed = gameSpeed * 0.2f
            
            // 更新山脉位置
            mountainX -= parallaxSpeed * 0.5f
            if (mountainX < -1000) {
                mountainX = 0f
            }
            
            // 更新云朵位置
            cloudX1 -= parallaxSpeed * 0.3f
            if (cloudX1 < -200) {
                cloudX1 = screenWidth
            }
            
            cloudX2 -= parallaxSpeed * 0.3f
            if (cloudX2 < -200) {
                cloudX2 = screenWidth
            }
            
            cloudX3 -= parallaxSpeed * 0.3f
            if (cloudX3 < -200) {
                cloudX3 = screenWidth
            }
            
            // 更新树木位置
            treeX1 -= parallaxSpeed * 0.8f
            if (treeX1 < -100) {
                treeX1 = screenWidth
            }
            
            treeX2 -= parallaxSpeed * 0.8f
            if (treeX2 < -100) {
                treeX2 = screenWidth
            }
            
            treeX3 -= parallaxSpeed * 0.8f
            if (treeX3 < -100) {
                treeX3 = screenWidth
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating background", e)
        }
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        try {
            // 检查canvas和paint是否有效
            if (canvas == null || paint == null) {
                Log.e(TAG, "Canvas or Paint is null in Background.draw()")
                return
            }
            
            // 更新屏幕尺寸
            if (canvas.width > 0 && canvas.height > 0) {
                screenWidth = canvas.width.toFloat()
                screenHeight = canvas.height.toFloat()
            } else {
                Log.w(TAG, "Canvas dimensions are invalid, using defaults")
            }
            
            // 绘制天空渐变
            val skyGradient = android.graphics.LinearGradient(
                0f, 0f, 0f, screenHeight * 0.6f,
                Color.rgb(135, 206, 235), // 天蓝色
                Color.rgb(255, 255, 255), // 白色
                android.graphics.Shader.TileMode.CLAMP
            )
            paint.shader = skyGradient
            canvas.drawRect(0f, 0f, screenWidth, screenHeight * 0.6f, paint)
            paint.shader = null
            
            // 绘制远山
            paint.color = Color.rgb(200, 200, 220)
            drawMountain(canvas, paint, mountainX, 100f)
            drawMountain(canvas, paint, mountainX + 800f, 150f)
            
            // 绘制云朵
            paint.color = Color.WHITE
            drawCloud(canvas, paint, cloudX1, 80f)
            drawCloud(canvas, paint, cloudX2, 120f)
            drawCloud(canvas, paint, cloudX3, 60f)
            
            // 绘制远处的树木
            paint.color = Color.rgb(100, 150, 100)
            drawBackgroundTree(canvas, paint, treeX1, 350f)
            drawBackgroundTree(canvas, paint, treeX2, 380f)
            drawBackgroundTree(canvas, paint, treeX3, 360f)
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing background", e)
        }
    }
    
    private fun drawMountain(canvas: Canvas, paint: Paint, x: Float, y: Float) {
        try {
            if (canvas == null || paint == null) return
            
            // 绘制三角形山脉
            val path = android.graphics.Path()
            path.moveTo(x, y + 300f)
            path.lineTo(x + 400f, y)
            path.lineTo(x + 800f, y + 300f)
            path.close()
            canvas.drawPath(path, paint)
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing mountain", e)
        }
    }
    
    private fun drawCloud(canvas: Canvas, paint: Paint, x: Float, y: Float) {
        try {
            if (canvas == null || paint == null) return
            
            // 绘制云朵（多个圆形组合）
            canvas.drawCircle(x, y, 30f, paint)
            canvas.drawCircle(x + 25f, y, 35f, paint)
            canvas.drawCircle(x + 50f, y, 30f, paint)
            canvas.drawCircle(x + 15f, y - 15f, 25f, paint)
            canvas.drawCircle(x + 35f, y - 15f, 25f, paint)
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing cloud", e)
        }
    }
    
    private fun drawBackgroundTree(canvas: Canvas, paint: Paint, x: Float, y: Float) {
        try {
            if (canvas == null || paint == null) return
            
            // 绘制简单的背景树木（三角形）
            val path = android.graphics.Path()
            path.moveTo(x, y)
            path.lineTo(x - 30f, y + 60f)
            path.lineTo(x + 30f, y + 60f)
            path.close()
            canvas.drawPath(path, paint)
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing background tree", e)
        }
    }
}