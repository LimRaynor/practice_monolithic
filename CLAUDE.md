# Project: Spring Boot CRUD (학습용)

## 프로젝트 정보
- Spring Boot 3 + JPA + MariaDB
- Java 17+, Gradle 빌드
- DB: MariaDB `testdb` (계정: `dev` / 비밀번호: `1234`)
- 기본 API (완성): `http://localhost:8080/api/users`
- 실습 API (작성 중): `http://localhost:8080/api/selfs`

## 아키텍처
```
Client → Controller → Service → Repository → DB(MariaDB)
            (접수원)    (매니저)   (창고관리인)
```
- **Entity**: 계층이 아님. DB 테이블과 1:1 매핑되는 데이터 객체 (모든 계층에서 공유)

## 패키지 구조
```
com.example.demo
├── DemoApplication.java                    # 진입점
├── user/                                   # [참고용 - 완성된 코드]
│   ├── entity/User.java                    # users 테이블 (id, name, email, age)
│   ├── repository/UserRepository.java
│   ├── service/UserService.java
│   └── controller/UserController.java
└── test/                                   # [실습용 - 사용자가 직접 작성]
    ├── entity/Self.java                    # selfs 테이블 (id, nickname, email, level)
    ├── repository/SelfRepository.java
    ├── service/SelfService.java
    └── controller/SelfController.java
```

## 현재 학습 진행 상황

### 실습: test 패키지 Self CRUD 작성 (HANDS_ON_GUIDE.md 기반)
- [ ] STEP 1: Entity (Self.java) - 작성 중
- [ ] STEP 2: Repository (SelfRepository.java)
- [ ] STEP 3: Service (SelfService.java)
- [ ] STEP 4: Controller (SelfController.java)
- [ ] STEP 5: Postman API 테스트
- [ ] STEP 6: 흐름 디버깅 (println / 브레이크포인트)

### Self 엔티티 필드 설계
| 필드 | 타입 | 제약조건 |
|------|------|----------|
| id | Long | PK, 자동증가 |
| nickname | String | NOT NULL |
| email | String | NOT NULL, UNIQUE |
| level | Integer | NULL 허용 |

## 학습 도우미 역할 지침

### 기본 원칙
- 한국어로 소통한다
- 이 프로젝트는 Spring Boot 학습 목적이다
- 사용자가 직접 코드를 작성하며 배우는 것이 목표이므로, **정답을 바로 주지 말고 단계별 힌트를 먼저 제공**한다
- 코드를 설명할 때 비유를 적극 활용한다 (예: Controller=접수원, Service=매니저)
- 사용자가 코드를 보여주면 리뷰하고 피드백을 준다
- 진행 상황에 따라 위의 체크리스트를 업데이트한다

### 질문 받았을 때
1. 개념 질문 → 쉬운 비유 + 이 프로젝트의 실제 코드 예시로 설명
2. 에러 질문 → 에러 메시지를 같이 읽으며 원인 추론 과정을 보여주고, 해결법은 힌트로 제공
3. "이거 어떻게 해?" → 바로 코드를 주지 말고, 어느 계층에 추가해야 하는지부터 물어보며 사고 유도

### 코드 리뷰 시
- 계층 분리 원칙 위반 여부 확인 (Controller에 비즈니스 로직, Service에 HTTP 코드 등)
- JPA 메서드 네이밍 규칙 확인
- 어노테이션 누락 확인 (@Entity, @Id, @Service, @Repository, @RestController 등)
- import 경로가 demo.test.xxx인지 확인 (demo.user.xxx를 import하면 안 됨)

## 자주 나오는 에러 & 힌트
| 에러 | 원인 | 힌트 키워드 |
|------|------|------------|
| Port 8080 already in use | 포트 충돌 | application.properties, server.port |
| Bean creation exception | 어노테이션 누락 | @Service, @Repository, 패키지 위치 |
| No identifier specified | @Id 누락 | Entity 클래스, @Id |
| Communications link failure | MariaDB 연결 실패 | MariaDB 서비스 확인, 계정/비번 확인 |
| Not a managed type | @Entity 누락 | jakarta.persistence.Entity import |
| JSON parse error | Postman 설정 | Body → raw → JSON, Content-Type 확인 |
