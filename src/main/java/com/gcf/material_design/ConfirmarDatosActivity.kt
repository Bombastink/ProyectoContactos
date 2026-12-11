package com.gcf.material_design

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ConfirmarDatosActivity : AppCompatActivity() {

    private var nombre: String = ""
    private var fechaNacimiento: String = ""
    private var telefono: String = ""
    private var email: String = ""
    private var descripcion: String = ""
    private var anio: Int = -1
    private var mes: Int = -1
    private var dia: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmar_datos)

        supportActionBar?.apply {
            title = getString(R.string.titulo_confirmar)
            setDisplayHomeAsUpEnabled(true)
        }

        val rootView = findViewById<View>(R.id.rootConfirmar)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        nombre = intent.getStringExtra(ContactExtras.EXTRA_NOMBRE).orEmpty()
        fechaNacimiento = intent.getStringExtra(ContactExtras.EXTRA_FECHA_NACIMIENTO).orEmpty()
        telefono = intent.getStringExtra(ContactExtras.EXTRA_TELEFONO).orEmpty()
        email = intent.getStringExtra(ContactExtras.EXTRA_EMAIL).orEmpty()
        descripcion = intent.getStringExtra(ContactExtras.EXTRA_DESCRIPCION).orEmpty()
        anio = intent.getIntExtra(ContactExtras.EXTRA_ANIO, -1)
        mes = intent.getIntExtra(ContactExtras.EXTRA_MES, -1)
        dia = intent.getIntExtra(ContactExtras.EXTRA_DIA, -1)

        val fallback = getString(R.string.sin_especificar)
        findViewById<TextView>(R.id.tvNombre).text = nombre.ifBlank { fallback }
        findViewById<TextView>(R.id.tvFechaNacimiento).text = fechaNacimiento.ifBlank { fallback }
        findViewById<TextView>(R.id.tvTelefono).text = telefono.ifBlank { fallback }
        findViewById<TextView>(R.id.tvEmail).text = email.ifBlank { fallback }
        findViewById<TextView>(R.id.tvDescripcion).text = descripcion.ifBlank { fallback }

        findViewById<Button>(R.id.btnEditarDatos).setOnClickListener {
            returnToEdit()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                returnToEdit()
            }
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            returnToEdit()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun returnToEdit() {
        val resultIntent = Intent().apply {
            putExtra(ContactExtras.EXTRA_NOMBRE, nombre)
            putExtra(ContactExtras.EXTRA_FECHA_NACIMIENTO, fechaNacimiento)
            putExtra(ContactExtras.EXTRA_TELEFONO, telefono)
            putExtra(ContactExtras.EXTRA_EMAIL, email)
            putExtra(ContactExtras.EXTRA_DESCRIPCION, descripcion)
            putExtra(ContactExtras.EXTRA_ANIO, anio)
            putExtra(ContactExtras.EXTRA_MES, mes)
            putExtra(ContactExtras.EXTRA_DIA, dia)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}
