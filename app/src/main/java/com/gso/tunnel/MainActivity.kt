package com.gso.tunnel

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.BufferedReader
import java.io.StringReader

class MainActivity : Activity() {
    private lateinit var backend: GoBackend
    private val tunnel = object : Tunnel {
        override fun getName() = "gso-tunnel"
        override fun onStateChange(newState: Tunnel.State) { runOnUiThread { status.text = "Estado: $newState" } }
    }
    private lateinit var status: TextView
    private lateinit var configInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        backend = GoBackend(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(0xFF090D18.toInt())
        }
        fun label(text: String, size: Float) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(0xFFF4F7FF.toInt())
        }
        root.addView(label("GSO TUNNEL", 28f))
        root.addView(label("Sua conexão. Seu controle.", 14f))
        status = label("Estado: desconectado", 16f)
        root.addView(status)
        configInput = EditText(this).apply {
            hint = "Cole aqui sua configuração WireGuard"
            setHintTextColor(0xFF8993A8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF182238.toInt())
            minLines = 8
            gravity = android.view.Gravity.TOP
            setPadding(16, 16, 16, 16)
        }
        root.addView(configInput, LinearLayout.LayoutParams(-1, 0, 1f))
        val connect = Button(this).apply { text = "CONECTAR"; setOnClickListener { connectTunnel() } }
        root.addView(connect)
        val disconnect = Button(this).apply { text = "DESCONECTAR"; setOnClickListener { disconnectTunnel() } }
        root.addView(disconnect)
        setContentView(root)
    }

    private fun connectTunnel() {
        val raw = configInput.text.toString()
        if (raw.isBlank()) { status.text = "Cole uma configuração WireGuard válida."; return }
        try {
            val config = Config.parse(BufferedReader(StringReader(raw)))
            val intent = GoBackend.VpnService.prepare(this)
            if (intent != null) startActivityForResult(intent, 77)
            else bringTunnelUp(config)
        } catch (e: Exception) { status.text = "Configuração inválida: ${e.message}" }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 77 && resultCode == RESULT_OK) {
            try {
                val config = Config.parse(BufferedReader(StringReader(configInput.text.toString())))
                bringTunnelUp(config)
            } catch (e: Exception) { status.text = "Falha: ${e.message}" }
        }
    }

    private fun bringTunnelUp(config: Config) {
        Thread {
            try { backend.setState(tunnel, Tunnel.State.UP, config) }
            catch (e: Exception) { runOnUiThread { status.text = "Falha ao conectar: ${e.message}" } }
        }.start()
    }

    private fun disconnectTunnel() {
        Thread {
            try { backend.setState(tunnel, Tunnel.State.DOWN, null) }
            catch (e: Exception) { runOnUiThread { status.text = "Falha ao desconectar: ${e.message}" } }
        }.start()
    }
}
