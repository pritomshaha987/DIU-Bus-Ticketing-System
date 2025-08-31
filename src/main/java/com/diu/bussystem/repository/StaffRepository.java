package com.diu.bussystem.repository;

import com.diu.bussystem.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    Staff findByUsername(String username);
}
