
package com.ute.foodgo.chuquan

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object MonAnImageLoader {

    suspend fun hienThi(
        imageView: ImageView,
        source: String
    ) {
        imageView.tag = source

        if (source.isBlank()) return

        val bitmap = withContext(Dispatchers.IO) {
            try {
                if (
                    source.startsWith("https://") ||
                    source.startsWith("http://")
                ) {
                    val connection =
                        URL(source).openConnection() as HttpURLConnection

                    try {
                        connection.connectTimeout = 15000
                        connection.readTimeout = 15000
                        connection.useCaches = false
                        connection.setRequestProperty(
                            "Cache-Control",
                            "no-cache"
                        )

                        val responseCode = connection.responseCode

                        if (responseCode !in 200..299) {
                            error("Không tải được ảnh. HTTP $responseCode")
                        }

                        connection.inputStream.use {
                            BitmapFactory.decodeStream(it)
                        }
                    } finally {
                        connection.disconnect()
                    }
                } else {
                    imageView.context.contentResolver
                        .openInputStream(Uri.parse(source))
                        ?.use {
                            BitmapFactory.decodeStream(it)
                        }
                }
            } catch (e: Exception) {
                android.util.Log.e(
                    "MonAnImageLoader",
                    "Lỗi tải ảnh: $source",
                    e
                )
                null
            }
        }

        if (imageView.tag == source && bitmap != null) {
            imageView.setImageBitmap(bitmap)
        }
    }
}
