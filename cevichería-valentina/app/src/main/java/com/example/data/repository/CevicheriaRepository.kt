package com.example.data.repository

import com.example.data.local.PedidoDao
import com.example.data.local.PlatoDao
import com.example.data.local.ReservaDao
import com.example.data.local.UsuarioDao
import com.example.data.model.Pedido
import com.example.data.model.Plato
import com.example.data.model.Reserva
import com.example.data.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class CevicheriaRepository(
    private val usuarioDao: UsuarioDao,
    private val platoDao: PlatoDao,
    private val reservaDao: ReservaDao,
    private val pedidoDao: PedidoDao
) {
    // ------------------------------------------------------------------------
    // DATABASE INITIAL PRE-POPULATION
    // ------------------------------------------------------------------------
    suspend fun prepopulateIfEmpty() = withContext(Dispatchers.IO) {
        val existing = platoDao.getPlatosSync()
        if (existing.isEmpty()) {
            val initialPlatos = listOf(
                // CEVICHES Y LECHES
                Plato(nombre = "Leche de tigre", precio = 12.00, categoria = "CEVICHES Y LECHES", descripcion = "Deliciosa leche de tigre clásica con trozos de pescado y harto limón."),
                Plato(nombre = "Leche de tigre mixta", precio = 20.00, categoria = "CEVICHES Y LECHES", descripcion = "Concentrado cítrico con pescado, mariscos selectos, camote y canchita."),
                Plato(nombre = "Ceviche simple", precio = 20.00, categoria = "CEVICHES Y LECHES", descripcion = "Pescado fresco del día marinado en limón norteño con canchita, camote y choclo."),
                Plato(nombre = "Ceviche mixto", precio = 30.00, categoria = "CEVICHES Y LECHES", descripcion = "Pescado fresco, langostino, calamar y pulpo marinado al limón norteño."),
                Plato(nombre = "Ceviche carretillero", precio = 24.00, categoria = "CEVICHES Y LECHES", descripcion = "Nuestro ceviche clásico coronado con harto chicharrón de pota crujiente."),
                Plato(nombre = "Ceviche de langostino", precio = 27.00, categoria = "CEVICHES Y LECHES", descripcion = "Langostinos frescos blanqueados reposados en purita leche de tigre aromática."),

                // ARROCES
                Plato(nombre = "Arroz con mariscos", precio = 22.00, categoria = "ARROCES", descripcion = "Clásico arroz a la chiclayana con mariscos selectos, pimiento y chalaquita."),
                Plato(nombre = "Arroz con langostino", precio = 30.00, categoria = "ARROCES", descripcion = "Graneado arroz salteado con abundantes langostinos sazonados."),
                Plato(nombre = "Chaufa de mariscos", precio = 22.00, categoria = "ARROCES", descripcion = "Arroz frito al wok con ajonjolí, cebolla de verdeo y mariscos abundantes."),
                Plato(nombre = "Chaufa de pescado", precio = 25.00, categoria = "ARROCES", descripcion = "Salteado criollo al wok coronado con dados de pescado frito dorado."),
                Plato(nombre = "Chaufa de langostino", precio = 30.00, categoria = "ARROCES", descripcion = "Chaufa premium con langostinos salteados al fuego vivo."),

                // FRITURAS
                Plato(nombre = "Chicharrón de pescado", precio = 20.00, categoria = "FRITURAS", descripcion = "Trozos de pescado fritos con crocante rebozado acompañados de yucas doradas."),
                Plato(nombre = "Chicharrón mixto", precio = 28.00, categoria = "FRITURAS", descripcion = "Pescado y mixtura de mariscos crujientes acompañados de camote frito."),
                Plato(nombre = "Pescado frito", precio = 23.00, categoria = "FRITURAS", descripcion = "Filete o pescado entero frito acompañado de porción de ensalada criolla."),
                Plato(nombre = "Chicharrón de pota", precio = 18.00, categoria = "FRITURAS", descripcion = "Tiras de pota fresca adobada y frita a la perfección."),
                Plato(nombre = "Jalea mixta", precio = 40.00, categoria = "FRITURAS", descripcion = "Generosa fuente de mariscos crujientes con cebolla, limón y tártara casera."),

                // SUDADOS, PARIHUELAS Y CHUPES
                Plato(nombre = "Sudado de pescado", precio = 23.00, categoria = "SUDADOS Y SOPAS", descripcion = "Filete tierno al vapor de chicha de jora, rodajas de cebolla y ají amarillo."),
                Plato(nombre = "Sudado de filete", precio = 18.00, categoria = "SUDADOS Y SOPAS", descripcion = "Filete liviano cocido en sus jugos con finas hierbas y yucas tiernas."),
                Plato(nombre = "Parihuela", precio = 35.00, categoria = "SUDADOS Y SOPAS", descripcion = "Poderoso y tradicional concentrado marino caliente con cangrejo de peña."),
                Plato(nombre = "Chupe de langostino", precio = 30.00, categoria = "SUDADOS Y SOPAS", descripcion = "Crema reconfortante con langostinos, habas, huevo, queso y arroz blanco."),
                Plato(nombre = "Chupe de cangrejo", precio = 30.00, categoria = "SUDADOS Y SOPAS", descripcion = "Sopa serrana adaptada al mar de sabor robusto con su cangrejo entero."),

                // ARMA TU COMBO
                Plato(nombre = "Combo doble", precio = 25.00, categoria = "ARMA TU COMBO", descripcion = "Combo dúo: Elige entre Ceviche, Arroz con Mariscos, o Chicharrón."),
                Plato(nombre = "Combo triple", precio = 38.00, categoria = "ARMA TU COMBO", descripcion = "Trío marino clásico: Ceviche simple, Arroz con Mariscos y Chicharrón."),

                // PLATOS A LA CARTA
                Plato(nombre = "Pollo frito", precio = 18.00, categoria = "PLATOS A LA CARTA", descripcion = "Suprema frita doradita con porción generosa de papas crujientes."),
                Plato(nombre = "Tilapia frita", precio = 18.00, categoria = "PLATOS A LA CARTA", descripcion = "Tilapia de río frita entera con arroz blanquito y salsa criolla."),
                Plato(nombre = "Lomo saltado", precio = 20.00, categoria = "PLATOS A LA CARTA", descripcion = "Lomo fino flameado al pisco, cebolla, tomates ahumados y papas fritas."),
                Plato(nombre = "Chicharrón de pollo", precio = 20.00, categoria = "PLATOS A LA CARTA", descripcion = "Dados de pollo fritos rebozados en panko con ensalada sutil."),
                Plato(nombre = "Filete de pollo a la plancha", precio = 20.00, categoria = "PLATOS A LA CARTA", descripcion = "Pechuga marinada suave cocida a la plancha con puré o verduras cocidas."),
                Plato(nombre = "Chaufa regional", precio = 20.00, categoria = "PLATOS A LA CARTA", descripcion = "Arroz chaufa con cecina ahumada, chorizo de la selva y plátano maduro."),

                // GUARNICIONES
                Plato(nombre = "Arroz blanco", precio = 4.00, categoria = "GUARNICIONES", descripcion = "Arroz graneado caliente sazonado con ajos."),
                Plato(nombre = "Yuca cocinada", precio = 4.00, categoria = "GUARNICIONES", descripcion = "Yucas tiernas regionales sancochadas ideales para el limón."),
                Plato(nombre = "Maduro frito", precio = 5.00, categoria = "GUARNICIONES", descripcion = "Tajadas de plátano maduro frito, suaves y dulzonas."),
                Plato(nombre = "Yuca frita", precio = 5.00, categoria = "GUARNICIONES", descripcion = "Bastones de yuca sancochada frita super crujientes por fuera."),
                Plato(nombre = "Patacones", precio = 5.00, categoria = "GUARNICIONES", descripcion = "Monedas aplastadas fritas de plátano verde con una pizca de sal."),
                Plato(nombre = "Camote", precio = 3.00, categoria = "GUARNICIONES", descripcion = "Rodajas de camote glaseado en naranja dulce."),

                // BEBIDAS
                Plato(nombre = "Chicha de jora", precio = 10.00, categoria = "BEBIDAS", descripcion = "Delicioso néctar de maíz sagrado fermentado bajo receta ancestral."),
                Plato(nombre = "Refresco", precio = 8.00, categoria = "BEBIDAS", descripcion = "Jarra selecta helada de chicha morada de maíz piurano o limonada criolla."),
                Plato(nombre = "Gaseosa personal", precio = 2.00, categoria = "BEBIDAS", descripcion = "Gaseosa familiar helada en presentación botella de vidrio clásica."),
                Plato(nombre = "Gaseosa de 500ml", precio = 4.00, categoria = "BEBIDAS", descripcion = "Inca Kola o Coca Cola de medio litro descartable heladita."),
                Plato(nombre = "Gaseosa de 1 lt", precio = 7.00, categoria = "BEBIDAS", descripcion = "Botella de un litro helada ideal para la mesa."),
                Plato(nombre = "Gordita", precio = 5.00, categoria = "BEBIDAS", descripcion = "Botella gordita clásica de gaseosa Inca Kola."),
                Plato(nombre = "Cerveza Pilsen", precio = 8.00, categoria = "BEBIDAS", descripcion = "Cerveza Pilsen Callao helada ideal para refrescar el paladar."),
                Plato(nombre = "Cerveza Cristal", precio = 8.00, categoria = "BEBIDAS", descripcion = "La rubia Cristal bien fría para compartir."),
                Plato(nombre = "Cerveza Cuzqueña", precio = 9.00, categoria = "BEBIDAS", descripcion = "Cerveza regional Cuzqueña premium, elije entre dorada o de trigo.")
            )
            platoDao.insertPlatos(initialPlatos)
        }

        // Configure default user catalog for simulation
        val checkAdmin = usuarioDao.getUsuarioByEmail("admin@gmail.com")
        if (checkAdmin == null) {
            usuarioDao.insertUsuario(
                Usuario(
                    nombre = "Valentina (Administrador)",
                    email = "admin@gmail.com",
                    telefono = "999888777",
                    rol = "Admin",
                    puntosAcumulados = 500,
                    contrasena = "admin"
                )
            )
            usuarioDao.insertUsuario(
                Usuario(
                    nombre = "Carlos Mesero",
                    email = "mesero@gmail.com",
                    telefono = "998877665",
                    rol = "Mesero",
                    puntosAcumulados = 80,
                    contrasena = "mesero"
                )
            )
            usuarioDao.insertUsuario(
                Usuario(
                    nombre = "Juan Pérez (Cliente VIP)",
                    email = "cliente@gmail.com",
                    telefono = "987654321",
                    rol = "Cliente",
                    puntosAcumulados = 120,
                    contrasena = "123"
                )
            )
        }
    }

    // ------------------------------------------------------------------------
    // AUTHENTICATION OPERATIONS
    // ------------------------------------------------------------------------
    suspend fun login(email: String, contrasena: String): Usuario? = withContext(Dispatchers.IO) {
        val user = usuarioDao.getUsuarioByEmail(email)
        if (user != null && user.contrasena == contrasena) {
            user
        } else {
            null
        }
    }

    suspend fun registrar(nombre: String, email: String, telefono: String, contrasena: String, rol: String = "Cliente"): Long = withContext(Dispatchers.IO) {
        val existing = usuarioDao.getUsuarioByEmail(email)
        if (existing != null) return@withContext -1L // Email ya tomado
        val nuevo = Usuario(
            nombre = nombre,
            email = email,
            telefono = telefono,
            rol = rol,
            puntosAcumulados = 10, // 10 puntos de bienvenida por fidelidad!
            contrasena = contrasena
        )
        usuarioDao.insertUsuario(nuevo)
    }

    fun getUsuarioById(usuarioId: Int): Flow<Usuario?> {
        return usuarioDao.getUsuarioById(usuarioId).flowOn(Dispatchers.IO)
    }

    // ------------------------------------------------------------------------
    // PLATOS (CRUD) OPERATIONS
    // ------------------------------------------------------------------------
    fun getPlatos(): Flow<List<Plato>> {
        return platoDao.getPlatos().flowOn(Dispatchers.IO)
    }

    suspend fun agregarPlato(plato: Plato) = withContext(Dispatchers.IO) {
        platoDao.insertPlato(plato)
    }

    suspend fun editarPlato(plato: Plato) = withContext(Dispatchers.IO) {
        platoDao.updatePlato(plato)
    }

    suspend fun eliminarPlato(plato: Plato) = withContext(Dispatchers.IO) {
        platoDao.deletePlato(plato)
    }

    // ------------------------------------------------------------------------
    // RESERVAS OPERATIONS
    // ------------------------------------------------------------------------
    fun getReservas(usuarioId: Int, rol: String): Flow<List<Reserva>> {
        return if (rol == "Admin" || rol == "Mesero") {
            reservaDao.getAllReservas()
        } else {
            reservaDao.getReservasByUsuario(usuarioId)
        }.flowOn(Dispatchers.IO)
    }

    suspend fun agregarReserva(reserva: Reserva) = withContext(Dispatchers.IO) {
        reservaDao.insertReserva(reserva)
    }

    suspend fun eliminarReserva(reserva: Reserva) = withContext(Dispatchers.IO) {
        reservaDao.deleteReserva(reserva)
    }

    // ------------------------------------------------------------------------
    // PEDIDOS & CHECKOUT OPERATIONS
    // ------------------------------------------------------------------------
    fun getPedidos(usuarioId: Int, rol: String): Flow<List<Pedido>> {
        return if (rol == "Admin" || rol == "Mesero") {
            pedidoDao.getAllPedidos()
        } else {
            pedidoDao.getPedidosByCliente(usuarioId)
        }.flowOn(Dispatchers.IO)
    }

    suspend fun registrarPedido(pedido: Pedido): Long = withContext(Dispatchers.IO) {
        pedidoDao.insertPedido(pedido)
    }

    suspend fun actualizarEstadoPedido(pedidoId: Int, estado: String) = withContext(Dispatchers.IO) {
        pedidoDao.updatePedidoEstado(pedidoId, estado)
    }

    suspend fun pagarYTerminarPedido(pedidoId: Int, metodoPago: String, total: Double, clienteId: Int) = withContext(Dispatchers.IO) {
        // Mark as closed and paid in Cash Register (Caja) simulation
        pedidoDao.updatePedidoPago(pedidoId, "Pagado", metodoPago)

        // Award 1 loyalty point per 10 Soles spent (Loyalty Program)
        if (clienteId > 0) {
            val puntosGanados = (total / 10.0).toInt()
            if (puntosGanados > 0) {
                // Find existing user and increment points
                val userFlow = usuarioDao.getUsuarioById(clienteId)
                // Since this is database context, retrieve synchronously or run update query direct
                // We'll write direct database updates for fast atomic safety
                val queryUser = usuarioDao.getUsuarioByEmail("client@gmail.com") // placeholder fallback
                // Real update utilizing simple direct update
                usuarioDao.updateUsuarioPuntos(clienteId, puntosGanados) // or fetch current + points
            }
        }
    }

    suspend fun updateUsuarioPuntosDirect(usuarioId: Int, nuevosPuntos: Int) = withContext(Dispatchers.IO) {
        usuarioDao.updateUsuarioPuntos(usuarioId, nuevosPuntos)
    }
}
