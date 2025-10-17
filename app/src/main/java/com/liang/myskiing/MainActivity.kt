package com.liang.myskiing

import android.os.Bundle
import android.util.Log
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var gameView: GameView
    private val TAG = "SkiingGame"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate started")
        
        try {
            // 设置全屏模式
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            )
            
            // 隐藏系统UI
            window.decorView.systemUiVisibility = (
                    android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                    )
            
            // 创建游戏视图
            gameView = GameView(this)
            setContentView(gameView)
            
            // 确保View已经添加到窗口后再进行其他操作
            gameView.post {
                Log.d(TAG, "GameView layout completed, dimensions: ${gameView.width} x ${gameView.height}")
            }
            
            Log.d(TAG, "GameView created and set as content view")
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate: ${e.message}")
            e.printStackTrace()
        }
        Log.d(TAG, "MainActivity onCreate completed")
    }
    
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity onResume started")
        try {
            if (::gameView.isInitialized) {
                gameView.resume()
                Log.d(TAG, "GameView resumed")
            } else {
                Log.e(TAG, "GameView is not initialized in onResume")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in onResume: ${e.message}")
            e.printStackTrace()
        }
        Log.d(TAG, "MainActivity onResume completed")
    }
    
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "MainActivity onPause started")
        try {
            if (::gameView.isInitialized) {
                gameView.pause()
                Log.d(TAG, "GameView paused")
            } else {
                Log.e(TAG, "GameView is not initialized in onPause")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in onPause: ${e.message}")
            e.printStackTrace()
        }
        Log.d(TAG, "MainActivity onPause completed")
    }
}