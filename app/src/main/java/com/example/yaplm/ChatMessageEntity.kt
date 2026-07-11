package com.example.yaplm

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class ChatMessageEntity(
    @Id var id: Long = 0,
    @Index var sessionId: Long = 0,
    var text: String = "",
    var isUser: Boolean = false,
    var timestamp: Long = System.currentTimeMillis()
)
