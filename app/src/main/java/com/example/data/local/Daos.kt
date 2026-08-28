package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    fun getUser(): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
    
    @Query("UPDATE users SET language = :language WHERE id = 1")
    suspend fun updateLanguage(language: String)
}

@Dao
interface OpportunityDao {
    @Query("SELECT * FROM opportunities")
    fun getAllOpportunities(): Flow<List<Opportunity>>
    
    @Query("SELECT * FROM opportunities WHERE saved = 1")
    fun getSavedOpportunities(): Flow<List<Opportunity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpportunities(opportunities: List<Opportunity>)
    
    @Query("UPDATE opportunities SET saved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: Int, isSaved: Boolean)
}

@Dao
interface InstitutionDao {
    @Query("SELECT * FROM institutions")
    fun getAllInstitutions(): Flow<List<Institution>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstitutions(institutions: List<Institution>)
}
