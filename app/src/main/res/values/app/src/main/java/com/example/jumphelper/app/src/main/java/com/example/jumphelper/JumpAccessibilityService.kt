package com.example.jumphelper

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.TakeScreenshotCallback
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.hypot

data class Point(val x: Int, val y: Int)

class JumpAccessibilityService : AccessibilityService() {

    private var running = false
    private var worker: Thread? = null
    private lateinit var wm: WindowManager
    private var overlay: LinearLayout? = null
    private var status: TextView? = null

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()
    }

    private fun showOverlay() {
        val ll = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.argb(170, 0, 0, 0))
        }

        status = TextView(this).apply {
            text = "未开始"
            setTextColor(Color.WHITE)
            textSize = 14f
        }

        val btn = Button(this).apply {
            text = "开始/停止"
            setOnClickListener { toggle() }
        }

        ll.addView(status)
        ll.addView(btn)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 200
        }

        wm.addView(ll, params)
        overlay = ll
    }

    private fun toggle() {
        if (running) {
            running = false
            status?.text = "已停止"
            worker?.interrupt()
            worker = null
        } else {
            running = true
            status?.text = "运行中"
            worker = Thread { loop() }.also { it.start() }
        }
    }

    private fun loop() {
        while (running) {
            try {
                val bmp = screenshotBlocking()
                if (bmp == null) {
                    updateStatus("截图失败")
                    Thread.sleep(1000)
                    continue
                }

                val piece = findPiece(bmp)
                if (piece == null) {
                    updateStatus("未找到棋子")
                    Thread.sleep(1000)
                    continue
                }

                val target = findTarget(bmp, piece)
                if (target == null) {
                    updateStatus("未找到目标")
                    Thread.sleep(1000)
                    continue
                }

                val dist = hypot(
                    (target.x - piece.x).toDouble(),
                    (target.y - piece.y).toDouble()
                )

                val k = 1.35 * 1080.0 / bmp.width
                val pressMs = (dist * k).toInt().coerceIn(100, 2000)

                updateStatus("距离 ${"%.0f".format(dist)} px，按压 ${pressMs} ms")
                longPress(piece.x, piece.y, pressMs.toLong())
                Thread.sleep(1500)

            } catch (e: InterruptedException) {
                break
            } catch (e: Exception) {
                updateStatus("错误: ${e.message}")
                Thread.sleep(1000)
            }
        }
    }

    private fun updateStatus(msg: String) {
        mainHandler.post { status?.text = msg }
    }

    private fun screenshotBlocking(): Bitmap? {
        val latch = CountDownLatch(1)
        var result: Bitmap? = null

        takeScreenshot(
            Display.DEFAULT_DISPLAY,
            mainExecutor,
            object : TakeScreenshotCallback {
                override fun onSuccess(screenshot: ScreenshotResult) {
                    try {
                        val hb = screenshot.hardwareBuffer
                        val b = Bitmap.wrapHardwareBuffer(hb, screenshot.colorSpace)
                        result = b?.copy(Bitmap.Config.ARGB_8888, false)
                        hb.close()
                    } finally {
                        latch.countDown()
                    }
                }

                override fun onFailure(errorCode: Int) {
                    latch.countDown()
                }
            }
        )

