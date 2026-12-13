package com.cart3r.hackac.data

data class DeployRequest(
    val title: String,
    val message: String,
    val buttonText: String
)

data class TrainingPage(
    val id: String,
    val title: String,
    val createdAt: String,
    val url: String
)

data class PagesResponse(
    val pages: List<TrainingPage>
)

data class DeployResponse(
    val id: String,
    val url: String
)

data class DeleteResponse(
    val deleted: Boolean
)
