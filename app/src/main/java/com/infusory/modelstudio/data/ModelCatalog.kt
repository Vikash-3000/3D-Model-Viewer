package com.infusory.modelstudio.data

data class ModelAsset(val id: Int, val title: String, val fileName: String) {
    val assetPath: String get() = "models/$fileName"
}

object ModelCatalog {
    // Replace these filenames with the exact five GLB filenames supplied in the assignment.
    val all = listOf(
        ModelAsset(1, "Model 01", "model_1.glb"),
        ModelAsset(2, "Model 02", "model_2.glb"),
        ModelAsset(3, "Model 03", "model_3.glb"),
        ModelAsset(4, "Model 04", "model_4.glb"),
        ModelAsset(5, "Model 05", "model_5.glb")
    )
}
