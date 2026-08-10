package com.example.analysis

import android.graphics.Bitmap
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlin.math.abs

data class FaceClassificationResult(
    val hasFace: Boolean,
    val smilingProbability: Float? = null,
    val leftEyeOpenProbability: Float? = null,
    val rightEyeOpenProbability: Float? = null,
    val eulerY: Float? = null,
    val eulerZ: Float? = null,
    val classificationLabel: String = "No se detectó rostro",
    val description: String = "Por favor, asegúrate de que tu rostro esté visible y bien iluminado."
)

object FaceClassificationHelper {

    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .build()

    private val detector = FaceDetection.getClient(options)

    /**
     * Detects and classifies a face in a bitmap synchronously.
     * Should be called from a background thread.
     */
    fun classifyFace(bitmap: Bitmap): FaceClassificationResult {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val task = detector.process(image)
            // Wait for ML Kit task completion synchronously (safe on background threads)
            val faces = Tasks.await(task)
            if (faces.isNotEmpty()) {
                val face = faces[0] // Classify the primary face detected
                generateResult(face)
            } else {
                FaceClassificationResult(hasFace = false)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            FaceClassificationResult(hasFace = false, description = "Error al procesar la imagen con ML Kit.")
        }
    }

    /**
     * Generates a descriptive face classification based on ML Kit face features.
     */
    fun generateResult(face: Face): FaceClassificationResult {
        val smileProb = face.smilingProbability
        val leftEyeProb = face.leftEyeOpenProbability
        val rightEyeProb = face.rightEyeOpenProbability
        val eulerY = face.headEulerAngleY
        val eulerZ = face.headEulerAngleZ

        // 1. Mood
        val mood = when {
            smileProb == null -> "Expresión Indefinida"
            smileProb > 0.65f -> "Sonriente y Radiante 😊"
            smileProb < 0.15f -> "Serio y Enfocado 😐"
            else -> "Expresión Serena y Calmada 😌"
        }

        // 2. Eyes state
        val eyes = when {
            leftEyeProb == null || rightEyeProb == null -> "Mirada natural"
            leftEyeProb > 0.7f && rightEyeProb > 0.7f -> "Ojos abiertos y mirada atenta 👀"
            (leftEyeProb > 0.7f && rightEyeProb < 0.3f) || (leftEyeProb < 0.3f && rightEyeProb > 0.7f) -> "Expresión audaz / Guiño 😉"
            else -> "Ojos cerrados / Meditativo 😴"
        }

        // 3. Pose / Rotation
        val pose = when {
            abs(eulerY) > 15f && eulerY < 0 -> "Perfil lateral izquierdo"
            abs(eulerY) > 15f && eulerY > 0 -> "Perfil lateral derecho"
            abs(eulerZ) > 10f -> "Cabeza inclinada"
            else -> "Postura frontal simétrica"
        }

        val label = when {
            smileProb != null && smileProb > 0.65f -> "Alegre y Positivo"
            smileProb != null && smileProb < 0.15f -> "Serio y Misterioso"
            else -> "Equilibrado y Armónico"
        }

        val description = buildString {
            append("• Expresión: $mood\n")
            append("• Mirada: $eyes\n")
            append("• Postura: $pose")
        }

        return FaceClassificationResult(
            hasFace = true,
            smilingProbability = smileProb,
            leftEyeOpenProbability = leftEyeProb,
            rightEyeOpenProbability = rightEyeProb,
            eulerY = eulerY,
            eulerZ = eulerZ,
            classificationLabel = label,
            description = description
        )
    }
}
