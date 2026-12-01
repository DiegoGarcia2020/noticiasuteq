package com.example.noticiasuteq

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.noticiasuteq.data.SupabaseManager
import com.example.noticiasuteq.models.Revista
import com.example.noticiasuteq.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class RevistasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_revistas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cargarRevistas()
    }

    private fun cargarRevistas() {
        lifecycleScope.launch {
            try {

                val revistas = SupabaseManager.client.from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Revista>()

                val datos = revistas.map {
                    mapOf(
                        "imagen" to it.imagen.orEmpty(),
                        "titulo" to it.titulo.orEmpty(),
                        "fecha" to "Año: ${it.anio ?: ""} Mes ${it.mes ?: ""}",
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@RevistasActivity, datos, R.layout.ly_revista,
                    arrayOf("imagen", "titulo", "fecha", "url"),
                    intArrayOf(R.id.imgPortada, R.id.txtTitulo, R.id.txtFecha, R.id.txtEnlace)
                )
                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {

                        R.id.imgPortada -> {
                            Glide.with(this@RevistasActivity)
                                .load(data as? String)
                                .into(view as ImageView)
                            true
                        }

                        R.id.txtEnlace -> {
                            val url = data as? String ?: ""
                            (view as TextView).text = url
                            view.paintFlags = view.paintFlags or Paint.UNDERLINE_TEXT_FLAG
                            view.setOnClickListener { abrirEnlace(url) }
                            true
                        }
                        else -> false
                    }
                }
                findViewById<ListView>(R.id.lstRevistas).adapter = adapter
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@RevistasActivity, e)
            }
        }
    }

    private fun abrirEnlace(url: String) {
        if (url.isBlank()) return
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}
