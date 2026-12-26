package com.tobixin.rebuild

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** A draggable, user-controlled floating shortcut. It does not interact with game memory/processes. */
class FloatingOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var bubble: TextView? = null
    private var menu: LinearLayout? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var menuParams: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createBubble()
    }

    private fun overlayType(): Int = if (Build.VERSION.SDK_INT >= 26)
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

    private fun createBubble() {
        val b = TextView(this).apply {
            text = "TOBI × RIN"
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(22, 14, 22, 14)
            setBackgroundColor(0xEE202638.toInt())
            elevation = 10f
            contentDescription = "TOBI X RIN floating menu. Tap to open, drag to move."
        }
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24
            y = 180
        }
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var dragged = false
        b.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    startX = p.x; startY = p.y; dragged = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (kotlin.math.abs(dx) > 6 || kotlin.math.abs(dy) > 6) dragged = true
                    p.x = (startX - dx).coerceAtLeast(0)
                    p.y = (startY + dy).coerceAtLeast(0)
                    try { windowManager?.updateViewLayout(b, p) } catch (_: Exception) {}
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragged) toggleMenu()
                    true
                }
                else -> true
            }
        }
        bubble = b
        bubbleParams = p
        windowManager?.addView(b, p)
    }

    private fun toggleMenu() {
        if (menu != null) { removeMenu(); return }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0xF0202638.toInt())
            elevation = 12f
        }
        val title = TextView(this).apply {
            text = "TOBI × RIN  •  QUICK MENU"
            textSize = 12f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(10, 8, 10, 12)
        }
        val open = Button(this).apply {
            text = "OPEN CONTROL PANEL"
            setOnClickListener {
                val i = Intent(this@FloatingOverlayService, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(i)
                removeMenu()
            }
        }
        val close = Button(this).apply {
            text = "CLOSE FLOATING MENU"
            setOnClickListener { removeMenu() }
        }
        panel.addView(title); panel.addView(open); panel.addView(close)
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = bubbleParams?.x ?: 24
            y = (bubbleParams?.y ?: 180) + 58
        }
        menu = panel
        menuParams = p
        try { windowManager?.addView(panel, p) } catch (_: Exception) { menu = null; menuParams = null }
    }

    private fun removeMenu() {
        menu?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        menu = null
        menuParams = null
    }

    override fun onDestroy() {
        removeMenu()
        bubble?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
