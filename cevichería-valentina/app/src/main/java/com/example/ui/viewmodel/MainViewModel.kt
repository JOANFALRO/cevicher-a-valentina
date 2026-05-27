package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ItemPedido
import com.example.data.model.Pedido
import com.example.data.model.Plato
import com.example.data.model.Reserva
import com.example.data.model.Usuario
import com.example.data.repository.CevicheriaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(private val repository: CevicheriaRepository) : ViewModel() {

    // ------------------------------------------------------------------------
    // USER CONFIG & SESSION STATES
    // ------------------------------------------------------------------------
    private val _currentUser = MutableStateFlow<Usuario?>(null)
    val currentUser: StateFlow<Usuario?> = _currentUser.asStateFlow()

    private val _authStateMessage = MutableStateFlow<String?>(null)
    val authStateMessage: StateFlow<String?> = _authStateMessage.asStateFlow()

    private val _currentPage = MutableStateFlow("login") // login, register, home, admin_home, etc.
    val currentPage: StateFlow<String> = _currentPage.asStateFlow()

    // ------------------------------------------------------------------------
    // MENUS, CART & RESERVATIONS STATES
    // ------------------------------------------------------------------------
    private val _platos = MutableStateFlow<List<Plato>>(emptyList())
    val platos: StateFlow<List<Plato>> = _platos.asStateFlow()

    private val _cart = MutableStateFlow<List<ItemPedido>>(emptyList())
    val cart: StateFlow<List<ItemPedido>> = _cart.asStateFlow()

    private val _reservas = MutableStateFlow<List<Reserva>>(emptyList())
    val reservas: StateFlow<List<Reserva>> = _reservas.asStateFlow()

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    // ------------------------------------------------------------------------
    // OPERATIONS & CRUDS FIELDS (ADMIN/STAFF SIDES)
    // ------------------------------------------------------------------------
    private val _editingPlato = MutableStateFlow<Plato?>(null)
    val editingPlato: StateFlow<Plato?> = _editingPlato.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _receiptTicket = MutableStateFlow<String?>(null)
    val receiptTicket: StateFlow<String?> = _receiptTicket.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        // Collect database flows
        viewModelScope.launch {
            repository.getPlatos().collectLatest { platoList ->
                _platos.value = platoList
            }
        }
    }

    private fun loadSessionData(user: Usuario) {
        viewModelScope.launch {
            _currentUser.value = user
            // Collect reservations
            repository.getReservas(user.id, user.rol).collectLatest { resList ->
                _reservas.value = resList
            }
        }
        viewModelScope.launch {
            // Collect orders
            repository.getPedidos(user.id, user.rol).collectLatest { pedList ->
                _pedidos.value = pedList
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showSnackbar(msg: String) {
        _snackbarMessage.value = msg
    }

    // ------------------------------------------------------------------------
    // AUTHENTICATION LOGIC
    // ------------------------------------------------------------------------
    fun login(email: String, contrasena: String) {
        viewModelScope.launch {
            val user = repository.login(email, contrasena)
            if (user != null) {
                _authStateMessage.value = null
                loadSessionData(user)
                if (user.rol == "Admin" || user.rol == "Mesero") {
                    _currentPage.value = "admin_dashboard"
                } else {
                    _currentPage.value = "client_menu"
                }
            } else {
                _authStateMessage.value = "Credenciales incorrectas. Verifique e intente nuevamente."
            }
        }
    }

    fun registrarCliente(nombre: String, email: String, telefono: String, contrasena: String) {
        viewModelScope.launch {
            if (nombre.isBlank() || email.isBlank() || telefono.isBlank() || contrasena.isBlank()) {
                _authStateMessage.value = "Por favor, complete todos los campos."
                return@launch
            }
            val result = repository.registrar(nombre, email, telefono, contrasena, "Cliente")
            if (result != -1L) {
                _authStateMessage.value = null
                val user = repository.login(email, contrasena)
                if (user != null) {
                    loadSessionData(user)
                    _currentPage.value = "client_menu"
                }
            } else {
                _authStateMessage.value = "Este correo electrónico ya está registrado."
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _cart.value = emptyList()
        _reservas.value = emptyList()
        _pedidos.value = emptyList()
        _receiptTicket.value = null
        _currentPage.value = "login"
    }

    fun switchPage(page: String) {
        _currentPage.value = page
        // Clean messages on navigate
        _authStateMessage.value = null
        _receiptTicket.value = null
    }

    fun setCategoryFilter(cat: String) {
        _selectedCategory.value = cat
    }

    // ------------------------------------------------------------------------
    // CLIENT CART MANAGEMENT FOR SIMULATED ORDERING
    // ------------------------------------------------------------------------
    fun agregarAlCarrito(plato: Plato) {
        _cart.update { currentCart ->
            val existing = currentCart.find { it.platoId == plato.id }
            if (existing != null) {
                currentCart.map {
                    if (it.platoId == plato.id) it.copy(cantidad = it.cantidad + 1) else it
                }
            } else {
                currentCart + ItemPedido(
                    platoId = plato.id,
                    nombrePlato = plato.nombre,
                    precioPlato = plato.precio,
                    cantidad = 1
                )
            }
        }
        _snackbarMessage.value = "Se agregó ${plato.nombre} al pedido"
    }

    fun removerDelCarrito(platoId: Int) {
        _cart.update { currentCart ->
            val existing = currentCart.find { it.platoId == platoId }
            if (existing != null && existing.cantidad > 1) {
                currentCart.map {
                    if (it.platoId == platoId) it.copy(cantidad = it.cantidad - 1) else it
                }
            } else {
                currentCart.filter { it.platoId != platoId }
            }
        }
    }

    fun limpiarCarrito() {
        _cart.value = emptyList()
    }

    fun getSubtotalCarrito(): Double {
        return _cart.value.sumOf { it.precioPlato * it.cantidad }
    }

    fun realizarPedidoCliente(mesa: String) {
        viewModelScope.launch {
            val items = _cart.value
            if (items.isEmpty()) {
                _snackbarMessage.value = "El carrito está vacío."
                return@launch
            }
            val total = getSubtotalCarrito()
            val user = _currentUser.value
            val clienteId = user?.id ?: 0
            val nombreCl = user?.nombre ?: "Cliente Simulado"

            // Construct JSON String representing order items
            val serializedItems = items.joinToString(separator = ";") {
                "${it.platoId},${it.nombrePlato},${it.precioPlato},${it.cantidad}"
            }

            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateStr = dateFormat.format(Date())

            val nuevoPedido = Pedido(
                clienteId = clienteId,
                nombreCliente = nombreCl,
                mesaId = mesa,
                itemsJson = serializedItems,
                total = total,
                estado = "En Cocina", // Sends automatically to the kitchen queue
                fecha = dateStr,
                puntosGanados = (total / 10).toInt()
            )

            val orderId = repository.registrarPedido(nuevoPedido)
            if (orderId > 0) {
                _cart.value = emptyList()
                _snackbarMessage.value = "¡Pedido enviado a cocina! (ID: $orderId)"
                // Switch client screen automatically to points or order logs
                _currentPage.value = "client_orders"

                // Reward standard loyal points
                if (user != null) {
                    val nuevosPuntos = user.puntosAcumulados + (total / 10).toInt()
                    repository.updateUsuarioPuntosDirect(user.id, nuevosPuntos)
                    _currentUser.value = user.copy(puntosAcumulados = nuevosPuntos)
                }
            }
        }
    }

    // ------------------------------------------------------------------------
    // TABLE RESERVATIONS
    // ------------------------------------------------------------------------
    fun realizarReserva(fecha: String, hora: String, personas: Int) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (fecha.isBlank() || hora.isBlank() || personas <= 0) {
                _snackbarMessage.value = "Complete fecha, hora y comensales..."
                return@launch
            }
            val nueva = Reserva(
                usuarioId = user.id,
                nombreCliente = user.nombre,
                fecha = fecha,
                hora = hora,
                personas = personas
            )
            val result = repository.agregarReserva(nueva)
            if (result > 0) {
                _snackbarMessage.value = "¡Reserva de mesa confirmada con éxito!"
                // Update lists
                repository.getReservas(user.id, user.rol).collectLatest { resList ->
                    _reservas.value = resList
                }
            }
        }
    }

    fun eliminarReserva(reserva: Reserva) {
        viewModelScope.launch {
            repository.eliminarReserva(reserva)
            val user = _currentUser.value ?: return@launch
            _snackbarMessage.value = "Reserva de mesa cancelada."
            repository.getReservas(user.id, user.rol).collectLatest { resList ->
                _reservas.value = resList
            }
        }
    }

    // ------------------------------------------------------------------------
    // STAFF/ADMIN OPERATIONS
    // ------------------------------------------------------------------------

    // Admin Places Order Directly (Waiter Pad)
    fun registrarPedidoAdmin(clienteNombre: String, mesa: String, Items: List<ItemPedido>) {
        viewModelScope.launch {
            if (Items.isEmpty()) {
                _snackbarMessage.value = "No se han seleccionado platos para el pedido."
                return@launch
            }
            val total = Items.sumOf { it.precioPlato * it.cantidad }
            val serializedItems = Items.joinToString(separator = ";") {
                "${it.platoId},${it.nombrePlato},${it.precioPlato},${it.cantidad}"
            }
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateStr = dateFormat.format(Date())

            val nuevoPedido = Pedido(
                clienteId = 0, // Guest or unmapped Walk-in client
                nombreCliente = if (clienteNombre.isBlank()) "Cliente Salón" else clienteNombre,
                mesaId = mesa,
                itemsJson = serializedItems,
                total = total,
                estado = "En Cocina",
                fecha = dateStr,
                puntosGanados = (total / 10).toInt()
            )
            repository.registrarPedido(nuevoPedido)
            _snackbarMessage.value = "¡Comanda enviada a Cocina con éxito!"
        }
    }

    // Kitchen Workflow Transitions
    fun cambiarEstadoPedido(pedidoId: Int, nuevoEstado: String) {
        viewModelScope.launch {
            repository.actualizarEstadoPedido(pedidoId, nuevoEstado)
            _snackbarMessage.value = "Pedido #$pedidoId pasó a: $nuevoEstado"
        }
    }

    // Checkout & Payment Processing Simulation
    fun simularPagoCaja(pedido: Pedido, metodoPago: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            repository.pagarYTerminarPedido(pedido.id, metodoPago, pedido.total, pedido.clienteId)
            _snackbarMessage.value = "Cuenta Cerrada. Pago procesado en caja vía $metodoPago."

            // Formulate Sales receipt format (Ticket de Venta) with precise formatting
            val parseItems = parseSerializedItems(pedido.itemsJson)
            val formatTicket = buildString {
                appendLine("=========================================")
                appendLine("        CEVICHERIA VALENTINA ")
                appendLine("      Sabor con Tradición Marina")
                appendLine("=========================================")
                appendLine("Ticket de Venta: #00${pedido.id}")
                appendLine("Fecha : ${pedido.fecha}")
                appendLine("Mesa  : ${pedido.mesaId}")
                appendLine("Atendido por: Personal Valentina")
                appendLine("Cliente : ${pedido.nombreCliente}")
                appendLine("-----------------------------------------")
                appendLine(String.format("%-22s %-4s %9s", "Plato", "Cant", "Total (S/)"))
                appendLine("-----------------------------------------")
                parseItems.forEach {
                    val lineTotal = it.precioPlato * it.cantidad
                    appendLine(String.format("%-22s %-4d %9.2f",
                        if(it.nombrePlato.length > 20) it.nombrePlato.take(20) else it.nombrePlato,
                        it.cantidad,
                        lineTotal
                    ))
                }
                appendLine("-----------------------------------------")
                val igv = pedido.total * 0.18
                val subtotal = pedido.total - igv
                appendLine(String.format("%-27s %9.2f", "Subtotal S/", subtotal))
                appendLine(String.format("%-27s %9.2f", "IGV (18%) S/", igv))
                appendLine(String.format("%-27s %9.2f", "TOTAL NETO S/", pedido.total))
                appendLine("=========================================")
                appendLine("Método de Pago: $metodoPago")
                appendLine("¡Puntos acumulados! +${pedido.puntosGanados} pts")
                appendLine("   Gracias por su preferencia, vuelva pronto")
                appendLine("=========================================")
            }

            _receiptTicket.value = formatTicket
        }
    }

    fun parseSerializedItems(itemsJson: String): List<ItemPedido> {
        if (itemsJson.isBlank()) return emptyList()
        return try {
            itemsJson.split(";").map {
                val tokens = it.split(",")
                ItemPedido(
                    platoId = tokens[0].trim().toInt(),
                    nombrePlato = tokens[1].trim(),
                    precioPlato = tokens[2].trim().toDouble(),
                    cantidad = tokens[3].trim().toInt()
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun limpiarRecibo() {
        _receiptTicket.value = null
    }

    // ------------------------------------------------------------------------
    // MENU PLATO CRUD (ADMIN SIDES)
    // ------------------------------------------------------------------------
    fun setEditingPlato(plato: Plato?) {
        _editingPlato.value = plato
    }

    fun guardarPlato(nombre: String, precioStr: String, categoria: String, desc: String) {
        viewModelScope.launch {
            val precio = precioStr.toDoubleOrNull()
            if (nombre.isBlank() || precio == null || precio <= 0 || categoria.isBlank()) {
                _snackbarMessage.value = "Por favor ingrese valores válidos."
                return@launch
            }

            val currentEdit = _editingPlato.value
            if (currentEdit != null) {
                // Update
                val updated = currentEdit.copy(
                    nombre = nombre,
                    precio = precio,
                    categoria = categoria,
                    descripcion = desc
                )
                repository.editarPlato(updated)
                _snackbarMessage.value = "Plato '${nombre}' actualizado."
            } else {
                // Create
                val nuevo = Plato(
                    nombre = nombre,
                    precio = precio,
                    categoria = categoria,
                    descripcion = desc
                )
                repository.agregarPlato(nuevo)
                _snackbarMessage.value = "Nuevo plato '${nombre}' agregado con éxito."
            }
            _editingPlato.value = null
        }
    }

    fun eliminarPlatoAdmin(plato: Plato) {
        viewModelScope.launch {
            repository.eliminarPlato(plato)
            _snackbarMessage.value = "Plato '${plato.nombre}' eliminado comercialmente."
        }
    }

    // ------------------------------------------------------------------------
    // ANALYTICS & REPORTS SIMULATION
    // ------------------------------------------------------------------------
    fun getDishesPopularity(): Map<String, Int> {
        // Parse all orders and aggregate count
        val allOrders = _pedidos.value
        val counts = mutableMapOf<String, Int>()

        // Fallback mockup base counts to render nice graphs when orders are sparse
        counts["Ceviche mixto"] = 42
        counts["Arroz con mariscos"] = 35
        counts["Chicharrón mixto"] = 28
        counts["Parihuela"] = 19
        counts["Leche de tigre"] = 15

        allOrders.forEach { p ->
            val items = parseSerializedItems(p.itemsJson)
            items.forEach { item ->
                val prev = counts[item.nombrePlato] ?: 0
                counts[item.nombrePlato] = prev + item.cantidad
            }
        }
        return counts.toList().sortedByDescending { it.second }.take(5).toMap()
    }

    fun exportarReporteVentas() {
        _snackbarMessage.value = "Exportando Reporte de Ventas (Excel/PDF)... ¡Informe descargado con éxito!"
    }
}

class MainViewModelFactory(private val repository: CevicheriaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
