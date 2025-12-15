package com.proyectomovildya.snapclass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.proyectomovildya.snapclass.data.local.AppDatabase
import com.proyectomovildya.snapclass.data.local.ClassPhotoEntity
import com.proyectomovildya.snapclass.ui.screens.CameraScreen
import com.proyectomovildya.snapclass.ui.screens.ClassFeedScreen
import com.proyectomovildya.snapclass.ui.screens.HomeDashboard
import com.proyectomovildya.snapclass.ui.screens.ImageViewerScreen // <--- IMPORTA ESTO
import com.proyectomovildya.snapclass.LoginScreen
import com.proyectomovildya.snapclass.ui.theme.SnapClassTheme
import com.proyectomovildya.snapclass.ui.viewmodel.ClassFeedViewModel
import com.proyectomovildya.snapclass.ui.viewmodel.ClassFeedViewModelFactory
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SnapClassTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SnapClassApp()
                }
            }
        }
    }
}

@Composable
fun SnapClassApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val database = remember { AppDatabase.getDatabase(context) }
    val dao = remember { database.classPhotoDao() }

    var selectedClass by remember { mutableStateOf("") }
    var darkMode by remember { mutableStateOf(false) }
    var saveToGallery by remember { mutableStateOf(true) }

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(
                onLogin = { navController.navigate("home") { popUpTo("login") { inclusive = true } } }
            )
        }

        composable("home") {
            HomeRoute(
                onSelectClass = { className ->
                    selectedClass = className
                    navController.navigate("feed/$className")
                },
                onOpenCamera = {
                    val target = if (selectedClass.isNotEmpty()) selectedClass else "General"
                    navController.navigate("camera/$target")
                },
                onCreateClassRequest = { navController.navigate("create_class") },
                onLogout = { navController.navigate("login") { popUpTo(0) { inclusive = true } } },
                darkMode = darkMode,
                onDarkModeChange = { darkMode = it },
                saveToGallery = saveToGallery,
                onSaveToGalleryChange = { saveToGallery = it }
            )
        }

        composable(
            route = "feed/{className}",
            arguments = listOf(navArgument("className") { type = NavType.StringType })
        ) { backStackEntry ->
            val className = backStackEntry.arguments?.getString("className") ?: ""
            selectedClass = className

            val viewModel: ClassFeedViewModel = viewModel(factory = ClassFeedViewModelFactory(dao, className))

            ClassFeedScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenCamera = { navController.navigate("camera/$className") },
                // --- NUEVO: AL HACER CLIC EN LA FOTO ---
                onPhotoClick = { photoUrl ->
                    // Codificamos la URL para que no rompa la navegación (por las diagonales /)
                    val encodedUrl = URLEncoder.encode(photoUrl, StandardCharsets.UTF_8.toString())
                    navController.navigate("viewer/$encodedUrl")
                }
            )
        }

        composable(
            route = "camera/{className}",
            arguments = listOf(navArgument("className") { type = NavType.StringType })
        ) { backStackEntry ->
            val className = backStackEntry.arguments?.getString("className") ?: "General"

            CameraScreen(
                onBack = { navController.popBackStack() },
                onPhotoTaken = { photoUri ->
                    scope.launch {
                        val safeColor = listOf(0xFF3B82F6, 0xFFEC4899, 0xFF22C55E).random()
                        val newPhoto = ClassPhotoEntity(
                            subjectName = className,
                            url = photoUri,
                            userName = "Yo",
                            userColorHex = safeColor
                        )
                        dao.insertPhoto(newPhoto)
                        navController.popBackStack()
                    }
                }
            )
        }

        // --- NUEVA RUTA: VISOR DE IMÁGENES ---
        composable(
            route = "viewer/{photoUrl}",
            arguments = listOf(navArgument("photoUrl") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("photoUrl") ?: ""
            // Decodificamos la URL para tener la ruta original
            val decodedUrl = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())

            ImageViewerScreen(
                photoUrl = decodedUrl,
                onBack = { navController.popBackStack() }
            )
        }

        composable("create_class") {
            CreateClassScreen(onBack = { navController.popBackStack() })
        }
    }
}

// ... (El resto del archivo: HomeRoute, CreateClassScreen placeholder, etc. se queda igual)
@Composable
fun CreateClassScreen(onBack: () -> Unit) {
    Column {
        Text("Pantalla Crear Clase (Próximamente)")
        Button(onClick = onBack) { Text("Volver") }
    }
}

@Composable
fun ActionBottomSheet(onClose: () -> Unit, onScanQR: () -> Unit, onCreateClass: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {},
        title = { Text("Acciones Rápidas") },
        text = {
            Column {
                Button(onClick = onScanQR) { Text("Escanear QR / Cámara") }
                Button(onClick = onCreateClass) { Text("Crear Clase") }
            }
        }
    )
}

@Composable
fun SettingsModal(
    onClose: () -> Unit,
    onLogout: () -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    saveToGallery: Boolean,
    onSaveToGalleryChange: (Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { Button(onClick = onLogout) { Text("Cerrar Sesión") } },
        title = { Text("Configuración") },
        text = { Text("Versión 1.0 - Modo Local") }
    )
}

// --- PEGA ESTO AL FINAL DE MainActivity.kt ---

// Esta es la función que te faltaba:
@Composable
fun HomeRoute(
    onSelectClass: (String) -> Unit,
    onOpenCamera: (String) -> Unit,
    onCreateClassRequest: () -> Unit,
    onLogout: () -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    saveToGallery: Boolean,
    onSaveToGalleryChange: (Boolean) -> Unit
) {
    var showActionSheet by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    HomeDashboard(
        onSelectClass = onSelectClass,
        onFabClick = { showActionSheet = true },
        onOpenSettings = { showSettings = true }
    )

    if (showActionSheet) {
        ActionBottomSheet(
            onClose = { showActionSheet = false },
            onScanQR = {
                showActionSheet = false
                onOpenCamera("qr")
            },
            onCreateClass = {
                showActionSheet = false
                onCreateClassRequest()
            }
        )
    }

    if (showSettings) {
        SettingsModal(
            onClose = { showSettings = false },
            onLogout = onLogout,
            darkMode = darkMode,
            onDarkModeChange = onDarkModeChange,
            saveToGallery = saveToGallery,
            onSaveToGalleryChange = onSaveToGalleryChange
        )
    }
}