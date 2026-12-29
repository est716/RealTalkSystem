package com.example.demo.tags;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class ReviewerSecurityConfig {
    /** 固定測試帳號，公開部署前以環境變數覆蓋暫用密碼雜湊。 */
    @Bean
    InMemoryUserDetailsManager reviewers(@Value("${REVIEWER_PASSWORD_HASH:$2b$12$/AsTcbJSFsGZOKv9fISQ5eTCWQDaBAlPZOPdBQa8TRpcodnwvD94.}") String hash) {
        return new InMemoryUserDetailsManager(User.withUsername("RealTalkAdmin")
                .password(hash).roles("REVIEWER").build());
    }

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 限定後台 API 使用表單登入、工作階段和 CSRF，匿名聊天繼續使用角色憑證。 */
    @Bean
    SecurityFilterChain reviewerApi(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/admin/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/admin/csrf", "/api/admin/login").permitAll()
                        .anyRequest().hasRole("REVIEWER"))
                .requestCache(cache -> cache.disable())
                .exceptionHandling(errors -> errors.authenticationEntryPoint((req, res, ex) -> res.setStatus(401)))
                .formLogin(form -> form.loginProcessingUrl("/api/admin/login")
                        .successHandler((req, res, auth) -> res.setStatus(204))
                        .failureHandler((req, res, ex) -> res.setStatus(401)))
                .logout(out -> out.logoutUrl("/api/admin/logout")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
                .build();
    }
}
