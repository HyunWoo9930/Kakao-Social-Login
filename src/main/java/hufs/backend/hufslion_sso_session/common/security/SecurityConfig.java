//package hufs.backend.hufslion_sso_session.common.security;
//
//import java.util.Arrays;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import org.springframework.web.cors.CorsConfiguration;
//
//import hufs.backend.hufslion_sso_session.common.oauth2.CustomOAuth2UserService;
//import hufs.backend.hufslion_sso_session.common.oauth2.OAuth2AuthenticationFailureHandler;
//import hufs.backend.hufslion_sso_session.common.oauth2.OAuth2AuthenticationSuccessHandler;
//import hufs.backend.hufslion_sso_session.member.jwt.filter.FilterExceptionHandler;
//import hufs.backend.hufslion_sso_session.member.jwt.filter.JwtAuthenticationProcessingFilter;
//import lombok.RequiredArgsConstructor;
//
//@Configuration
//@EnableWebSecurity
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//	private final FilterExceptionHandler filterExceptionHandler;
//	private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
//	private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
//	private final CustomOAuth2UserService customOAuth2UserService;
//	private final JwtAuthenticationProcessingFilter jwtAuthenticationProcessingFilter;
//
//	@Bean
//	public PasswordEncoder passwordEncoder() {
//		return new BCryptPasswordEncoder();
//	}
//
//	@Bean
//
//	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//		http
//			.formLogin(AbstractHttpConfigurer::disable)
//			.httpBasic(AbstractHttpConfigurer::disable)
//			.csrf(AbstractHttpConfigurer::disable)
//			.cors(cors -> cors.configurationSource(request -> {
//				CorsConfiguration config = new CorsConfiguration();
//				config.setAllowedOrigins(Arrays.asList(
//					"http://localhost:3000"
//				));
//				config.setAllowedMethods(Arrays.asList(
//					"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
//				));
//				config.setAllowCredentials(true);
//				config.setAllowedHeaders(Arrays.asList(
//					"Authorization",
//					"X-Refresh-Token",
//					"Content-Type",
//					"X-Requested-With",
//					"Accept",
//					"Origin"
//				));
//				config.setMaxAge(3600L);
//				config.addExposedHeader("Authorization");
//				config.addExposedHeader("X-Refresh-Token");
//				return config;
//			}))
//			.headers(headers -> headers
//				.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
//			.sessionManagement(
//				sessionManagement -> sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//			.authorizeHttpRequests(authorize -> authorize
//				.requestMatchers(
//					"/api/swagger-resources/**",
//					"/api/swagger-ui/**",
//					"/api/swagger-ui.html",
//					"/api/v3/api-docs/**",
//					"/v3/api-docs/**",
//					"/swagger-resources/**",
//					"/swagger-ui/**",
//					"/swagger-ui.html",
//					"/actuator/health",
//					"/actuator/info",
//					"/actuator/prometheus",
//					"/api/webjars/**",
//					"/webjars/**",
//					"/uploads/**",
//					"/oauth2/authorization/**",
//					"/login/oauth2/code/**",
//					"/error"
//				).permitAll()   // Swagger, Spring Actuator, OAuth2 Debug 허가
//				.requestMatchers(
//					"/api/v1/member/**",
//					"/api/v1/vendor/**"
//				).permitAll()   // Member 관련 허가
//				.anyRequest().authenticated()
//			)
//			.oauth2Login(   // OAuth2
//				oauth2Login -> oauth2Login
//					.authorizationEndpoint(auth ->
//						auth.baseUri("/oauth2/authorization"))
//					.successHandler(oAuth2AuthenticationSuccessHandler)
//					.failureHandler(oAuth2AuthenticationFailureHandler)
//					.userInfoEndpoint(userInfoEndpointConfig -> userInfoEndpointConfig
//						.userService(customOAuth2UserService)))
//			.exceptionHandling(exception -> exception
//				.authenticationEntryPoint(filterExceptionHandler)   // 인증 실패 예외 핸들링
//				.accessDeniedHandler(filterExceptionHandler)        // 인가 실패 예외 핸들링
//			);
//
//		http.addFilterBefore(jwtAuthenticationProcessingFilter, UsernamePasswordAuthenticationFilter.class);
//
//		return http.build();
//	}
//}


package hufs.backend.hufslion_sso_session.common.security;

import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import hufs.backend.hufslion_sso_session.common.oauth2.CustomOAuth2UserService;
import hufs.backend.hufslion_sso_session.common.oauth2.OAuth2AuthenticationFailureHandler;
import hufs.backend.hufslion_sso_session.common.oauth2.OAuth2AuthenticationSuccessHandler;
import hufs.backend.hufslion_sso_session.member.jwt.filter.FilterExceptionHandler;
import hufs.backend.hufslion_sso_session.member.jwt.filter.JwtAuthenticationProcessingFilter;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final FilterExceptionHandler filterExceptionHandler;
    private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final JwtAuthenticationProcessingFilter jwtAuthenticationProcessingFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // -------------------------------
    // 1) 공개 체인 (Swagger/H2/OAuth2/정적)
    //    -> permitAll, JWT 필터 X
    // -------------------------------
    @Bean
    @Order(0)
    public SecurityFilterChain publicChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(
                        "/", "/error", "/favicon.ico",
                        "/css/**", "/js/**", "/images/**",
                        // H2 콘솔
                        "/h2-console/**",
                        // Swagger & OpenAPI
                        "/swagger-ui/**", "/v3/api-docs/**", "/v3/api-docs.yaml",
                        "/swagger-resources/**", "/webjars/**", "/api/swagger-ui/**",
                        "/api/swagger-resources/**", "/api/v3/api-docs/**", "/api/webjars/**",
                        // Actuator (원하면 유지)
                        "/actuator/health", "/actuator/info", "/actuator/prometheus",
                        // OAuth2 진입 및 콜백
                        "/oauth2/authorization/**", "/oauth2/**", "/login/oauth2/code/**"
                )
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration c = new CorsConfiguration();
                    c.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
                    c.setAllowedMethods(Arrays.asList("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
                    c.setAllowCredentials(true);
                    c.setAllowedHeaders(Arrays.asList(
                            "Authorization", "X-Refresh-Token", "Content-Type",
                            "X-Requested-With", "Accept", "Origin"
                    ));
                    c.setMaxAge(3600L);
                    c.addExposedHeader("Authorization");
                    c.addExposedHeader("X-Refresh-Token");
                    return c;
                }))
                .csrf(AbstractHttpConfigurer::disable) // (개발 단계) H2/Swagger 편의 위해 비활성
                .headers(h -> h.frameOptions(f -> f.sameOrigin())) // H2 콘솔 frame 허용
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // OAuth2 필터는 공개 체인에 있어야 /oauth2/**가 동작함
                .oauth2Login(oauth -> oauth
                        .authorizationEndpoint(authz -> authz.baseUri("/oauth2/authorization"))
                        .successHandler(oAuth2AuthenticationSuccessHandler)
                        .failureHandler(oAuth2AuthenticationFailureHandler)
                        .userInfoEndpoint(user -> user.userService(customOAuth2UserService))
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(filterExceptionHandler)
                        .accessDeniedHandler(filterExceptionHandler)
                );

        // ⚠ 여기엔 JWT 필터를 "추가하지 않습니다".
        return http.build();
    }

    // -------------------------------
    // 2) 기본 체인 (그 외 모든 API)
    //    -> JWT 필터 적용, 인증 필요
    // -------------------------------
    @Bean
    @Order(1)
    public SecurityFilterChain appChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration c = new CorsConfiguration();
                    c.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
                    c.setAllowedMethods(Arrays.asList("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
                    c.setAllowCredentials(true);
                    c.setAllowedHeaders(Arrays.asList(
                            "Authorization", "X-Refresh-Token", "Content-Type",
                            "X-Requested-With", "Accept", "Origin"
                    ));
                    c.setMaxAge(3600L);
                    c.addExposedHeader("Authorization");
                    c.addExposedHeader("X-Refresh-Token");
                    return c;
                }))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 공개로 열어둘 엔드포인트가 더 있으면 위 publicChain에 넣거나 여기에도 permitAll 추가
                        .requestMatchers("/api/v1/member/**", "/api/v1/vendor/**").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(filterExceptionHandler)
                        .accessDeniedHandler(filterExceptionHandler)
                );

        // ✅ JWT 필터는 기본 체인에만 적용
        http.addFilterBefore(jwtAuthenticationProcessingFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

