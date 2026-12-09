Kotlin

package com.setmusical.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.media.MediaPlayer
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private var player: MediaPlayer? = null
    private var selectedMusic: Uri? = null
    private lateinit var musicName: TextView
    private lateinit var playButton: Button

    private val neon = Color.rgb(57, 255, 20)
    private val black = Color.rgb(10, 10, 10)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 45, 28, 25)
            setBackgroundColor(black)
        }

        val title = TextView(this).apply {
            text = "SET MUSICAL"
            textSize = 30f
            setTextColor(neon)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "SMART DJ PLAYER"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        musicName = TextView(this).apply {
            text = "Nenhuma música seleccionada"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 55, 10, 55)
        }

        val chooseButton = Button(this).apply {
            text = "＋  ESCOLHER MÚSICAS"
            setTextColor(Color.BLACK)
            setBackgroundColor(neon)
            setOnClickListener { chooseMusic() }
        }

        playButton = Button(this).apply {
            text = "▶  REPRODUZIR"
            setOnClickListener { togglePlayback() }
        }

        val footer = TextView(this).apply {
            text = "MÚSICA • RITMO • ENERGIA"
            setTextColor(neon)
            gravity = Gravity.CENTER
            setPadding(0, 45, 0, 0)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(musicName)
        layout.addView(chooseButton)
        layout.addView(playButton)
        layout.addView(footer)

        setContentView(layout)
    }

    private fun chooseMusic() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "audio/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Legacy file picker result")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            selectedMusic = data?.data
            musicName.text = "Música seleccionada:\n${selectedMusic}"
        }
    }

    private fun togglePlayback() {
        val uri = selectedMusic

        if (uri == null) {
            Toast.makeText(
                this, "Escolhe primeiro uma música",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            if (player?.isPlaying == true) {
                player?.pause()
                playButton.text = "▶  REPRODUZIR"
            } else if (player != null) {
                player?.start()
                playButton.text = "Ⅱ  PAUSAR"
            } else {
                player = MediaPlayer().apply {
                    setDataSource(this@MainActivity, uri)
                    setOnCompletionListener {
                        playButton.text = "▶  REPRODUZIR"
                        release()
                        player = null
                    }
                    prepare()
                    start()
                }
                playButton.text = "Ⅱ  PAUSAR"
            }
        } catch (e: Exception) {
            Toast.makeText(
                this, "Não foi possível reproduzir a música",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
