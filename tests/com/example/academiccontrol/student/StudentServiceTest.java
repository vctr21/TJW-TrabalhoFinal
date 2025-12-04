package com.example.academiccontrol.student;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.entities.Student;
import com.example.academiccontrol.entities.StudentStatus;
import com.example.academiccontrol.services.StudentService;
import java.time.LocalDate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class StudentServiceTest {

    @Autowired
    private StudentService studentService;

    private Student buildStudent(String registration) {
        Student student = new Student();
        student.setName("Test Student");
        student.setRegistration(registration);
        student.setEmail(registration + "@example.com");
        student.setBirthDate(LocalDate.of(2000, 1, 1));
        student.setStatus(StudentStatus.ATIVO);
        return student;
    }

    @Test
    void shouldCreateStudentWithAuditUser() {
        Student student = buildStudent("REG-1");
        Student saved = studentService.create(student);
        Assertions.assertNotNull(saved.getId());
        Assertions.assertNotNull(saved.getCreatedBy());
    }

    @Test
    void shouldRejectDuplicateRegistration() {
        studentService.create(buildStudent("REG-2"));
        Assertions.assertThrows(BusinessException.class, () -> studentService.create(buildStudent("REG-2")));
    }
}
