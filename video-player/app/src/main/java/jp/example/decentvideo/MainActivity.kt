package jp.example.decentvideo

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.activity.ComponentActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.ui.PlayerView
import com.decent.usbaudio.UsbAudioPermissionHelper
import com.decent.usbaudio.media3.UsbAudioSink

@OptIn(UnstableApi::class)
class MainActivity : ComponentActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var statusText: TextView
    private var player: ExoPlayer? = null
    private var usbSink: UsbAudioSink? = null

    private val openVideo = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some document providers do not offer persistable grants.
            }
            play(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)
        statusText = findViewById(R.id.statusText)
        findViewById<Button>(R.id.openVideoButton).setOnClickListener {
            openVideo.launch(arrayOf("video/*"))
        }

        // Claim a USB Audio device as soon as Android launches the app
        // in response to a USB_DEVICE_ATTACHED intent.
        UsbAudioPermissionHelper.handleIntent(applicationContext, intent)

        buildPlayer()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        UsbAudioPermissionHelper.handleIntent(applicationContext, intent)
    }

    private fun buildPlayer() {
        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: android.content.Context,
                enableFloatOutput: Boolean,
                enableOffload: Boolean
            ): AudioSink {
                // Keep the decoded PCM in float form for the USB driver path.
                // The USB sink bypasses AudioFlinger when a supported DAC has
                // been detected and permission has been granted.
                val delegate = DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(true)
                    .build()

                return UsbAudioSink(delegate, context).also {
                    usbSink = it
                }
            }
        }
        renderersFactory.setExtensionRendererMode(
            DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
        )

        val loadControl = UsbAudioSink.wrapLoadControl(
            DefaultLoadControl.Builder().build()
        ) {
            usbSink?.isNativeEngineActive == true
        }

        val exoPlayer = ExoPlayer.Builder(this)
            .setRenderersFactory(renderersFactory)
            .setLoadControl(loadControl)
            .build()

        player = exoPlayer
        playerView.player = exoPlayer
        usbSink?.attachToPlayer(exoPlayer)
    }

    private fun play(uri: Uri) {
        val exoPlayer = player ?: return
        statusText.text = "再生中：USB DACが利用可能なら直接出力"
        exoPlayer.setMediaItem(MediaItem.fromUri(uri))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    override fun onDestroy() {
        playerView.player = null
        usbSink?.detachFromPlayer()
        player?.release()
        player = null
        usbSink = null
        super.onDestroy()
    }
}
