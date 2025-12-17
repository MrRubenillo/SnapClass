package com.proyectomovildya.snapclass.ui.utils

import android.util.Log
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

class QrCodeAnalyzer(
    private val onQrCodeScanned: (String) -> Unit
) : ImageAnalysis.Analyzer {

    // Aceptamos TODOS los formatos para asegurar que lo detecte
    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
        .build()

    private val scanner = BarcodeScanning.getClient(options)

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image

        if (mediaImage != null) {
            try {
                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        if (barcodes.isNotEmpty()) {
                            for (barcode in barcodes) {
                                // --- CORRECCIÓN CLAVE ---
                                // Si rawValue es null (por el error de seguridad), intentamos con displayValue
                                val qrContent = barcode.rawValue ?: barcode.displayValue ?: ""

                                Log.d("QR_SCANNER", "Leído: '$qrContent'")

                                if (qrContent.isNotEmpty()) {
                                    onQrCodeScanned(qrContent)
                                    // Importante: No cerramos aquí, dejamos que el onCompleteListener lo haga
                                    // para evitar condiciones de carrera.
                                }
                            }
                        }
                    }
                    .addOnFailureListener {
                        // Error silencioso, seguimos intentando
                    }
                    .addOnCompleteListener {
                        imageProxy.close()
                    }
            } catch (e: Exception) {
                e.printStackTrace()
                imageProxy.close()
            }
        } else {
            imageProxy.close()
        }
    }
}