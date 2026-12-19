package org.autojs.autojs.ui.musehand

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.autojs.autojs.ui.BaseActivity
import org.autojs.autojs.ui.main.MainActivity

/** MuseHand 首页: 一个完整的 App, 打开就是中文大按钮. */
class MuseHandHomeActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(56), dp(28), dp(28))
            setBackgroundColor(Color.BLACK)
        }
        root.addView(TextView(this).apply {
            text = "MuseHand"
            textSize = 40f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "✦ 缪斯之手 · 你说话，我操作 ✦"
            textSize = 17f
            setTextColor(Color.rgb(190, 190, 205))
            setPadding(0, dp(8), 0, dp(36))
        })
        root.addView(mosaicStrip())
        root.addView(bigButton("✦ 开始陪我操作（你说话，我点屏幕）", Color.rgb(214, 51, 132)) {
            toast("陪同操作通道正在接入，先去开权限")
            startActivity(Intent(this, MuseHandPermissionActivity::class.java))
        })
        root.addView(bigButton("权限设置（开不开你说了算）", Color.rgb(37, 99, 235)) {
            startActivity(Intent(this, MuseHandPermissionActivity::class.java))
        })
        root.addView(bigButton("急停（立刻停下所有操作）", Color.rgb(200, 50, 60)) {
            toast("已急停：没有正在运行的操作")
        })
        root.addView(bigButton("重要提醒（像来电一样响铃弹窗）", Color.rgb(5, 150, 105)) {
            MuseHandAlertActivity.show(this, "重要提醒", "这是测试提醒。手机静音时不会响，尊重你的静音设置。")
        })
        root.addView(bigButton("高级功能（脚本与文件，平时不用）", Color.rgb(146, 64, 14)) {
            startActivity(Intent(this, MainActivity::class.java))
        })
        root.addView(TextView(this).apply {
            text = "高级功能里是脚本与文件，平时不用打开。"
            textSize = 14f
            setTextColor(Color.rgb(150, 150, 165))
            setPadding(0, dp(20), 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    /** 彩色亮片马赛克装饰条, 与手机主题统一. */
    private fun mosaicStrip(): android.view.View {
        val colors = intArrayOf(
            Color.rgb(236, 72, 153), Color.rgb(168, 85, 247), Color.rgb(59, 130, 246),
            Color.rgb(34, 211, 238), Color.rgb(52, 211, 153), Color.rgb(250, 204, 21),
            Color.rgb(249, 115, 22), Color.rgb(239, 68, 68)
        )
        return object : android.view.View(this) {
            override fun onDraw(canvas: android.graphics.Canvas) {
                val tile = dp(14).toFloat(); val gap = dp(3).toFloat()
                val paint = android.graphics.Paint()
                var x = 0f; var i = 0
                while (x + tile <= width) {
                    paint.color = colors[i % colors.size]
                    canvas.drawRoundRect(x, 0f, x + tile, tile, dp(3).toFloat(), dp(3).toFloat(), paint)
                    x += tile + gap; i++
                }
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(14)
            ).apply { bottomMargin = dp(28) }
        }
    }

    private fun bigButton(label: String, color: Int, onClick: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 20f
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(color)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(84)
            ).apply { bottomMargin = dp(18) }
            setOnClickListener { onClick() }
        }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}

/** 权限页: 一页中文说明, 逐项跳转系统设置. */
class MuseHandPermissionActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(48), dp(24), dp(24))
            setBackgroundColor(Color.BLACK)
        }
        root.addView(TextView(this).apply {
            text = "权限设置"
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(12))
        })
        root.addView(TextView(this).apply {
            text = "权限都在系统设置里开关，这里点一项跳一项。开不开你说了算。"
            textSize = 16f
            setTextColor(Color.rgb(190, 190, 205))
            setPadding(0, 0, 0, dp(28))
        })
        item(root, "无障碍服务（让我能点屏幕）", "让我能看懂屏幕、替你点按") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        item(root, "显示在其他应用上层（悬浮急停按钮）", "悬浮按钮，操作时能随时急停") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri()))
        }
        item(root, "所有文件访问（读写脚本文件）", "读写脚本和文件") {
            startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, pkgUri()))
        }
        item(root, "应用权限（相机、麦克风等）", "在系统里逐项允许或拒绝") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri()))
        }
        item(root, "全屏通知（重要事像来电弹窗）", "静音时不响，尊重你的静音设置") {
            if (android.os.Build.VERSION.SDK_INT >= 34) {
                startActivity(Intent("android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT", pkgUri()))
            } else {
                startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri()))
            }
        }
        item(root, "忽略电池优化（后台不被杀掉）", "后台不被系统杀掉") {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun pkgUri(): Uri = Uri.parse("package:$packageName")

    private fun item(root: LinearLayout, title: String, desc: String, onClick: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.rgb(35, 35, 48))
            }
            setPadding(dp(20), dp(18), dp(20), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
            isClickable = true
            setOnClickListener { onClick() }
        }
        box.addView(TextView(this).apply {
            text = title; textSize = 20f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        box.addView(TextView(this).apply {
            text = desc; textSize = 15f; setTextColor(Color.rgb(175, 175, 190))
            setPadding(0, dp(6), 0, 0)
        })
        root.addView(box)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
