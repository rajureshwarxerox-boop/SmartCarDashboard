package com.mangesh.smartcardashboard

import android.app.AlertDialog
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
    private lateinit var clock: TextView
    private lateinit var date: TextView

    private var isPlaying = false
    private var selectedMap = "Mappls"

    private val handler = Handler(Looper.getMainLooper())

    private val clockUpdater = object : Runnable {
        override fun run() {
            clock.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            date.text = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
            handler.postDelayed(this, 1000)
        }
    }

    private val mediaReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent ?: return

            songTitle.text =
                intent.getStringExtra("title") ?: "No music playing"

            artist.text =
                intent.getStringExtra("artist") ?: "Start your music app"

            isPlaying = intent.getBooleanExtra("playing", false)

            playButton.text = if (isPlaying) "Ⅱ" else "▶"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)

        buildDashboard()

        registerReceiver(
            mediaReceiver,
            IntentFilter(MediaSessionListener.ACTION_UPDATE),
            RECEIVER_NOT_EXPORTED
        )

        handler.post(clockUpdater)

        if (!isNotificationAccessEnabled()) {
            AlertDialog.Builder(this)
                .setTitle("Enable Music Detection")
                .setMessage(
                    "Allow notification access to detect active music sessions and show playback controls."
                )
                .setPositiveButton("Open Settings") { _, _ ->
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
                .setNegativeButton("Later", null)
                .show()
        }
    }

    private fun isNotificationAccessEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        ) ?: return false

        return enabled.contains(packageName)
    }

    private fun buildDashboard() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 12)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(2, 7, 19),
                    Color.rgb(5, 20, 43),
                    Color.rgb(0, 12, 30)
                )
            )
        }

        // TOP BAR

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = TextView(this).apply {
            text = "◈  SMART DRIVE"
            setTextColor(Color.CYAN)
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
        }

        top.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val clockBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }

        clock = TextView(this).apply {
            text = "--:--"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        date = TextView(this).apply {
            text = "Loading date"
            textSize = 12f
            setTextColor(Color.LTGRAY)
        }

        clockBox.addView(clock)
        clockBox.addView(date)
        top.addView(clockBox)

        root.addView(
            top,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = 14
            }
        )

        // MAIN CONTENT

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        // MAP PANEL

        val mapCard = card().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 15, 18, 15)
        }

        val mapTitle = label(
            "LIVE NAVIGATION",
            Color.CYAN,
            18f
        )

        mapTitle.gravity = Gravity.START
        mapTitle.typeface = Typeface.DEFAULT_BOLD

        mapCard.addView(mapTitle)

        val mapDisplay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(4, 19, 39),
                    Color.rgb(7, 31, 55)
                )
            ).apply {
                cornerRadius = 20f
                setStroke(1, Color.rgb(0, 145, 210))
            }
        }

        val mapIcon = label("◎", Color.CYAN, 65f)

        val mapText = label(
            "NAVIGATION READY",
            Color.WHITE,
            21f
        )

        mapText.typeface = Typeface.DEFAULT_BOLD

        val mapSub = label(
            "Choose your navigation app",
            Color.LTGRAY,
            14f
        )

        mapDisplay.addView(mapIcon)
        mapDisplay.addView(mapText)
        mapDisplay.addView(mapSub)

        mapCard.addView(
            mapDisplay,
            LinearLayout.LayoutParams(-1, 0, 1f).apply {
                topMargin = 12
                bottomMargin = 12
            }
        )

        val mapButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        mapButtons.addView(
            actionButton("MAPPLS") {
                selectedMap = "Mappls"
                openMappls()
            }
        )

        mapButtons.addView(
            actionButton("GOOGLE MAPS") {
                selectedMap = "Google Maps"
                openGoogleMaps()
            }
        )

        mapCard.addView(mapButtons)

        row.addView(
            mapCard,
            LinearLayout.LayoutParams(0, -1, 2.1f)
        )

        // RIGHT PANEL

        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val musicCard = card().apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }

        musicCard.addView(
            label("♫  NOW PLAYING", Color.CYAN, 17f)
        )

        songTitle = label(
            "No music playing",
            Color.WHITE,
            21f
        )

        songTitle.typeface = Typeface.DEFAULT_BOLD

        artist = label(
            "Start your music app",
            Color.LTGRAY,
            14f
        )

        musicCard.addView(songTitle)
        musicCard.addView(artist)

        val controls = LinearLayout(this).apply {
            gravity = Gravity.CENTER
        }

        controls.addView(
            actionButton("|◀") {
                mediaCommand(MediaSessionListener.ACTION_PREVIOUS)
            }
        )

        playButton = actionButton("▶") {
            mediaCommand(MediaSessionListener.ACTION_PLAY_PAUSE)
        }

        controls.addView(playButton)

        controls.addView(
            actionButton("▶|") {
                mediaCommand(MediaSessionListener.ACTION_NEXT)
            }
        )

        musicCard.addView(controls)

        right.addView(
            musicCard,
            LinearLayout.LayoutParams(-1, 0, 1.3f)
        )

        // SPEED PANEL

        val speedCard = card().apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        speedCard.addView(
            label("GPS SPEED", Color.CYAN, 15f)
        )

        speedCard.addView(
            label("-- km/h", Color.WHITE, 34f).apply {
                typeface = Typeface.DEFAULT_BOLD
            }
        )

        speedCard.addView(
            label("GPS connection pending", Color.LTGRAY, 12f)
        )

        right.addView(
            speedCard,
            LinearLayout.LayoutParams(-1, 0, 0.7f).apply {
                topMargin = 10
            }
        )

        row.addView(
            right,
            LinearLayout.LayoutParams(0, -1, 1f).apply {
                leftMargin = 12
            }
        )

        root.addView(
            row,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        // BOTTOM DOCK

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        }

        listOf(
            "APPS",
            "MAPPLS",
            "GOOGLE MAPS",
            "MUSIC",
            "SETTINGS"
        ).forEach { name ->

            dock.addView(
                actionButton(name) {
                    when (name) {
                        "MAPPLS" -> openMappls()
                        "GOOGLE MAPS" -> openGoogleMaps()
                        "MUSIC" -> openMusicChooser()
                        "SETTINGS" ->
                            startActivity(
                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            )
                        else -> openMusicChooser()
                    }
                }
            )
        }

        root.addView(dock)

        setContentView(root)
    }

    private fun card() = LinearLayout(this).apply {

        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.rgb(8, 25, 49),
                Color.rgb(3, 12, 29)
            )
        ).apply {
            cornerRadius = 24f
            setStroke(2, Color.rgb(0, 125, 205))
        }

        setPadding(10, 10, 10, 10)
    }

    private fun label(
        text: String,
        color: Int,
        size: Float
    ) = TextView(this).apply {

        this.text = text
        setTextColor(color)
        textSize = size
        gravity = Gravity.CENTER
        setPadding(6, 7, 6, 7)
    }

    private fun actionButton(
        text: String,
        click: () -> Unit
    ) = Button(this).apply {

        this.text = text
        textSize = 12f
        setTextColor(Color.WHITE)

        setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(0, 91, 165)
            )
        )

        isAllCaps = false
        setOnClickListener { click() }
    }

    private fun mediaCommand(action: String) {
        startService(
            Intent(this, MediaSessionListener::class.java)
                .setAction(action)
        )
    }

    private fun openMappls() {
        launchFirst(
            listOf("com.mmi.maps"),
            "geo:0,0?q=Khamgaon"
        )
    }

    private fun openGoogleMaps() {
        launchFirst(
            listOf("com.google.android.apps.maps"),
            "google.navigation:q=Khamgaon"
        )
    }

    private fun launchFirst(
        packages: List<String>,
        uri: String
    ) {
        val pm = packageManager

        val intent = packages.firstNotNullOfOrNull {
            pm.getLaunchIntentForPackage(it)
        } ?: Intent(
            Intent.ACTION_VIEW,
            android.net.Uri.parse(uri)
        )

        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Navigation app not found",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openMusicChooser() {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_APP_MUSIC)

        try {
            startActivity(
                Intent.createChooser(intent, "Choose music app")
            )
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Music app not found",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(clockUpdater)

        try {
            unregisterReceiver(mediaReceiver)
        } catch (_: Exception) {
        }

        super.onDestroy()
    }
}
