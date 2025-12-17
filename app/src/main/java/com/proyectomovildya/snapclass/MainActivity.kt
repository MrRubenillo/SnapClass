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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.proyectomovildya.snapclass.data.local.AppDatabase
import com.proyectomovildya.snapclass.ui.components.ActionBottomSheet
import com.proyectomovildya.snapclass.ui.components.SettingsModal
import com.proyectomovildya.snapclass.ui.screens.CameraScreen
import com.proyectomovildya.snapclass.ui.screens.ClassFeedScreen
import com.proyectomovildya.snapclass.ui.screens.CreateClassScreen
import com.proyectomovildya.snapclass.ui.screens.HomeDashboard
import com.proyectomovildya.snapclass.ui.screens.ImageViewerScreen
import com.proyectomovildya.snapclass.ui.screens.LoginScreen
import com.proyectomovildya.snapclass.ui.screens.QRScannerScreen
import com.proyectomovildya.snapclass.ui.theme.SnapClassTheme
import com.proyectomovildya.snapclass.ui.viewmodel.ClassFeedViewModel
import com.proyectomovildya.snapclass.ui.viewmodel.ClassFeedViewModelFactory
import com.proyectomovildya.snapclass.ui.viewmodel.HomeViewModel
import com.proyectomovildya.snapclass.ui.viewmodel.HomeViewModelFactory
import java.util.Base64
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(applicationContext)

        setContent {
            var isDarkMode by rememberSaveable { mutableStateOf(false) }
            SnapClassTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SnapClassApp(database = database, isDarkMode = isDarkMode, onToggleDarkMode = { isDarkMode = !isDarkMode })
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
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(database.classPhotoDao()))
    val currentUser = Firebase.auth.currentUser
    val startScreen = if (currentUser != null) "home" else "login"

    NavHost(navController = navController, startDestination = startScreen) {

        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("home") { popUpTo("login") { inclusive = true } }
            })
        }

        composable("home") {
            HomeRoute(
                viewModel = homeViewModel,
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                onOpenCamera = { subjectId -> navController.navigate("camera/$subjectId") },
                onLogout = { navController.navigate("login") { popUpTo("home") { inclusive = true } } },
                onScanQrClick = { navController.navigate("qr_scanner") },
                onNavigateToFeed = { subjectId, subjectName, adminId ->
                    navController.navigate("class_feed/$subjectId/$subjectName/$adminId")
                }
            )
        }

        composable("qr_scanner") {
            val context = LocalContext.current
            QRScannerScreen(
                onBack = { navController.popBackStack() },
                onQrScanned = { rawCode ->
                    val parts = rawCode.split("|")
                    val cleanClassId = if (parts.size >= 2 && parts[0] == "SNAPCLASS") parts[1] else rawCode
                    Toast.makeText(context, "Procesando...", Toast.LENGTH_SHORT).show()

                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
                    else vibrator.vibrate(200)

                    val user = Firebase.auth.currentUser
                    if (user != null) {
                        val db = Firebase.firestore
                        val classRef = db.collection("subjects").document(cleanClassId)
                        classRef.update("studentIds", FieldValue.arrayUnion(user.uid))
                            .addOnSuccessListener {
                                Toast.makeText(context, "¡Unido a la clase!", Toast.LENGTH_LONG).show()
                                navController.popBackStack()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "No se pudo unir o la clase no existe.", Toast.LENGTH_LONG).show()
                                navController.popBackStack()
                            }
                    }
                }
            )
        }

        composable(route = "camera/{subjectId}") { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            val context = LocalContext.current

            CameraScreen(
                onPhotoTaken = { uriString ->
                    val user = Firebase.auth.currentUser
                    val fileUri = Uri.parse(uriString)
                    val storageRef = Firebase.storage.reference.child("images/$subjectId/${UUID.randomUUID()}.jpg")

                    Toast.makeText(context, "Subiendo foto...", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()

                    storageRef.putFile(fileUri).addOnSuccessListener {
                        storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                            val photoData = hashMapOf(
                                "url" to downloadUrl.toString(),
                                "dateAdded" to System.currentTimeMillis(),
                                "subjectId" to subjectId,
                                "userName" to (user?.displayName ?: "Alumno"),
                                "userId" to (user?.uid ?: ""),
                                "userColorHex" to 0xFF000000,
                                "userPhotoUrl" to user?.photoUrl?.toString()
                            )
                            val db = Firebase.firestore
                            db.collection("subjects").document(subjectId).collection("photos").add(photoData)
                            db.collection("subjects").document(subjectId).update("photoCount", FieldValue.increment(1))
                        }
                    }.addOnFailureListener {
                        Toast.makeText(context, "Error al subir: ${it.message}", Toast.LENGTH_LONG).show()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "class_feed/{subjectId}/{subjectName}/{adminId}"
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: ""
            val adminId = backStackEntry.arguments?.getString("adminId") ?: ""

            val feedViewModel: ClassFeedViewModel = viewModel(factory = ClassFeedViewModelFactory(database.classPhotoDao(), subjectId))

            ClassFeedScreen(
                className = subjectName,
                viewModel = feedViewModel,
                subjectId = subjectId,
                adminId = adminId,
                onBack = { navController.popBackStack() },
                onTakePhoto = { navController.navigate("camera/$subjectId") },
                onPhotoClick = { photoUrl, photoOwnerId, classAdminId, photoId, classId ->
                    val encodedUrl = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Base64.getUrlEncoder().encodeToString(photoUrl.toByteArray())
                    } else {
                        android.util.Base64.encodeToString(photoUrl.toByteArray(), android.util.Base64.URL_SAFE)
                    }
                    navController.navigate("image_viewer?url=$encodedUrl&ownerId=$photoOwnerId&adminId=$classAdminId&photoId=$photoId&subjectId=$classId")
                }
            )
        }

        composable(
            route = "image_viewer?url={url}&ownerId={ownerId}&adminId={adminId}&photoId={photoId}&subjectId={subjectId}",
            arguments = listOf(
                navArgument("url") { type = NavType.StringType },
                navArgument("ownerId") { type = NavType.StringType },
                navArgument("adminId") { type = NavType.StringType },
                navArgument("photoId") { type = NavType.StringType },
                navArgument("subjectId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
            val ownerId = backStackEntry.arguments?.getString("ownerId") ?: ""
            val adminId = backStackEntry.arguments?.getString("adminId") ?: ""
            val photoId = backStackEntry.arguments?.getString("photoId") ?: ""
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            val context = LocalContext.current

            val photoUrl = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    String(Base64.getUrlDecoder().decode(encodedUrl))
                } else {
                    String(android.util.Base64.decode(encodedUrl, android.util.Base64.URL_SAFE))
                }
            } catch (e: Exception) { "" }

            val currentUserId = Firebase.auth.currentUser?.uid ?: ""
            val isMyPhoto = (currentUserId == ownerId)
            val isAdmin = (currentUserId == adminId)
            var votes by remember { mutableIntStateOf(0) }

            ImageViewerScreen(
                photoUrl = photoUrl,
                isMyPhoto = isMyPhoto,
                isAdmin = isAdmin,
                currentVotes = votes,
                onBack = { navController.popBackStack() },
                onDelete = {
                    Toast.makeText(context, "Borrando...", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()

                    try {
                        Firebase.storage.getReferenceFromUrl(photoUrl).delete()
                    } catch (e: Exception) { e.printStackTrace() }

                    val db = Firebase.firestore
                    db.collection("subjects").document(subjectId).collection("photos").document(photoId).delete()
                        .addOnSuccessListener {
                            db.collection("subjects").document(subjectId).update("photoCount", FieldValue.increment(-1))
                            Toast.makeText(context, "Imagen eliminada", Toast.LENGTH_SHORT).show()
                        }
                },
                onVoteDelete = { votes++ }
            )
        }
    }
}

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenCamera: (String) -> Unit,
    onLogout: () -> Unit,
    onScanQrClick: () -> Unit,
    onNavigateToFeed: (String, String, String) -> Unit
) {
    val subjects by viewModel.subjects.collectAsState()
    var showActionSheet by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showCreateClassDialog by rememberSaveable { mutableStateOf(false) }

    HomeDashboard(
        subjects = subjects,
        onSelectClass = { classItem ->
            onNavigateToFeed(classItem.id, classItem.name, classItem.adminId)
        },
        onFabClick = { showActionSheet = true },
        onOpenSettings = { showSettings = true },
        onDeleteClass = { subject -> viewModel.deleteSubject(subject) }
    )

    if (showActionSheet) {
        ActionBottomSheet(
            onDismiss = { showActionSheet = false },
            onScanQR = { showActionSheet = false; onScanQrClick() },
            onCreateClass = { showActionSheet = false; showCreateClassDialog = true }
        )
    }

    if (showCreateClassDialog) {
        Dialog(onDismissRequest = { showCreateClassDialog = false }) {
            CreateClassScreen(
                onBack = { showCreateClassDialog = false },
                onCreate = { name, color, iconName ->
                    viewModel.createSubject(name, color, iconName,
                        onSuccess = { showCreateClassDialog = false },
                        onError = {})
                }
            )
        }
    }

    if (showSettings) {
        SettingsModal(
            onDismiss = { showSettings = false },
            isDarkMode = isDarkMode,
            onDarkModeChange = { onToggleDarkMode() },
            onLogout = { showSettings = false; onLogout() }
        )
    }
}