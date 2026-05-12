package com.netology.chat.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ChatPageIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ChatMessageRepository repository;

    @Test
    void getChatPageReturns200() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Учебный чат")));
    }

    @Test
    void postValidCreatesMessageAndRedirects() throws Exception {
        mockMvc.perform(post("/")
                        .param("author", "Student")
                        .param("text", "Привет, Нетология!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void postInvalidDoesNotCreate() throws Exception {
        mockMvc.perform(post("/")
                        .param("author", "")
                        .param("text", ""))
                .andExpect(status().isOk());

        assertThat(repository.count()).isZero();
    }

    @Test
    void messagesSortedNewestFirst() throws Exception {
        ChatMessage old = new ChatMessage();
        old.setAuthor("First");
        old.setText("Первое сообщение");
        repository.save(old);

        Thread.sleep(5);

        ChatMessage neu = new ChatMessage();
        neu.setAuthor("Second");
        neu.setText("Второе сообщение");
        repository.save(neu);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Второе сообщение")))
                .andExpect(content().string(containsString("Первое сообщение")));
        // порядок в HTML: первым должен идти более новый (Second)
        String html = mockMvc.perform(get("/")).andReturn().getResponse().getContentAsString();
        int idxNew = html.indexOf("Второе сообщение");
        int idxOld = html.indexOf("Первое сообщение");
        assertThat(idxNew).isLessThan(idxOld);
    }

    @Test
    void messageTextEscaped() throws Exception {
        ChatMessage m = new ChatMessage();
        m.setAuthor("Safe");
        m.setText("<script>alert(1)</script>");
        repository.save(m);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")));
    }
}
