
package com.edupulse.studentservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.edupulse.studentservice.entity.Student;
import com.edupulse.studentservice.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    // Helper method to create test students
    private Student createTestStudent(String name, String className, String section) {
        Student student = new Student();
        student.setName(name);
        student.setClassName(className);
        student.setSection(section);
        return student;
    }

    // TEST 1: Create student
    @Test
    void shouldCreateStudentSuccessfully() {

        Student student = createTestStudent("Akhilesh", "CSE", "A");

        when(studentRepository.save(student)).thenReturn(student);

        Student result = studentService.createStudent(student);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Akhilesh");
        assertThat(result.getClassName()).isEqualTo("CSE");
        assertThat(result.getSection()).isEqualTo("A");

        verify(studentRepository, times(1)).save(student);
    }

    // TEST 2: Get all students
    @Test
    void shouldGetAllStudents() {

        Student student1 = createTestStudent("Akhilesh", "CSE", "A");
        Student student2 = createTestStudent("Jitendra", "CSE", "B");

        when(studentRepository.findAll())
                .thenReturn(List.of(student1, student2));

        List<Student> result = studentService.getAllStudents();

        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(student1, student2);

        verify(studentRepository).findAll();
    }

    // TEST 3: Get all students when database is empty
    @Test
    void shouldReturnEmptyListWhenNoStudentsExist() {

        when(studentRepository.findAll()).thenReturn(List.of());

        List<Student> result = studentService.getAllStudents();

        assertThat(result).isEmpty();
    }

    // TEST 4: Get student by ID
    @Test
    void shouldGetStudentById() {

        Student student = createTestStudent("Akhilesh", "CSE", "A");

        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Akhilesh");

        verify(studentRepository).findById(1L);
    }

    // TEST 5: Student not found by ID
    @Test
    void shouldReturnNullWhenStudentNotFound() {

        when(studentRepository.findById(100L))
                .thenReturn(Optional.empty());

        Student result = studentService.getStudentById(100L);

        assertThat(result).isNull();
    }

    // TEST 6: Update student
    @Test
    void shouldUpdateStudentSuccessfully() {

        Student existingStudent =
                createTestStudent("Old Name", "CSE", "A");

        Student updatedDetails =
                createTestStudent("New Name", "IT", "B");

        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.save(existingStudent))
                .thenReturn(existingStudent);

        Student result =
                studentService.updateStudent(1L, updatedDetails);

        assertThat(result.getName()).isEqualTo("New Name");
        assertThat(result.getClassName()).isEqualTo("IT");
        assertThat(result.getSection()).isEqualTo("B");

        verify(studentRepository).save(existingStudent);
    }

    // TEST 7: Update student that does not exist
    @Test
    void shouldReturnNullWhenUpdatingNonExistingStudent() {

        Student updatedDetails =
                createTestStudent("New Name", "IT", "B");

        when(studentRepository.findById(100L))
                .thenReturn(Optional.empty());

        Student result =
                studentService.updateStudent(100L, updatedDetails);

        assertThat(result).isNull();

        verify(studentRepository, never()).save(any(Student.class));
    }

    // TEST 8: Delete student
    @Test
    void shouldDeleteStudentSuccessfully() {

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).deleteById(1L);
    }
}
