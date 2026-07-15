package com.attendance.config;

import com.attendance.entity.Role;
import com.attendance.entity.Subject;
import com.attendance.entity.User;
import com.attendance.repository.SubjectRepository;
import com.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a default admin, one faculty and one student account plus a sample
 * subject the very first time the application starts against an empty
 * database, so the app can be logged into immediately.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // already seeded
        }

        User admin = userRepository.save(User.builder()
                .name("System Admin")
                .username("admin")
                .email("admin@college.edu")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .active(true)
                .build());

        User faculty = userRepository.save(User.builder()
                .name("Dr. Ramesh Kumar")
                .username("faculty1")
                .email("faculty1@college.edu")
                .password(passwordEncoder.encode("faculty123"))
                .role(Role.FACULTY)
                .department("Computer Science")
                .active(true)
                .build());

        userRepository.save(User.builder()
                .name("Aisha Sharma")
                .username("student1")
                .email("student1@college.edu")
                .password(passwordEncoder.encode("student123"))
                .role(Role.STUDENT)
                .rollNumber("CS2023-001")
                .department("CSE-A")
                .active(true)
                .build());

        subjectRepository.save(Subject.builder()
                .name("Data Structures")
                .code("CS201")
                .semester("3")
                .faculty(faculty)
                .build());

        System.out.println("=========================================================");
        System.out.println(" Seeded default accounts:");
        System.out.println("   Admin    -> username: admin     / password: admin123");
        System.out.println("   Faculty  -> username: faculty1  / password: faculty123");
        System.out.println("   Student  -> username: student1  / password: student123");
        System.out.println("=========================================================");
    }
}
