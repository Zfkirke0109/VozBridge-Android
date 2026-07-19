package com.zfkirke0109.vozbridge

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView

class CaptionOverlay(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())
    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var textView: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    fun isAvailable(): Boolean = Settings.canDrawOverlays(context)

    fun showOrUpdate(caption: String) {
        main.post {
            if (!isAvailable()) return@post
            val existing = textView
            if (existing != null) {
                existing.text = caption
                return@post
            }

            val view = TextView(context).apply {
                text = caption
                setTextColor(Color.WHITE)
                textSize = 18f
                setBackgroundColor(0xD9111418.toInt())
                setPadding(28, 18, 28, 18)
                maxWidth = (context.resources.displayMetrics.widthPixels * 0.92f).toInt()
                gravity = Gravity.CENTER
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                y = 180
            }
            installDragBehavior(view, params)
            runCatching { windowManager.addView(view, params) }
                .onSuccess {
                    textView = view
                    layoutParams = params
                }
        }
    }

    private fun installDragBehavior(view: View, params: WindowManager.LayoutParams) {
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        view.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - downX).toInt()
                    params.y = startY - (event.rawY - downY).toInt()
                    runCatching { windowManager.updateViewLayout(view, params) }
                    true
                }
                else -> false
            }
        }
    }

    fun remove() {
        main.post {
            textView?.let { runCatching { windowManager.removeView(it) } }
            textView = null
            layoutParams = null
        }
    }
}
