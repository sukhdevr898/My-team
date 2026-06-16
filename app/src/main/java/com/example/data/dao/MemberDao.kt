package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Member
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member)

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)

    @Query("SELECT * FROM members ORDER BY createdAt DESC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("""
        SELECT * FROM members 
        WHERE memberName LIKE '%' || :query || '%' 
        OR memberId LIKE '%' || :query || '%' 
        OR mobileNumber LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun searchMembers(query: String): Flow<List<Member>>

    @Query("SELECT COUNT(*) FROM members")
    fun countMembers(): Flow<Int>
    
    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: Int): Member?
}
