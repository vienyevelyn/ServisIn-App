
package org.umn.servis_in_project.ui.screens.Camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.exifinterface.media.ExifInterface
import org.umn.servis_in_project.ui.screens.Camera.CameraPreview
import java.io.File
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    onBackClick: () -> Unit,
    onPhotoCaptured: (Uri) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("Camera not started.") }
    var capturing by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    DisposableEffect(cameraExecutor) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    val displayedBitmap = photoBitmap

    if (displayedBitmap != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // top black area: Retake button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.6f)
                ) {
                    Text(
                        text = "Retake",
                        color = Color.White,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(start = 20.dp, top = 12.dp)
                            .clickable {
                                photoBitmap = null
                                photoUri = null
                                status = "Camera ready to take a photo..."
                            }
                    )
                }

                // Captured photo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(2.5f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = displayedBitmap.asImageBitmap(),
                        contentDescription = "Captured Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                // bottom area: Use Photo button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            photoUri?.let { uri ->
                                onPhotoCaptured(uri)
                            }
                        },
                        enabled = photoUri != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(vertical = 16.dp),
                        contentPadding = PaddingValues(
                            horizontal = 24.dp,
                            vertical = 16.dp
                        )
                    ) {
                        Text(
                            text = "Use Photo",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        return
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // top black part: Back button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f)
            ) {
                Text(
                    text = "Back",
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(start = 20.dp, top = 12.dp)
                        .clickable {
                            onBackClick()
                        }
                )
            }

            // Camera preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2.5f),
                contentAlignment = Alignment.Center
            ) {
                CameraPreview(
                    lifecycleOwner = lifecycleOwner,
                    onImageCaptureReady = { capture ->
                        imageCapture = capture
                        status = "Camera ready to take a photo..."
                    },
                    onError = { message ->
                        status = message
                    }
                )
            }

            // bottom black area: Status and capture button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                // Camera status
                Text(
                    text = status,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                )

                // Capture button
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(bottom = 24.dp)
                        .size(76.dp)
                        .background(
                            color = if (capturing) {
                                Color.Gray
                            } else {
                                Color(0xFFE0E0E0)
                            },
                            shape = CircleShape
                        )
                        .padding(6.dp)
                        .background(Color.White, CircleShape)
                        .padding(5.dp)
                        .background(
                            color = if (capturing) {
                                Color.Gray
                            } else {
                                Color(0xFF424242)
                            },
                            shape = CircleShape
                        )
                        .clickable(enabled = !capturing) {

                            val capture = imageCapture

                            if (capture == null) {
                                status = "Preparing camera..."
                            } else {

                                capturing = true
                                status = "Capturing photo..."

                                val photoFile = File(
                                    context.cacheDir,
                                    "booking_temp_${System.currentTimeMillis()}.jpg"
                                )

                                val outputOptions =
                                    ImageCapture.OutputFileOptions.Builder(
                                        photoFile
                                    ).build()

                                capture.takePicture(
                                    outputOptions,
                                    cameraExecutor,
                                    object : ImageCapture.OnImageSavedCallback {

                                        override fun onImageSaved(
                                            outputFileResults: ImageCapture.OutputFileResults
                                        ) {
                                            val bitmap: Bitmap? =
                                                decodePortraitBitmap(photoFile)

                                            Handler(Looper.getMainLooper()).post {

                                                capturing = false

                                                if (bitmap != null) {
                                                    photoBitmap = bitmap
                                                    photoUri = Uri.fromFile(photoFile)
                                                    status = "Photo captured successfully..."
                                                } else {
                                                    status = "Failed to display photo..."
                                                }
                                            }
                                        }

                                        override fun onError(
                                            exception: ImageCaptureException
                                        ) {
                                            Handler(Looper.getMainLooper()).post {
                                                capturing = false
                                                status =
                                                    "Failed to capture photo: ${exception.message}"
                                            }
                                        }
                                    }
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                }
            }
        }
    }
}

private fun decodePortraitBitmap(photoFile: File): Bitmap? {

    val originalBitmap =
        BitmapFactory.decodeFile(photoFile.absolutePath)
            ?: return null

    try {

        val exif = ExifInterface(photoFile.absolutePath)

        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val matrix = Matrix()

        when (orientation) {

            ExifInterface.ORIENTATION_ROTATE_90 ->
                matrix.postRotate(90f)

            ExifInterface.ORIENTATION_ROTATE_180 ->
                matrix.postRotate(180f)

            ExifInterface.ORIENTATION_ROTATE_270 ->
                matrix.postRotate(270f)

            ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
                matrix.postScale(-1f, 1f)

            ExifInterface.ORIENTATION_FLIP_VERTICAL ->
                matrix.postScale(1f, -1f)

            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setValues(
                    floatArrayOf(
                        0f, 1f, 0f,
                        1f, 0f, 0f,
                        0f, 0f, 1f
                    )
                )
            }

            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setValues(
                    floatArrayOf(
                        0f, -1f, 0f,
                        -1f, 0f, 0f,
                        0f, 0f, 1f
                    )
                )
            }
        }

        var correctedBitmap = Bitmap.createBitmap(
            originalBitmap,
            0,
            0,
            originalBitmap.width,
            originalBitmap.height,
            matrix,
            true
        )

        // Ensure portrait orientation
        if (correctedBitmap.width > correctedBitmap.height) {

            val portraitMatrix = Matrix().apply {
                postRotate(90f)
            }

            val portraitBitmap = Bitmap.createBitmap(
                correctedBitmap,
                0,
                0,
                correctedBitmap.width,
                correctedBitmap.height,
                portraitMatrix,
                true
            )

            if (portraitBitmap !== correctedBitmap) {
                correctedBitmap.recycle()
            }

            correctedBitmap = portraitBitmap
        }

        if (correctedBitmap !== originalBitmap) {
            originalBitmap.recycle()
        }

        return correctedBitmap

    } catch (e: Exception) {

        originalBitmap.recycle()
        return null
    }
}
