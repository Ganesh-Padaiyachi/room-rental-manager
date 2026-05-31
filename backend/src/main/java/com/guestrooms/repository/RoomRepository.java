package com.guestrooms.repository;

import com.guestrooms.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findAllByOrderBySortOrderAscNameAsc();
    Optional<Room> findByNameIgnoreCase(String name);
}
