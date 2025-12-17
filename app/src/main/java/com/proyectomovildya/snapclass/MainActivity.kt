package com.proyectomovildya.snapclass

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.* // Importa Box, Column, Row, etc.
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.proyectomovildya.snapclass.data.local.AppDatabase
import com.proyectomovildya.snapclass.ui.components.ActionBottomSheet
import com.proyectomovildya.snapclass.ui.components.SettingsModal
// IMPORTANTE: Asegúrate de que QrCameraView esté importado.
// Si marca rojo, bórralo y presiona Alt+Enter.
// Normalmente está en tus screens o components.
import com.proyectomovildya.snapclass.ui.screens.QRScannerScreen
import com.proyectomovildya.snapclass.ui.screens.CameraScreen
import com.proyectomovildya.snapclass.ui.screens.ClassFeedScreen
import com.proyectomovildya.snapclass.ui.screens.CreateClassScreen
import com.proyectomovildya.snapclass.ui.screens.HomeDashboard
import com.proyectomovildya.snapclass.ui.screens.ImageViewerScreen
import com.proyectomovildya.snapclass.ui.screens.LoginScreen
import com.proyectomovildya.snapclass.ui.theme.SnapClassTheme
import com.proyectomovildya.snapclass.ui.viewmodel.ClassFeedViewModel
import com.proyectomovildya.snapclass.ui.viewmodel.ClassFeedViewModelFactory
import com.proyectomovildya.snapclass.ui.viewmodel.HomeViewModel
import com.proyectomovildya.snapclass.ui.viewmodel.HomeViewModelFactory
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)

        setContent {
            // Estado global del tema oscuro
            var isDarkMode by rememberSaveable { mutableStateOf(false) }

            SnapClassTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SnapClassApp(
                        database = database,
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = { isDarkMode = !isDarkMode }
                    )
                }
            }
        }
    }
}

@Composable
fun SnapClassApp(
    database: AppDatabase,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    val navController = rememberNavController()
    // ViewModel compartido para el Home
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(database.classPhotoDao())
    )

    // LÓGICA DE AUTO-LOGIN 🧠
    // Si ya hay usuario, vamos directo a HOME. Si no, a LOGIN.
    val currentUser = Firebase.auth.currentUser
    val startScreen = if (currentUser != null) "home" else "login"

    NavHost(navController = navController, startDestination = startScreen) {

        // --- 1. LOGIN ---
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // --- 2. HOME (Dashboard) ---
        composable("home") {
            HomeRoute(
                viewModel = homeViewModel,
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                onOpenCamera = { subjectId ->
                    navController.navigate("camera/$subjectId")
                },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onScanQrClick = {
                    navController.navigate("qr_scanner")
                },
                onNavigateToFeed = { subjectId, subjectName ->
                    // Navegamos al muro de la clase
                    navController.navigate("class_feed/$subjectId/$subjectName")
                }
            )
        }

        // --- 3. QR SCANNER (Lógica de Unirse) --- 📷
        // --- 3. QR SCANNER (Usando tu QRScannerScreen existente) --- 📷
        composable("qr_scanner") {
            val context = LocalContext.current

            // Tu pantalla ya maneja permisos y cámara. Solo definimos qué hacer al escanear.
            QRScannerScreen(
                onBack = { navController.popBackStack() },
                onQrScanned = { code ->
                    // 1. Feedback rápido al usuario
                    Toast.makeText(context, "Verificando código: $code...", Toast.LENGTH_SHORT).show()
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    if (Build.VERSION.SDK_INT >= 26) {
                        vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        vibrator.vibrate(200)
                    }

                    // 2. 🔥 Lógica de Firebase (Validar y Unirse)
                    val currentUser = Firebase.auth.currentUser
                    if (currentUser != null) {
                        val db = Firebase.firestore
                        val classRef = db.collection("subjects").document(code)

                        classRef.get()
                            .addOnSuccessListener { document ->
                                if (document.exists()) {
                                    // La clase existe -> Agregamos al alumno
                                    val studentData = hashMapOf(
                                        "uid" to currentUser.uid,
                                        "name" to (currentUser.displayName ?: "Sin Nombre"),
                                        "email" to (currentUser.email ?: ""),
                                        "joinedAt" to System.currentTimeMillis()
                                    )

                                    classRef.collection("students")
                                        .document(currentUser.uid)
                                        .set(studentData)
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "¡Unido a la clase!", Toast.LENGTH_LONG).show()
                                            navController.popBackStack() // Volver al Home
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(context, "Error al guardar alumno", Toast.LENGTH_SHORT).show()
                                            navController.popBackStack() // Salimos para reiniciar el escáner
                                        }
                                } else {
                                    Toast.makeText(context, "Ese código de clase no existe", Toast.LENGTH_LONG).show()
                                    navController.popBackStack() // Salimos para que pueda intentar de nuevo
                                }
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Error de conexión", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                    }
                }
            )
        }

        // --- 4. CÁMARA (AHORA SUBE A LA NUBE ☁️) ---
        composable(route = "camera/{subjectId}") { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""

            // 1. Obtenemos el contexto (Para mostrar el Toast)
            val context = LocalContext.current

            CameraScreen(
                onPhotoTaken = { uriString -> // <-- Recibimos un String
                    val user = Firebase.auth.currentUser

                    // 2. CONVERSIÓN CLAVE: De String a Uri 🔑
                    val fileUri = Uri.parse(uriString)

                    // 3. Preparamos la referencia en Storage
                    // IMPORTANTE: Si te da error, cambia .reference por el .getInstance("gs://...")
                    // Pero como ya arreglaste el JSON, esto debería bastar:
                    val storageRef = Firebase.storage.reference
                        .child("images/$subjectId/${UUID.randomUUID()}.jpg")

                    // Avisamos al usuario
                    Toast.makeText(context, "Subiendo foto...", Toast.LENGTH_SHORT).show()

                    // Nos salimos de la cámara para no estorbar
                    navController.popBackStack()

                    // 4. Subimos el archivo
                    storageRef.putFile(fileUri)
                        .addOnSuccessListener {
                            // 5. Obtenemos el link de descarga público
                            storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->

                                // 6. Guardamos en Firestore
                                val photoData = hashMapOf(
                                    "url" to downloadUrl.toString(),
                                    "dateAdded" to System.currentTimeMillis(),
                                    "subjectId" to subjectId,
                                    "userName" to (user?.displayName ?: "Alumno"),
                                    "userId" to (user?.uid ?: ""),
                                    "userColorHex" to 0xFF000000,
                                    "userPhotoUrl" to user?.photoUrl?.toString()
                                )

                                Firebase.firestore.collection("subjects")
                                    .document(subjectId)
                                    .collection("photos")
                                    .add(photoData)
                                    .addOnSuccessListener {
                                        println("¡Foto compartida con éxito!")
                                    }
                            }
                        }
                        .addOnFailureListener {
                            println("Error al subir imagen: $it")
                            Toast.makeText(context, "Error al subir: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // --- 5. CLASS FEED (Muro de la clase) --- 🖼️
        composable(
            route = "class_feed/{subjectId}/{subjectName}"
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: "Clase"

            // ViewModel específico para esta materia
            val feedViewModel: ClassFeedViewModel = viewModel(
                factory = ClassFeedViewModelFactory(
                    dao = database.classPhotoDao(),
                    subjectId = subjectId
                )
            )

            ClassFeedScreen(
                className = subjectName,
                viewModel = feedViewModel,
                subjectId = subjectId, // Pasamos el ID para generar el QR
                onBack = { navController.popBackStack() },
                onTakePhoto = {
                    navController.navigate("camera/$subjectId")
                },
                onPhotoClick = { photoUrl, photoOwnerId ->
                    // Codificamos la URL para viajar seguro
                    val encodedUrl = URLEncoder.encode(photoUrl, StandardCharsets.UTF_8.toString())
                    // Navegamos al visor pasando URL y Dueño
                    navController.navigate("image_viewer/$encodedUrl/$photoOwnerId")
                }
            )
        }

        // --- 6. IMAGE VIEWER (Visor con Zoom y Borrado) --- 🔍
        composable(
            route = "image_viewer/{photoUrl}/{ownerId}",
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("photoUrl") ?: ""
            val ownerId = backStackEntry.arguments?.getString("ownerId") ?: ""

            val photoUrl = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())

            // VERIFICAMOS SI SOY EL DUEÑO DE LA FOTO 🕵️‍♂️
            val currentUserId = Firebase.auth.currentUser?.uid ?: ""
            val isMyPhoto = (currentUserId == ownerId)

            // Estado temporal de votos (Simulado para la V1)
            var votes by remember { mutableIntStateOf(0) }

            ImageViewerScreen(
                photoUrl = photoUrl,
                isMyPhoto = isMyPhoto,
                currentVotes = votes,
                onBack = { navController.popBackStack() },
                onDelete = {
                    // TODO: Aquí llamarías a viewModel.deletePhoto(...)
                    navController.popBackStack()
                },
                onVoteDelete = {
                    // Simulación de voto
                    votes++
                }
            )
        }
    }
}

// COMPOSABLE INTERMEDIO PARA EL HOME
@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenCamera: (String) -> Unit,
    onLogout: () -> Unit,
    onScanQrClick: () -> Unit,
    onNavigateToFeed: (String, String) -> Unit
) {
    val subjects by viewModel.subjects.collectAsState()

    var showActionSheet by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showCreateClassDialog by rememberSaveable { mutableStateOf(false) }

    HomeDashboard(
        subjects = subjects,
        onSelectClass = { classItem ->
            onNavigateToFeed(classItem.id, classItem.name)
        },
        onFabClick = { showActionSheet = true },
        onOpenSettings = { showSettings = true },
        onDeleteClass = { subjectToDelete ->
            viewModel.deleteSubject(subjectToDelete)
        }
    )

    // Menú de acciones (+)
    if (showActionSheet) {
        ActionBottomSheet(
            onDismiss = { showActionSheet = false },
            onScanQR = {
                showActionSheet = false
                onScanQrClick()
            },
            onCreateClass = {
                showActionSheet = false
                showCreateClassDialog = true
            }
        )
    }

    // Diálogo de Crear Clase
    if (showCreateClassDialog) {
        Dialog(onDismissRequest = { showCreateClassDialog = false }) {
            CreateClassScreen(
                onBack = { showCreateClassDialog = false },
                onCreate = { name, color, iconName ->
                    viewModel.createSubject(
                        name = name,
                        color = color,
                        iconName = iconName,
                        onSuccess = { showCreateClassDialog = false },
                        onError = { /* Manejar error */ }
                    )
                }
            )
        }
    }

    // Configuración
    if (showSettings) {
        SettingsModal(
            onDismiss = { showSettings = false },
            isDarkMode = isDarkMode,
            onDarkModeChange = { onToggleDarkMode() },
            onLogout = {
                showSettings = false
                onLogout()
            }
        )
    }
}