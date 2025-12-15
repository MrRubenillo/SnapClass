package com.proyectomovildya.snapclass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proyectomovildya.snapclass.model.Subject
import com.proyectomovildya.snapclass.ui.components.SubjectCard

// Definimos los colores de las materias (Tomados de Tailwind)
val Blue500 = Color(0xFF3B82F6)
val Amber500 = Color(0xFFF59E0B)
val Purple500 = Color(0xFFA855F7)
val Green500 = Color(0xFF22C55E)
val Pink500 = Color(0xFFEC4899)
val Indigo500 = Color(0xFF6366F1)
val SnapBlue = Color(0xFF2563EB) // El azul principal de la app

@Composable
fun HomeDashboard(
    onSelectClass: (String) -> Unit,
    onFabClick: () -> Unit,
    onOpenSettings: () -> Unit
) {
    // Datos de prueba (Dummy Data) - Igual que en tu archivo HomeDashboard.tsx
    // Nota: Usamos iconos genéricos por ahora porque no tenemos la librería extendida
    val subjects = listOf(
        Subject(1, "Cálculo", Icons.Default.Create, Blue500, 24),
        Subject(2, "Historia", Icons.Default.DateRange, Amber500, 18),
        Subject(3, "Física", Icons.Default.Settings, Purple500, 31),
        Subject(4, "Geografía", Icons.Default.LocationOn, Green500, 15),
        Subject(5, "Artes", Icons.Default.Face, Pink500, 22),
        Subject(6, "Música", Icons.Default.PlayArrow, Indigo500, 12)
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onFabClick,
                containerColor = SnapBlue, // bg-blue-600
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(64.dp) // w-14 h-14 aprox
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Añadir Clase",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9FAFB)) // bg-gray-50
                .padding(paddingValues)
        ) {
            // --- HEADER AZUL ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SnapBlue) // bg-blue-600
                    .padding(24.dp)
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Mis Clases",
                            color = Color.White,
                            fontSize = 30.sp, // text-2xl
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${subjects.size} clases inscritas",
                            color = Color(0xFFDBEAFE), // text-blue-100
                            fontSize = 14.sp
                        )
                    }

                    // Botón de configuración
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }
            }

            // --- GRID DE MATERIAS ---
            // Aquí usamos la SubjectCard que creaste antes
            LazyVerticalGrid(
                columns = GridCells.Fixed(2), // grid-cols-2
                contentPadding = PaddingValues(16.dp), // p-6
                horizontalArrangement = Arrangement.spacedBy(16.dp), // gap-4
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(subjects) { subject ->
                    SubjectCard(
                        subject = subject,
                        onClick = { onSelectClass(subject.name) }
                    )
                }
            }
        }
    }
}