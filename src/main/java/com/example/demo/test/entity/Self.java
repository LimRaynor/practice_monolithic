package com.example.demo.test.entity;

import jakarta.persistence.*;

@Entity //행위보다는 추상적인개녕?
// 객체하나당 하나의행
@Table(name= "loveking")
public class Self {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private /*int*/long userid;

    @Column/* (nullable = false) - 자동생성되는 컬럼이라 지움 */
    private String userpassword;

    @Column(nullable = false)
    private String useremail;

    @Column(nullable = false)
    private String creat_at;
}
