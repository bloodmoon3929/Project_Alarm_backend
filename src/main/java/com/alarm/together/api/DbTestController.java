package com.alarm.together.api;

import com.alarm.together.entity.TestUser;
import com.alarm.together.repository.TestUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/db-test")
@RequiredArgsConstructor
public class DbTestController {
    
    private final TestUserRepository testUserRepository;
    
    /**
     * DB 연결 테스트 및 초기 데이터 생성 (GET - 브라우저에서 바로 테스트 가능)
     */
    @GetMapping("/init")
    public ResponseEntity<Map<String, Object>> initGet() {
        return init();
    }
    
    /**
     * DB 연결 테스트 및 초기 데이터 생성 (POST)
     */
    @PostMapping("/init")
    public ResponseEntity<Map<String, Object>> init() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 기존 데이터 삭제
            testUserRepository.deleteAll();
            
            // 테스트 데이터 생성
            TestUser user1 = new TestUser("홍길동", "hong@example.com");
            TestUser user2 = new TestUser("김영희", "kim@example.com");
            TestUser user3 = new TestUser("이철수", "lee@example.com");
            
            testUserRepository.save(user1);
            testUserRepository.save(user2);
            testUserRepository.save(user3);
            
            response.put("success", true);
            response.put("message", "DB 초기화 및 테스트 데이터 생성 완료");
            response.put("createdCount", 3);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "오류 발생: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 모든 사용자 조회
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<TestUser> users = testUserRepository.findAll();
            response.put("success", true);
            response.put("count", users.size());
            response.put("users", users);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "조회 실패: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 사용자 추가
     */
    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String name = request.get("name");
            String email = request.get("email");
            
            if (name == null || email == null) {
                response.put("success", false);
                response.put("message", "name과 email은 필수입니다");
                return ResponseEntity.badRequest().body(response);
            }
            
            TestUser user = new TestUser(name, email);
            TestUser savedUser = testUserRepository.save(user);
            
            response.put("success", true);
            response.put("message", "사용자 생성 완료");
            response.put("user", savedUser);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "생성 실패: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * ID로 사용자 조회
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<TestUser> user = testUserRepository.findById(id);
            
            if (user.isPresent()) {
                response.put("success", true);
                response.put("user", user.get());
            } else {
                response.put("success", false);
                response.put("message", "사용자를 찾을 수 없습니다 (ID: " + id + ")");
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "조회 실패: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 이메일로 사용자 검색
     */
    @GetMapping("/users/email/{email}")
    public ResponseEntity<Map<String, Object>> getUserByEmail(@PathVariable String email) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<TestUser> user = testUserRepository.findByEmail(email);
            
            if (user.isPresent()) {
                response.put("success", true);
                response.put("user", user.get());
            } else {
                response.put("success", false);
                response.put("message", "이메일로 사용자를 찾을 수 없습니다: " + email);
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "조회 실패: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 사용자 삭제
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (testUserRepository.existsById(id)) {
                testUserRepository.deleteById(id);
                response.put("success", true);
                response.put("message", "사용자 삭제 완료 (ID: " + id + ")");
            } else {
                response.put("success", false);
                response.put("message", "삭제할 사용자를 찾을 수 없습니다 (ID: " + id + ")");
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "삭제 실패: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * DB 상태 확인
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getDbStatus() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            long userCount = testUserRepository.count();
            
            response.put("success", true);
            response.put("dbConnected", true);
            response.put("totalUsers", userCount);
            response.put("message", "DB가 정상적으로 연결되어 있습니다");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("dbConnected", false);
            response.put("message", "DB 연결 실패: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
