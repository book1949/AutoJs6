package org.autojs.autojs.ui.settings

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.autojs.autojs.core.notification.NotificationListenerService
import org.autojs.autojs.permission.MuseHandPermissionGate

/**
 * MuseHand 权限开关页: 权限全部保留, 逐项手动开/关.
 * 开关 = 用户意图 (SharedPreferences); 关掉后脚本请求被拒绝.
 * 每项显示系统授权状态, 点「系统设置」跳对应开关页.
 */
class PermissionSwitchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "MuseHand 权限开关"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 32)
        }
        root.addView(TextView(this).apply {
            text = "权限全部保留，由你逐项开/关。关掉的权限，脚本请求会被拒绝；" +
                "已在系统里授予的，建议再点「系统设置」一并关掉。"
            textSize = 14f
            setPadding(0, 0, 0, 32)
        })
        MuseHandPermissionGate.GROUPS.forEach { group -> root.addView(row(group)) }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun row(group: MuseHandPermissionGate.Group): LinearLayout {
        val status = TextView(this).apply { textSize = 12f }
        fun refresh() { status.text = "系统状态: ${systemStatus(group)}" }
        refresh()
        val switch = Switch(this).apply {
            isChecked = MuseHandPermissionGate.isEnabled(this@PermissionSwitchActivity, group.key)
            setOnCheckedChangeListener { _, checked ->
                MuseHandPermissionGate.setEnabled(this@PermissionSwitchActivity, group.key, checked)
                Toast.makeText(
                    this@PermissionSwitchActivity,
                    "${group.label} 已${if (checked) "开启" else "关闭"}",
                    Toast.LENGTH_SHORT,
                ).show()
                refresh()
            }
        }
        val settingsBtn = Button(this).apply {
            text = "系统设置"
            setOnClickListener { openSystemSettings(group) }
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 20, 0, 20)
            addView(LinearLayout(this@PermissionSwitchActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                addView(TextView(this@PermissionSwitchActivity).apply {
                    text = group.label; textSize = 16f
                })
                addView(status)
            })
            addView(switch)
            addView(settingsBtn)
        }
    }

    private fun systemStatus(group: MuseHandPermissionGate.Group): String = when (group.key) {
        "notification_listener" ->
            if (NotificationListenerService.isNotificationListenerEnabled(this)) "已开启" else "未开启"
        "overlay" -> if (Settings.canDrawOverlays(this)) "已开启" else "未开启"
        "all_files" -> if (Build.VERSION.SDK_INT >= 30 &&
            android.os.Environment.isExternalStorageManager()) "已开启" else "未开启/不适用"
        "accessibility", "screen_capture" -> "见系统设置/使用时授权"
        else -> {
            val granted = group.permissions.count {
                checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
            }
            when {
                group.permissions.isEmpty() -> "—"
                granted == group.permissions.size -> "已授权"
                granted == 0 -> "未授权"
                else -> "部分授权 ($granted/${group.permissions.size})"
            }
        }
    }

    private fun openSystemSettings(group: MuseHandPermissionGate.Group) {
        val intent = when (group.key) {
            "accessibility" -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            "notification_listener" -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            "overlay" -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"),
            )
            "all_files" -> if (Build.VERSION.SDK_INT >= 30) Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName"),
            ) else appDetails()
            else -> appDetails()
        }
        runCatching { startActivity(intent) }
            .onFailure { runCatching { startActivity(appDetails()) } }
    }

    private fun appDetails() = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:$packageName"),
    )

    companion object {
        fun launch(context: Context) {
            context.startActivity(Intent(context, PermissionSwitchActivity::class.java))
        }
    }
}
