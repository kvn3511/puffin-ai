package com.example.puffinai.tier

enum class DeviceTier(val modelAssetName: String, val displayName: String) {
    TIER_0("lfm2_5_350m_xnnpack_8w4da.pte", "350M"),
    TIER_1("gemma3_1b.task", "1B")
}