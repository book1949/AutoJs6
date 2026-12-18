package org.autojs.autojs.permission

import android.Manifest
import android.content.Context
import android.widget.Toast

/**
 * MuseHand 权限手动开关.
 *
 * 权限全部保留, 用户可在「权限开关」页逐项开/关.
 * 关掉的组: 脚本请求运行时权限时被过滤, 通知监听回调被丢弃.
 * 状态存 SharedPreferences, 默认全部开启 (与改造前行为一致).
 */
object MuseHandPermissionGate {

    private const val PREFS = "musehand_permission_switches"

    data class Group(val key: String, val label: String, val permissions: List<String>)

    val GROUPS: List<Group> = listOf(
        Group("accessibility", "无障碍服务", emptyList()),
        Group("screen_capture", "录屏 / 截图", emptyList()),
        Group("overlay", "悬浮窗", listOf(Manifest.permission.SYSTEM_ALERT_WINDOW)),
        Group("notification_listener", "通知监听", emptyList()),
        Group("all_files", "所有文件访问", listOf("android.permission.MANAGE_EXTERNAL_STORAGE")),
        Group("sms", "短信", listOf(
            Manifest.permission.SEND_SMS, Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS, Manifest.permission.RECEIVE_MMS,
            Manifest.permission.RECEIVE_WAP_PUSH,
        )),
        Group("contacts", "通讯录", listOf(
            Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.GET_ACCOUNTS,
        )),
        Group("location", "定位", listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
        )),
        Group("camera", "相机", listOf(Manifest.permission.CAMERA)),
        Group("microphone", "麦克风", listOf(Manifest.permission.RECORD_AUDIO)),
        Group("phone", "电话", listOf(
            Manifest.permission.READ_PHONE_STATE, Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CALL_LOG, Manifest.permission.WRITE_CALL_LOG,
        )),
        Group("calendar", "日历", listOf(
            Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR,
        )),
        Group("storage", "存储 / 媒体", listOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO,
        )),
        Group("bluetooth", "蓝牙", listOf(
            Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
        )),
        Group("notifications", "发送通知", listOf(Manifest.permission.POST_NOTIFICATIONS)),
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @JvmStatic
    fun isEnabled(context: Context, key: String): Boolean =
        prefs(context).getBoolean(key, true)

    @JvmStatic
    fun setEnabled(context: Context, key: String, enabled: Boolean) {
        prefs(context).edit().putBoolean(key, enabled).apply()
    }

    @JvmStatic
    fun groupOf(permission: String): Group? =
        GROUPS.firstOrNull { permission in it.permissions }

    /** 过滤掉用户已关掉的权限组, 返回仍可请求的权限. */
    @JvmStatic
    fun filterRequestable(context: Context, permissions: Array<String>): Array<String> {
        val blocked = mutableListOf<String>()
        val allowed = permissions.filter { raw ->
            val p = if (raw.startsWith("android.permission.")) raw
            else "android.permission." + raw.uppercase()
            val group = groupOf(p)
            val ok = group == null || isEnabled(context, group.key)
            if (!ok) blocked.add(group!!.label)
            ok
        }
        if (blocked.isNotEmpty()) {
            Toast.makeText(
                context.applicationContext,
                "MuseHand 权限开关已关: ${blocked.distinct().joinToString()}，已拒绝脚本请求",
                Toast.LENGTH_LONG,
            ).show()
        }
        return allowed.toTypedArray()
    }
}
