package com.example.myandroidapp
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sin
class MainActivity : AppCompatActivity() {
    private var track: AudioTrack? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Нажми на экран для звука"
            textSize = 22f
            gravity = Gravity.CENTER
            setOnClickListener { playBeep() } }
        setContentView(tv)
        playBeep() }
    private fun playBeep() {
        track?.stop()
        track?.release()
        val sampleRate = 22050
        val count = sampleRate / 4
        val pcm = ShortArray(count) { i ->
            val env = 1.0 - i.toDouble() / count
            (sin(2.0 * Math.PI * 660.0 * i / sampleRate) * env * Short.MAX_VALUE * 0.4)
                .toInt().toShort() }
        track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build())
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build())
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build().apply {
                write(pcm, 0, pcm.size)
                play() }}
    override fun onDestroy() {
        track?.release()
        track = null
        super.onDestroy() } }
