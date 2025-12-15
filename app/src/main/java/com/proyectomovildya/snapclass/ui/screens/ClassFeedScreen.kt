package com.proyectomovildya.snapclass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable // <--- IMPORTANTE
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.proyectomovildya.snapclass.model.ClassPhoto
import com.proyectomovildya.snapclass.ui.viewmodel.ClassFeedViewModel
import com.proyectomovildya.snapclass.ui.viewmodel.FeedUiState

private val FeedBlue = Color(0xFF2563EB)

@Composable
fun ClassFeedScreen(
    viewModel: ClassFeedViewModel,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit,
    onPhotoClick: (String) -> Unit // <--- NUEVO PARÁMETRO
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // --- HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(FeedBlue)
                .padding(16.dp)
                .statusBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Fotos de Clase", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(
                onClick = onOpenCamera,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF1D4ED8), RoundedCornerShape(8.dp))
            ) {
                Icon(Icons.Default.Add, "Cámara", tint = Color.White)
            }
        }

        // --- CONTENIDO ---
        when (val state = uiState) {
            is FeedUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is FeedUiState.Success -> {
                if (state.photos.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay fotos aún. ¡Toma la primera!", color = Color.Gray)
                    }
                } else {
                    PhotoGrid(photos = state.photos, onPhotoClick = onPhotoClick) // Pasamos el evento
                }
            }
        }
    }
}

@Composable
fun PhotoGrid(
    photos: List<ClassPhoto>,
    onPhotoClick: (String) -> Unit // <--- NUEVO PARÁMETRO
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(photos) { photo ->
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF3F4F6))
                    // AQUÍ ESTÁ EL CLICK:
                    .clickable { onPhotoClick(photo.url) }
            ) {
                AsyncImage(
                    model = photo.url,
                    contentDescription = "Foto de clase",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(photo.userColor)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val initial = if (photo.userName.isNotEmpty()) photo.userName.first().toString() else "?"
                        Text(text = initial, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}