package com.netology.chat.web;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Страница чата: отображение истории и приём POST с редиректом после успешного сохранения.
 */
@Controller
public class ChatPageController {

    private static final Logger log = LoggerFactory.getLogger(ChatPageController.class);

    private final ChatMessageRepository repository;

    public ChatPageController(ChatMessageRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String chatPage(Model model) {
        log.debug("Получен запрос к странице чата");
        model.addAttribute("form", new ChatMessageForm());
        model.addAttribute("messages", repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
        log.debug("Подготовлен список сообщений: count={}", repository.count());
        return "chat_page";
    }

    @PostMapping("/")
    public String submit(@Valid @ModelAttribute("form") ChatMessageForm form, BindingResult binding, Model model) {
        log.debug("Начата обработка отправки сообщения");
        if (binding.hasErrors()) {
            log.debug("Форма содержит ошибки валидации: {}", binding.getAllErrors());
            model.addAttribute("messages", repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
            return "chat_page";
        }
        ChatMessage saved = repository.save(form.toEntity());
        log.info("Сообщение успешно сохранено: id={}, author={}", saved.getId(), saved.getAuthor());
        return "redirect:/";
    }
}
