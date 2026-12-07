package com.ute.foodgo.common

import com.ute.foodgo.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.okhttp.OkHttp

/** Client dung chung, chi khoi tao khi duoc su dung lan dau. */
object SupabaseClient {
    val client: io.github.jan.supabase.SupabaseClient by lazy {
        require(BuildConfig.SUPABASE_URL.startsWith("https://")) {
            "Hay cau hinh SUPABASE_URL (HTTPS) trong local.properties va build lai."
        }
        require(BuildConfig.SUPABASE_PUBLISHABLE_KEY.startsWith("sb_publishable_")) {
            "Hay cau hinh SUPABASE_PUBLISHABLE_KEY (sb_publishable_...) trong local.properties va build lai."
        }
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
        ) {
            httpEngine = OkHttp.create()
            install(Auth)
            install(Postgrest)
        }
    }
}
