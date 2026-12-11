package com._s26582.smart.rental.contract.management.system.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.time.Duration;
import java.util.Locale;

/**
 * ARABIC / ENGLISH
 *
 * The texts of the website are in two files:
 *   src/main/resources/messages.properties      (English)
 *   src/main/resources/messages_ar.properties   (Arabic)
 * In the HTML we write #{nav.home} and Thymeleaf shows the text in the chosen language.
 *
 * Any link with ?lang=ar or ?lang=en changes the language (the language button in the top bar).
 * The choice is remembered in a cookie for one year.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new LatinDigitsLocaleResolver();
        resolver.setDefaultLocale(Locale.forLanguageTag("ar-u-nu-latn"));     // Arabic by default (with 0-9 digits, see below)
        resolver.setCookieMaxAge(Duration.ofDays(365));
        return resolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");                          // ?lang=ar  or  ?lang=en
        registry.addInterceptor(interceptor);
    }

    /**
     * Java writes numbers in Arabic as ٠١٢٣ by default. The rest of the site uses 0123,
     * so for Arabic we ask for Latin digits ("nu-latn" = numbering system: Latin).
     */
    static class LatinDigitsLocaleResolver extends CookieLocaleResolver {

        LatinDigitsLocaleResolver() {
            super("lang");                                           // name of the cookie
        }

        /** Called when the language changes (?lang=ar): Arabic is saved with Latin digits. */
        @Override
        public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
            super.setLocale(request, response, withLatinDigits(locale));
        }

        private Locale withLatinDigits(Locale locale) {
            if (locale == null || !"ar".equals(locale.getLanguage())) return locale;
            return new Locale.Builder().setLocale(locale).setUnicodeLocaleKeyword("nu", "latn").build();
        }
    }
}
