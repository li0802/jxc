package com.example.erp.config;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(cs -> cs.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                // 登录 / 注册 + swagger 文档放行
                .requestMatchers(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**"
                ).permitAll()

                // 修改密码、查询用户需要登录
                .requestMatchers("/api/auth/change-password")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers("/api/auth/users")
                    .hasRole("ADMIN")

                // 预检请求放行（CORS）
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // GET 查询接口
                // 采购与导入导出先放行，便于前端联调；其余 GET 仍需登录角色
                .requestMatchers(HttpMethod.GET, "/api/purchase/**", "/api/import-export/**")
                    .permitAll()
                // 进货统计 / 出货统计 报表，在演示环境也放行
                .requestMatchers(HttpMethod.GET, "/api/reports/purchase-stats", "/api/reports/sales-stats")
                    .permitAll()
                .requestMatchers(HttpMethod.GET, "/api/**")
                    .hasAnyRole("ADMIN", "STAFF")

                // 采购订单（增/改）
                .requestMatchers(HttpMethod.POST, "/api/purchase/**")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.PUT,  "/api/purchase/**")
                    .hasAnyRole("ADMIN", "STAFF")

                // 销售订单（增/改）
                .requestMatchers(HttpMethod.POST, "/api/sales/**")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.PUT, "/api/sales/**")
                    .hasAnyRole("ADMIN", "STAFF")

                // 导入导出
                .requestMatchers("/api/import-export/**")
                    .hasAnyRole("ADMIN", "STAFF")

                // 删除采购订单：允许 admin/staff
                .requestMatchers(HttpMethod.DELETE, "/api/purchase/**")
                    .hasAnyRole("ADMIN", "STAFF")

                // 其它删除：仅 admin
                .requestMatchers(HttpMethod.DELETE, "/api/**")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 前端开发地址
        config.addAllowedOrigin("http://localhost:5173");
        config.addAllowedOrigin("http://127.0.0.1:5173");
        config.setAllowCredentials(true);
        config.addAllowedHeader("*");
        config.addAllowedMethod("GET");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("PUT");
        config.addAllowedMethod("DELETE");
        config.addAllowedMethod("PATCH");
        config.addAllowedMethod("OPTIONS");
        config.addExposedHeader("Authorization");
        config.addExposedHeader("Content-Disposition");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

