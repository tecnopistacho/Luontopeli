// 📁 viewmodel/CameraViewModel.kt
package com.example.luontopeli.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.luontopeli.data.local.AppDatabase
import com.example.luontopeli.data.local.entity.NatureSpot
import com.example.luontopeli.data.remote.firebase.AuthManager
import com.example.luontopeli.data.remote.firebase.FirestoreManager
import com.example.luontopeli.data.remote.firebase.StorageManager
import com.example.luontopeli.data.repository.NatureSpotRepository
import com.example.luontopeli.ml.ClassificationResult
import com.example.luontopeli.ml.PlantClassifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel kameranäkymälle (CameraScreen).
 *
 * Hallinnoi kuvien ottamista (CameraX), kasvin tunnistamista (ML Kit)
 * ja luontolöytöjen tallentamista Room-tietokantaan.
 */
class CameraViewModel(application: Application) : AndroidViewModel(application) {

    /** Room-tietokantainstanssi */
    private val db = AppDatabase.getDatabase(application)

    /**
     * NatureSpotRepository hallinnoi luontolöytöjen tallennusta.
     */
    private val repository = NatureSpotRepository(
        dao = db.natureSpotDao(),
        firestoreManager = FirestoreManager(),
        storageManager = StorageManager(),
        authManager = AuthManager()
    )

    /** ML Kit -pohjainen kasvin tunnistaja (toimii laitteella ilman internetiä) */
    private val classifier = PlantClassifier()

    /** Otetun kuvan paikallinen tiedostopolku (null = ei kuvaa) */
    private val _capturedImagePath = MutableStateFlow<String?>(null)
    val capturedImagePath: StateFlow<String?> = _capturedImagePath.asStateFlow()

    /** Latausilmaisin (true = kuva otetaan tai tunnistus käynnissä) */
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** ML Kit -tunnistuksen tulos (null = tunnistusta ei ole suoritettu) */
    private val _classificationResult = MutableStateFlow<ClassificationResult?>(null)
    val classificationResult: StateFlow<ClassificationResult?> = _classificationResult.asStateFlow()

    /** Nykyinen GPS-sijainti (asetetaan MapViewModelista) löydön sijaintitiedoiksi */
    var currentLatitude: Double = 0.0
    var currentLongitude: Double = 0.0

    /** Expose labeler for real-time preview analysis (shared instance) */
    fun getLabeler() = classifier.labeler

    // Week 5 - Real-time labels from ImageAnalysis
    private val _realtimeLabels = MutableStateFlow<List<String>>(emptyList())
    val realtimeLabels: StateFlow<List<String>> = _realtimeLabels.asStateFlow()

    fun updateRealtimeLabels(labels: List<String>) {
        _realtimeLabels.value = labels
    }

    /**
     * Ottaa kuvan CameraX:n ImageCapture-objektilla ja tunnistaa kasvin.
     */
    fun takePhotoAndClassify(context: Context, imageCapture: ImageCapture) {
        _isLoading.value = true

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            .format(Date())
        val outputDir = File(context.filesDir, "nature_photos").also { it.mkdirs() }
        val outputFile = File(outputDir, "IMG_${timestamp}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {

                /** Kuva tallennettu onnistuneesti – käynnistä ML Kit -tunnistus */
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    _capturedImagePath.value = outputFile.absolutePath

                    // Tunnista kasvi kuvasta ML Kit:n avulla
                    viewModelScope.launch {
                        try {
                            val uri = Uri.fromFile(outputFile)
                            val result = classifier.classify(uri, context)
                            _classificationResult.value = result
                        } catch (e: Exception) {
                            _classificationResult.value =
                                ClassificationResult.Error(e.message ?: "Tuntematon virhe")
                        }
                        _isLoading.value = false
                    }
                }

                /** Kuvan otto epäonnistui (esim. kameravirhe) */
                override fun onError(exception: ImageCaptureException) {
                    _isLoading.value = false
                }
            }
        )
    }

    /**
     * Tyhjentää otetun kuvan ja tunnistustuloksen.
     * Palauttaa UI:n kameran esikatselunäkymään.
     */
    fun clearCapturedImage() {
        _capturedImagePath.value = null
        _classificationResult.value = null
    }

    /**
     * Tallentaa nykyisen luontolöydön Room-tietokantaan.
     * Luo NatureSpot-entiteetin ML Kit -tunnistustuloksen perusteella.
     */
    fun saveCurrentSpot() {
        val imagePath = _capturedImagePath.value ?: return
        viewModelScope.launch {
            val result = _classificationResult.value

            val spot = NatureSpot(
                name = when (result) {
                    is ClassificationResult.Success -> result.label
                    else -> "Luontolöytö"
                },
                latitude = currentLatitude,
                longitude = currentLongitude,
                imageLocalPath = imagePath,
                plantLabel = (result as? ClassificationResult.Success)?.label,
                confidence = (result as? ClassificationResult.Success)?.confidence
            )
            repository.insertSpot(spot)
            clearCapturedImage()
        }
    }

    /** Vapauttaa ML Kit -resurssit ViewModelin tuhoutuessa. */
    override fun onCleared() {
        super.onCleared()
        classifier.close()
    }
}
