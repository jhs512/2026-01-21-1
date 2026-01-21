package com.back.domain.member

import com.querydsl.jpa.impl.JPAQueryFactory
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MemberRepositoryTest @Autowired constructor(
    private val memberRepository: MemberRepository,
    private val em: EntityManager
) {

    @Test
    fun `Member 저장 후 검색`() {
        val member = Member(name = "홍길동", email = "hong@test.com")
        memberRepository.save(member)

        val found = memberRepository.findById(member.id!!)

        assertNotNull(found.get())
        assertEquals("홍길동", found.get().name)
        assertEquals("hong@test.com", found.get().email)
    }

    @Test
    fun `QueryDSL로 Member 검색`() {
        val member = Member(name = "김철수", email = "kim@test.com")
        memberRepository.save(member)
        em.flush()
        em.clear()

        val queryFactory = JPAQueryFactory(em)
        val qMember = QMember.member

        val found = queryFactory
            .selectFrom(qMember)
            .where(qMember.name.eq("김철수"))
            .fetchOne()

        assertNotNull(found)
        assertEquals("김철수", found.name)
        assertEquals("kim@test.com", found.email)
    }
}
