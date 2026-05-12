package com.netology.chat.web;

import org.springframework.data.jpa.repository.JpaRepository;

/** Репозиторий сообщений чата. */
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
}
