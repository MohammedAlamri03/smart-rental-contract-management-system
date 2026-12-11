package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.model.Landlord;
import com._s26582.smart.rental.contract.management.system.service.NotificationService;
import com._s26582.smart.rental.contract.management.system.service.SettingsService;
import com._s26582.smart.rental.contract.management.system.config.Messages;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Values that EVERY page needs (top bar):
 *   ${landlord}        -> the logged-in landlord (null for a visitor)
 *   ${attentionCount}  -> the number on the notifications bell
 * It also shows a clear message when an uploaded file is too big.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    private final SettingsService settingsService;
    private final NotificationService notificationService;
    private final Messages messages;

    public GlobalModelAdvice(SettingsService settingsService, NotificationService notificationService, Messages messages) {
        this.settingsService = settingsService;
        this.notificationService = notificationService;
        this.messages = messages;
    }

    /** A file bigger than 10 MB (see application.yaml): go back to the same page with a message. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String fileTooBig(HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("message", messages.get("error.tooBig"));
        String back = request.getHeader("Referer");
        return "redirect:" + (back != null ? back : "/properties");
    }

    @ModelAttribute("landlord")
    public Landlord landlord() {
        return settingsService.getLandlord();
    }

    @ModelAttribute("attentionCount")
    public int attentionCount() {
        return notificationService.count();
    }
}
