package com.example.yaplm

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.HnswIndex
import io.objectbox.annotation.VectorDistanceType

@Entity
data class DocumentChunk(
    @Id var id: Long = 0,
    val fileName: String = "",
    val text: String = "",
    @HnswIndex(dimensions = 512, distanceType = VectorDistanceType.COSINE)
    val embedding: FloatArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DocumentChunk) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
