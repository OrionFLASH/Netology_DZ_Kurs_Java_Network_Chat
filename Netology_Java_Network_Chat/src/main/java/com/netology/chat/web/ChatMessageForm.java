package com.netology.chat.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Данные формы создания сообщения. */
public class ChatMessageForm {

    @NotBlank
    @Size(max = 100)
    private String author = "";

    @NotBlank
    @Size(max = 2000)
    private String text = "";

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public ChatMessage toEntity() {
        ChatMessage m = new ChatMessage();
        m.setAuthor(author.strip());
        m.setText(text.strip());
        return m;
    }
}
