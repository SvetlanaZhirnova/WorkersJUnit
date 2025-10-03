package com.company;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;

class EmployeeTest {

    @Test
    @DisplayName("Создание сотрудника с конструктором по умолчанию")
    void employee_DefaultConstructor_ObjectCreated() {
        // given:
        Employee employee = new Employee();

        // when & then:
        Assertions.assertNotNull(employee);
        Assertions.assertEquals(0, employee.id);
        Assertions.assertNull(employee.firstName);
        Assertions.assertNull(employee.lastName);
        Assertions.assertNull(employee.country);
        Assertions.assertEquals(0, employee.age);
    }

    @Test
    @DisplayName("Создание сотрудника с параметризованным конструктором")
    void employee_ParameterizedConstructor_FieldsSetCorrectly() {
        // given:
        long id = 1;
        String firstName = "John";
        String lastName = "Smith";
        String country = "USA";
        int age = 25;

        // when:
        Employee employee = new Employee(id, firstName, lastName, country, age);

        // then:
        Assertions.assertEquals(id, employee.id);
        Assertions.assertEquals(firstName, employee.firstName);
        Assertions.assertEquals(lastName, employee.lastName);
        Assertions.assertEquals(country, employee.country);
        Assertions.assertEquals(age, employee.age);
    }

    @Test
    @DisplayName("Метод toString возвращает корректную строку")
    void toString_ValidEmployee_ReturnsCorrectString() {
        // given:
        Employee employee = new Employee(1, "John", "Smith", "USA", 25);

        // when:
        String result = employee.toString();

        // then:
        Assertions.assertTrue(result.contains("id=1"));
        Assertions.assertTrue(result.contains("firstName='John'"));
        Assertions.assertTrue(result.contains("lastName='Smith'"));
        Assertions.assertTrue(result.contains("country='USA'"));
        Assertions.assertTrue(result.contains("age=25"));
    }
}