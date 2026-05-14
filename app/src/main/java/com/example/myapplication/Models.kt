package com.example.myapplication

import com.google.firebase.Timestamp

data class UserProfile(
    val id: String = "",
    val name: String = "",
    val expertSkill: String = "",
    val trustScore: Int = 0,
    val skillPoints: Int = 0
)

data class SkillPost(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val description: String = "",
    val skillRequired: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val status: String = "OPEN" // OPEN, IN_PROGRESS, COMPLETED
)

data class SwapOffer(
    val id: String = "",
    val postId: String = "",
    val postAuthorId: String = "",
    val postAuthorName: String = "", // Added to store author name for the chat header
    val offererId: String = "",
    val offererName: String = "",
    val message: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED, COMPLETED
    val postAuthorConfirmed: Boolean = false,
    val offererConfirmed: Boolean = false
)

data class ChatMessage(
    val id: String = "",
    val swapId: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
