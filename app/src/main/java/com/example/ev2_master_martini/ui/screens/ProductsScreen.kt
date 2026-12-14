package com.example.ev2_master_martini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ev2_master_martini.data.remote.dto.ProductDto
import com.example.ev2_master_martini.data.remote.dto.ProductRequestDto
import com.example.ev2_master_martini.model.ProductsUiState
import com.example.ev2_master_martini.ui.components.AppTopBar
import com.example.ev2_master_martini.ui.theme.Ev2_Master_MartiniTheme

@Composable
fun ProductsScreen(
    state: ProductsUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onCreateProduct: (ProductRequestDto) -> Unit,
    onUpdateProduct: (Long, ProductRequestDto) -> Unit,
    onDeleteProduct: (Long) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<ProductDto?>(null) }
    var productToDelete by remember { mutableStateOf<ProductDto?>(null) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Productos", onBack = onBack)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Productos del catálogo",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Los cambios se guardan en la base de datos del backend.",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        selectedProduct = null
                        showForm = true
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !state.isSaving
                ) {
                    Text("Agregar producto")
                }
                OutlinedButton(onClick = onRefresh, enabled = !state.isLoading) {
                    Text("Actualizar")
                }
            }

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            state.successMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            if (state.isLoading && state.products.isEmpty()) {
                CircularProgressIndicator()
            } else if (!state.isLoading && state.products.isEmpty() && state.errorMessage == null) {
                Text("Todavía no hay productos. Agrega el primero.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            enabled = !state.isSaving,
                            onEdit = {
                                selectedProduct = product
                                showForm = true
                            },
                            onDelete = { productToDelete = product }
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        ProductFormDialog(
            product = selectedProduct,
            saving = state.isSaving,
            onDismiss = { showForm = false },
            onSave = { request ->
                val product = selectedProduct
                if (product == null) {
                    onCreateProduct(request)
                } else {
                    onUpdateProduct(product.id, request)
                }
                showForm = false
            }
        )
    }

    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Quieres eliminar «${product.name}»?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        productToDelete = null
                        onDeleteProduct(product.id)
                    },
                    enabled = !state.isSaving
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ProductCard(
    product: ProductDto,
    enabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(product.name, style = MaterialTheme.typography.titleMedium)
            Text(product.category, color = MaterialTheme.colorScheme.primary)
            product.description?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            Text("Precio: ${product.price} · Stock: ${product.stock}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit, enabled = enabled) {
                    Text("Editar")
                }
                TextButton(onClick = onDelete, enabled = enabled) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ProductFormDialog(
    product: ProductDto?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (ProductRequestDto) -> Unit
) {
    var name by remember(product) { mutableStateOf(product?.name.orEmpty()) }
    var category by remember(product) { mutableStateOf(product?.category.orEmpty()) }
    var description by remember(product) { mutableStateOf(product?.description.orEmpty()) }
    var price by remember(product) { mutableStateOf(product?.price?.toString().orEmpty()) }
    var stock by remember(product) { mutableStateOf(product?.stock?.toString().orEmpty()) }
    var showErrors by remember(product) { mutableStateOf(false) }
    val parsedPrice = price.toDoubleOrNull()
    val parsedStock = stock.toIntOrNull()
    val nameError = showErrors && name.isBlank()
    val categoryError = showErrors && category.isBlank()
    val priceError = showErrors && (parsedPrice == null || parsedPrice < 0.0)
    val stockError = showErrors && (parsedStock == null || parsedStock < 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "Nuevo producto" else "Editar producto") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    isError = nameError,
                    supportingText = { if (nameError) Text("El nombre es obligatorio.") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoría") },
                    isError = categoryError,
                    supportingText = { if (categoryError) Text("La categoría es obligatoria.") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    minLines = 2
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Precio") },
                    isError = priceError,
                    supportingText = {
                        if (priceError) Text("Ingresa un precio numérico mayor o igual a cero.")
                    },
                    singleLine = true
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it },
                    label = { Text("Stock") },
                    isError = stockError,
                    supportingText = {
                        if (stockError) Text("Ingresa una cantidad entera mayor o igual a cero.")
                    },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showErrors = true
                    if (name.isNotBlank() && category.isNotBlank() &&
                        parsedPrice != null && parsedPrice >= 0.0 &&
                        parsedStock != null && parsedStock >= 0
                    ) {
                        onSave(
                            ProductRequestDto(
                                name = name.trim(),
                                category = category.trim(),
                                description = description.trim().ifBlank { null },
                                price = parsedPrice,
                                stock = parsedStock
                            )
                        )
                    }
                },
                enabled = !saving
            ) {
                Text(if (saving) "Guardando…" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("Cancelar")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ProductsScreenPreview() {
    Ev2_Master_MartiniTheme {
        ProductsScreen(
            state = ProductsUiState(
                isLoading = false,
                products = listOf(
                    ProductDto(
                        id = 1,
                        name = "Cobertura de chocolate",
                        category = "Chocolatería",
                        description = "Cobertura semiamarga para pastelería.",
                        price = 5990.0,
                        stock = 12
                    )
                )
            ),
            onBack = {},
            onRefresh = {},
            onCreateProduct = {},
            onUpdateProduct = { _, _ -> },
            onDeleteProduct = {}
        )
    }
}
