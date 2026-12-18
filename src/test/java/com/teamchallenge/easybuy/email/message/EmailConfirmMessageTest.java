package com.teamchallenge.easybuy.email.message;

import com.teamchallenge.easybuy.email.dto.EmailTokenDto;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailConfirmMessageTest {

    @Test
    void supportsEmailTokenAndBuildsMessageWithToken() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages/messages");
        messageSource.setDefaultEncoding("UTF-8");
        EmailConfirmMessage emailConfirmMessage = new EmailConfirmMessage(messageSource);

        assertTrue(emailConfirmMessage.supports(EmailTokenDto.class));
        assertFalse(emailConfirmMessage.supports(EmailConfirmMessage.class));
        assertTrue(emailConfirmMessage.buildMessage(new EmailTokenDto("123456"), Locale.ROOT).contains("123456"));
    }
}
