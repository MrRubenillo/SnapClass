package com.proyectomovildya.snapclass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proyectomovildya.snapclass.model.Subject
import com.proyectomovildya.snapclass.ui.components.SubjectCard
import com.proyectomovildya.snapclass.ui.utils.AppIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateClassScreen(
    onBack: () -> Unit,
    onCreate: (String, Long, String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var className by remember { mutableStateOf("") }

    val availableColors = listOf(
        0xFF3B82F6, 0xFFEF4444, 0xFF10B981, 0xFFF59E0B,
        0xFF8B5CF6, 0xFFEC4899, 0xFF6366F1, 0xFF14B8A6
    )
    var selectedColor by remember { mutableStateOf(availableColors[0]) }
    var selectedIconName by remember { mutableStateOf("folder") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Materia", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // --- 1. Nombre ---
            Column {
                Text("Nombre de la clase", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    placeholder = { Text("Ej. Matemáticas") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            // --- 2. Color ---
            Text("Color de etiqueta", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                availableColors.forEach { colorHex ->
                    val isSelected = colorHex == selectedColor
                    val color = Color(colorHex)

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                selectedColor = colorHex
                                focusManager.clearFocus()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Seleccionado",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- 3. Icono ---
            Column {
                Text("Elige un icono", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(12.dp))

                val rows = AppIcons.availableIcons.chunked(4)

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    rows.forEach { rowIcons ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            rowIcons.forEach { (name, icon) ->
                                val isSelected = selectedIconName == name
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) Color(selectedColor)
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable {
                                            selectedIconName = name
                                            focusManager.clearFocus()
                                        }
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = name,
                                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- 4. PREVIEW ---
            Column {
                Text("Vista Previa", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(12.dp))

                // AQUÍ ESTABA EL ERROR: Faltaba adminId
                val previewSubject = Subject(
                    id = "",
                    name = if (className.isEmpty()) "Nombre de la Clase" else className,
                    icon = AppIcons.getIcon(selectedIconName),
                    color = Color(selectedColor),
                    photoCount = 0,
                    adminId = "" // <--- CORRECCIÓN: Agregamos este campo vacío para la vista previa
                )

                Box(modifier = Modifier.width(200.dp)) {
                    SubjectCard(
                        subject = previewSubject,
                        onClick = {},
                        onLongClick = {}
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 5. Botón Crear ---
            Button(
                onClick = {
                    if (className.isNotEmpty()) {
                        onCreate(className, selectedColor, selectedIconName)
                    }
                },
                enabled = className.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB),
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            ) {
                Text("Crear Materia", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}