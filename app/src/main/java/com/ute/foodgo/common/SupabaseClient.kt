package com.ute.foodgo.common

import com.ute.foodgo.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import io.ktor.client.engine.okhttp.OkHttp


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
            install(Storage)
        }
    }
}