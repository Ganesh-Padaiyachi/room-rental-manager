package com.guestrooms.repository;

import com.guestrooms.model.RoomContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomContactRepository extends JpaRepository<RoomContact, Long> {
    List<RoomContact> findByRoomIdOrderByPrimaryContactDescNameAsc(Long roomId);
    List<RoomContact> findAllByOrderByRoom_SortOrderAscNameAsc();
}
