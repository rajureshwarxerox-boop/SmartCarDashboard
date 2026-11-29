package com.mangesh.smartcardashboard
import android.app.AlertDialog
import android.app.Activity
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var songTitle: TextView
    private lateinit var artist: TextView
    private lateinit var playButton: Button
    private var isPlaying = false
    private var selectedMap = "Mappls"

    private val mediaReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent ?: return
            songTitle.text = intent.getStringExtra("title") ?: "No music playing"
            artist.text = intent.getStringExtra("artist") ?: "Start your music app"
            isPlaying = intent.getBooleanExtra("playing", false)
            playButton.text = if (isPlaying) "Ⅱ" else "▶"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        buildDashboard()
        registerReceiver(mediaReceiver, IntentFilter(MediaSessionListener.ACTION_UPDATE), RECEIVER_NOT_EXPORTED)
        if (!isNotificationAccessEnabled()) {
            AlertDialog.Builder(this).setTitle("Enable automatic music detection")
                .setMessage("Allow Smart Car Dashboard to read active media-session information so it can show the currently playing app, song and playback controls. It does not read messages or contacts.")
                .setPositiveButton("Open permission settings") { _, _ -> startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
                .setNegativeButton("Later", null).show()
        }
    }

    private fun isNotificationAccessEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        return enabled.contains(packageName)
    }

    private fun buildDashboard() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(14, 10, 14, 10); background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(3,8,20), Color.rgb(0,24,55))) }
        val top = TextView(this).apply { text = "◈  SMART CAR DASHBOARD                                      Wi-Fi  •  Bluetooth      " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()); setTextColor(Color.WHITE); textSize = 17f; setPadding(8,4,8,12) }
        root.addView(top)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val mapCard = card(); mapCard.orientation = LinearLayout.VERTICAL
        val mapHeader = TextView(this).apply { text = "LIVE NAVIGATION"; setTextColor(Color.CYAN); textSize = 17f; setPadding(14,12,8,8); typeface = Typeface.DEFAULT_BOLD }
        mapCard.addView(mapHeader)
        val mapInfo = TextView(this).apply { text = "Choose a navigation app to start.\n\nThe selected app opens with live turn-by-turn navigation."; gravity = Gravity.CENTER; setTextColor(Color.WHITE); textSize = 22f }
        mapCard.addView(mapInfo, LinearLayout.LayoutParams(-1,0,1f))
        val mapButtons = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        mapButtons.addView(actionButton("MAPPLS") { selectedMap = "Mappls"; openMappls() })
        mapButtons.addView(actionButton("GOOGLE MAPS") { selectedMap = "Google Maps"; openGoogleMaps() })
        mapCard.addView(mapButtons)
        row.addView(mapCard, LinearLayout.LayoutParams(0,-1,1.65f))

        val right = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val musicCard = card().apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL; setPadding(18,12,18,12) }
        musicCard.addView(label("NOW PLAYING  •  AUTO DETECT", Color.CYAN, 15f))
        songTitle = label("No music playing", Color.WHITE, 23f); songTitle.typeface = Typeface.DEFAULT_BOLD
        artist = label("Start Spotify or your local music app", Color.LTGRAY, 16f)
        musicCard.addView(songTitle); musicCard.addView(artist)
        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER }
        controls.addView(actionButton("|◀") { mediaCommand(MediaSessionListener.ACTION_PREVIOUS) })
        playButton = actionButton("▶") { mediaCommand(MediaSessionListener.ACTION_PLAY_PAUSE) }
        controls.addView(playButton)
        controls.addView(actionButton("▶|") { mediaCommand(MediaSessionListener.ACTION_NEXT) })
        musicCard.addView(controls)
        right.addView(musicCard, LinearLayout.LayoutParams(-1,0,1.3f))
        val bottomRight = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val speedCard = card().apply { gravity = Gravity.CENTER; orientation = LinearLayout.VERTICAL }
        speedCard.addView(label("GPS SPEED", Color.CYAN, 15f)); speedCard.addView(label("0 km/h", Color.WHITE, 34f))
        bottomRight.addView(speedCard, LinearLayout.LayoutParams(0,-1,1f))
        val timeCard = card().apply { gravity = Gravity.CENTER; orientation = LinearLayout.VERTICAL }
        timeCard.addView(label(SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()), Color.WHITE, 28f)); timeCard.addView(label(SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date()), Color.LTGRAY, 14f))
        bottomRight.addView(timeCard, LinearLayout.LayoutParams(0,-1,1f))
        right.addView(bottomRight, LinearLayout.LayoutParams(-1,0,0.8f))
        val rightParams = LinearLayout.LayoutParams(0,-1,1f).apply { leftMargin = 10 }
        row.addView(right,rightParams)
        root.addView(row, LinearLayout.LayoutParams(-1,0,1f))
        val dock = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL; setPadding(4,12,4,4) }
        listOf("APPS", "MAPPLS", "GOOGLE MAPS", "MUSIC", "SETTINGS").forEach { name -> dock.addView(actionButton(name) { when(name) { "MAPPLS" -> openMappls(); "GOOGLE MAPS" -> openGoogleMaps(); "MUSIC" -> openMusicChooser(); "SETTINGS" -> startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)); else -> openMusicChooser() } }) }
        root.addView(dock)
        setContentView(root)
    }

    private fun card() = LinearLayout(this).apply { background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(8,22,48), Color.rgb(3,12,30))).also { it.cornerRadius = 22f; it.setStroke(2, Color.rgb(0,105,220)) }; setPadding(8,8,8,8) }
    private fun label(text: String, color: Int, size: Float) = TextView(this).apply { this.text=text; setTextColor(color); textSize=size; gravity=Gravity.CENTER; setPadding(6,6,6,6) }
    private fun actionButton(text: String, click: () -> Unit) = Button(this).apply { this.text=text; textSize=13f; setTextColor(Color.WHITE); setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(0,93,180))); setOnClickListener { click() }; isAllCaps=false }
    private fun mediaCommand(action: String) { startService(Intent(this, MediaSessionListener::class.java).setAction(action)) }
    private fun openMappls() { launchFirst(listOf("com.mmi.maps"), "geo:0,0?q=Khamgaon") }
    private fun openGoogleMaps() { launchFirst(listOf("com.google.android.apps.maps"), "google.navigation:q=Khamgaon") }
    private fun launchFirst(packages: List<String>, uri: String) {
        val pm = packageManager
        val intent = packages.firstNotNullOfOrNull { pm.getLaunchIntentForPackage(it) } ?: Intent(Intent.ACTION_VIEW, android.net.Uri.parse(uri))
        try { startActivity(intent) } catch (_: Exception) { Toast.makeText(this,"Navigation app not found. Please install it.",Toast.LENGTH_LONG).show() }
    }
    private fun openMusicChooser() {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)
        try { startActivity(Intent.createChooser(i,"Choose music app")) } catch (_: Exception) { Toast.makeText(this,"Install a music player first.",Toast.LENGTH_SHORT).show() }
    }
    override fun onDestroy() { try { unregisterReceiver(mediaReceiver) } catch (_: Exception) {}; super.onDestroy() }
}
