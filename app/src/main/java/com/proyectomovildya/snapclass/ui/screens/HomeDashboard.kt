package com.proyectomovildya.snapclass.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning // <--- Importante
import androidx.compose.material3.*
import androidx.compose.runtime.* // <--- Importante
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proyectomovildya.snapclass.model.Subject
import com.proyectomovildya.snapclass.ui.components.SubjectCard

@Composable
fun HomeDashboard(
    subjects: List<Subject>,
    onSelectClass: (Subject) -> Unit,
    onFabClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onDeleteClass: (Subject) -> Unit
) {
    // ESTADOS PARA EL DIÁLOGO DE CONFIRMACIÓN 🛡️
    var showDeleteDialog by remember { mutableStateOf(false) }
    var subjectToDelete by remember { mutableStateOf<Subject?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onFabClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Materia")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Encabezado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mis Clases",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${subjects.size} clases inscritas",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                }
            }

            // Grilla de Materias
            if (subjects.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tienes materias aún. ¡Crea una!", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(subjects) { subject ->
                        SubjectCard(
                            subject = subject,
                            onClick = { onSelectClass(subject) },
                            // CAMBIO: En lugar de borrar directo, guardamos cuál y mostramos el diálogo
                            onLongClick = {
                                subjectToDelete = subject
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }

        // --- VENTANA DE CONFIRMACIÓN ---
        if (showDeleteDialog && subjectToDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                icon = { Icon(Icons.Default.Warning, contentDescription = null) },
                title = { Text(text = "¿Borrar clase?") },
                text = { Text(text = "Se eliminará la materia '${subjectToDelete?.name}'. Esto no se puede deshacer.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            // Si dice que SÍ, borramos de verdad
                            subjectToDelete?.let { onDeleteClass(it) }
                            showDeleteDialog = false
                            subjectToDelete = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Borrar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}