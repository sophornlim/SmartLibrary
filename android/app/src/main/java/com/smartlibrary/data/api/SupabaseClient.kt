package com.smartlibrary.data.api

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    private const val SUPABASE_URL = "https://xbpydgrofpizxicwtxcl.supabase.co"
    private const val SUPABASE_ANON_KEY = "sb_publishable_ca7wQSa5LZE9RGjzMBbesw_ZN12Td1P"

    val client by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_ANON_KEY
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}
