package com.example.pointcalc

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.LinearLayout

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var view: LinearLayout? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startAsForeground()
        if (view == null) showOverlay()
        return START_STICKY
    }

    private fun startAsForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("float", "หน้าต่างลอย", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "float")
            .setContentTitle("คิดแต้ม กำลังทำงาน")
            .setContentText("หน้าต่างลอยเปิดอยู่")
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .build()
        if (Build.VERSION.SDK_INT >= 34)
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
    }

    private fun showOverlay() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val density = resources.displayMetrics.density
        val params = WindowManager.LayoutParams(
            (300 * density).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            0, // โฟกัสได้ เพื่อให้พิมพ์ตัวเลขได้
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40; y = 200
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        }
        val calc = CalcView(this)
        calc.header.text = "คิดแต้ม 5%   (ลากเพื่อย้าย · แตะ ✕ เพื่อปิด)"
        calc.header.textSize = 12f

        var sx = 0; var sy = 0; var tx = 0f; var ty = 0f
        calc.header.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = params.x; sy = params.y; tx = e.rawX; ty = e.rawY }
                MotionEvent.ACTION_MOVE -> {
                    params.x = sx + (e.rawX - tx).toInt()
                    params.y = sy + (e.rawY - ty).toInt()
                    wm.updateViewLayout(calc, params)
                }
            }
            true
        }
        val close = android.widget.TextView(this).apply {
            text = "✕ ปิด"
            setTextColor(android.graphics.Color.parseColor("#C62828"))
            setPadding(32, 8, 32, 16)
            gravity = Gravity.END
            setOnClickListener { stopSelf() }
        }
        calc.addView(close)
        view = calc
        wm.addView(calc, params)
    }

    override fun onDestroy() {
        view?.let { wm.removeView(it) }
        view = null
        super.onDestroy()
    }
}
