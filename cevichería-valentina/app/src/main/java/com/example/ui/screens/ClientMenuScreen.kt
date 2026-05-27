package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookOnline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FoodBank
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import com.example.data.model.ItemPedido
import com.example.data.model.Plato
import com.example.data.model.Usuario
import com.example.data.model.Reserva
import com.example.data.model.Pedido
import com.example.ui.theme.CeruleanAccent
import com.example.ui.theme.DeepNavySecondary
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClientMenuScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val platos by viewModel.platos.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val reservas by viewModel.reservas.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var activeTab by remember { mutableStateOf("carta") } // "carta", "reservas", "perfil"
    var showCartDialog by remember { mutableStateOf(false) }
    var selectedMesa by remember { mutableStateOf("Mesa 5") }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        "ALL", "CEVICHES Y LECHES", "ARROCES", "FRITURAS",
        "SUDADOS Y SOPAS", "ARMA TU COMBO", "PLATOS A LA CARTA",
        "GUARNICIONES", "BEBIDAS"
    )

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
                    selected = activeTab == "carta",
                    onClick = { activeTab = "carta" },
                    icon = { Icon(Icons.Filled.RestaurantMenu, contentDescription = "Carta") },
                    label = { Text("La Carta", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PureWhite,
                        selectedTextColor = DeepNavySecondary,
                        unselectedIconColor = DeepNavySecondary.copy(alpha = 0.5f),
                        unselectedTextColor = DeepNavySecondary.copy(alpha = 0.5f),
                        indicatorColor = DeepNavySecondary
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "reservas",
                    onClick = { activeTab = "reservas" },
                    icon = { Icon(Icons.Filled.BookOnline, contentDescription = "Reservar") },
                    label = { Text("Reservas", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PureWhite,
                        selectedTextColor = DeepNavySecondary,
                        unselectedIconColor = DeepNavySecondary.copy(alpha = 0.5f),
                        unselectedTextColor = DeepNavySecondary.copy(alpha = 0.5f),
                        indicatorColor = DeepNavySecondary
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "perfil",
                    onClick = { activeTab = "perfil" },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Puntos/Fidelidad") },
                    label = { Text("Mis Puntos", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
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
            // Elegant top branding header
            ClientTopbarHeader(
                userNombre = currentUser?.nombre ?: "Comensal",
                puntosAcumulados = currentUser?.puntosAcumulados ?: 0,
                onLogout = { viewModel.logout() }
            )

            when (activeTab) {
                "carta" -> {
                    // Filtro de Búsqueda
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("¿Qué deseas comer hoy? Buscar plato...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Buscar",
                                tint = TurquoisePrimary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Limpiar",
                                        tint = Color.Gray
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp),
                        shape = RoundedCornerShape(24.dp),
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

                    // Category selector horizontal scroll
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Transparent)
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) DeepNavySecondary else PureWhite.copy(alpha = 0.6f))
                                    .then(
                                        if (isSelected) Modifier else Modifier.border(
                                            1.dp,
                                            TurquoisePrimary.copy(alpha = 0.15f),
                                            CircleShape
                                        )
                                    )
                                    .clickable { viewModel.setCategoryFilter(cat) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (cat == "ALL") "Todos" else cat,
                                    color = if (isSelected) PureWhite else DeepNavySecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Floating Shopping Cart Summary if it has items
                    AnimatedVisibility(
                        visible = cart.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TurquoiseLight)
                                .clickable { showCartDialog = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(DeepNavySecondary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingCart,
                                        contentDescription = "Carrito",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${cart.sumOf { it.cantidad }} platos agregados",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = DeepNavySecondary
                                    )
                                    Text(
                                        text = "Pulsa aquí para simular tu pedido",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                            Text(
                                text = "S/ ${String.format("%.2f", viewModel.getSubtotalCarrito())}",
                                color = CeruleanAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                modifier = Modifier
                                    .background(PureWhite, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Dishes menu body
                    val filteredPlatos = platos.filter { plato ->
                        val matchesCategory = (selectedCategory == "ALL" || plato.categoria == selectedCategory)
                        val matchesSearch = if (searchQuery.isBlank()) {
                            true
                        } else {
                            plato.nombre.contains(searchQuery, ignoreCase = true)
                        }
                        matchesCategory && matchesSearch
                    }

                    if (filteredPlatos.isEmpty()) {
                        // Empty states helper
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FoodBank,
                                contentDescription = "No hay platos",
                                tint = TurquoisePrimary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "No se encontraron platos que coincidan con \"$searchQuery\"."
                                } else {
                                    "No se encontraron platos en esta categoría."
                                },
                                color = DeepNavySecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredPlatos) { plato ->
                                PlatoMenuCard(
                                    plato = plato,
                                    onAddClick = { viewModel.agregarAlCarrito(plato) }
                                )
                            }
                        }
                    }
                }

                "reservas" -> {
                    // Reservation View Organizer
                    ClientReservationsView(
                        reservas = reservas,
                        onSubmit = { f, h, p -> viewModel.realizarReserva(f, h, p) },
                        onDelete = { res -> viewModel.eliminarReserva(res) }
                    )
                }

                "perfil" -> {
                    // Loyalty Reward Hub
                    ClientLoyaltyView(
                        user = currentUser ?: Usuario(nombre="Comensal", email="", telefono="", contrasena="", rol="Cliente"),
                        orders = viewModel.pedidos.collectAsState().value,
                        viewModel = viewModel
                    )
                }
            }
        }

        // Cart Dialog overlay
        if (showCartDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { showCartDialog = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Simulación de Tu Pedido",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = DeepNavySecondary
                            )
                            IconButton(onClick = { showCartDialog = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.Gray)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        // Selected Mesa Selector
                        Text(
                            text = "Seleccione su Mesa o Servicio:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavySecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Mesa 3", "Mesa 5", "Mesa 12", "Para Llevar").forEach { m ->
                                val active = selectedMesa == m
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) TurquoisePrimary else TurquoiseLight)
                                        .clickable { selectedMesa = m }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = m,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) PureWhite else DeepNavySecondary
                                    )
                                }
                            }
                        }

                        // Food row details
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .maxHeight(240.dp)
                        ) {
                            items(cart) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.nombrePlato,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = DeepNavySecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "S/ ${String.format("%.2f", item.precioPlato)} c/u",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Remove,
                                            contentDescription = "Restar",
                                            tint = DeepNavySecondary,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(
                                                    TurquoiseLight,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .clickable { viewModel.removerDelCarrito(item.platoId) }
                                                .padding(3.dp)
                                        )
                                        Text(
                                            text = "${item.cantidad}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Sumar",
                                            tint = DeepNavySecondary,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(
                                                    TurquoiseLight,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .clickable {
                                                    val matchedPlato = platos.find { it.id == item.platoId }
                                                    if (matchedPlato != null) viewModel.agregarAlCarrito(matchedPlato)
                                                }
                                                .padding(3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Total a Pagar:", fontWeight = FontWeight.Bold, color = DeepNavySecondary)
                            Text(
                                text = "S/ ${String.format("%.2f", viewModel.getSubtotalCarrito())}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = CeruleanAccent
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.limpiarCarrito(); showCartDialog = false },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray, contentColor = Color.DarkGray),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("VACIAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    viewModel.realizarPedidoCliente(selectedMesa)
                                    showCartDialog = false
                                },
                                modifier = Modifier
                                    .weight(2f)
                                    .testTag("checkout_order_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavySecondary, contentColor = PureWhite),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("COMPRAR Y ENVIAR A COCINA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// COMPONENT MODULES
// ----------------------------------------------------------------------------

@Composable
fun ClientTopbarHeader(
    userNombre: String,
    puntosAcumulados: Int,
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
                Text(
                    text = "CEVICHERÍA PREMIUM",
                    color = DeepNavySecondary.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Loyalty Points display in elegant box
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite.copy(alpha = 0.8f))
                        .border(1.dp, TurquoisePrimary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "MIS PUNTOS",
                            color = TurquoisePrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "$puntosAcumulados",
                            color = DeepNavySecondary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Small elegant logout button in modern design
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
                        contentDescription = "Cerrar sesión",
                        tint = DeepNavySecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PlatoMenuCard(
    plato: Plato,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .border(1.dp, Color.White, RoundedCornerShape(28.dp)),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Simulated Dish Icon / Photo Layout
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                TurquoisePrimary.copy(alpha = 0.2f),
                                DeepNavySecondary.copy(alpha = 0.1f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Vector marine symbols inside food slot simulation
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.RestaurantMenu,
                        contentDescription = "Plato",
                        tint = DeepNavySecondary,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = if (plato.categoria.contains("BEBIDAS")) "Bebida ❄️" else "Delicia 🍤",
                        fontSize = 9.sp,
                        color = DeepNavySecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plato.nombre,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavySecondary,
                    fontSize = 14.sp
                )
                Text(
                    text = plato.descripcion.ifBlank { "Un plato exquisito elaborado con cebollas, ajíes peruanos y los ingredientes más frescos de Valentina." },
                    color = Color.Gray,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Highlights Price layout in custom Cerulean Accent shape
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CeruleanAccent)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "S/ ${String.format("%.2f", plato.precio)}",
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }

                    // Rounded + Button in TurquoiseLight style with deep secondary symbol
                    IconButton(
                        onClick = onAddClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TurquoiseLight)
                            .clickable { onAddClick() }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Añadir",
                            tint = DeepNavySecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClientReservationsView(
    reservas: List<Reserva>,
    onSubmit: (fecha: String, hora: String, personas: Int) -> Unit,
    onDelete: (Reserva) -> Unit
) {
    var reqFecha by remember { mutableStateOf("26/05/2026") }
    var reqHora by remember { mutableStateOf("13:30") }
    var reqPersonas by remember { mutableStateOf("4") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // New Reservation card overlay planner
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Reservar Mesa en el local",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavySecondary
                        )
                    }
                    Text(
                        text = "Asegure su mesa al instante sin colas en Cevichería Valentina",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = reqFecha,
                        onValueChange = { reqFecha = it },
                        label = { Text("Fecha de Reserva (DD/MM/AAAA)") },
                        leadingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = TurquoisePrimary) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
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
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = reqHora,
                            onValueChange = { reqHora = it },
                            label = { Text("Hora (e.g. 13:00)") },
                            leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, tint = TurquoisePrimary) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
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
                            value = reqPersonas,
                            onValueChange = { reqPersonas = it },
                            label = { Text("N° Personas") },
                            leadingIcon = { Icon(Icons.Filled.Groups, contentDescription = null, tint = TurquoisePrimary) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepNavySecondary,
                                unfocusedTextColor = DeepNavySecondary,
                                focusedLabelColor = TurquoisePrimary,
                                unfocusedLabelColor = Color.Gray,
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = Color.LightGray
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val perNum = reqPersonas.toIntOrNull() ?: 2
                            onSubmit(reqFecha, reqHora, perNum)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavySecondary, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("AGENDAR MI RESERVA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Historial / Reservas Siguientes",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DeepNavySecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (reservas.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite.copy(alpha=0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No tienes reservaciones agendadas. ¡Usa el programador de arriba!",
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            items(reservas) { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color.Green, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Mesa Reservada #${res.mesa}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = DeepNavySecondary
                                )
                            }
                            Text(
                                text = "Fecha: ${res.fecha} a las: ${res.hora}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "Comensales: ${res.personas} personas | Estado: ${res.estado}",
                                fontSize = 11.sp,
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(onClick = { onDelete(res) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color.Red.copy(alpha=0.8f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClientLoyaltyView(
    user: Usuario,
    orders: List<Pedido>,
    viewModel: MainViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Points Loyalty card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = CeruleanAccent,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Club de Fidelidad Valentina",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavySecondary
                    )
                    Text(
                        text = "Ganas 1 punto por cada S/ 10 de compra en nuestra cevichería",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(DeepNavySecondary, TurquoisePrimary)
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "PUNTOS DISPONIBLES",
                                letterSpacing = 2.sp,
                                color = TurquoiseLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${user.puntosAcumulados}",
                                color = PureWhite,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Próximo canje: Postre Especial o Bebida Gratis a los 150 puntos 🍰🥤",
                        fontSize = 11.sp,
                        color = DeepNavySecondary,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Text(
                text = "Historial de Pedidos Realizados",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DeepNavySecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (orders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite.copy(alpha=0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No registas compras aún en Caja Valentina.",
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            items(orders) { ped ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pedido #${ped.id}",
                                fontWeight = FontWeight.Bold,
                                color = DeepNavySecondary,
                                fontSize = 13.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when (ped.estado) {
                                            "Pagado" -> Color.Green.copy(alpha=0.15f)
                                            "Listo para Servir" -> Color.Yellow.copy(alpha=0.15f)
                                            else -> TurquoiseLight
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = ped.estado,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (ped.estado) {
                                        "Pagado" -> Color(0xFF2E7D32)
                                        "Listo para Servir" -> Color(0xFFF57F17)
                                        else -> DeepNavySecondary
                                    }
                                )
                            }
                        }

                        Text(
                            text = "Fecha: ${ped.fecha}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        val list = viewModel.parseSerializedItems(ped.itemsJson)
                        Text(
                            text = list.joinToString { "${it.cantidad}x ${it.nombrePlato}" },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Acumulado: +${ped.puntosGanados} pts",
                                fontSize = 11.sp,
                                color = CeruleanAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "S/ ${String.format("%.2f", ped.total)}",
                                fontSize = 13.sp,
                                color = DeepNavySecondary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helper Modifier to bound heights in compose lazy elements inside dialogues
fun Modifier.maxHeight(max: androidx.compose.ui.unit.Dp): Modifier = this.height(max)
