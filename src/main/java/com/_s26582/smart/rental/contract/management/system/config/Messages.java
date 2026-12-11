package com._s26582.smart.rental.contract.management.system.config;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * Gets a text in the current language (Arabic or English) from Java code.
 * Example:  messages.get("flash.saved")  ->  "Saved"  or  "تم الحفظ"
 *
 * The services send message KEYS (e.g. "error.rent"); the controllers turn them into text with this class.
 */
@Component
public class Messages {

    private final MessageSource messageSource;

    public Messages(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String get(String key, Object... values) {
        return messageSource.getMessage(key, values, key, LocaleContextHolder.getLocale());
    }
}
