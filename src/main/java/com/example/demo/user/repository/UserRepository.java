// ==========================================
// [3단계 - Repository] UserRepository.java - DB와 직접 대화하는 계층
// ==========================================
// Repository는 "DB 담당 직원"이다.
// Service가 "이 사용자 찾아줘", "이거 저장해줘" 하면
// Repository가 직접 DB에 SQL을 날려서 처리한다.
//
// JpaRepository를 상속받으면 기본 CRUD가 자동으로 만들어진다:
// - findAll()      → SELECT * FROM users
// - findById(1)    → SELECT * FROM users WHERE id = 1
// - save(user)     → INSERT 또는 UPDATE
// - delete(user)   → DELETE FROM users WHERE id = ?
// - count()        → SELECT COUNT(*) FROM users
//
// 전체 흐름에서의 위치:
// Controller → Service → [여기] → DB
// ==========================================
package com.example.demo.user.repository;

import com.example.demo.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository // "이 인터페이스는 DB 접근 담당이다"라고 Spring에게 알려줌
//                                         ↓ 다룰 엔티티   ↓ ID 타입
public interface UserRepository extends JpaRepository<User, Long> {

    // --- [커스텀 메서드 1] 이메일로 사용자 찾기 ---
    // 메서드 이름 규칙: findBy + 필드명 → Spring이 자동으로 SQL을 만들어줌
    // findByEmail → SELECT * FROM users WHERE email = ?
    // Optional: 결과가 있을 수도 없을 수도 있음 (null 대신 사용)
    Optional<User> findByEmail(String email);

    // --- [커스텀 메서드 2] 이름으로 사용자 찾기 ---
    // findByName → SELECT * FROM users WHERE name = ?
    Optional<User> findByName(String name);

    // --- [커스텀 메서드 3] 이메일 존재 여부 확인 ---
    // existsByEmail → SELECT COUNT(*) > 0 FROM users WHERE email = ?
    // 반환값: true(존재함) / false(없음)
    // Service에서 이메일 중복 체크할 때 사용
    boolean existsByEmail(String email);
}
