// ==========================================
// [2단계 - Service] UserService.java - 비즈니스 로직을 처리하는 계층
// ==========================================
// Service는 "중간 관리자"이다.
// Controller가 요청을 전달하면, Service가 판단하고 처리한다.
//
// 예시 흐름 (사용자 생성):
// 1) Controller가 "이 사용자 등록해줘" 하고 Service에게 넘김
// 2) Service가 "이메일 중복인지 확인해볼게" → Repository에게 물어봄
// 3) 중복 아니면 → Repository에게 "저장해줘" 요청
// 4) 중복이면 → 에러 발생시킴
//
// 핵심: Controller는 판단을 안 하고, Repository는 로직을 안 한다.
//       판단/검증/처리는 전부 Service의 역할이다.
//
// 전체 흐름에서의 위치:
// Controller → [여기] → Repository → DB
// ==========================================
package com.example.demo.user.service;

import com.example.demo.user.entity.User;
import com.example.demo.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service // "이 클래스는 비즈니스 로직 담당이다"라고 Spring에게 알려줌
public class UserService {

    @Autowired // Spring이 UserRepository를 자동으로 찾아서 여기에 연결해줌 (의존성 주입)
    private UserRepository userRepository;

    // =============================================
    // [1] 전체 사용자 조회
    // =============================================
    // 흐름: Controller.getAllUsers() → 여기 → Repository.findAll() → DB
    // 결과: DB에 있는 모든 사용자를 List로 반환
    public List<User> getAllUsers() {
        return userRepository.findAll();
        // Repository가 SELECT * FROM users 실행 → 결과를 List<User>로 반환\
    }

    // =============================================
    // [2] ID로 사용자 1명 조회
    // =============================================
    // 흐름: Controller.getUserById(1) → 여기 → Repository.findById(1) → DB
    // 결과: 해당 ID의 사용자 반환, 없으면 에러
    public User getUserById(Long id) {
        return userRepository.findById(id)
            // findById는 Optional을 반환함 (값이 있을 수도, 없을 수도 있음)
            // .orElseThrow: 값이 없으면(사용자가 없으면) 에러를 던짐
            .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다. ID: " + id));
    }

    // =============================================
    // [3] 사용자 생성 (비즈니스 로직 포함)
    // =============================================
    // 흐름: Controller.createUser(user) → 여기 → Repository.save(user) → DB
    // 비즈니스 로직: 이메일 중복 체크
    public User createUser(User user) {
        // [비즈니스 로직] 이메일 중복 확인
        // Repository에게 "이 이메일 이미 있어?" 물어봄
        if (userRepository.existsByEmail(user.getEmail())) {
            // 이미 있으면 → 에러 발생, 저장 안 함
            throw new RuntimeException("이미 존재하는 이메일입니다: " + user.getEmail());
        }

        // 중복 아니면 → Repository에게 "저장해줘" 요청
        return userRepository.save(user);
        // Repository가 INSERT INTO users (name, email, age) VALUES (?, ?, ?) 실행
        // 저장된 User 반환 (이때 id가 자동 생성되어 있음)
    }

    // =============================================
    // [4] 사용자 정보 수정
    // =============================================
    // 흐름: Controller.updateUser(1, 새정보) → 여기 → Repository.save(수정된user) → DB
    // 비즈니스 로직: 기존 사용자 존재 여부 확인 후 수정
    public User updateUser(Long id, User userDetails) {
        // 먼저 수정할 사용자가 DB에 있는지 확인 (없으면 위의 getUserById에서 에러 발생)
        User user = getUserById(id);

        // 기존 객체의 값을 새로운 값으로 바꿈
        user.setName(userDetails.getName());    // 이름 변경
        user.setEmail(userDetails.getEmail());  // 이메일 변경
        user.setAge(userDetails.getAge());      // 나이 변경

        // 변경된 객체를 다시 저장 (id가 이미 있으므로 UPDATE가 실행됨)
        return userRepository.save(user);
        // Repository가 UPDATE users SET name=?, email=?, age=? WHERE id=? 실행
    }

    // =============================================
    // [5] 사용자 삭제
    // =============================================
    // 흐름: Controller.deleteUser(1) → 여기 → Repository.delete(user) → DB
    public void deleteUser(Long id) {
        // 삭제할 사용자가 있는지 먼저 확인 (없으면 에러)
        User user = getUserById(id);

        // 있으면 삭제
        userRepository.delete(user);
        // Repository가 DELETE FROM users WHERE id = ? 실행
    }

    // =============================================
    // [6] 이메일로 사용자 찾기
    // =============================================
    // 흐름: Controller.getUserByEmail("hong@...") → 여기 → Repository.findByEmail("hong@...") → DB
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("해당 이메일의 사용자가 없습니다: " + email));
    }
}
