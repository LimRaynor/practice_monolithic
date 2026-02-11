# 🚀 Spring Boot 3계층 아키텍처 완벽 가이드

## 📚 목차
1. 전체 구조 이해하기
2. 실제 동작 흐름 (예제로 이해)
3. 각 계층의 역할
4. 직접 따라해보기

---

## 1️⃣ 전체 구조 이해하기

```
┌─────────────────────────────────────────────────────────┐
│                      클라이언트                           │
│            (웹 브라우저, 모바일 앱 등)                      │
└─────────────────────────────────────────────────────────┘
                           ↓ HTTP 요청
                           ↓ (예: GET /api/users/1)
┌─────────────────────────────────────────────────────────┐
│                  Controller 계층                         │
│                   (접수원 역할)                           │
│  - HTTP 요청을 받음                                       │
│  - 요청을 이해하고 적절한 Service로 전달                    │
│  - Service의 결과를 HTTP 응답으로 변환                     │
└─────────────────────────────────────────────────────────┘
                           ↓
                           ↓ 메서드 호출
┌─────────────────────────────────────────────────────────┐
│                   Service 계층                           │
│                  (비서/매니저 역할)                        │
│  - 비즈니스 로직 처리 (검증, 계산 등)                       │
│  - 여러 Repository를 조합하여 복잡한 작업 수행              │
│  - 트랜잭션 관리                                          │
└─────────────────────────────────────────────────────────┘
                           ↓
                           ↓ 메서드 호출
┌─────────────────────────────────────────────────────────┐
│                 Repository 계층                          │
│                  (창고 관리인 역할)                        │
│  - DB와 직접 소통                                         │
│  - CRUD 작업 (생성, 조회, 수정, 삭제)                      │
│  - SQL 쿼리 자동 생성                                     │
└─────────────────────────────────────────────────────────┘
                           ↓
                           ↓ SQL 쿼리
┌─────────────────────────────────────────────────────────┐
│                    데이터베이스                           │
│              (MySQL, PostgreSQL 등)                      │
└─────────────────────────────────────────────────────────┘
```

---

## 2️⃣ 실제 동작 흐름 (예제로 이해)

### 예제 1: 새로운 사용자 생성하기

#### 📨 요청
```http
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "name": "홍길동",
  "email": "hong@example.com",
  "age": 25
}
```

#### 🔄 처리 과정 (단계별 설명)

**1단계: Controller가 요청을 받음**
```java
// UserController.java
@PostMapping
public ResponseEntity<User> createUser(@RequestBody User user) {
    // ↓ HTTP 요청의 JSON 데이터가 User 객체로 자동 변환됨
    // user.name = "홍길동"
    // user.email = "hong@example.com"
    // user.age = 25
    
    // ↓ Service에게 일을 시킴
    User createdUser = userService.createUser(user);
```

**2단계: Service가 비즈니스 로직 처리**
```java
// UserService.java
public User createUser(User user) {
    // ↓ 먼저 이메일 중복 체크 (비즈니스 로직)
    if (userRepository.existsByEmail(user.getEmail())) {
        // "hong@example.com"이 이미 DB에 있는지 확인
        throw new RuntimeException("이미 존재하는 이메일입니다");
    }
    
    // ↓ 중복이 아니면 Repository에게 저장 요청
    return userRepository.save(user);
```

**3단계: Repository가 DB에 저장**
```java
// UserRepository.java
// save() 메서드가 실행되면...
// ↓ 자동으로 아래 SQL이 생성되어 DB에 전송됨:

INSERT INTO users (name, email, age) 
VALUES ('홍길동', 'hong@example.com', 25);

// ↓ DB가 저장 후 자동 생성된 ID(예: 1)를 돌려줌
// User 객체의 id 필드에 1이 채워짐
```

**4단계: 결과가 역순으로 반환됨**
```
Repository → Service → Controller → 클라이언트
```

**5단계: Controller가 HTTP 응답 생성**
```java
// UserController.java
return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
// ↓ 클라이언트에게 이렇게 응답됨:
```

#### 📬 응답
```http
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 1,
  "name": "홍길동",
  "email": "hong@example.com",
  "age": 25
}
```

---

### 예제 2: 특정 사용자 조회하기

#### 📨 요청
```http
GET http://localhost:8080/api/users/1
```

#### 🔄 처리 과정

**1단계: Controller**
```java
@GetMapping("/{id}")
public ResponseEntity<User> getUserById(@PathVariable Long id) {
    // URL의 "1"이 id 변수에 들어옴: id = 1
    User user = userService.getUserById(id);
```

**2단계: Service**
```java
public User getUserById(Long id) {
    return userRepository.findById(id)  // Repository에게 요청
        .orElseThrow(() -> new RuntimeException("사용자 없음"));
```

**3단계: Repository → DB**
```sql
-- 자동 생성되는 SQL
SELECT * FROM users WHERE id = 1;
```

**4단계: DB → Repository → Service → Controller**
```java
// DB에서 찾은 데이터가 User 객체로 변환됨
User { id=1, name="홍길동", email="hong@example.com", age=25 }
```

#### 📬 응답
```json
{
  "id": 1,
  "name": "홍길동",
  "email": "hong@example.com",
  "age": 25
}
```

---

## 3️⃣ 각 계층의 역할 자세히

### 🎯 Controller (UserController.java)

**역할**: "접수원"
- ✅ HTTP 요청을 받음 (GET, POST, PUT, DELETE)
- ✅ URL에서 데이터 추출 (@PathVariable, @RequestParam)
- ✅ 요청 Body를 Java 객체로 변환 (@RequestBody)
- ✅ Service를 호출
- ✅ 결과를 HTTP 응답으로 변환 (JSON)
- ✅ HTTP 상태 코드 설정 (200, 201, 404, 500 등)

**주의사항**:
- ❌ DB 작업 직접 하지 않음
- ❌ 비즈니스 로직 넣지 않음
- ✅ 단순히 받고 전달하고 응답하는 역할만!

---

### 🎯 Service (UserService.java)

**역할**: "비서/매니저"
- ✅ 비즈니스 로직 처리
  - 데이터 검증 (예: 이메일 중복 체크)
  - 계산 (예: 할인율 적용)
  - 조건 판단 (예: 권한 체크)
- ✅ 여러 Repository 조합
- ✅ 트랜잭션 관리 (@Transactional)
- ✅ 예외 처리

**예시**:
```java
// ✅ Service에 있어야 할 것
if (user.getAge() < 18) {
    throw new RuntimeException("미성년자는 가입 불가");
}

if (userRepository.existsByEmail(email)) {
    throw new RuntimeException("중복 이메일");
}

// ❌ Controller에 있으면 안 됨!
```

---

### 🎯 Repository (UserRepository.java)

**역할**: "창고 관리인"
- ✅ DB와 직접 소통
- ✅ CRUD 작업만 수행
  - Create (저장)
  - Read (조회)
  - Update (수정)
  - Delete (삭제)
- ✅ SQL 쿼리 자동 생성

**특징**:
- Interface만 선언하면 Spring이 자동으로 구현체를 만들어줌!
- 메서드 이름만으로 쿼리 생성
  - findByEmail() → SELECT * FROM users WHERE email = ?
  - existsByEmail() → SELECT COUNT(*) > 0 FROM users WHERE email = ?
  - deleteByAge() → DELETE FROM users WHERE age = ?

---

### 🎯 Entity (User.java)

**역할**: "설계도"
- ✅ DB 테이블 구조를 정의
- ✅ Java 클래스 ↔ DB 테이블 매핑
- ✅ 데이터를 담는 그릇

**매핑 규칙**:
```java
@Entity              → DB 테이블
class User           → users 테이블
private Long id      → id 컬럼 (BIGINT)
private String name  → name 컬럼 (VARCHAR)
private Integer age  → age 컬럼 (INT)
```

---

## 4️⃣ 직접 따라해보기 - 연습 과제!

### 연습 1: 나이로 사용자 찾기 기능 추가

**도전 과제**: "30세 이상 사용자 조회" 기능을 추가해보세요!

#### 힌트 1: Repository에 메서드 추가
```java
// UserRepository.java에 추가할 내용
List<User> findByAgeGreaterThanEqual(Integer age);
// "Age가 ? 이상인 것 찾기"라는 의미
```

#### 힌트 2: Service에 메서드 추가
```java
// UserService.java에 추가할 내용
public List<User> getUsersByMinAge(Integer minAge) {
    return userRepository.findByAgeGreaterThanEqual(minAge);
}
```

#### 힌트 3: Controller에 엔드포인트 추가
```java
// UserController.java에 추가할 내용
@GetMapping("/age")
public ResponseEntity<List<User>> getUsersByAge(@RequestParam Integer min) {
    List<User> users = userService.getUsersByMinAge(min);
    return ResponseEntity.ok(users);
}
```

**테스트 URL**: `GET http://localhost:8080/api/users/age?min=30`

---

### 연습 2: 사용자 수 세기 기능

**도전 과제**: 전체 사용자 수를 반환하는 API 만들기!

```java
// 1. Service에 추가
public long getTotalUserCount() {
    return userRepository.count();  // JPA가 제공하는 기본 메서드
}

// 2. Controller에 추가
@GetMapping("/count")
public ResponseEntity<Long> getUserCount() {
    long count = userService.getTotalUserCount();
    return ResponseEntity.ok(count);
}
```

**테스트 URL**: `GET http://localhost:8080/api/users/count`
**예상 응답**: `5` (숫자만)

---

## 🎓 핵심 요약

### 데이터 흐름 (요청 → 응답)
```
클라이언트 
    ↓ HTTP 요청
Controller (받기 → 전달)
    ↓ 메서드 호출
Service (로직 처리 → 검증)
    ↓ 메서드 호출
Repository (DB 작업)
    ↓ SQL 쿼리
데이터베이스
    ↑ 결과 반환
Repository (객체 변환)
    ↑ 객체 반환
Service (추가 처리)
    ↑ 객체 반환
Controller (JSON 변환)
    ↑ HTTP 응답
클라이언트
```

### 각 계층이 하지 말아야 할 것
- ❌ **Controller**: DB 접근, 비즈니스 로직
- ❌ **Service**: HTTP 관련 코드 (Request, Response)
- ❌ **Repository**: 검증, 계산 등의 로직

### 왜 이렇게 나눌까?
1. **유지보수**: 각 계층만 수정하면 됨
2. **테스트**: 각 계층을 독립적으로 테스트 가능
3. **재사용**: Service 로직을 여러 Controller에서 사용 가능
4. **협업**: 역할이 명확해서 팀 작업이 쉬움

---

## 🚀 다음 단계

이제 이 코드를 보고:
1. 각 줄이 무슨 역할을 하는지 이해했나요?
2. 데이터가 어떻게 흐르는지 그림으로 그려볼 수 있나요?
3. 새로운 기능을 어느 계층에 추가해야 할지 알겠나요?

이해가 되었다면, 이제 직접 타이핑해보면서 익혀보세요! 💪
연습 문제를 풀면서 손에 익히는 게 가장 중요합니다!
