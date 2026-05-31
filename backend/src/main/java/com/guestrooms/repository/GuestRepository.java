package com.guestrooms.repository;

import com.guestrooms.model.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    List<Guest> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
