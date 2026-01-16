package com.alarm.together.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "test_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestUser {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(unique = true)
    private String email;
    
    // 테스트용 생성자
    public TestUser(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
