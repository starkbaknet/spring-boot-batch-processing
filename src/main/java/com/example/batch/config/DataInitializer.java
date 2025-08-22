package com.example.batch.config;

import com.example.batch.model.Course;
import com.example.batch.model.User;
import com.example.batch.repository.CourseRepository;
import com.example.batch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeSampleData();
    }

    private void initializeSampleData() {
        log.info("Initializing sample data...");

        // Create sample courses
        Course course1 = new Course();
        course1.setTitle("Spring Boot Fundamentals");
        course1.setDescription("Learn the basics of Spring Boot development");
        course1.setIsPrivate(true);
        courseRepository.save(course1);

        Course course2 = new Course();
        course2.setTitle("Advanced Java Programming");
        course2.setDescription("Deep dive into advanced Java concepts");
        course2.setIsPrivate(true);
        courseRepository.save(course2);

        // Create sample users
        User user1 = new User();
        user1.setEmail("bak.stark06@gmail.com");
        user1.setName("John Doe");
        user1.setRole(User.Role.student);
        userRepository.save(user1);

        User user2 = new User();
        user2.setEmail("starkbaknetlinks@gmail.com");
        user2.setName("Jane Smith");
        user2.setRole(User.Role.student);
        userRepository.save(user2);

        User user3 = new User();
        user3.setEmail("salimbaktash093@gmail.com");
        user3.setName("Jane Smith 2");
        user3.setRole(User.Role.student);
        userRepository.save(user3);

        User teacher = new User();
        teacher.setEmail("teacher@example.com");
        teacher.setName("Prof. Wilson");
        teacher.setRole(User.Role.teacher);
        userRepository.save(teacher);

        log.info("Sample data initialized successfully");
        log.info("Course 1 ID: {}", course1.getId());
        log.info("Course 2 ID: {}", course2.getId());
        log.info("Created {} users", userRepository.count());
    }
}
