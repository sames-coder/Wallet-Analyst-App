package dev.samandar.walletapp.feature.scanner.presentation.qr

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.atomic.AtomicBoolean

class ReceiptAnalyzer(
    private val onTextDetected: (String) -> Unit,
    private val onQrDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val barcodeScanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )
    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    private val isProcessing = AtomicBoolean(false)
    private val isClosed = AtomicBoolean(false)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image

        if (isClosed.get() || mediaImage == null || !isProcessing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val image = runCatching {
            InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        }.getOrElse {
            finishFrame(imageProxy)
            return
        }

        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                val qrCode = barcodes.firstOrNull()?.rawValue
                if (!qrCode.isNullOrBlank()) {
                    onQrDetected(qrCode)
                    finishFrame(imageProxy)
                } else {
                    analyzeText(image, imageProxy)
                }
            }
            .addOnFailureListener {
                finishFrame(imageProxy)
            }
    }

    private fun analyzeText(image: InputImage, imageProxy: ImageProxy) {
        textRecognizer.process(image)
            .addOnSuccessListener { visionText ->
                val text = visionText.text
                if (text.isNotBlank() && text.length > 50) {
                    onTextDetected(text)
                }
            }
            .addOnCompleteListener {
                finishFrame(imageProxy)
            }
    }

    fun close() {
        isClosed.set(true)
        barcodeScanner.close()
        textRecognizer.close()
    }

    private fun finishFrame(imageProxy: ImageProxy) {
        imageProxy.close()
        isProcessing.set(false)
    }
}
