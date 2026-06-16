package com.example.repository

import com.example.data.dao.MemberDao
import com.example.data.model.Member
import kotlinx.coroutines.flow.Flow

class MemberRepository(private val memberDao: MemberDao) {
    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()
    val memberCount: Flow<Int> = memberDao.countMembers()

    fun searchMembers(query: String): Flow<List<Member>> {
        return memberDao.searchMembers(query)
    }

    suspend fun insertMember(member: Member) {
        memberDao.insertMember(member)
    }

    suspend fun updateMember(member: Member) {
        memberDao.updateMember(member)
    }

    suspend fun deleteMember(member: Member) {
        memberDao.deleteMember(member)
    }
    
    suspend fun getMemberById(id: Int): Member? {
        return memberDao.getMemberById(id)
    }
}
