package com.example.poolcompanion

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var rootView: LinearLayout
    private lateinit var bubbleView: TextView
    private lateinit var menuView: LinearLayout
    private lateinit var statsText: TextView

    private var wins = 0
    private var losses = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 300
        }

        rootView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        bubbleView = TextView(this).apply {
            text = "8"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            width = 130
            height = 130
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#111A14"))
                setStroke(4, Color.parseColor("#22C55E"))
            }
        }

        menuView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(36, 28, 36, 28)
            background = GradientDrawable().apply {
                cornerRadius = 28f
                setColor(Color.parseColor("#E6111A14"))
                setStroke(3, Color.parseColor("#22C55E"))
            }
        }

        val title = TextView(this).apply {
            text = "8BP COMPANION"
            setTextColor(Color.parseColor("#86EFAC"))
            textSize = 12f
            setPadding(0, 0, 0, 12)
        }

        statsText = TextView(this).apply {
            text = "W: 0 | L: 0 (0%)"
            setTextColor(Color.WHITE)
            textSize = 16f
            setPadding(0, 0, 0, 16)
        }

        val buttonsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val btnWin = Button(this).apply {
            text = "+ W"
            setOnClickListener {
                wins++
                updateStats()
            }
        }

        val btnLoss = Button(this).apply {
            text = "+ L"
            setOnClickListener {
                losses++
                updateStats()
            }
        }

        val btnReset = Button(this).apply {
            text = "Reset"
            setOnClickListener {
                wins = 0
                losses = 0
                updateStats()
            }
        }

        val btnMin = Button(this).apply {
            text = "Skryť"
            setOnClickListener {
                menuView.visibility = View.GONE
                bubbleView.visibility = View.VISIBLE
            }
        }

        val btnClose = Button(this).apply {
            text = "Zavrieť"
            setOnClickListener {
                stopSelf()
            }
        }

        buttonsRow.addView(btnWin)
        buttonsRow.addView(btnLoss)

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        bottomRow.addView(btnMin)
        bottomRow.addView(btnClose)

        menuView.addView(title)
        menuView.addView(statsText)
        menuView.addView(buttonsRow)
        menuView.addView(btnReset)
        menuView.addView(bottomRow)

        rootView.addView(bubbleView)
        rootView.addView(menuView)

        val touchListener = object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(rootView, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        val diffX = abs(event.rawX - initialTouchX)
                        val diffY = abs(event.rawY - initialTouchY)
                        if (diffX < 10 && diffY < 10) {
                            bubbleView.visibility = View.GONE
                            menuView.visibility = View.VISIBLE
                        }
                        return true
                    }
                }
                return false
            }
        }

        bubbleView.setOnTouchListener(touchListener)
        windowManager.addView(rootView, params)
    }

    private fun updateStats() {
        val total = wins + losses
        val winRate = if (total > 0) (wins * 100) / total else 0
        statsText.text = "W: $wins | L: $losses ($winRate%)"
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::rootView.isInitialized) {
            windowManager.removeView(rootView)
        }
    }
}

