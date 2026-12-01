package com.example.noticiasuteq

import android.content.Intent
import android.graphics.Color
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
import com.example.noticiasuteq.models.Noticia
import com.example.noticiasuteq.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class NoticiasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_noticias)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        cargarNoticias()
    }

    private fun cargarNoticias() {
        lifecycleScope.launch {
            try {

                val noticias = SupabaseManager.client.from("noticias")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Noticia>()

                val datos = noticias.map {
                    mapOf(
                        "categoria" to it.categoria.orEmpty(),
                        "titulo" to it.titulo.orEmpty(),
                        "imagen" to it.imagen.orEmpty(),
                        "fecha" to "Publicada el: ${it.fechaPublicacion.orEmpty()}",
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@NoticiasActivity, datos, R.layout.ly_noticia,
                    arrayOf("categoria", "titulo", "imagen", "fecha", "url"),
                    intArrayOf(R.id.txtCategoria, R.id.txtTitulo, R.id.imgPortada,
                        R.id.txtFecha, R.id.txtEnlace)
                )
                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
                        // Imagen de portada con Glide
                        R.id.imgPortada -> {
                            Glide.with(this@NoticiasActivity)
                                .load(data as? String)
                                .into(view as ImageView)
                            true
                        }
                        // Categoría: dorado si es "Académica", verde en los demás casos
                        R.id.txtCategoria -> {
                            val categoria = data as? String ?: ""
                            (view as TextView).text = categoria
                            view.setTextColor(
                                if (categoria.equals("Académica", true)) Color.parseColor("#D4B500")
                                else Color.parseColor("#2E7D32")
                            )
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
                findViewById<ListView>(R.id.lstNoticias).adapter = adapter
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@NoticiasActivity, e)
            }
        }
    }

    private fun abrirEnlace(url: String) {
        if (url.isBlank()) return
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}
