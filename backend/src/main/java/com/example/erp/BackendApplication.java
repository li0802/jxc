package com.example.erp;

import com.example.erp.entity.User;
import com.example.erp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class BackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

    @Bean
    public CommandLineRunner initUsers(UserRepository repo){
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            if(repo.findByUsername("admin").isEmpty()){
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin"));
                admin.setRole("admin");
                admin.setName("管理员");
                repo.save(admin);
            }
            if(repo.findByUsername("staff").isEmpty()){
                User staff = new User();
                staff.setUsername("staff");
                staff.setPassword(encoder.encode("123456"));
                staff.setRole("staff");
                staff.setName("员工用户");
                repo.save(staff);
            }
        };
    }
}
