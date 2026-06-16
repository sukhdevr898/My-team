package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: String,
    val memberName: String,
    val mobileNumber: String,
    val remarks: String,
    val createdAt: Long = System.currentTimeMillis()
)
