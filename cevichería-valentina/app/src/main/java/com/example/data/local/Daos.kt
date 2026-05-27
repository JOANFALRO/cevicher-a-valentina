package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Pedido
import com.example.data.model.Plato
import com.example.data.model.Reserva
import com.example.data.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun getUsuarioById(id: Int): Flow<Usuario?>

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun getUsuarioByEmail(email: String): Usuario?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsuario(usuario: Usuario): Long

    @Query("UPDATE usuarios SET puntosAcumulados = :puntos WHERE id = :id")
    suspend fun updateUsuarioPuntos(id: Int, puntos: Int)
}

@Dao
interface PlatoDao {
    @Query("SELECT * FROM platos ORDER BY categoria, nombre")
    fun getPlatos(): Flow<List<Plato>>

    @Query("SELECT * FROM platos ORDER BY categoria, nombre")
    suspend fun getPlatosSync(): List<Plato>

    @Query("SELECT * FROM platos WHERE categoria = :categoria ORDER BY nombre")
    fun getPlatosByCategoria(categoria: String): Flow<List<Plato>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlato(plato: Plato): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlatos(platos: List<Plato>)

    @Update
    suspend fun updatePlato(plato: Plato)

    @Delete
    suspend fun deletePlato(plato: Plato)
}

@Dao
interface ReservaDao {
    @Query("SELECT * FROM reservas ORDER BY fecha DESC, hora DESC")
    fun getAllReservas(): Flow<List<Reserva>>

    @Query("SELECT * FROM reservas WHERE usuarioId = :usuarioId ORDER BY fecha DESC, hora DESC")
    fun getReservasByUsuario(usuarioId: Int): Flow<List<Reserva>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReserva(reserva: Reserva): Long

    @Delete
    suspend fun deleteReserva(reserva: Reserva)
}

@Dao
interface PedidoDao {
    @Query("SELECT * FROM pedidos ORDER BY id DESC")
    fun getAllPedidos(): Flow<List<Pedido>>

    @Query("SELECT * FROM pedidos WHERE clienteId = :clienteId ORDER BY id DESC")
    fun getPedidosByCliente(clienteId: Int): Flow<List<Pedido>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPedido(pedido: Pedido): Long

    @Query("UPDATE pedidos SET estado = :estado WHERE id = :id")
    suspend fun updatePedidoEstado(id: Int, estado: String)

    @Query("UPDATE pedidos SET estado = :estado, metodoPago = :metodoPago WHERE id = :id")
    suspend fun updatePedidoPago(id: Int, estado: String, metodoPago: String)
}
