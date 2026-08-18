package dev.imka.forumsaintek.data.model

import com.google.gson.annotations.SerializedName

data class SubforumCountDto(
    @SerializedName("threads") val threads: Int? = 0
)

data class SubforumDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("slug") val slug: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("_count") val count: SubforumCountDto? = null
)

data class SubforumDetailData(
    @SerializedName("subforum") val subforum: SubforumWithThreadsDto
)

data class SubforumWithThreadsDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("slug") val slug: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("threads") val threads: List<ThreadDto>? = emptyList()
)
