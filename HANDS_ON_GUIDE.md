# 직접 따라하기 - Spring Boot CRUD 실습 가이드 (MariaDB + LOVEKING)

## 이 가이드의 목표

`demo.user` 패키지에 있는 완성된 User CRUD 코드를 **참고**하면서,
`demo.test` 패키지에 직접 코드를 작성하며 **Spring Boot의 요청 흐름**을 체득한다.

```
[참고용 - 읽기만]          [실습용 - 여기에 직접 작성]
demo.user.entity.User       →  demo.test.entity.Self
demo.user.repository.UserRepository  →  demo.test.repository.SelfRepository
demo.user.service.UserService        →  demo.test.service.SelfService
demo.user.controller.UserController  →  demo.test.controller.SelfController
```

---

## 사전 준비

### 1. MariaDB 확인

MySQL/MariaDB에 접속해서 아래가 완료되어 있어야 한다.

```sql
-- dev 계정 생성
CREATE USER 'dev'@'localhost' IDENTIFIED BY '1234';
-- testdb 데이터베이스 생성
CREATE DATABASE IF NOT EXISTS testdb;
-- 권한 부여
GRANT ALL PRIVILEGES ON testdb.* TO 'dev'@'localhost';
FLUSH PRIVILEGES;
```

### 2. LOVEKING 테이블 확인

이미 만들어둔 LOVEKING 테이블이 있어야 한다.

```sql
CREATE TABLE LOVEKING (
    Id INT AUTO_INCREMENT PRIMARY KEY,
    userid VARCHAR(255) NOT NULL,
    userpassword VARCHAR(255) NOT NULL,
    useremail VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

샘플 데이터도 이미 들어있다:

```sql
SELECT * FROM LOVEKING;
-- john_doe, jane_smith, kim_minho, ... 등 10건
```

### 3. 접속 확인

```bash
mysql -u dev -p1234 testdb
```

`testdb>` 프롬프트가 뜨면 성공.

### 4. 프로젝트 설정 확인

`application.properties`가 이미 MariaDB로 설정되어 있다.

```properties
# MariaDB 연결 정보
spring.datasource.url=jdbc:mariadb://localhost:3306/testdb
spring.datasource.driverClassName=org.mariadb.jdbc.Driver
spring.datasource.username=dev
spring.datasource.password=1234

# JPA 설정
spring.jpa.database-platform=org.hibernate.dialect.MariaDBDialect
spring.jpa.hibernate.ddl-auto=update    # 앱 실행 시 테이블 자동 생성/수정
spring.jpa.show-sql=true                # 실행되는 SQL을 콘솔에 출력
spring.jpa.properties.hibernate.format_sql=true  # SQL을 보기 좋게 정렬
```

`build.gradle`의 의존성도 확인.

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    runtimeOnly 'org.mariadb.jdbc:mariadb-java-client'  // MariaDB 드라이버
}
```

---

## 전체 흐름 한눈에 보기

```
클라이언트 (Postman)
    │
    │  HTTP 요청 (POST /api/selfs, Body: JSON)
    ▼
┌─────────────────────────────────────────────┐
│  SelfController  (@RestController)          │
│  - HTTP 요청을 받는 "접수 창구"             │
│  - JSON → 자바 객체 변환                    │
│  - Service를 호출하고, 결과를 응답           │
└──────────────────┬──────────────────────────┘
                   │ 자바 메서드 호출
                   ▼
┌─────────────────────────────────────────────┐
│  SelfService  (@Service)                    │
│  - 비즈니스 로직을 처리하는 "중간 관리자"   │
│  - 유효성 검증, 중복 체크 등                │
│  - Repository를 호출                        │
└──────────────────┬──────────────────────────┘
                   │ 자바 메서드 호출
                   ▼
┌─────────────────────────────────────────────┐
│  SelfRepository  (JpaRepository)            │
│  - DB와 직접 대화하는 "창고 관리인"         │
│  - 메서드 호출 → SQL 자동 생성 → DB 실행    │
└──────────────────┬──────────────────────────┘
                   │ SQL 실행
                   ▼
┌─────────────────────────────────────────────┐
│  MariaDB (testdb)                           │
│  - LOVEKING 테이블에 실제 데이터 저장       │
│  - SELECT, INSERT, UPDATE, DELETE 실행      │
└─────────────────────────────────────────────┘
```

---

## STEP 1: Entity 작성 - Self.java

> Entity = DB 테이블을 자바 클래스로 표현한 것. 모든 계층에서 데이터를 담는 그릇.

### 먼저 user 패키지의 User.java를 읽어보자

`demo.user.entity.User` 파일을 열어서 아래를 확인한다.

| 어노테이션 | 의미 |
|-----------|------|
| `@Entity` | "이 클래스는 DB 테이블이다" |
| `@Table(name = "users")` | 테이블 이름 지정 |
| `@Id` | 기본키(PK) |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | 자동 증가 (1, 2, 3...) |
| `@Column(nullable = false)` | NOT NULL 제약조건 |
| `@Column(unique = true)` | 중복 불가 제약조건 |

### 이제 Self.java를 작성한다

`demo.test.entity.Self` 파일을 열고, 아래 설계대로 작성해보자.

**LOVEKING 테이블 구조 (이미 DB에 존재):**

```
LOVEKING 테이블
+----+----------+--------------+------------------+---------------------+
| Id | userid   | userpassword | useremail        | created_at          |
+----+----------+--------------+------------------+---------------------+
| 1  | john_doe | pass1234     | john@example.com | 2026-02-12 09:58:00 |
| 2  | jane_smith| qwerty99    | jane@example.com | 2026-02-12 09:58:00 |
+----+----------+--------------+------------------+---------------------+
```

**User.java와 LOVEKING의 매핑 비교:**

```
User.java (참고용)          Self.java (LOVEKING용)
─────────────────          ──────────────────────
@Table(name = "users")  →  @Table(name = "loveking")
Long id                 →  Long id
String name             →  String userid
String email            →  String userpassword
Integer age             →  String useremail
                        →  LocalDateTime createdAt  ← DB가 자동 생성
```

**작성할 내용:**

```java
package com.example.demo.test.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// [TODO] 1. @Entity 어노테이션 추가
// [TODO] 2. @Table(name = "loveking") 어노테이션 추가
public class Self {

    // [TODO] 3. id 필드 - Long 타입, @Id, @GeneratedValue 추가

    // [TODO] 4. userid 필드 - String 타입, NOT NULL
    //   힌트: @Column(nullable = false)

    // [TODO] 5. userpassword 필드 - String 타입, NOT NULL
    //   힌트: @Column(nullable = false)

    // [TODO] 6. useremail 필드 - String 타입, NULL 허용
    //   힌트: 어노테이션 없이 그냥 선언

    // [TODO] 7. createdAt 필드 - LocalDateTime 타입
    //   힌트: DB가 자동으로 넣어주므로 JPA가 INSERT/UPDATE에 포함하지 않도록 설정
    //   @Column(name = "created_at", insertable = false, updatable = false)

    // [TODO] 8. 기본 생성자 (JPA 필수)

    // [TODO] 9. 매개변수 있는 생성자 (userid, userpassword, useremail)
    //   createdAt은 DB가 자동 생성하므로 생성자에 넣지 않는다

    // [TODO] 10. 모든 필드의 Getter / Setter
}
```

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.example.demo.test.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "loveking")
public class Self {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userid;

    @Column(nullable = false)
    private String userpassword;

    private String useremail;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Self() {
    }

    public Self(String userid, String userpassword, String useremail) {
        this.userid = userid;
        this.userpassword = userpassword;
        this.useremail = useremail;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserid() { return userid; }
    public void setUserid(String userid) { this.userid = userid; }

    public String getUserpassword() { return userpassword; }
    public void setUserpassword(String userpassword) { this.userpassword = userpassword; }

    public String getUseremail() { return useremail; }
    public void setUseremail(String useremail) { this.useremail = useremail; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```
</details>

### 주의: createdAt 필드의 @Column 설정

```java
@Column(name = "created_at", insertable = false, updatable = false)
private LocalDateTime createdAt;
```

| 속성 | 의미 |
|------|------|
| `name = "created_at"` | 자바의 `createdAt` → DB의 `created_at` 컬럼에 매핑 |
| `insertable = false` | INSERT할 때 이 컬럼 값을 보내지 않음 (DB의 DEFAULT가 처리) |
| `updatable = false` | UPDATE할 때 이 컬럼 값을 변경하지 않음 (생성 시각은 바뀌면 안 됨) |

### 확인 포인트

Entity를 작성하고 앱을 실행하면, 이미 존재하는 LOVEKING 테이블과 연결된다.
(`ddl-auto=update`이므로 테이블이 있으면 새로 만들지 않고 기존 것을 사용)

**MariaDB에서 확인:**

```sql
mysql -u dev -p1234 testdb
DESC loveking;            -- 컬럼 구조 확인
SELECT * FROM loveking;   -- 이미 넣어둔 샘플 데이터 확인
```

---

## STEP 2: Repository 작성 - SelfRepository.java

> Repository = DB에 SQL을 날리는 계층. JpaRepository를 상속하면 기본 CRUD가 자동 생성.

### 먼저 user 패키지의 UserRepository.java를 읽어보자

`demo.user.repository.UserRepository`에서 확인할 것:

- `interface`로 선언 (class가 아님)
- `JpaRepository<User, Long>` 상속 → 제네릭 첫번째 = Entity 타입, 두번째 = PK 타입
- 메서드 이름만 쓰면 Spring이 SQL을 자동으로 생성해준다

```
JpaRepository가 자동으로 만들어주는 메서드들:
  findAll()      → SELECT * FROM loveking
  findById(1L)   → SELECT * FROM loveking WHERE id = 1
  save(self)     → INSERT 또는 UPDATE
  delete(self)   → DELETE FROM loveking WHERE id = ?
  count()        → SELECT COUNT(*) FROM loveking
  existsById(1L) → SELECT COUNT(*) > 0 FROM loveking WHERE id = 1
```

### 이제 SelfRepository.java를 작성한다

```java
package com.example.demo.test.repository;

// [TODO] 1. 필요한 import 추가
//   - Self 엔티티
//   - JpaRepository
//   - @Repository
//   - Optional

// [TODO] 2. @Repository 어노테이션 추가
// [TODO] 3. interface로 선언하고 JpaRepository<Self, Long> 상속
//   주의: class가 아니라 interface다!
public class SelfRepository {

    // [TODO] 4. userid로 Self 찾기 - Optional<Self> findByUserid(String userid)
    //   → SELECT * FROM loveking WHERE userid = ?

    // [TODO] 5. useremail로 Self 찾기 - Optional<Self> findByUseremail(String useremail)
    //   → SELECT * FROM loveking WHERE useremail = ?

    // [TODO] 6. userid 존재 여부 확인 - boolean existsByUserid(String userid)
    //   → SELECT COUNT(*) > 0 FROM loveking WHERE userid = ?
}
```

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.example.demo.test.repository;

import com.example.demo.test.entity.Self;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SelfRepository extends JpaRepository<Self, Long> {

    Optional<Self> findByUserid(String userid);

    Optional<Self> findByUseremail(String useremail);

    boolean existsByUserid(String userid);
}
```

**주의: `class` → `interface`로 바꿔야 한다!**
</details>

### 핵심 개념: 메서드 이름 규칙

Spring Data JPA는 메서드 이름을 분석해서 SQL을 자동 생성한다.

```
findBy + 필드명             → WHERE 필드 = ?
findBy + 필드명 + Containing → WHERE 필드 LIKE '%?%'
findBy + 필드명 + Between    → WHERE 필드 BETWEEN ? AND ?
existsBy + 필드명           → COUNT(*) > 0 WHERE 필드 = ?
countBy + 필드명            → SELECT COUNT(*) WHERE 필드 = ?
```

**LOVEKING 예시:**
```
findByUserid("john_doe")         → WHERE userid = 'john_doe'
findByUseremail("john@example.com") → WHERE useremail = 'john@example.com'
existsByUserid("john_doe")       → COUNT(*) > 0 WHERE userid = 'john_doe'
```

---

## STEP 3: Service 작성 - SelfService.java

> Service = 비즈니스 로직 처리. Controller에서 요청을 받고, Repository에게 DB 작업을 시킨다.

### 먼저 user 패키지의 UserService.java를 읽어보자

`demo.user.service.UserService`에서 확인할 것:

- `@Service` 어노테이션 → Spring이 이 클래스를 빈(Bean)으로 등록
- `@Autowired`로 Repository를 주입받음 → 직접 new 하지 않는다
- 각 메서드가 Repository의 메서드를 호출
- 비즈니스 로직 (중복 체크, 존재 여부 확인) 이 여기에 있다

### 이제 SelfService.java를 작성한다

아래 메서드를 하나씩 구현하자. User 코드를 참고하되, 필드명을 Self에 맞게 바꾼다.

```java
package com.example.demo.test.service;

// [TODO] 1. 필요한 import 추가

// [TODO] 2. @Service 어노테이션
public class SelfService {

    // [TODO] 3. @Autowired로 SelfRepository 주입

    // =============================================
    // [메서드 1] 전체 조회 - getAllSelfs()
    // =============================================
    // 흐름: Controller → 여기 → Repository.findAll() → DB
    // 반환: List<Self>
    // [TODO] 구현하기


    // =============================================
    // [메서드 2] ID로 1건 조회 - getSelfById(Long id)
    // =============================================
    // 흐름: Controller → 여기 → Repository.findById(id) → DB
    // 반환: Self (없으면 RuntimeException)
    // 힌트: .orElseThrow() 사용
    // [TODO] 구현하기


    // =============================================
    // [메서드 3] 생성 - createSelf(Self self)
    // =============================================
    // 흐름: Controller → 여기 → Repository.save(self) → DB
    // 비즈니스 로직: userid 중복 체크 (existsByUserid)
    // 중복이면 RuntimeException, 아니면 save
    // [TODO] 구현하기


    // =============================================
    // [메서드 4] 수정 - updateSelf(Long id, Self selfDetails)
    // =============================================
    // 흐름: Controller → 여기 → Repository.save(수정된self) → DB
    // 1. getSelfById로 기존 데이터 조회
    // 2. set으로 값 변경 (userid, userpassword, useremail)
    //    주의: createdAt은 수정하지 않는다!
    // 3. save로 저장
    // [TODO] 구현하기


    // =============================================
    // [메서드 5] 삭제 - deleteSelf(Long id)
    // =============================================
    // 흐름: Controller → 여기 → Repository.delete(self) → DB
    // 1. getSelfById로 존재 확인
    // 2. delete로 삭제
    // 반환: void
    // [TODO] 구현하기


    // =============================================
    // [메서드 6] userid로 조회 - getSelfByUserid(String userid)
    // =============================================
    // 흐름: Controller → 여기 → Repository.findByUserid(userid) → DB
    // 없으면 RuntimeException
    // [TODO] 구현하기

}
```

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.example.demo.test.service;

import com.example.demo.test.entity.Self;
import com.example.demo.test.repository.SelfRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SelfService {

    @Autowired
    private SelfRepository selfRepository;

    // [1] 전체 조회
    public List<Self> getAllSelfs() {
        return selfRepository.findAll();
    }

    // [2] ID로 조회
    public Self getSelfById(Long id) {
        return selfRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("회원을 찾을 수 없습니다. ID: " + id));
    }

    // [3] 생성
    public Self createSelf(Self self) {
        if (selfRepository.existsByUserid(self.getUserid())) {
            throw new RuntimeException("이미 존재하는 userid입니다: " + self.getUserid());
        }
        return selfRepository.save(self);
    }

    // [4] 수정
    public Self updateSelf(Long id, Self selfDetails) {
        Self self = getSelfById(id);
        self.setUserid(selfDetails.getUserid());
        self.setUserpassword(selfDetails.getUserpassword());
        self.setUseremail(selfDetails.getUseremail());
        // createdAt은 수정하지 않는다 (DB가 관리하는 값)
        return selfRepository.save(self);
    }

    // [5] 삭제
    public void deleteSelf(Long id) {
        Self self = getSelfById(id);
        selfRepository.delete(self);
    }

    // [6] userid로 조회
    public Self getSelfByUserid(String userid) {
        return selfRepository.findByUserid(userid)
            .orElseThrow(() -> new RuntimeException("해당 userid의 회원이 없습니다: " + userid));
    }
}
```
</details>

### 흐름 추적: createSelf가 호출되면 무슨 일이 일어나는가?

```
1. Controller에서 createSelf(self) 호출
       ↓
2. selfRepository.existsByUserid("newplayer") 호출
       ↓
3. Hibernate가 SQL 생성:
   SELECT count(*) > 0 FROM loveking WHERE userid = 'newplayer'
       ↓
4. DB 결과: false (없음)
       ↓
5. selfRepository.save(self) 호출
       ↓
6. Hibernate가 SQL 생성:
   INSERT INTO loveking (userid, userpassword, useremail) VALUES ('newplayer', 'pass999', 'new@example.com')
       ↓
7. DB가 id를 자동 생성 (auto_increment) → id = 11
   DB가 created_at도 자동 생성 → 현재 시각
       ↓
8. 저장된 Self 객체 반환 (id=11, created_at 포함)
       ↓
9. Controller가 이 객체를 JSON으로 변환해서 응답
```

---

## STEP 4: Controller 작성 - SelfController.java

> Controller = HTTP 요청을 받는 접수 창구. URL과 메서드를 매핑하고, Service를 호출한다.

### 먼저 user 패키지의 UserController.java를 읽어보자

`demo.user.controller.UserController`에서 확인할 것:

| 어노테이션 | 의미 |
|-----------|------|
| `@RestController` | REST API 컨트롤러 (JSON 응답) |
| `@RequestMapping("/api/users")` | 기본 URL 경로 |
| `@GetMapping` | GET 요청 처리 |
| `@PostMapping` | POST 요청 처리 |
| `@PutMapping("/{id}")` | PUT 요청 처리 (URL에서 id 추출) |
| `@DeleteMapping("/{id}")` | DELETE 요청 처리 |
| `@PathVariable` | URL 경로의 변수 ({id} 부분) |
| `@RequestBody` | HTTP Body의 JSON → 자바 객체 변환 |
| `@RequestParam` | URL의 쿼리 파라미터 (?key=value) |

### 이제 SelfController.java를 작성한다

기본 URL은 `/api/selfs`로 한다.

```java
package com.example.demo.test.controller;

// [TODO] 1. 필요한 import 추가

// [TODO] 2. @RestController 어노테이션
// [TODO] 3. @RequestMapping("/api/selfs") 어노테이션
public class SelfController {

    // [TODO] 4. @Autowired로 SelfService 주입

    // =============================================
    // [API 1] GET /api/selfs → 전체 조회
    // =============================================
    // 응답: 200 OK + List<Self> (JSON 배열)
    // [TODO] 구현하기


    // =============================================
    // [API 2] GET /api/selfs/{id} → ID로 1건 조회
    // =============================================
    // 응답: 200 OK + Self (JSON 객체)
    // 힌트: @GetMapping("/{id}"), @PathVariable
    // [TODO] 구현하기


    // =============================================
    // [API 3] POST /api/selfs → 생성
    // =============================================
    // 요청 Body: {"userid":"newplayer","userpassword":"pass999","useremail":"new@example.com"}
    // 응답: 201 Created + 생성된 Self
    // 힌트: @PostMapping, @RequestBody, HttpStatus.CREATED
    // [TODO] 구현하기


    // =============================================
    // [API 4] PUT /api/selfs/{id} → 수정
    // =============================================
    // 요청 Body: {"userid":"updated_user","userpassword":"newpass!","useremail":"updated@example.com"}
    // 응답: 200 OK + 수정된 Self
    // 힌트: @PutMapping("/{id}"), @PathVariable, @RequestBody
    // [TODO] 구현하기


    // =============================================
    // [API 5] DELETE /api/selfs/{id} → 삭제
    // =============================================
    // 응답: 204 No Content
    // 힌트: @DeleteMapping("/{id}"), ResponseEntity.noContent().build()
    // [TODO] 구현하기


    // =============================================
    // [API 6] GET /api/selfs/search?userid=xxx → userid 검색
    // =============================================
    // 응답: 200 OK + Self
    // 힌트: @GetMapping("/search"), @RequestParam
    // [TODO] 구현하기

}
```

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.example.demo.test.controller;

import com.example.demo.test.entity.Self;
import com.example.demo.test.service.SelfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/selfs")
public class SelfController {

    @Autowired
    private SelfService selfService;

    // [1] GET /api/selfs
    @GetMapping
    public ResponseEntity<List<Self>> getAllSelfs() {
        List<Self> selfs = selfService.getAllSelfs();
        return ResponseEntity.ok(selfs);
    }

    // [2] GET /api/selfs/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Self> getSelfById(@PathVariable Long id) {
        Self self = selfService.getSelfById(id);
        return ResponseEntity.ok(self);
    }

    // [3] POST /api/selfs
    @PostMapping
    public ResponseEntity<Self> createSelf(@RequestBody Self self) {
        Self createdSelf = selfService.createSelf(self);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSelf);
    }

    // [4] PUT /api/selfs/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Self> updateSelf(
            @PathVariable Long id,
            @RequestBody Self selfDetails
    ) {
        Self updatedSelf = selfService.updateSelf(id, selfDetails);
        return ResponseEntity.ok(updatedSelf);
    }

    // [5] DELETE /api/selfs/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSelf(@PathVariable Long id) {
        selfService.deleteSelf(id);
        return ResponseEntity.noContent().build();
    }

    // [6] GET /api/selfs/search?userid=xxx
    @GetMapping("/search")
    public ResponseEntity<Self> getSelfByUserid(@RequestParam String userid) {
        Self self = selfService.getSelfByUserid(userid);
        return ResponseEntity.ok(self);
    }
}
```
</details>

---

## STEP 5: 실행 및 API 테스트

### 앱 실행

IntelliJ에서 `DemoApplication.java` 우클릭 → Run.

콘솔에 아래 메시지가 나오면 성공:

```
Started DemoApplication in X.XXX seconds
Tomcat started on port(s): 8080
```

### Postman으로 테스트

#### 1) 먼저 기존 데이터 확인 (GET) - 이미 10건의 샘플 데이터가 있다!

```
GET http://localhost:8080/api/selfs
```

**기대 응답 (200 OK):**
```json
[
  {
    "id": 1,
    "userid": "john_doe",
    "userpassword": "pass1234",
    "useremail": "john@example.com",
    "createdAt": "2026-02-12T09:58:00"
  },
  {
    "id": 2,
    "userid": "jane_smith",
    "userpassword": "qwerty99",
    "useremail": "jane@example.com",
    "createdAt": "2026-02-12T09:58:00"
  },
  ...
]
```

이미 넣어둔 샘플 데이터가 나오면 Entity ↔ DB 매핑 성공!

#### 2) 새로운 회원 생성 (POST)

```
POST http://localhost:8080/api/selfs
Headers: Content-Type: application/json
Body (raw, JSON):
{
  "userid": "newplayer",
  "userpassword": "pass999",
  "useremail": "new@example.com"
}
```

**기대 응답 (201 Created):**
```json
{
  "id": 11,
  "userid": "newplayer",
  "userpassword": "pass999",
  "useremail": "new@example.com",
  "createdAt": "2026-02-12T10:30:00"
}
```

**이때 콘솔에 출력되는 SQL:**
```sql
Hibernate:
    select count(*)
    from loveking s1_0
    where s1_0.userid=?

Hibernate:
    insert into loveking (useremail, userpassword, userid)
    values (?, ?, ?)
```

#### 3) 중복 userid로 생성 시도 (에러 확인)

```json
POST http://localhost:8080/api/selfs
{
  "userid": "john_doe",
  "userpassword": "test123",
  "useremail": "test@example.com"
}
```

**기대 결과:** 500 에러 + "이미 존재하는 userid입니다: john_doe"

#### 4) ID로 조회 (GET)

```
GET http://localhost:8080/api/selfs/1
```

**기대 응답:** john_doe의 정보

#### 5) 수정 (PUT)

```
PUT http://localhost:8080/api/selfs/1
Body:
{
  "userid": "john_doe_updated",
  "userpassword": "newpass!456",
  "useremail": "john_new@example.com"
}
```

**기대 응답 (200 OK):** 수정된 정보 (createdAt은 변경되지 않음)

#### 6) userid로 검색 (GET)

```
GET http://localhost:8080/api/selfs/search?userid=jane_smith
```

**기대 응답:** jane_smith의 정보

#### 7) 삭제 (DELETE)

```
DELETE http://localhost:8080/api/selfs/10
```

**기대 응답:** 204 No Content (Body 없음)

#### 8) MariaDB에서 직접 확인

```sql
mysql -u dev -p1234 testdb
SELECT * FROM loveking;
```

Postman에서 수정/삭제/추가한 결과가 실제 DB에 반영되어 있는지 확인한다.
**MariaDB는 앱을 종료해도 데이터가 사라지지 않는다.**

---

## STEP 6: 전체 흐름 디버깅으로 확인하기

코드를 다 작성했으면, 실제로 요청이 어떻게 흘러가는지 눈으로 확인해보자.

### 방법 1: println으로 추적

각 계층에 `System.out.println`을 추가해서 호출 순서를 확인한다.

**SelfController.java - createSelf 메서드에 추가:**
```java
@PostMapping
public ResponseEntity<Self> createSelf(@RequestBody Self self) {
    System.out.println(">>> [1] Controller: 요청 받음 - " + self.getUserid());
    Self createdSelf = selfService.createSelf(self);
    System.out.println(">>> [4] Controller: 응답 반환 - id=" + createdSelf.getId());
    return ResponseEntity.status(HttpStatus.CREATED).body(createdSelf);
}
```

**SelfService.java - createSelf 메서드에 추가:**
```java
public Self createSelf(Self self) {
    System.out.println(">>> [2] Service: userid 중복 체크 - " + self.getUserid());
    if (selfRepository.existsByUserid(self.getUserid())) {
        throw new RuntimeException("이미 존재하는 userid입니다: " + self.getUserid());
    }
    System.out.println(">>> [3] Service: Repository에 저장 요청");
    return selfRepository.save(self);
}
```

**Postman에서 POST 요청을 보내면 콘솔 출력:**
```
>>> [1] Controller: 요청 받음 - newplayer
>>> [2] Service: userid 중복 체크 - newplayer
Hibernate: select count(*) from loveking s1_0 where s1_0.userid=?
>>> [3] Service: Repository에 저장 요청
Hibernate: insert into loveking (useremail, userpassword, userid) values (?, ?, ?)
>>> [4] Controller: 응답 반환 - id=11
```

### 방법 2: IntelliJ 디버거 (브레이크포인트)

1. Controller의 `createSelf` 첫 줄에 빨간 점 (브레이크포인트) 찍기
2. Service의 `createSelf` 첫 줄에도 브레이크포인트 찍기
3. Debug 모드로 앱 실행 (벌레 아이콘)
4. Postman에서 POST 요청 보내기
5. 코드가 한 줄씩 멈추면서 변수 값을 직접 확인할 수 있다

---

## 자주 발생하는 에러와 해결법

### 1. `Port 8080 already in use`
이미 8080 포트를 사용 중.
```properties
# application.properties에서 포트 변경
server.port=8081
```

### 2. `Communications link failure` / `Could not create connection`
MariaDB가 꺼져있거나 접속 정보가 틀림.
```bash
# MariaDB 실행 확인
mysql -u dev -p1234 testdb
# 안 되면 MariaDB 서비스 시작
net start MariaDB  # 또는 net start MySQL
```

### 3. `Bean creation exception` / `No qualifying bean`
어노테이션 누락.
- Entity에 `@Entity` 있는지 확인
- Repository에 `@Repository` 있는지, **interface**인지 확인
- Service에 `@Service` 있는지 확인
- Controller에 `@RestController` 있는지 확인
- import 경로가 `demo.test.xxx`인지 확인 (demo.user.xxx를 import하면 안 됨)

### 4. `Not a managed type: class Self`
Entity에 `@Entity` 어노테이션이 없거나, `jakarta.persistence.Entity`가 아닌 다른 것을 import한 경우.

### 5. `Table 'testdb.loveking' doesn't exist`
LOVEKING 테이블이 아직 안 만들어졌거나, `@Table(name = "loveking")`의 이름이 틀린 경우.
MariaDB에서 `SHOW TABLES;`로 확인.

### 6. `JSON parse error` / `RequestBody` 관련
Postman에서 Body 타입을 **raw → JSON**으로 설정했는지 확인.
Content-Type 헤더가 `application/json`인지 확인.

### 7. `created_at` 관련 에러
Entity에서 `@Column(name = "created_at", insertable = false, updatable = false)` 설정이 빠지면,
JPA가 INSERT 시 created_at에 null을 넣으려고 해서 에러가 날 수 있다.

---

## 체크리스트

완료했다면 체크해보자.

- [ ] Self Entity를 LOVEKING 테이블에 맞게 작성했다
- [ ] MariaDB에서 `DESC loveking;`으로 테이블 구조를 확인했다
- [ ] SelfRepository를 interface로 작성했다
- [ ] SelfService에 6개 메서드를 모두 구현했다
- [ ] SelfController에 6개 API를 모두 구현했다
- [ ] Postman으로 GET (전체 조회)하여 기존 샘플 데이터 10건을 확인했다
- [ ] Postman으로 POST (생성)을 테스트했다
- [ ] Postman으로 GET (ID 조회, userid 검색)을 테스트했다
- [ ] Postman으로 PUT (수정)을 테스트했다
- [ ] Postman으로 DELETE (삭제)를 테스트했다
- [ ] 콘솔에서 Hibernate SQL 로그를 확인하며 어떤 쿼리가 실행되는지 이해했다
- [ ] MariaDB에서 `SELECT * FROM loveking;`으로 실제 데이터를 확인했다
- [ ] println 또는 디버거로 Controller → Service → Repository 흐름을 추적했다

---

## 각 계층 역할 정리 (최종 확인)

| 계층 | 파일 | 역할 | 핵심 어노테이션 |
|------|------|------|----------------|
| Entity | Self.java | DB 테이블(LOVEKING) = 자바 클래스. 데이터 그릇 | @Entity, @Table, @Id |
| Repository | SelfRepository.java | DB 접근. SQL 자동 생성 | @Repository, JpaRepository |
| Service | SelfService.java | 비즈니스 로직 (검증, 판단) | @Service, @Autowired |
| Controller | SelfController.java | HTTP 요청 접수, 응답 반환 | @RestController, @RequestMapping |

**기억할 원칙:**
- Controller는 **판단하지 않는다** (Service에게 넘긴다)
- Service는 **HTTP를 모른다** (ResponseEntity를 쓰지 않는다)
- Repository는 **로직을 처리하지 않는다** (SQL만 실행한다)
- Entity는 **계층이 아니다** (모든 곳에서 공유하는 데이터 객체)

**User vs Self 필드 매핑 최종 비교:**

```
User (참고용)              Self (LOVEKING 실습용)
───────────               ─────────────────────
users 테이블              loveking 테이블
Long id                   Long id
String name               String userid
String email (unique)     String userpassword
Integer age               String useremail
                          LocalDateTime createdAt (DB 자동생성)
```
