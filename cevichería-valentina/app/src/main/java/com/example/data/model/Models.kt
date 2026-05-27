package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val telefono: String,
    val email: String,
    val rol: String, // "Cliente", "Mesero", "Admin"
    val puntosAcumulados: Int = 0,
    val contrasena: String
)

@Entity(tableName = "platos")
data class Plato(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val precio: Double,
    val categoria: String, // "CEVICHES Y LECHES", "ARROCES", "FRITURAS", etc.
    val descripcion: String = "",
    val esSimulado: Boolean = true
)

@Entity(tableName = "reservas")
data class Reserva(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val nombreCliente: String,
    val fecha: String, // YYYY-MM-DD
    val hora: String,  // HH:MM
    val personas: Int,
    val mesa: Int = (1..15).random(),
    val estado: String = "Confirmado" // "Confirmado", "Pendiente", "Cancelado"
)

@Entity(tableName = "pedidos")
data class Pedido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clienteId: Int = 0,
    val nombreCliente: String,
    val mesaId: String, // e.g. "Mesa 4", "Para Llevar"
    val itemsJson: String, // Serialized list of ItemPedido
    val total: Double,
    val estado: String, // "En Cocina", "Listo para Servir", "Pagado"
    val fecha: String, // YYYY-MM-DD HH:MM
    val puntosGanados: Int,
    val metodoPago: String? = null, // "Efectivo", "Tarjeta", "Yape / Plin"
    val ticketImpreso: String? = null
)

// Auxiliary class for items in a single order
data class ItemPedido(
    val platoId: Int,
    val nombrePlato: String,
    val precioPlato: Double,
    val cantidad: Int
)
