package com.proyectomovildya.snapclass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReportProblem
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
    isMyPhoto: Boolean,
    isAdmin: Boolean, // <--- NUEVO: ¿Soy el admin de la clase?
    currentVotes: Int,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onVoteDelete: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var showDialog by remember { mutableStateOf(false) }

    // LÓGICA DE PERMISO TOTAL 🛡️
    // Puedes borrar si: Eres el dueño DE LA FOTO -O- Eres el ADMIN de la clase
    val canDelete = isMyPhoto || isAdmin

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

        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Default.Close, "Cerrar", tint = Color.White)
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)) {
            if (canDelete) {
                // BOTÓN DE BORRAR (Para dueño o Admin)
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
                // BOTÓN DE REPORTAR (Para el resto)
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.ReportProblem, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reportar ($currentVotes/5)")
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (canDelete) "¿Borrar foto?" else "¿Reportar foto?") },
            text = {
                Text(if (canDelete) "Esta acción no se puede deshacer." else "Si 5 personas votan, la foto se eliminará automáticamente.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDialog = false
                        if (canDelete) onDelete() else onVoteDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (canDelete) MaterialTheme.colorScheme.error else Color(0xFFF59E0B))
                ) {
                    Text(if (canDelete) "Borrar" else "Votar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
            }
        )
    }
}