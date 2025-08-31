package com.diu.bussystem.repository;

import com.diu.bussystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.email LIKE %:keyword% OR u.fullName LIKE %:keyword% OR str(u.id) LIKE %:keyword%")
    List<User> searchByKeyword(@Param("keyword") String keyword);

    User findByEmail(String email);



}

