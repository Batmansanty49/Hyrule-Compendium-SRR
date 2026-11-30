package com.example.hyrulecompendiumsrr.data.model

import com.google.gson.annotations.SerializedName

data class CompendiumResponse(
    @SerializedName("data")
    val data: List<CompendiumEntry>
)

data class CompendiumEntry(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("image")
    val image: String,
    @SerializedName("common_locations")
    val commonLocations: List<String>?
)