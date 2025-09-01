package com.example.practica_01

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessaging

class catalogo_productos : AppCompatActivity() {

    private lateinit var spiProd: Spinner
    private lateinit var tvDatos: TextView
    private lateinit var pendingIntentSI: PendingIntent
    private lateinit var pendingIntentNO: PendingIntent
    private lateinit var listaProductos: ArrayList<Producto>
    private val CHANNEL_ID = "Notificacion_Compra"
    private lateinit var AgregarProd: ImageButton
    private lateinit var TerminarCompra: ImageButton
    private val carrito = ArrayList<Producto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // 👈 Debe ir aquí
        enableEdgeToEdge()
        setContentView(R.layout.activity_catalogo_productos)

        // 🔔 Obtener token FCM
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                android.util.Log.d("FCM", "Token: $token")
            }
        }

        // ✅ Permiso para notificaciones (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        setSupportActionBar(findViewById(R.id.BarraMain))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        AgregarProd = findViewById(R.id.btnAgregar)
        TerminarCompra = findViewById(R.id.btnCarrito)
        spiProd = findViewById(R.id.spiProd)
        tvDatos = findViewById(R.id.tvDatos)

        val nombresControles = arrayOf(
            "Xbox Wireless Controller - Carbon Black",
            "Xbox Wireless Controller - Robot White",
            "Xbox Wireless Controller - Shock Blue",
            "Xbox Wireless Controller - Pulse Red",
            "Xbox Wireless Controller - Electric Volt",
            "Xbox Wireless Controller - Aqua Shift",
            "Xbox Wireless Controller - Lunar Shift",
            "Xbox Wireless Controller - Stellar Shift",
            "Xbox Elite Series 2 Controller"
        )

        listaProductos = arrayListOf(
            Producto("Xbox Wireless Controller - Carbon Black", 1399.00, true),
            Producto("Xbox Wireless Controller - Robot White", 1399.00, true),
            Producto("Xbox Wireless Controller - Shock Blue", 1499.00, false),
            Producto("Xbox Wireless Controller - Pulse Red", 1499.00, true),
            Producto("Xbox Wireless Controller - Electric Volt", 1499.00, true),
            Producto("Xbox Wireless Controller - Aqua Shift", 1599.00, false),
            Producto("Xbox Wireless Controller - Lunar Shift", 1599.00, true),
            Producto("Xbox Wireless Controller - Stellar Shift", 1599.00, true),
            Producto("Xbox Elite Series 2 Controller", 3999.00, true)
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            nombresControles
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spiProd.adapter = adapter

        spiProd.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val prod = listaProductos[position]
                val datos = """
                    Nombre: ${prod.nombre}
                    Precio: $${prod.precio}
                    Disponible: ${if (prod.disponible) "Sí" else "No"}
                """.trimIndent()
                tvDatos.text = datos
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                tvDatos.text = "Selecciona un producto"
            }
        }

        AgregarProd.setOnClickListener { agregarProducto() }
        TerminarCompra.setOnClickListener { terminarCompra() }
    }

    private fun agregarProducto() {
        val pos = spiProd.selectedItemPosition
        val producto = listaProductos[pos]

        if (!producto.disponible) {
            Toast.makeText(this, "El producto no está disponible, intente con otro", Toast.LENGTH_SHORT).show()
            return
        }

        if (carrito.size < 10) {
            carrito.add(producto)
            tvDatos.text = "${producto.nombre} agregado al carrito\nCarrito: ${carrito.size} productos"
        } else {
            tvDatos.text = "Carrito lleno (máx. 10 productos)"
        }
    }

    @SuppressLint("MissingPermission")
    private fun terminarCompra() {
        if (carrito.isNotEmpty()) {
            carrito.clear()
            tvDatos.text = "Carrito vacío. Listo para confirmar compra."
            createNotificationChannel()
            configureActions()
            buildNotificacion()
        } else {
            Toast.makeText(this, "Agrega productos al carrito", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val notificationId = 200
    }

    private fun createNotificationChannel() {
        val name = "Carrito de Compras"
        val descriptionText = "Tienda en línea"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        val notificationManager: NotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun configureActions() {
        // Acción Sí
        val accionSi = Intent(this, FormularioCompra::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        pendingIntentSI = PendingIntent.getActivity(this, 0, accionSi, PendingIntent.FLAG_IMMUTABLE)

        // Acción No
        val accionNo = Intent(this, CancelarCompra::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        pendingIntentNO = PendingIntent.getActivity(this, 1, accionNo, PendingIntent.FLAG_IMMUTABLE)
    }

    @SuppressLint("MissingPermission")
    private fun buildNotificacion() {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.outline_circle_notifications_24)
            .setContentTitle("Controles Xbox")
            .setContentText("¿Desea realizar la compra?")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(R.drawable.outline_circle_notifications_24, getString(R.string.si), pendingIntentSI)
            .addAction(R.drawable.outline_circle_notifications_24, getString(R.string.no), pendingIntentNO)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(this)) {
            notify(notificationId, builder.build())
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        return true
    }
}
