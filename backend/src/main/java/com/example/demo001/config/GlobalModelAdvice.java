package com.example.demo001.config;

import com.example.demo001.entity.User;
import com.example.demo001.service.MessageService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpSession;

@ControllerAdvice
@Profile("legacy-mvc")
public class GlobalModelAdvice {

    private final MessageService messageService;

    public GlobalModelAdvice(MessageService messageService) {
        this.messageService = messageService;
    }

    @ModelAttribute("globalUnreadCount")
    public long globalUnreadCount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        return user == null ? 0 : messageService.countUnread(user.getId());
    }
}
