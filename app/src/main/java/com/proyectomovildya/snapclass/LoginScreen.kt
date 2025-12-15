package com.proyectomovildya.snapclass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Definimos el color azul exacto de tu diseño (Tailwind blue-600)
val SnapBlue = Color(0xFF2563EB)

@Composable
fun LoginScreen(onLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // --- LOGO ---
        // El cuadrado azul con bordes redondeados (rounded-3xl en Tailwind ~ 24.dp)
        Box(
            modifier = Modifier
                .size(96.dp) // w-24 h-24
                .clip(RoundedCornerShape(24.dp))
                .background(SnapBlue)
                .padding(bottom = 16.dp), // Ajuste visual
            contentAlignment = Alignment.Center
        ) {
            // Simulamos el logo de tu SVG con texto o iconos por ahora
            // (En el futuro importaremos tu SVG real como VectorDrawable)
            Text(
                text = "SC",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(32.dp)) // Espacio mb-12

        // --- TÍTULO ---
        Text(
            text = "SnapClass",
            color = SnapBlue,
            fontSize = 32.sp, // ~ text-3xl
            fontWeight = FontWeight.Bold
        )

        // --- SUBTÍTULO ---
        Text(
            text = "Collaborate with your classmates",
            color = Color.Gray, // text-gray-500
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(48.dp)) // Espacio grande antes del botón

        // --- BOTÓN DE GOOGLE ---
        Button(
            onClick = onLogin,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White, // Fondo blanco
                contentColor = Color(0xFF374151) // Texto gris oscuro (gray-700)
            ),
            shape = RoundedCornerShape(12.dp), // rounded-xl
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp) // py-6 aproximado
                .border(2.dp, Color(0xFFD1D5DB), RoundedCornerShape(12.dp)) // Borde gris claro (gray-300)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Icono simulado de Google
                // Nota: Para el logo multicolor real de Google, necesitaríamos un recurso 'R.drawable.ic_google'
                // Por ahora usamos un texto 'G' coloreado o un icono simple.
                Text(
                    text = "G ",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Sign in with Google",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- FOOTER ---
        Text(
            text = "By signing in, you agree to our Terms of Service",
            color = Color(0xFF9CA3AF), // text-gray-400
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}