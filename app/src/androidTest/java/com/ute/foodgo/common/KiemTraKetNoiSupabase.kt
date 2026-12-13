package com.ute.foodgo.common

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ute.foodgo.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@Serializable
private data class CauHinhAuth(val external: Map<String, Boolean>)

@RunWith(AndroidJUnit4::class)
class KiemTraKetNoiSupabase {
    private val boGiaiMa = Json { ignoreUnknownKeys = true }

    @Test
    fun docCauHinhAuthKhongTruyCapBang() = runBlocking {
        assumeTrue("Chua cau hinh Supabase trong local.properties", BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank())
        // Khoi tao SDK that de kiem tra ca cau hinh Auth va PostgREST.
        assertNotNull(SupabaseClientProvider.client)
        HttpClient(OkHttp) {
            install(HttpTimeout) { requestTimeoutMillis = 15_000 }
        }.use { http ->
            // Chi doc cau hinh Auth cong khai; khong tao user/session, khong can bang hay thay doi RLS.
            val response = http.get("${BuildConfig.SUPABASE_URL.trimEnd('/')}/auth/v1/settings") {
                header("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            }
            assertEquals("Endpoint Auth settings phai tra HTTP 200", HttpStatusCode.OK, response.status)
            val settings = boGiaiMa.decodeFromString<CauHinhAuth>(response.bodyAsText())
            assertTrue("Phan hoi phai co cau hinh Auth providers", settings.external.isNotEmpty())
        }
    }
}
