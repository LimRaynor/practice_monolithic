// ==========================================
// [엔티티] User.java - DB의 "users" 테이블을 자바 클래스로 표현한 것
// ==========================================
// 이 클래스 = DB 테이블 1개와 1:1 매핑
//
// DB의 users 테이블:
// +----+--------+-------------------+-----+
// | id | name   | email             | age |
// +----+--------+-------------------+-----+
// | 1  | 홍길동 | hong@example.com  | 25  |
// | 2  | 김철수 | kim@example.com   | 30  |
// +----+--------+-------------------+-----+
//
// 이 클래스의 역할:
// - DB에서 꺼낸 데이터를 담는 그릇
// - 클라이언트에서 보낸 JSON 데이터를 담는 그릇
// - Controller, Service, Repository 모든 계층에서 데이터를 주고받을 때 사용
//
// 전체 흐름에서의 위치:
// 모든 계층에서 공통으로 사용하는 "데이터 그릇"
// ==========================================
package com.example.demo.user.entity;

import jakarta.persistence.*;

// @Entity: "이 클래스는 DB 테이블이다"라고 Spring에게 알려줌
@Entity
// @Table(name = "users"): DB에서 테이블 이름을 "users"로 지정
@Table(name = "users")
public class User {

    // --- [컬럼 1] id: 고유 번호 (Primary Key) ---
    @Id // 이 필드가 기본키(PK)라는 뜻
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB가 자동으로 1, 2, 3... 번호를 매겨줌
    private Long id;

    // --- [컬럼 2] name: 사용자 이름 ---
    @Column(nullable = false) // NULL 불가 = 반드시 값이 있어야 함
    private String name;

    // --- [컬럼 3] email: 사용자 이메일 ---
    @Column(nullable = false, unique = true) // NULL 불가 + 중복 불가 (같은 이메일 2번 저장 안됨)
    private String email;

    // --- [컬럼 4] age: 사용자 나이 ---
    // 어노테이션 없음 = NULL 허용, 중복 허용
    private Integer age;

    // --- 기본 생성자 ---
    // JPA가 DB에서 데이터를 꺼내서 User 객체를 만들 때 이 생성자를 사용함
    // 반드시 있어야 함 (없으면 에러)
    public User() {
    }

    // --- 값을 넣어서 만드는 생성자 ---
    // 예: new User("홍길동", "hong@example.com", 25)
    public User(String name, String email, Integer age) {
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // --- Getter: 값을 읽어오는 메서드 ---
    // user.getName() → "홍길동" 반환
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Integer getAge() {
        return age;
    }

    // --- Setter: 값을 변경하는 메서드 ---
    // user.setName("김철수") → 이름이 "김철수"로 바뀜
    // Service에서 사용자 정보를 수정할 때 사용
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}
