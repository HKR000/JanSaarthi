package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "users")
@Serializable
data class User(
    @PrimaryKey val id: Int = 1, // Single user app for MVP
    val language: String = "English",
    val state: String = "",
    val district: String = "",
    val block: String = "",
    val village: String = "",
    val age: Int = 0,
    val occupation: String = "",
    val incomeRange: String = "",
    val goals: String = "",
    val isOnboarded: Boolean = false
)

@Entity(tableName = "opportunities")
@Serializable
data class Opportunity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // Government, Agriculture, Jobs, Business, Education, Family
    val type: String, // Scheme, Job, Mandi, Loan, etc.
    val isOfficial: Boolean,
    val eligibilityStatus: String, // Eligible, Likely Eligible, Not Eligible, Cannot determine
    val potentialBenefit: String,
    val deadline: String = "",
    val source: String = "",
    val reason: String = "", // Why it is recommended
    val actionText: String = "Apply Now",
    val saved: Boolean = false
)

@Entity(tableName = "institutions")
data class Institution(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // CSC, Bank, Mandi, FPO, Hospital
    val distance: String,
    val canHelpWith: String
)
