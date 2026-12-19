package com.malkabul.takip.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import com.malkabul.takip.MainActivity
import java.util.Locale

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", System.currentTimeMillis()).toInt()
        val title = intent.getStringExtra("title") ?: "Depo Hatırlatıcısı"
        val message = intent.getStringExtra("message") ?: ""
        val speak = intent.getBooleanExtra("speak", true)

        showNotification(context, id, title, message)

        if (speak) {
            val speechText = if (message.isNotBlank()) "$title. $message" else title
            speakAloud(context.applicationContext, speechText)
        }
    }

    private fun showNotification(context: Context, id: Int, title: String, message: String) {
        val channelId = "malkabul_reminders_v1"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Depo Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Sesli ve titreşimli mal kabul hatırlatıcıları"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message.ifBlank { "Mal kabul hatırlatıcı zamanı geldi." })
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 400, 200, 400))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(id, notification)
    }

    private fun speakAloud(appContext: Context, text: String) {
        var tts: TextToSpeech? = null
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("tr", "TR")
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "malkabul_tts")
                Handler(Looper.getMainLooper()).postDelayed({
                    tts?.stop()
                    tts?.shutdown()
                }, 8000L)
            }
        }
    }
}
