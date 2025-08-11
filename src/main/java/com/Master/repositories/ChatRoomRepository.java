package com.Master.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Master.models.ChatRoom;

public interface ChatRoomRepository extends JpaRepository<ChatRoom,Long>{

}
