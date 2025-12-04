package com.example.academiccontrol.enrollment;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.entities.Discipline;
import com.example.academiccontrol.entities.Enrollment;
import com.example.academiccontrol.entities.EnrollmentStatus;
import com.example.academiccontrol.entities.Student;
import com.example.academiccontrol.entities.StudentStatus;
import com.example.academiccontrol.services.DisciplineService;
import com.example.academiccontrol.services.EnrollmentService;
import com.example.academiccontrol.services.StudentService;
import java.time.LocalDate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class EnrollmentServiceTest {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private DisciplineService disciplineService;

    private Student student;
    private Discipline discipline;

    @BeforeEach
    void setup() {
        student = new Student();
        student.setName("Enrollment Student");
        student.setRegistration("ENR-1");
        student.setEmail("enr@example.com");
        student.setBirthDate(LocalDate.of(2001, 1, 1));
        student.setStatus(StudentStatus.ATIVO);
        student = studentService.create(student);

        discipline = new Discipline();
        discipline.setCode("DISC-1");
        discipline.setName("Algorithms");
        discipline.setWorkload(60);
        discipline.setSemester("2023.2");
        discipline = disciplineService.create(discipline);
    }

    @Test
    void shouldPreventDuplicateEnrollment() {
        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus(EnrollmentStatus.CURSANDO);
        enrollmentService.create(student.getId(), discipline.getId(), enrollment);

        Enrollment duplicate = new Enrollment();
        duplicate.setEnrollmentDate(LocalDate.now());
        duplicate.setStatus(EnrollmentStatus.CURSANDO);

        Assertions.assertThrows(BusinessException.class,
                () -> enrollmentService.create(student.getId(), discipline.getId(), duplicate));
    }
}
