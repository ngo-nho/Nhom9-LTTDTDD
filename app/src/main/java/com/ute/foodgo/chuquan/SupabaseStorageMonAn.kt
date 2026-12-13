package com.ute.foodgo.chuquan

import android.content.Context
import android.net.Uri
import com.ute.foodgo.common.SupabaseClientProvider
import java.util.UUID
import io.github.jan.supabase.storage.storage

object SupabaseStorageMonAn {

    private const val BUCKET = "mon-an"
    private const val MAX_SIZE = 5 * 1024 * 1024

    suspend fun taiAnhLen(
        context: Context,
        uri: Uri
    ): String {

        val mimeType = context.contentResolver.getType(uri)
            ?: error("Không xác định được định dạng ảnh.")

        val extension = when (mimeType.lowercase()) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> error("Chỉ hỗ trợ ảnh JPG, PNG hoặc WEBP.")
        }

        val bytes = context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBytes() }
            ?: error("Không thể đọc ảnh đã chọn.")

        require(bytes.isNotEmpty()) {
            "Ảnh được chọn không có dữ liệu."
        }

        require(bytes.size <= MAX_SIZE) {
            "Ảnh vượt quá dung lượng tối đa 5 MB."
        }

        val path = "mon-an/${UUID.randomUUID()}.$extension"

        val storage = SupabaseClientProvider.client
            .storage
            .from(BUCKET)

        storage.upload(path, bytes) {
            upsert = false
        }

        return storage.publicUrl(path)
    }
}