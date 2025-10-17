package com.liang.myskiing

import android.graphics.Canvas
import android.util.Log
import android.view.SurfaceHolder

class GameThread(private val surfaceHolder: SurfaceHolder, private val gameView: GameView) : Thread() {
    private var running: Boolean = false
    private val targetFPS = 60
    private val TAG = "SkiingGame"
    
    fun setRunning(isRunning: Boolean) {
        this.running = isRunning
        Log.d(TAG, "GameThread running set to: $isRunning")
    }
    
    override fun run() {
        Log.d(TAG, "GameThread started")
        var startTime: Long
        var timeMillis: Long
        var waitTime: Long
        val targetTime = (1000 / targetFPS).toLong()
        
        while (running) {
            startTime = System.nanoTime()
            
            var canvas: Canvas? = null
            try {
                // 锁定画布
                canvas = surfaceHolder.lockCanvas()
                if (canvas != null) {
                    synchronized(surfaceHolder) {
                        try {
                            // 更新游戏状态
                            gameView.update()
                            // 绘制游戏画面
                            gameView.draw(canvas)
                        } catch (gameEx: Exception) {
                            Log.e(TAG, "Error in game update/draw: ${gameEx.message}")
                            gameEx.printStackTrace()
                            // 尝试继续运行，不要因为单次错误而终止线程
                        }
                    }
                } else {
                    Log.w(TAG, "Canvas is null, cannot draw")
                    // 短暂休眠，避免空循环占用CPU
                    try {
                        sleep(50)
                    } catch (e: InterruptedException) {
                        Log.w(TAG, "Sleep interrupted")
                    }
                }
            } catch (lockEx: Exception) {
                Log.e(TAG, "Error locking canvas: ${lockEx.message}")
                lockEx.printStackTrace()
                // 短暂休眠，避免错误循环占用CPU
                try {
                    sleep(50)
                } catch (e: InterruptedException) {
                    Log.w(TAG, "Sleep interrupted")
                }
            } finally {
                try {
                    canvas?.let {
                        surfaceHolder.unlockCanvasAndPost(it)
                    }
                } catch (unlockEx: Exception) {
                    Log.e(TAG, "Error unlocking canvas: ${unlockEx.message}")
                    unlockEx.printStackTrace()
                }
            }
            
            timeMillis = (System.nanoTime() - startTime) / 1000000
            waitTime = targetTime - timeMillis
            
            if (waitTime > 0) {
                try {
                    sleep(waitTime)
                } catch (e: InterruptedException) {
                    Log.w(TAG, "Thread interrupted during sleep")
                    // 检查是否应该继续运行
                    if (!running) {
                        Log.d(TAG, "Thread interrupted, exiting")
                        break
                    }
                }
            }
        }
        Log.d(TAG, "GameThread stopped")
    }
}