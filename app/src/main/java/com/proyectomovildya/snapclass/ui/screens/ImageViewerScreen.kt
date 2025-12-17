package com.proyectomovildya.snapclass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReportProblem // Triángulo de alerta
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ImageViewerScreen(
    photoUrl: String,
    isMyPhoto: Boolean, // <--- NUEVO: ¿Es mi foto?
    currentVotes: Int,  // <--- NUEVO: ¿Cuántos votos lleva?
    onBack: () -> Unit,
    onDelete: () -> Unit,       // Callback para borrar directo (Dueño)
    onVoteDelete: () -> Unit    // Callback para votar (Comunidad)
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 5f)
                    if (scale > 1f) {
                        val newOffset = offset + pan
                        offset = newOffset
                    } else {
                        offset = androidx.compose.ui.geometry.Offset.Zero
                    }
                }
            }
    ) {
        // IMAGEN
        AsyncImage(
            model = photoUrl,
            contentDescription = "Imagen Pantalla Completa",
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        )

        // BOTÓN CERRAR (Arriba Derecha)
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Default.Close, "Cerrar", tint = Color.White)
        }

        // --- ZONA DE ACCIÓN (Abajo) ---
        // Aquí decidimos qué botón mostrar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            if (isMyPhoto) {
                // ERES EL DUEÑO: BOTÓN DE BORRAR 🗑️
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Borrar")
                }
            } else {
                // NO ES TUYA: BOTÓN DE REPORTAR/VOTAR ⚠️
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)), // Naranja Alerta
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.ReportProblem, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    // Mostramos cuántos votos lleva para animar a otros
                    Text("Reportar ($currentVotes/5)")
                }
            }
        }
    }

    // DIÁLOGO DE CONFIRMACIÓN INTELIGENTE 🧠
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(if (isMyPhoto) "¿Borrar foto?" else "¿Reportar foto?")
            },
            text = {
                Text(
                    if (isMyPhoto) "Esta acción no se puede deshacer."
                    else "Si 5 personas votan, la foto se eliminará automáticamente."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDialog = false
                        if (isMyPhoto) onDelete() else onVoteDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMyPhoto) MaterialTheme.colorScheme.error else Color(0xFFF59E0B)
                    )
                ) {
                    Text(if (isMyPhoto) "Borrar" else "Votar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}