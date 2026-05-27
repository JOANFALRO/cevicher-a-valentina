package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RoomService
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ItemPedido
import com.example.data.model.Pedido
import com.example.data.model.Plato
import com.example.ui.theme.CeruleanAccent
import com.example.ui.theme.DeepNavySecondary
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdminDashboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val receiptTicket by viewModel.receiptTicket.collectAsState()

    var activePanel by remember { mutableStateOf("comandero") } // "comandero", "crud_carta", "analitica"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .border(
                        width = 1.dp,
                        color = TurquoisePrimary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                    ),
                containerColor = PureWhite,
                tonalElevation = 12.dp
            ) {
                NavigationBarItem(
                    selected = activePanel == "comandero",
                    onClick = { activePanel = "comandero" },
                    icon = { Icon(Icons.Filled.PointOfSale, contentDescription = "Comandero") },
                    label = { Text("Operaciones", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PureWhite,
                        selectedTextColor = DeepNavySecondary,
                        unselectedIconColor = DeepNavySecondary.copy(alpha = 0.5f),
                        unselectedTextColor = DeepNavySecondary.copy(alpha = 0.5f),
                        indicatorColor = DeepNavySecondary
                    )
                )
                NavigationBarItem(
                    selected = activePanel == "crud_carta",
                    onClick = { activePanel = "crud_carta" },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "CRUD") },
                    label = { Text("Gestionar Carta", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PureWhite,
                        selectedTextColor = DeepNavySecondary,
                        unselectedIconColor = DeepNavySecondary.copy(alpha = 0.5f),
                        unselectedTextColor = DeepNavySecondary.copy(alpha = 0.5f),
                        indicatorColor = DeepNavySecondary
                    )
                )
                NavigationBarItem(
                    selected = activePanel == "analitica",
                    onClick = { activePanel = "analitica" },
                    icon = { Icon(Icons.Filled.Analytics, contentDescription = "Estadísticas") },
                    label = { Text("Analítica", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PureWhite,
                        selectedTextColor = DeepNavySecondary,
                        unselectedIconColor = DeepNavySecondary.copy(alpha = 0.5f),
                        unselectedTextColor = DeepNavySecondary.copy(alpha = 0.5f),
                        indicatorColor = DeepNavySecondary
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Elegant Admin branding header
            AdminHeaderPanel(
                username = currentUser?.nombre ?: "Usuario Personal",
                role = currentUser?.rol ?: "Staff",
                onLogout = { viewModel.logout() }
            )

            when (activePanel) {
                "comandero" -> ComanderoOperationsView(viewModel)
                "crud_carta" -> CrudCartaView(viewModel)
                "analitica" -> AnaliticaStatsView(viewModel)
            }
        }

        // Receipt Printer modal popup
        if (receiptTicket != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .clickable { viewModel.limpiarRecibo() },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .clickable(enabled = false) {}
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Print, contentDescription = null, tint = DeepNavySecondary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Módulo de Impresión Térmica",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavySecondary
                                )
                            }
                            IconButton(onClick = { viewModel.limpiarRecibo() }) {
                                Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))

                        // Printed formatted ticket monospace display
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = receiptTicket ?: "",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.showSnackbar("Enviando comando de impresión bluetooth a ticketera local de 58mm...")
                                viewModel.limpiarRecibo()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavySecondary, contentColor = PureWhite),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("IMPRIMIR RECIBO (Bluetooth 58mm)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// ADMIN BRANDING TOP HEADER
// ----------------------------------------------------------------------------
@Composable
fun AdminHeaderPanel(
    username: String,
    role: String,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(TurquoiseLight)
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Valentina",
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavySecondary,
                    fontSize = 32.sp,
                    lineHeight = 36.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color(0xFF2EC4B6), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PANEL PRO ($role)",
                        color = DeepNavySecondary.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Info block
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite.copy(alpha = 0.8f))
                        .border(1.dp, TurquoisePrimary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "USUARIO",
                            color = TurquoisePrimary,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = username.split(" ").first(),
                            color = DeepNavySecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.6f))
                        .border(1.dp, DeepNavySecondary.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ExitToApp,
                        contentDescription = "Salir",
                        tint = DeepNavySecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// WORKSPACE 1: COMANDERO & CAJA
// ----------------------------------------------------------------------------
@Composable
fun ComanderoOperationsView(viewModel: MainViewModel) {
    var subTab by remember { mutableIntStateOf(0) } // 0: Waiter Comandero, 1: Kitchen Queue, 2: Caja Cashier
    val tabTitles = listOf("Toma Pedidos 📝", "Cocina 🍳", "Caja/Cobros 🪙")

    val orders by viewModel.pedidos.collectAsState()
    val platos by viewModel.platos.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = PureWhite,
            contentColor = DeepNavySecondary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[subTab]),
                    color = TurquoisePrimary
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = subTab == index,
                    onClick = { subTab = index },
                    text = { Text(text = title, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
            }
        }

        when (subTab) {
            0 -> {
                // Waiter Comanda Placement
                ComanderoWaiterPad(platos = platos, onSubmitOrder = { client, mesa, items ->
                    viewModel.registrarPedidoAdmin(client, mesa, items)
                })
            }
            1 -> {
                // Live Cooking Queue display
                val kitchenQueue = orders.filter { it.estado == "En Cocina" }
                KitchenWorkflowQueue(
                    kitchenQueue = kitchenQueue,
                    onStatusChange = { pid, st -> viewModel.cambiarEstadoPedido(pid, st) },
                    viewModel = viewModel,
                    onNewOrderClick = { subTab = 0 }
                )
            }
            2 -> {
                // Cash Register checkout closure
                val readyToCheckout = orders.filter { it.estado == "Listo para Servir" || it.estado == "En Cocina" }
                CashierCheckoutPanel(
                    pendingOrders = readyToCheckout,
                    onPay = { order, method -> viewModel.simularPagoCaja(order, method) },
                    viewModel = viewModel,
                    onNewOrderClick = { subTab = 0 }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComanderoWaiterPad(
    platos: List<Plato>,
    onSubmitOrder: (nombreCliente: String, mesa: String, items: List<ItemPedido>) -> Unit
) {
    var waiterClient by remember { mutableStateOf("") }
    var waiterMesa by remember { mutableStateOf("Mesa 3") }
    val currentSelectedItems = remember { mutableStateListOf<ItemPedido>() }
    var searchQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Nueva Comanda / Registro de Salón",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DeepNavySecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = waiterClient,
                        onValueChange = { waiterClient = it },
                        label = { Text("Nombre del Cliente (Opcional)") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepNavySecondary,
                            unfocusedTextColor = DeepNavySecondary,
                            focusedLabelColor = TurquoisePrimary,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Mesa 1", "Mesa 3", "Mesa 6", "Mesa 10", "Llevar").forEach { m ->
                            val isSelected = waiterMesa == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) TurquoisePrimary else LightGrayBg)
                                    .clickable { waiterMesa = m }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = m,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PureWhite else DeepNavySecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Seleccionar Platos para la Mesa",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DeepNavySecondary
            )
        }

        // Horizontal Category Flow search to select plate
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Search bar for selective plate filter
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar plato por nombre...", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Buscar",
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Limpiar",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepNavySecondary,
                            unfocusedTextColor = DeepNavySecondary,
                            focusedLabelColor = TurquoisePrimary,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.6f),
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite.copy(alpha = 0.8f)
                        )
                    )

                    val filteredPlatos = if (searchQuery.isBlank()) {
                        platos
                    } else {
                        platos.filter {
                            it.nombre.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    if (filteredPlatos.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron platos coincidentes.",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredPlatos.forEach { p ->
                                val matched = currentSelectedItems.find { it.platoId == p.id }
                                val quantity = matched?.cantidad ?: 0
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (quantity > 0) TurquoiseLight else LightGrayBg)
                                        .border(
                                            width = 1.dp,
                                            color = if (quantity > 0) TurquoisePrimary else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            val idx = currentSelectedItems.indexOfFirst { it.platoId == p.id }
                                            if (idx != -1) {
                                                val c = currentSelectedItems[idx]
                                                currentSelectedItems[idx] = c.copy(cantidad = c.cantidad + 1)
                                            } else {
                                                currentSelectedItems.add(
                                                    ItemPedido(p.id, p.nombre, p.precio, 1)
                                                )
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = p.nombre,
                                            fontSize = 11.sp,
                                            color = DeepNavySecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (quantity > 0) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$quantity",
                                                color = PureWhite,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .background(CeruleanAccent, CircleShape)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cart items selected so far
        if (currentSelectedItems.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Detalle de Comanda Actual",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepNavySecondary
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        currentSelectedItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.cantidad}x ${item.nombrePlato}",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "S/ ${String.format("%.2f", item.precioPlato * item.cantidad)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { currentSelectedItems.removeAll { it.platoId == item.platoId } },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Total Comanda:", fontWeight = FontWeight.Bold)
                            Text(
                                text = "S/ ${String.format("%.2f", currentSelectedItems.sumOf { it.precioPlato * it.cantidad })}",
                                fontWeight = FontWeight.Bold,
                                color = CeruleanAccent,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    waiterClient = ""
                                    waiterMesa = "Mesa 3"
                                    currentSelectedItems.clear()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray, contentColor = Color.DarkGray),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("NUEVO PEDIDO", fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                            }

                            Button(
                                onClick = {
                                    onSubmitOrder(waiterClient, waiterMesa, currentSelectedItems.toList())
                                    waiterClient = ""
                                    currentSelectedItems.clear()
                                },
                                modifier = Modifier.weight(1.5f),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavySecondary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("ENVIAR COMANDA 🍤🔥", fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KitchenWorkflowQueue(
    kitchenQueue: List<Pedido>,
    onStatusChange: (pedidoId: Int, nuevoEstado: String) -> Unit,
    viewModel: MainViewModel,
    onNewOrderClick: () -> Unit
) {
    if (kitchenQueue.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.SoupKitchen, contentDescription = null, tint = TurquoisePrimary.copy(alpha=0.5f), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Sartén Limpia, Woks Apagados",
                fontWeight = FontWeight.Bold,
                color = DeepNavySecondary,
                fontSize = 14.sp
            )
            Text(
                text = "No hay comandas activas pendientes en la cocina.",
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNewOrderClick,
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("TOMAR NUEVA COMANDA 📝", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PureWhite)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Comandas en Preparación (${kitchenQueue.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavySecondary
                )
            }
            items(kitchenQueue) { ped ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Comanda #${ped.id}", fontWeight = FontWeight.Bold, color = DeepNavySecondary)
                                Text(text = "Mesa: ${ped.mesaId}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TurquoisePrimary)
                            }

                            Button(
                                onClick = { onStatusChange(ped.id, "Listo para Servir") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4A261)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "LISTO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        // Render dishes itemizer list
                        val itemsList = viewModel.parseSerializedItems(ped.itemsJson)
                        itemsList.forEach { item ->
                            Text(
                                text = "👉  ${item.cantidad} x ${item.nombrePlato}",
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Entrada: ${ped.fecha} | Cliente: ${ped.nombreCliente}",
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CashierCheckoutPanel(
    pendingOrders: List<Pedido>,
    onPay: (pedido: Pedido, metodo: String) -> Unit,
    viewModel: MainViewModel,
    onNewOrderClick: () -> Unit
) {
    if (pendingOrders.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.LocalAtm, contentDescription = null, tint = TurquoisePrimary.copy(alpha=0.5f), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Caja Cuadrada, Cero Cuentas",
                fontWeight = FontWeight.Bold,
                color = DeepNavySecondary,
                fontSize = 14.sp
            )
            Text(
                text = "Todas las comandas del salón están debitadas y cobradas.",
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNewOrderClick,
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("TOMAR NUEVA COMANDA 📝", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PureWhite)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Cerrar Cuentas / Cobros Pendientes",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavySecondary
                )
            }
            items(pendingOrders) { ped ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (ped.estado == "Pagado") TurquoiseLight.copy(alpha=0.5f) else PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Comanda #${ped.id}", fontWeight = FontWeight.Bold, color = DeepNavySecondary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (ped.estado == "Listo para Servir") Color(0xFFE76F51).copy(alpha=0.15f) else TurquoiseLight,
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = ped.estado, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DeepNavySecondary)
                                    }
                                }
                                Text(text = "Mesa: ${ped.mesaId} | Cliente: ${ped.nombreCliente}", fontSize = 11.sp, color = Color.Gray)
                            }

                            Text(
                                text = "S/ ${String.format("%.2f", ped.total)}",
                                fontWeight = FontWeight.ExtraBold,
                                color = CeruleanAccent,
                                fontSize = 16.sp
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        if (ped.estado != "Pagado") {
                            Text(
                                text = "Simular Procesamiento de Pago en Caja:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Efectivo", "Tarjeta", "Yape").forEach { metodo ->
                                    Button(
                                        onClick = { onPay(ped, metodo) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary, contentColor = PureWhite),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = metodo, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Cobrado vía ${ped.metodoPago}",
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Button(
                                    onClick = { onPay(ped, ped.metodoPago ?: "Efectivo") }, // regenera ticket
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavySecondary, contentColor = PureWhite),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(10.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("REVER TICKET", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// WORKSPACE 2: CRUD CARTA / MENÚ PLATOS
// ----------------------------------------------------------------------------
@Composable
fun CrudCartaView(viewModel: MainViewModel) {
    val platos by viewModel.platos.collectAsState()
    val editingPlato by viewModel.editingPlato.collectAsState()

    var showFormDialog by remember { mutableStateOf(false) }

    // local field parameters for add/edit popup CRUD flow
    var localNombre by remember { mutableStateOf("") }
    var localPrecio by remember { mutableStateOf("") }
    var localCategoria by remember { mutableStateOf("CEVICHES Y LECHES") }
    var localDesc by remember { mutableStateOf("") }

    if (editingPlato != null && !showFormDialog) {
        // Load fields
        editingPlato?.let {
            localNombre = it.nombre
            localPrecio = "${it.precio}"
            localCategoria = it.categoria
            localDesc = it.descripcion
            showFormDialog = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mantenimiento CRUD de Platos",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DeepNavySecondary
                )
                Button(
                    onClick = {
                        viewModel.setEditingPlato(null)
                        localNombre = ""
                        localPrecio = ""
                        localCategoria = "CEVICHES Y LECHES"
                        localDesc = ""
                        showFormDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nuevo Plato", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(platos) { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = p.nombre, fontWeight = FontWeight.Bold, color = DeepNavySecondary, fontSize = 13.sp)
                        Text(text = "Categoría: ${p.categoria}", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "S/ ${String.format("%.2f", p.precio)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CeruleanAccent
                        )
                    }

                    Row {
                        IconButton(onClick = {
                            viewModel.setEditingPlato(p)
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = TurquoisePrimary)
                        }
                        IconButton(onClick = {
                            viewModel.eliminarPlatoAdmin(p)
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color.Red.copy(alpha=0.8f))
                        }
                    }
                }
            }
        }
    }

    // Interactive CRUD add/edit dialog
    if (showFormDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = if (editingPlato != null) "Editar Plato Existente" else "Agregar Nuevo Plato a la Carta",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DeepNavySecondary
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    OutlinedTextField(
                        value = localNombre,
                        onValueChange = { localNombre = it },
                        label = { Text("Nombre del Plato *") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepNavySecondary,
                            unfocusedTextColor = DeepNavySecondary,
                            focusedLabelColor = TurquoisePrimary,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    OutlinedTextField(
                        value = localPrecio,
                        onValueChange = { localPrecio = it },
                        label = { Text("Precio en Soles (S/) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepNavySecondary,
                            unfocusedTextColor = DeepNavySecondary,
                            focusedLabelColor = TurquoisePrimary,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    OutlinedTextField(
                        value = localCategoria,
                        onValueChange = { localCategoria = it.uppercase() },
                        label = { Text("Categoría (Mayúscula: CEVICHES Y LECHES, etc.) *") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepNavySecondary,
                            unfocusedTextColor = DeepNavySecondary,
                            focusedLabelColor = TurquoisePrimary,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    OutlinedTextField(
                        value = localDesc,
                        onValueChange = { localDesc = it },
                        label = { Text("Descripción del Plato") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepNavySecondary,
                            unfocusedTextColor = DeepNavySecondary,
                            focusedLabelColor = TurquoisePrimary,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.setEditingPlato(null)
                                showFormDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray, contentColor = Color.DarkGray),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("CANCELAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.guardarPlato(localNombre, localPrecio, localCategoria, localDesc)
                                showFormDialog = false
                            },
                            modifier = Modifier.weight(2f),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavySecondary, contentColor = PureWhite),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("GUARDAR PLATO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// WORKSPACE 3: ANALÍTICA (CANVAS BAR & PIE GRAPHICS)
// ----------------------------------------------------------------------------
@Composable
fun AnaliticaStatsView(viewModel: MainViewModel) {
    val bestSellers = viewModel.getDishesPopularity()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Rendimiento & Platos Más Vendidos",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DeepNavySecondary
                        )
                        Text(
                            text = "Gráfico interactivo de barras sintonizado con pedidos de caja",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }

                    IconButton(
                        onClick = { viewModel.exportarReporteVentas() },
                        modifier = Modifier.background(TurquoiseLight, CircleShape)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = "Descargar informe", tint = DeepNavySecondary)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // Canvas based Bar Chart diagramming bestselling items
                CanvasBarChart(bestSellers = bestSellers)

                Spacer(modifier = Modifier.height(16.dp))

                // Platos rankings list text
                Text(
                    text = "Preferencias del Consumidor (Top Ventas):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavySecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                bestSellers.toList().forEachIndexed { index, (plato, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "👑 #${index+1}  $plato", fontSize = 12.sp, color = Color.DarkGray)
                        Text(
                            text = "$count porciones vendidas",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CeruleanAccent
                        )
                    }
                }
            }
        }

        // Pie chart for Categories Popularity Distribution inside Native Canvas
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Distribución de Demanda por Categoría",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DeepNavySecondary
                )
                Text(
                    text = "Diagrama circular (pie chart) dibujado a mano sobre Canvas",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                CanvasPieChart()
            }
        }
    }
}

@Composable
fun CanvasBarChart(bestSellers: Map<String, Int>) {
    val items = bestSellers.toList()
    if (items.isEmpty()) return

    val maxCount = (items.maxOfOrNull { it.second } ?: 1).toFloat()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(LightGrayBg, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        val width = size.width
        val height = size.height

        val barPadding = 20.dp.toPx()
        val numBars = items.size
        val barWidth = (width - (barPadding * (numBars + 1))) / numBars

        items.forEachIndexed { index, (name, count) ->
            val barHeightFraction = count / maxCount
            val barHeight = (height - 30.dp.toPx()) * barHeightFraction
            val x = barPadding + index * (barWidth + barPadding)
            val y = height - 20.dp.toPx() - barHeight

            // Draw shadow bar
            drawRoundRect(
                color = Color.LightGray.copy(alpha = 0.3f),
                topLeft = Offset(x, height - 20.dp.toPx() - (height - 30.dp.toPx())),
                size = Size(barWidth, height - 30.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
            )

            // Draw actual bar mapping value
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(CeruleanAccent, TurquoisePrimary)
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
            )

            // Draw aggregate value tag above bar
            drawContext.canvas.nativeCanvas.drawText(
                "$count",
                x + barWidth / 2f,
                y - 6.dp.toPx(),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.DKGRAY
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 10.dp.toPx()
                    isFakeBoldText = true
                }
            )

            // Truncate name for bottom axis label
            val shortName = if (name.length > 8) name.take(7) + ".." else name
            drawContext.canvas.nativeCanvas.drawText(
                shortName,
                x + barWidth / 2f,
                height - 4.dp.toPx(),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.BLACK
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 8.5.dp.toPx()
                }
            )
        }
    }
}

@Composable
fun CanvasPieChart() {
    val distribution = listOf(
        Pair("Ceviches y tigres", 45f),
        Pair("Frituras crujientes", 22f),
        Pair("Arroces wok", 18f),
        Pair("Bebidas frias", 15f)
    )
    val colors = listOf(DeepNavySecondary, TurquoisePrimary, CeruleanAccent, Color(0xFFE9C46A))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(110.dp)
                .weight(1f)
        ) {
            var currentAngle = -90f
            distribution.forEachIndexed { i, d ->
                val sweep = (d.second / 100f) * 360f
                drawArc(
                    color = colors[i],
                    startAngle = currentAngle,
                    sweepAngle = sweep,
                    useCenter = true
                )
                currentAngle += sweep
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1.2f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            distribution.forEachIndexed { i, d ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(colors[i], RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${d.first}: ${d.second.toInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
