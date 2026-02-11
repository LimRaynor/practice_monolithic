// ==========================================
// [1단계 - Controller] UserController.java - 클라이언트 요청을 제일 먼저 받는 계층
// ==========================================
// Controller는 "접수 창구"이다.
// 클라이언트(브라우저, Postman 등)가 HTTP 요청을 보내면
// 이 클래스가 제일 먼저 받아서, Service에게 넘긴다.
// Service가 처리한 결과를 다시 클라이언트에게 JSON으로 응답한다.
//
// 이 Controller가 처리하는 URL: http://localhost:8080/api/users
//
// 전체 흐름에서의 위치:
// 클라이언트 → [여기] → Service → Repository → DB
//
// 요청/응답 예시 (사용자 생성):
// 클라이언트가 POST /api/users 로 {"name":"홍길동","email":"hong@example.com","age":25} 보냄
//   → Controller가 받음
//   → Service에게 넘김
//   → Service가 중복 체크 후 Repository에게 저장 요청
//   → Repository가 DB에 INSERT
//   → 결과가 역순으로 돌아옴
//   → Controller가 클라이언트에게 201 Created + 저장된 User JSON 응답
// ==========================================
package com.example.demo.user.controller;

import com.example.demo.user.entity.User;
import com.example.demo.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // "이 클래스는 REST API 컨트롤러다" (JSON으로 응답한다는 뜻)
@RequestMapping("/api/users") // 이 컨트롤러의 기본 URL = /api/users
public class UserController {

    @Autowired // Spring이 UserService를 자동으로 찾아서 여기에 연결해줌
    private UserService userService;

    // =============================================
    // [1] GET /api/users → 모든 사용자 조회
    // =============================================
    // 요청 예시: GET http://localhost:8080/api/users
    // 응답 예시: [{"id":1,"name":"홍길동","email":"hong@example.com","age":25}, ...]
    @GetMapping // GET 요청이 오면 이 메서드가 실행됨
    public ResponseEntity<List<User>> getAllUsers() {
        // Service에게 "모든 사용자 가져와" 요청
        List<User> users = userService.getAllUsers();
        // ResponseEntity.ok() = HTTP 200 상태코드 + 데이터를 JSON으로 응답
        return ResponseEntity.ok(users);
    }

    // =============================================
    // [2] GET /api/users/1 → ID로 사용자 1명 조회
    // =============================================
    // 요청 예시: GET http://localhost:8080/api/users/1
    // 응답 예시: {"id":1,"name":"홍길동","email":"hong@example.com","age":25}
    @GetMapping("/{id}") // /api/users/뒤에 오는 값이 id로 들어옴
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        // @PathVariable: URL의 {id} 부분을 변수로 받음
        // 예: /api/users/3 → id = 3
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    // =============================================
    // [3] POST /api/users → 사용자 생성
    // =============================================
    // 요청 예시: POST http://localhost:8080/api/users
    // 요청 Body: {"name":"홍길동","email":"hong@example.com","age":25}
    // 응답: 201 Created + 생성된 User (id 포함)
    @PostMapping // POST 요청이 오면 이 메서드가 실행됨
    public ResponseEntity<User> createUser(@RequestBody User user) {
        // @RequestBody: 클라이언트가 보낸 JSON을 User 객체로 자동 변환
        // {"name":"홍길동"} → user.getName() = "홍길동"
        User createdUser = userService.createUser(user);
        // HttpStatus.CREATED = 201 상태코드 (새로 만들어졌다는 뜻)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    // =============================================
    // [4] PUT /api/users/1 → 사용자 정보 수정
    // =============================================
    // 요청 예시: PUT http://localhost:8080/api/users/1
    // 요청 Body: {"name":"김철수","email":"kim@example.com","age":30}
    // 응답: 200 OK + 수정된 User
    @PutMapping("/{id}") // PUT 요청 + URL에서 id 추출
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,       // URL에서 id 가져옴
            @RequestBody User userDetails // Body에서 수정할 정보 가져옴
    ) {
        User updatedUser = userService.updateUser(id, userDetails);
        return ResponseEntity.ok(updatedUser);
    }

    // =============================================
    // [5] DELETE /api/users/1 → 사용자 삭제
    // =============================================
    // 요청 예시: DELETE http://localhost:8080/api/users/1
    // 응답: 204 No Content (성공했지만 돌려줄 데이터 없음)
    @DeleteMapping("/{id}") // DELETE 요청이 오면 이 메서드가 실행됨
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        // noContent() = 204 상태코드 (삭제 성공, 반환할 내용 없음)
        return ResponseEntity.noContent().build();
    }

    // =============================================
    // [6] GET /api/users/search?email=hong@example.com → 이메일로 검색
    // =============================================
    // 요청 예시: GET http://localhost:8080/api/users/search?email=hong@example.com
    // 응답: 200 OK + 해당 User
    @GetMapping("/search") // /api/users/search 경로
    public ResponseEntity<User> getUserByEmail(@RequestParam String email) {
        // @RequestParam: URL의 ?뒤에 있는 값을 가져옴
        // ?email=hong@example.com → email = "hong@example.com"
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }
}
