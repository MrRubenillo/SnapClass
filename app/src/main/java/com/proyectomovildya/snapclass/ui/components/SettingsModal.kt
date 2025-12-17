package com.proyectomovildya.snapclass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsModal(
    onDismiss: () -> Unit,
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit, // Callback para cambiar el tema
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val user = Firebase.auth.currentUser
    val userName = user?.displayName ?: "Usuario"
    val userEmail = user?.email ?: "Correo no disponible"
    val photoUrl = user?.photoUrl

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface // Se adapta al tema
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- FOTO DE PERFIL ---
            if (photoUrl != null) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Foto de perfil",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- INFO USUARIO ---
            Text(
                text = userName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = userEmail,
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(24.dp))

            // --- FILA DE BOTONES COMPARTIDOS (50% / 50%) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp) // Espacio entre botones
            ) {
                // 1. BOTÓN MODO OSCURO (Izquierda) 🌗
                // Usamos OutlinedButton para que sea menos agresivo que el de Salir
                OutlinedButton(
                    onClick = { onDarkModeChange(!isDarkMode) }, // Invierte el valor actual
                    modifier = Modifier
                        .weight(1f) // Ocupa el 50% del espacio
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        // Si es oscuro, borde blanco. Si es claro, borde gris.
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    // Cambiamos el icono según el estado
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isDarkMode) "Claro" else "Oscuro")
                }

                // 2. BOTÓN CERRAR SESIÓN (Derecha) 🚪
                Button(
                    onClick = {
                        scope.launch {
                            Firebase.auth.signOut()
                            val googleSignInClient = GoogleSignIn.getClient(
                                context,
                                GoogleSignInOptions.DEFAULT_SIGN_IN
                            )
                            googleSignInClient.signOut().addOnCompleteListener {
                                onLogout()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f) // Ocupa el otro 50%
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFEBEE), // Fondo Rojo suave
                        contentColor = Color.Red        // Texto Rojo
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp) // Plano para que se vea limpio
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Salir")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}