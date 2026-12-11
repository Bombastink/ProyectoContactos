package com.gcf.material_design

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etFechaNacimiento: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etDescripcion: TextInputEditText

    private var selectedYear: Int = -1
    private var selectedMonth: Int = -1
    private var selectedDay: Int = -1

    private val confirmLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.let { applyExtras(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportActionBar?.title = getString(R.string.titulo_formulario)

        val rootView = findViewById<View>(R.id.rootMain)
        applySystemBarInsets(rootView)

        val tilFechaNacimiento = findViewById<TextInputLayout>(R.id.tilFechaNacimiento)
        etNombre = findViewById(R.id.etNombre)
        etFechaNacimiento = findViewById(R.id.etFechaNacimiento)
        etTelefono = findViewById(R.id.etTelefono)
        etEmail = findViewById(R.id.etEmail)
        etDescripcion = findViewById(R.id.etDescripcion)
        val btnSiguiente = findViewById<Button>(R.id.btnSiguiente)

        if (savedInstanceState != null) {
            selectedYear = savedInstanceState.getInt(ContactExtras.EXTRA_ANIO, -1)
            selectedMonth = savedInstanceState.getInt(ContactExtras.EXTRA_MES, -1)
            selectedDay = savedInstanceState.getInt(ContactExtras.EXTRA_DIA, -1)
        } else if ((intent != null) && hasContactExtras(intent)) {
            applyExtras(intent)
        }

        etFechaNacimiento.setOnClickListener {
            showDatePicker()
        }
        tilFechaNacimiento.setEndIconOnClickListener {
            showDatePicker()
        }

        btnSiguiente.setOnClickListener {
            val intent = Intent(this, ConfirmarDatosActivity::class.java).apply {
                putExtra(ContactExtras.EXTRA_NOMBRE, etNombre.text?.toString().orEmpty().trim())
                putExtra(
                    ContactExtras.EXTRA_FECHA_NACIMIENTO,
                    etFechaNacimiento.text?.toString().orEmpty().trim(),
                )
                putExtra(ContactExtras.EXTRA_TELEFONO, etTelefono.text?.toString().orEmpty().trim())
                putExtra(ContactExtras.EXTRA_EMAIL, etEmail.text?.toString().orEmpty().trim())
                putExtra(
                    ContactExtras.EXTRA_DESCRIPCION,
                    etDescripcion.text?.toString().orEmpty().trim(),
                )
                putExtra(ContactExtras.EXTRA_ANIO, selectedYear)
                putExtra(ContactExtras.EXTRA_MES, selectedMonth)
                putExtra(ContactExtras.EXTRA_DIA, selectedDay)
            }
            confirmLauncher.launch(intent)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(ContactExtras.EXTRA_ANIO, selectedYear)
        outState.putInt(ContactExtras.EXTRA_MES, selectedMonth)
        outState.putInt(ContactExtras.EXTRA_DIA, selectedDay)
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val initialYear = if (selectedYear != -1) selectedYear else calendar[Calendar.YEAR]
        val initialMonth = if (selectedMonth != -1) selectedMonth else calendar[Calendar.MONTH]
        val initialDay = if (selectedDay != -1) selectedDay else calendar[Calendar.DAY_OF_MONTH]

        val dialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedYear = year
                selectedMonth = month
                selectedDay = dayOfMonth
                val formatted = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    dayOfMonth,
                    month + 1,
                    year,
                )
                etFechaNacimiento.setText(formatted)
            },
            initialYear,
            initialMonth,
            initialDay,
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    private fun hasContactExtras(intent: Intent): Boolean {
        return intent.hasExtra(ContactExtras.EXTRA_NOMBRE) ||
            intent.hasExtra(ContactExtras.EXTRA_FECHA_NACIMIENTO) ||
            intent.hasExtra(ContactExtras.EXTRA_TELEFONO) ||
            intent.hasExtra(ContactExtras.EXTRA_EMAIL) ||
            intent.hasExtra(ContactExtras.EXTRA_DESCRIPCION)
    }

    private fun applyExtras(data: Intent) {
        etNombre.setText(data.getStringExtra(ContactExtras.EXTRA_NOMBRE).orEmpty())
        etFechaNacimiento.setText(
            data.getStringExtra(ContactExtras.EXTRA_FECHA_NACIMIENTO).orEmpty(),
        )
        etTelefono.setText(data.getStringExtra(ContactExtras.EXTRA_TELEFONO).orEmpty())
        etEmail.setText(data.getStringExtra(ContactExtras.EXTRA_EMAIL).orEmpty())
        etDescripcion.setText(data.getStringExtra(ContactExtras.EXTRA_DESCRIPCION).orEmpty())
        selectedYear = data.getIntExtra(ContactExtras.EXTRA_ANIO, -1)
        selectedMonth = data.getIntExtra(ContactExtras.EXTRA_MES, -1)
        selectedDay = data.getIntExtra(ContactExtras.EXTRA_DIA, -1)
    }

    private fun applySystemBarInsets(view: View) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime(),
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }
}
