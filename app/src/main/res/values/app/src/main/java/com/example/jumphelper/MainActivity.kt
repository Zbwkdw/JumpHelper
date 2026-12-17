package com.example.jumphelper

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val tip = TextView(this).apply {
            text = """
                跳一跳辅助使用步骤：
                1. 授予悬浮窗权限
                2. 打开无障碍设置，启用 JumpHelper
                3. 回到游戏，点击悬浮窗“开始/停止”
            """.trimIndent()
            textSize = 16f
        }

        val btnOverlay = Button(this).apply {
            text = "授予悬浮窗权限"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }

        val btnAccess = Button(this).apply {
            text = "打开无障碍设置"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        root.addView(tip)
        root.addView(btnOverlay)
        root.addView(btnAccess)
        setContentView(root)
    }
}
