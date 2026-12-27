package com.ropul.player

import android.app.Activity
import android.os.Bundle
import android.net.Uri
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Typeface
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.interfaces.IMedia
import org.videolan.libvlc.util.VLCVideoLayout

class MainActivity : Activity() {

    private lateinit var libVLC: LibVLC
    private lateinit var player: MediaPlayer
    private lateinit var videoLayout: VLCVideoLayout
    private lateinit var urlInput: EditText
    private lateinit var subtitleInput: EditText

    private val pickVideo = 101
    private val pickSubtitle = 102

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(12, 12, 18)
        window.navigationBarColor = Color.rgb(12, 12, 18)

        libVLC = LibVLC(this, arrayListOf("--no-drop-late-frames"))
        player = MediaPlayer(libVLC)

        createInterface()
    }

    private fun createInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 15, 22))
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }

        val title = TextView(this).apply {
            text = "ROPUL PLAYER"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(16))
        }
        root.addView(title)

        videoLayout = VLCVideoLayout(this)
        videoLayout.setBackgroundColor(Color.BLACK)

        root.addView(
            videoLayout,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        player.attachViews(videoLayout, null, true, false)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        addButton(controls, "▶ Play") {
            if (!player.isPlaying) player.play()
        }

        addButton(controls, "Ⅱ Pause") {
            player.pause()
        }

        addButton(controls, "■ Stop") {
            player.stop()
        }

        root.addView(controls)

        urlInput = EditText(this).apply {
            hint = "Video URL (MP4 / MKV / HLS...)"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(Color.rgb(35, 35, 45))
        }

        root.addView(
            urlInput,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(12)
            }
        )

        addFullButton(root, "▶ Play Online Video") {
            val url = urlInput.text.toString().trim()
            if (url.startsWith("http://") || url.startsWith("https://")) {
                player.play(Uri.parse(url))
            } else {
                toast("সঠিক Video URL দিন")
            }
        }

        addFullButton(root, "📁 Open Local Video") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "video/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            startActivityForResult(intent, pickVideo)
        }

        subtitleInput = EditText(this).apply {
            hint = "Online Subtitle URL (.srt / .ass / .vtt)"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(Color.rgb(35, 35, 45))
        }

        root.addView(
            subtitleInput,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(8)
            }
        )

        addFullButton(root, "CC Add Online Subtitle") {
            val url = subtitleInput.text.toString().trim()
            if (url.startsWith("http://") || url.startsWith("https://")) {
                addSubtitle(Uri.parse(url))
            } else {
                toast("সঠিক Subtitle URL দিন")
            }
        }

        addFullButton(root, "📄 Open Local Subtitle") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "*/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            startActivityForResult(intent, pickSubtitle)
        }

        setContentView(root)
    }

    private fun addButton(
        parent: LinearLayout,
        text: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            this.text = text
            textSize = 12f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(45, 45, 60))
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(3), dp(8), dp(3), dp(8))
            }
        )
    }

    private fun addFullButton(
        parent: LinearLayout,
        text: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(80, 45, 160))
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply {
                topMargin = dp(5)
            }
        )
    }

    private fun addSubtitle(uri: Uri) {
        try {
            val success = player.addSlave(
                IMedia.Slave.Type.Subtitle,
                uri,
                true
            )
            toast(if (success) "Subtitle যোগ করা হয়েছে" else "Subtitle লোড হয়নি")
        } catch (e: Exception) {
            toast("Subtitle Error: ${e.message}")
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return
        val uri = data?.data ?: return

        when (requestCode) {
            pickVideo -> player.play(uri)
            pickSubtitle -> addSubtitle(uri)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onStart() {
        super.onStart()
        if (::player.isInitialized && ::videoLayout.isInitialized) {
            player.attachViews(videoLayout, null, true, false)
        }
    }

    override fun onStop() {
        if (::player.isInitialized) {
            player.detachViews()
        }
        super.onStop()
    }

    override fun onDestroy() {
        if (::player.isInitialized) player.release()
        if (::libVLC.isInitialized) libVLC.release()
        super.onDestroy()
    }
}
