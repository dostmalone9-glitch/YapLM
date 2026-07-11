package com.example.yaplm

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

@Entity
data class ChatSession(
    @Id var id: Long = 0,
    var title: String = "",
    var mode: String = "Chat",
    var createdAt: Long = System.currentTimeMillis()
)
