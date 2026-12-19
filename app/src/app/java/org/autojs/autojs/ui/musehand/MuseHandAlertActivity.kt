package org.autojs.autojs.ui.musehand

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import org.autojs.autojs.ui.BaseActivity

/** 重要提醒: 像正常来电一样响铃+全屏弹窗. 尊重静音/勿扰, 不突破. */
class MuseHandAlertActivity : BaseActivity() {
    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true); setTurnScreenOn(true)
        }
        val title = intent.getStringExtra("title") ?: "重要提醒"
        val body = intent.getStringExtra("body") ?: ""
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(32), dp(48), dp(32), dp(48)); setBackgroundColor(Color.BLACK)
        }
        root.addView(TextView(this).apply {
            text = "✦ $title"; textSize = 36f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = body; textSize = 20f; setTextColor(Color.rgb(210, 210, 225))
            gravity = Gravity.CENTER; setPadding(0, dp(24), 0, dp(48))
        })
        root.addView(Button(this).apply {
            text = "知道了（关闭提醒）"; textSize = 24f; isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(84))
            setOnClickListener { finish() }
        })
        setContentView(root)
        ringRespectingSilent()
    }

    private fun ringRespectingSilent() {
        val am = getSystemService(AudioManager::class.java)
        if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(this, uri)?.apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isLooping = true
            play()
        }
    }

    override fun onDestroy() { ringtone?.stop(); super.onDestroy() }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    companion object {
        /** 发全屏通知 (像来电). 需用户授权全屏通知; 静音/勿扰时系统自行决定, 不突破. */
        fun show(context: Context, title: String, body: String) {
            val intent = Intent(context, MuseHandAlertActivity::class.java)
                .putExtra("title", title).putExtra("body", body)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val pi = PendingIntent.getActivity(
                context, 7, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val nm = context.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nm.createNotificationChannel(
                    NotificationChannel("musehand_alert", "重要提醒（像来电一样）", NotificationManager.IMPORTANCE_HIGH)
                )
            }
            val notification = NotificationCompat.Builder(context, "musehand_alert")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title).setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setFullScreenIntent(pi, true)
                .setContentIntent(pi).setAutoCancel(true).build()
            nm.notify(7, notification)
            context.startActivity(intent)
        }
    }
}
