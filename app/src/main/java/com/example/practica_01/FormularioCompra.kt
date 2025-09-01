package com.example.practica_01

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class FormularioCompra : AppCompatActivity() {
    val notificationId=200
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_formulario_compra)
        NotificationManagerCompat.from(this).apply {
            cancel(notificationId)
        }
        val edtNombre = findViewById<EditText>(R.id.edtnombre)
        val edtCorreo = findViewById<EditText>(R.id.edtcorreo)
        val edtTel = findViewById<EditText>(R.id.edtTel)
        val edtDir = findViewById<EditText>(R.id.edtDir)
        val chipGroup = findViewById<ChipGroup>(R.id.chgroup)
        val btnFinal = findViewById<Button>(R.id.btnFinal)
        setSupportActionBar(findViewById(R.id.barrainfo))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        btnFinal.setOnClickListener {
            finalizarCompra(
                edtNombre.text.toString(),
                edtCorreo.text.toString(),
                edtTel.text.toString(),
                edtDir.text.toString(),
                chipGroup
            )
        }
    }

    private fun finalizarCompra(
        nombre: String,
        correo: String,
        telefono: String,
        direccion: String,
        chipGroup: ChipGroup
    ) {

        if (nombre.isEmpty() || correo.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            Toast.makeText(this, "Por favor, llena todos los campos", Toast.LENGTH_SHORT).show()
            return
        }


        val selectedId = chipGroup.checkedChipId
        if (selectedId == -1) {
            Toast.makeText(this, "Selecciona un método de pago", Toast.LENGTH_SHORT).show()
            return
        }

        val chip = findViewById<Chip>(selectedId)
        val metodoPago = chip.text.toString()
        showThanksNotification()
        Toast.makeText(this,"Gracias por tu compra, nos pondremos en contacto", Toast.LENGTH_LONG).show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val intent = Intent(this, catalogo_productos::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        return super.onOptionsItemSelected(item)
    }

    private fun showThanksNotification() {
        val channelId = "Notificacion_Compra"

        // Crear canal (solo necesario en Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Confirmación de compra",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones de compras"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.outline_circle_notifications_24)
            .setContentTitle("Tienda en línea")
            .setContentText("¡Gracias por su compra!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(this)) {
            notify(201, builder.build())
        }
    }
}