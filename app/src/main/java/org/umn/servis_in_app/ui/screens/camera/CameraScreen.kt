package org.umn.servis_in_app.ui.screens.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.compose.runtime.Composable
import androidx.exifinterface.media.ExifInterface
import java.io.File

@Composable
fun CameraScreen(

) {

}

private fun decodePotraitBitmap(photoFile: File): Bitmap? {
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
            ExifInterface.ORIENTATION_ROTATE_90 -> {
                matrix.postRotate(90f)
            }

            ExifInterface.ORIENTATION_ROTATE_180 -> {
                matrix.postRotate(270f)
            }

            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.postScale(1f, -1f)
            }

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

        if (correctedBitmap.width > correctedBitmap.height) {
            val potraitMatrix = Matrix().apply {
                postRotate(90f)
            }
            val potraitBitmap = Bitmap.createBitmap(
                correctedBitmap,
                0,
                0,
                correctedBitmap.width,
                correctedBitmap.height,
                potraitMatrix,
                true
            )
            if (potraitBitmap !== originalBitmap) {
                correctedBitmap.recycle()
            }
            correctedBitmap = potraitBitmap
        }
        if (correctedBitmap !== originalBitmap) {
            originalBitmap.recycle()
        }
        return correctedBitmap
    }
    catch (e: Exception) {
        originalBitmap.recycle()
        return null
    }
}
