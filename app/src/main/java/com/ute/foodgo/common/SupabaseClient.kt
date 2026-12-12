
package com.ute.foodgo.common

import com.ute.foodgo.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Client Supabase dùng chung toàn ứng dụng.
 * Chỉ khởi tạo một lần khi được sử dụng lần đầu.
 */
object SupabaseClientProvider {

    val client: SupabaseClient by lazy {

        require(BuildConfig.SUPABASE_URL.startsWith("https://")) {
            "Hãy cấu hình SUPABASE_URL trong local.properties."
        }

        require(BuildConfig.SUPABASE_PUBLISHABLE_KEY.startsWith("sb_publishable_")) {
            "Hãy cấu hình SUPABASE_PUBLISHABLE_KEY trong local.properties."
        }

        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            httpEngine = OkHttp.create()

            install(Auth)
            install(Postgrest)
        }
    }
}
