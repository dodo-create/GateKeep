package com.example.gatekeep

data class User(
    val userId: Long,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: String, // "ADMIN", "SECURITY", "HOMEOWNER"
    val contact: String,
    val isActive: Boolean
)

data class Block(
    val blockId: Long,
    val blockName: String
)

data class Flat(
    val flatId: Long,
    val flatNumber: String,
    val blockId: Long,
    val homeownerId: Long,
    val blockName: String? = null,
    val homeownerName: String? = null,
    val homeownerEmail: String? = null,
    val homeownerContact: String? = null
)

data class SecurityAssignment(
    val assignmentId: Long,
    val guardId: Long,
    val blockId: Long,
    val assignedDate: String, // "yyyy-MM-dd"
    val guardName: String? = null,
    val blockName: String? = null
)

data class VisitorRequest(
    val requestId: Long,
    val visitorName: String,
    val visitorContact: String,
    val purpose: String,
    val remarks: String?,
    val flatId: Long,
    val blockId: Long,
    val guardId: Long,
    val homeownerId: Long,
    val status: String, // "PENDING", "ACCEPTED", "DENIED"
    val requestTimestamp: String,
    val responseTimestamp: String?,
    val flatNumber: String? = null,
    val blockName: String? = null,
    val guardName: String? = null,
    val homeownerName: String? = null
)