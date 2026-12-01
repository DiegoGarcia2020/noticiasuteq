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
import com.example.noticiasuteq.models.Video
import com.example.noticiasuteq.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class VideosActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_videos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Al tocar la portada (o cualquier parte del elemento) se abre el video
        val lvVideos = findViewById<ListView>(R.id.lstVideos)
        lvVideos.setOnItemClickListener { parent, _, position, _ ->
            val video = parent.getItemAtPosition(position) as? Map<*, *>
                ?: return@setOnItemClickListener
            abrirEnlace(video["url"] as? String ?: "")
        }
        cargarVideos()
    }

    private fun cargarVideos() {
        lifecycleScope.launch {
            try {
                // Últimos 10 videos, del más reciente al más antiguo
                val videos = SupabaseManager.client.from("videos_youtube")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Video>()

                val datos = videos.map {
                    mapOf(
                        "titulo" to it.titulo.orEmpty(),
                        "imagen" to it.imagen.orEmpty(),
                        "fecha" to "Publicado el: ${it.fechaPublicacion.orEmpty()}",
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@VideosActivity, datos, R.layout.ly_video,
                    arrayOf("titulo", "imagen", "fecha", "url"),
                    intArrayOf(R.id.txtTitulo, R.id.imgPortada, R.id.txtFecha, R.id.txtEnlace)
                )
                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
                        // Portada del video con Glide
                        R.id.imgPortada -> {
                            Glide.with(this@VideosActivity)
                                .load(data as? String)
                                .into(view as ImageView)
                            true
                        }
                        // Enlace subrayado que abre el video en YouTube o en el navegador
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
                findViewById<ListView>(R.id.lstVideos).adapter = adapter
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@VideosActivity, e)
            }
        }
    }

    private fun abrirEnlace(url: String) {
        if (url.isBlank()) return
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}
