package com.example.evaliaproject.config;

import jakarta.servlet.Filter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JwtAuthentificationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChainUser(HttpSecurity http) throws Exception{
        http
//                .securityMatcher("/api/v1/**")
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**","/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/v3/api-docs",
                        "/swagger-resources/**",
                        "/webjars/**").permitAll()
                        .requestMatchers("/Announcement/addAnnouncement",
                                "/reclamation/addReclamation",
                                "/reclamation/**",
                                "/reponsepaneliste/add",
                                "/reponsepaneliste/update/{id}",
                                "/reponsepaneliste/get/{id}",
                                "/reponsepaneliste/all",
                                "/reponsepaneliste/byQuestion/{qid}",
                                "/reponsepaneliste/delete/{id}",
                                "/quiz/addQuiz",
                                "/quiz/getAllQuiz",
                                "/quiz/getDetailsQuiz/{id}",
                                "/quiz/updateQuiz/{id}",
                                "/quiz/deleteQuiz/{id}",
                                "/quiz/submitQuiz/{id}",
                                "/question/add",
                                "/question/update/{id}",
                                "/question/delete/{id}",
                                "/question/get/{id}",
                                "/question/all",
                                "/question/byQuiz/{idQuiz}",
                                "/Announcement/getAllAnnounces",
                                "/Announcement/getDetailsAnnouncement/{id}",
                                "/Announcement/updateAnnouncement/{id}",
                                "/Announcement/deleteAnnouncement/{id}",
                                "/Announcement/images/{filename}",
                                "/Announcement/updateAnnounceWithImages/**",
                                "/Announcement/**",

                                "/recompenses/**",
                                "/recompenses/getDetailsRecompenses/{id}",
                                "/recompenses/updateRecompenses/{id}",
                                "/recompenses/deleteRecompenses/{id}",
                                "/categories/getDetailsCategory/{id}",
                                "/categories/getAllCategory",
                                "/categories/**",

                                "/feedback-files/**").permitAll()
                        .requestMatchers("/api/v1/profile/**").permitAll()
                        .requestMatchers("/Announcement/by-category/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/Announcement/mine").authenticated()
                        .requestMatchers(HttpMethod.POST, "/feedback/simple/announces/{id}","feedback/announces/{id}","/feedback/owner/all","/feedback/owner/announces/{announcementId}").authenticated()


                        .requestMatchers("/feedback/**").authenticated()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/recompenses/byAnnouncement/**").permitAll()
                        // .requestMatchers("/Announcement/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/Announcement/addAnnounce","/Announcement/downloadannounce/**").permitAll()
                        .requestMatchers("/api/v1/auth/authenticate/first-login/verify","/api/v1/auth/verify","/api/v1/auth/register","/api/v1/auth/authenticate","/api/v1/auth/confirm-otp").permitAll()
                        .requestMatchers("/api/v1/auth/password/forgot","/api/v1/auth/password/reset").permitAll()
                                .requestMatchers("/admin/**").hasRole("ADMINVALIDATION")
                                .requestMatchers("/api/v1/admin/**").hasRole("ADMINVALIDATION")
                                .anyRequest().authenticated()
        )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

     return http.build();
    }
//    @Bean
//    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
//        var config = new org.springframework.web.cors.CorsConfiguration();
//        config.setAllowedOrigins(java.util.List.of(
//                "http://localhost:4200",
//                "http://localhost:51203"   // ton port Angular actuel (vu dans la capture)
//        ));
//        config.setAllowedMethods(java.util.List.of("GET","POST","PUT","DELETE","OPTIONS"));
//        config.setAllowedHeaders(java.util.List.of("Authorization","Content-Type","X-Requested-With"));
//        config.setExposedHeaders(java.util.List.of("Content-Disposition"));
//        config.setAllowCredentials(true); // mets false si tu n’utilises pas withCredentials côté Angular
//
//        var source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return source;
//    }


    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        var config = new org.springframework.web.cors.CorsConfiguration();
        // En dev : précise le(s) origin(s) de ton front
        config.setAllowedOriginPatterns(java.util.List.of(
                "http://localhost:4200",
                "http://127.0.0.1:4200"
        ));
        config.setAllowedMethods(java.util.List.of("GET","POST","PUT","DELETE","PATCH","OPTIONS"));
        config.setAllowedHeaders(java.util.List.of("Authorization","Content-Type","X-Requested-With"));
        config.setExposedHeaders(java.util.List.of("Content-Disposition"));
        config.setAllowCredentials(true); // mets false si tu n’utilises pas withCredentials côté Angular

        var source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

}
