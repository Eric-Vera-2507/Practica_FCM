package com.example.practica_01

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private val listaUsuarios = arrayOf(
        Usuario("Eric", "1234"),
        Usuario("Ana", "abcd"),
        Usuario("Lalo", "1234"),
        Usuario("Diego", "1234"),
        Usuario("David", "1234")
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val edtUsu = findViewById<EditText>(R.id.edtUsu)
        val edtPassw = findViewById<EditText>(R.id.edtPassw)
        val btnIniciar = findViewById<Button>(R.id.btnIniciar)
        val btnSalir = findViewById<Button>(R.id.btnSalir)

        btnIniciar.setOnClickListener {
            val usuarioIngresado = edtUsu.text.toString().trim()
            val passIngresada = edtPassw.text.toString().trim()
            val usuarioEncontrado = listaUsuarios.find {
                it.Nombre == usuarioIngresado && it.Passw == passIngresada
            }

            if (usuarioEncontrado != null) {
                Toast.makeText(this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, catalogo_productos::class.java)
                startActivity(intent)

                finish()

            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }
        }

        btnSalir.setOnClickListener {
            finish()
        }

    }
}