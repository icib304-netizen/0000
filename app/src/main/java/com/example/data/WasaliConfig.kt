package com.example.data

/**
 * Single source of truth for the live Supabase project connection.
 * Publishable anon key is safe for client-side use under RLS per the Wasali contract.
 */
object WasaliConfig {
    const val SUPABASE_URL: String = "https://ujqfrnwrjytbzgaufjmj.supabase.co"
    const val SUPABASE_ANON_KEY: String = "sb_publishable_02_oQzbVaGuwcjcVIrEikQ_9LYFG_FB"

    const val DEFAULT_AREA: String = "القناطر الخيرية"
    const val DEFAULT_SCOPE: String = "توصيل للمناطق اللي حواليها"
    const val DEFAULT_HOURS: String = "متاحين كل يوم من 9 صباحًا لـ 11 مساءً"
    const val DEFAULT_WHATSAPP: String = "201065290347"

    const val PREFS_SESSION: String = "wasali_session_prefs"
}
