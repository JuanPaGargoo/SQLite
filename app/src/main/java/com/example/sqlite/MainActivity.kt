package com.example.sqlite

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sqlite.ui.theme.Amber
import com.example.sqlite.ui.theme.CatFamilia
import com.example.sqlite.ui.theme.CatOtro
import com.example.sqlite.ui.theme.CatPersonal
import com.example.sqlite.ui.theme.CatTrabajo
import com.example.sqlite.ui.theme.Indigo
import com.example.sqlite.ui.theme.SQLiteTheme
import com.example.sqlite.ui.theme.Violet

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SQLiteTheme {
                PantallaContactos()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaContactos() {
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }

    var todos by remember { mutableStateOf(dbHelper.obtenerTodos()) }
    var busqueda by remember { mutableStateOf("") }
    var categoriaFiltro by remember { mutableStateOf<String?>(null) } // null = Todos

    fun recargar() { todos = dbHelper.obtenerTodos(busqueda) }

    // Lista visible tras aplicar el filtro de categoría (la búsqueda la hace SQL).
    val visibles = remember(todos, categoriaFiltro) {
        if (categoriaFiltro == null) todos else todos.filter { it.categoria == categoriaFiltro }
    }

    var dialogoAbierto by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Contacto?>(null) }
    var aBorrar by remember { mutableStateOf<Contacto?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editando = null; dialogoAbierto = true },
                containerColor = Indigo,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar contacto")
            }
        }
    ) { _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            Cabecera(total = todos.size, favoritos = todos.count { it.favorito })

            // Buscador.
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it; recargar() },
                placeholder = { Text("Buscar por nombre, teléfono o correo") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Filtros por categoría.
            FiltrosCategoria(categoriaFiltro) { categoriaFiltro = it }

            if (visibles.isEmpty()) {
                EstadoVacio(hayContactos = todos.isNotEmpty())
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(visibles, key = { it.id }) { contacto ->
                        ContactoItem(
                            contacto = contacto,
                            onEditar = { editando = contacto; dialogoAbierto = true },
                            onBorrar = { aBorrar = contacto },
                            onFavorito = {
                                dbHelper.alternarFavorito(contacto)
                                recargar()
                            }
                        )
                    }
                }
            }
        }
    }

    if (dialogoAbierto) {
        DialogoContacto(
            contacto = editando,
            onCancelar = { dialogoAbierto = false },
            onGuardar = { c ->
                if (c.id == 0) {
                    dbHelper.insertar(c)
                    Toast.makeText(context, "Contacto agregado", Toast.LENGTH_SHORT).show()
                } else {
                    dbHelper.actualizar(c)
                    Toast.makeText(context, "Contacto actualizado", Toast.LENGTH_SHORT).show()
                }
                recargar()
                dialogoAbierto = false
            }
        )
    }

    aBorrar?.let { contacto ->
        AlertDialog(
            onDismissRequest = { aBorrar = null },
            title = { Text("Eliminar contacto") },
            text = { Text("¿Seguro que deseas eliminar a \"${contacto.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    dbHelper.eliminar(contacto.id)
                    recargar()
                    aBorrar = null
                    Toast.makeText(context, "Contacto eliminado", Toast.LENGTH_SHORT).show()
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { aBorrar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun Cabecera(total: Int, favoritos: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Brush.linearGradient(listOf(Indigo, Violet)))
            .padding(start = 20.dp, end = 20.dp, top = 52.dp, bottom = 20.dp)
    ) {
        Column {
            Text(
                "Agenda SQLite",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                "Tus contactos guardados localmente",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill("$total", "Contactos")
                StatPill("$favoritos", "Favoritos")
            }
        }
    }
}

@Composable
private fun StatPill(valor: String, etiqueta: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(valor, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(Modifier.width(8.dp))
        Text(etiqueta, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltrosCategoria(seleccion: String?, onSeleccion: (String?) -> Unit) {
    val items: List<Pair<String, String?>> = listOf("Todos" to null) +
            Categoria.entries.map { it.etiqueta to it.etiqueta }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        items(items) { (etiqueta, valor) ->
            FilterChip(
                selected = seleccion == valor,
                onClick = { onSeleccion(valor) },
                label = { Text(etiqueta) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Indigo,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun ContactoItem(
    contacto: Contacto,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
    onFavorito: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(contacto.nombre, colorCategoria(contacto.categoria))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(
                    text = contacto.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (contacto.telefono.isNotBlank()) {
                    LineaInfo(Icons.Default.Call, contacto.telefono)
                }
                if (contacto.correo.isNotBlank()) {
                    LineaInfo(Icons.Default.Email, contacto.correo)
                }
            }
            IconButton(onClick = onFavorito) {
                Icon(
                    imageVector = if (contacto.favorito) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorito",
                    tint = if (contacto.favorito) Amber else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Indigo)
            }
            IconButton(onClick = onBorrar) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun LineaInfo(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 2.dp)
    ) {
        Icon(
            icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            texto,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Avatar(nombre: String, color: Color) {
    val inicial = nombre.trim().firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.65f)))),
        contentAlignment = Alignment.Center
    ) {
        Text(inicial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}

@Composable
private fun EstadoVacio(hayContactos: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.PersonOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(72.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                if (hayContactos) "Sin resultados para tu búsqueda" else "Aún no tienes contactos",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                if (hayContactos) "Prueba con otro filtro o término" else "Pulsa + para agregar el primero",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoContacto(
    contacto: Contacto?,
    onCancelar: () -> Unit,
    onGuardar: (Contacto) -> Unit
) {
    var nombre by remember { mutableStateOf(contacto?.nombre ?: "") }
    var telefono by remember { mutableStateOf(contacto?.telefono ?: "") }
    var correo by remember { mutableStateOf(contacto?.correo ?: "") }
    var categoria by remember { mutableStateOf(contacto?.categoria ?: Categoria.PERSONAL.etiqueta) }
    var favorito by remember { mutableStateOf(contacto?.favorito ?: false) }
    var intentoGuardar by remember { mutableStateOf(false) }

    val nombreInvalido = nombre.isBlank()
    val correoInvalido = correo.isNotBlank() &&
            !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (contacto == null) "Nuevo contacto" else "Editar contacto") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre *") },
                    singleLine = true,
                    isError = intentoGuardar && nombreInvalido,
                    supportingText = {
                        if (intentoGuardar && nombreInvalido) Text("El nombre es obligatorio")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo") },
                    singleLine = true,
                    isError = correoInvalido,
                    supportingText = { if (correoInvalido) Text("Correo no válido") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )

                SelectorCategoria(categoria) { categoria = it }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Amber)
                    Spacer(Modifier.width(8.dp))
                    Text("Marcar como favorito", modifier = Modifier.weight(1f))
                    Switch(checked = favorito, onCheckedChange = { favorito = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                intentoGuardar = true
                if (!nombreInvalido && !correoInvalido) {
                    onGuardar(
                        Contacto(
                            id = contacto?.id ?: 0,
                            nombre = nombre.trim(),
                            telefono = telefono.trim(),
                            correo = correo.trim(),
                            categoria = categoria,
                            favorito = favorito
                        )
                    )
                }
            }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorCategoria(seleccion: String, onSeleccion: (String) -> Unit) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it },
        modifier = Modifier.padding(top = 6.dp)
    ) {
        OutlinedTextField(
            value = seleccion,
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoría") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            Categoria.entries.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.etiqueta) },
                    onClick = {
                        onSeleccion(cat.etiqueta)
                        expandido = false
                    }
                )
            }
        }
    }
}

private fun colorCategoria(categoria: String): Color = when (Categoria.desde(categoria)) {
    Categoria.PERSONAL -> CatPersonal
    Categoria.TRABAJO -> CatTrabajo
    Categoria.FAMILIA -> CatFamilia
    Categoria.OTRO -> CatOtro
}
