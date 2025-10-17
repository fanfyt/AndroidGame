package com.liang.myskiing

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.Log
import kotlin.random.Random

class Obstacle(initialX: Float) {
    companion object {
        private const val TAG = "SkiingGame.Obstacle"
    }
    
    // 障碍物位置和尺寸
    var x = initialX
    private val y = 400f // 障碍物始终在地面高度
    val width = 60f
    private val height = 80f
    
    // 障碍物类型
    enum class ObstacleType {
        ROCK, TREE, RAMP
    }
    
    private val type = ObstacleType.values()[Random.nextInt(ObstacleType.values().size)]
    
    // 障碍物颜色
    private val color = try {
        when (type) {
            ObstacleType.ROCK -> Color.rgb(150, 150, 150) // 灰色岩石
            ObstacleType.TREE -> Color.rgb(50, 150, 50) // 绿色树木
            ObstacleType.RAMP -> Color.rgb(200, 150, 100) // 棕色坡道
        }
    } catch (e: Exception) {
        Log.e(TAG, "Error setting obstacle color", e)
        Color.GRAY // 默认颜色
    }
    
    fun update(gameSpeed: Float) {
        try {
            // 障碍物向左移动
            x -= gameSpeed
            
            // 确保位置有效
            if (x < -width) {
                x = -width // 防止数值溢出
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating obstacle", e)
        }
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        try {
            if (canvas == null || paint == null) {
                Log.w(TAG, "Invalid canvas or paint object")
                return
            }
            
            paint.color = color
            
            when (type) {
                ObstacleType.ROCK -> drawRock(canvas, paint)
                ObstacleType.TREE -> drawTree(canvas, paint)
                ObstacleType.RAMP -> drawRamp(canvas, paint)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error drawing obstacle", e)
        }
    }
    
    private fun drawRock(canvas: Canvas, paint: Paint) {
        // 绘制岩石（使用简单的多边形代替drawVertices）
        val path = android.graphics.Path()
        path.moveTo(x + width * 0.2f, y + height)
        path.lineTo(x, y + height * 0.6f)
        path.lineTo(x + width * 0.1f, y + height * 0.3f)
        path.lineTo(x + width * 0.4f, y)
        path.lineTo(x + width * 0.7f, y + height * 0.2f)
        path.lineTo(x + width * 0.9f, y + height * 0.5f)
        path.lineTo(x + width * 0.8f, y + height)
        path.close()
        canvas.drawPath(path, paint)
    }
    
    private fun drawTree(canvas: Canvas, paint: Paint) {
        // 绘制树干
        val trunkWidth = width * 0.3f
        val trunkHeight = height * 0.4f
        val trunkLeft = x + (width - trunkWidth) / 2
        val trunkTop = y + height - trunkHeight
        canvas.drawRect(trunkLeft, trunkTop, trunkLeft + trunkWidth, trunkTop + trunkHeight, paint)
        
        // 绘制树冠（三角形）
        paint.color = Color.rgb(30, 120, 30) // 深绿色
        val treeWidth = width * 0.8f
        val treeHeight = height * 0.7f
        val treeLeft = x + (width - treeWidth) / 2
        val treeTop = y + height - trunkHeight - treeHeight
        
        val path = android.graphics.Path()
        path.moveTo(treeLeft + treeWidth / 2, treeTop)
        path.lineTo(treeLeft, treeTop + treeHeight)
        path.lineTo(treeLeft + treeWidth, treeTop + treeHeight)
        path.close()
        canvas.drawPath(path, paint)
    }
    
    private fun drawRamp(canvas: Canvas, paint: Paint) {
        // 绘制坡道（梯形）
        val path = android.graphics.Path()
        path.moveTo(x + width * 0.2f, y + height)
        path.lineTo(x, y + height * 0.7f)
        path.lineTo(x + width, y + height * 0.3f)
        path.lineTo(x + width * 0.8f, y + height)
        path.close()
        canvas.drawPath(path, paint)
    }
    
    fun getCollisionRect(): RectF {
        return try {
            RectF(x, y, x + width, y + height)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating collision rect", e)
            RectF(0f, 0f, 0f, 0f) // 返回空矩形作为安全回退
        }
    }
}