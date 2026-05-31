package com.guestrooms.repository;

import com.guestrooms.model.Stay;
import com.guestrooms.model.StayStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StayRepository extends JpaRepository<Stay, Long> {
    List<Stay> findByStatusOrderByRoom_SortOrderAsc(StayStatus status);
    List<Stay> findAllByOrderByRoom_SortOrderAscStartDateDesc();
    Optional<Stay> findFirstByRoomIdAndStatusOrderByStartDateDesc(Long roomId, StayStatus status);
}
