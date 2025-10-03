package com.company;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import java.util.List;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

class MainTest {

    @Test
    @DisplayName("Парсинг CSV файла с корректными данными")
    void parseCSV_ValidFile_ReturnsEmployeeList() {
        // given:
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        String fileName = "src/test/resources/test_data.csv";

        createTestCSVFile(fileName);

        // when:
        List<Employee> result = Main.parseCSV(columnMapping, fileName);

        // then:
        Assertions.assertNotNull(result, "Список сотрудников не должен быть null");
        Assertions.assertEquals(2, result.size(), "Должно быть 2 сотрудника");

        Employee firstEmployee = result.get(0);
        Assertions.assertEquals(1, firstEmployee.id);
        Assertions.assertEquals("John", firstEmployee.firstName);
        Assertions.assertEquals("Smith", firstEmployee.lastName);
        Assertions.assertEquals("USA", firstEmployee.country);
        Assertions.assertEquals(25, firstEmployee.age);

        // cleanup:
        deleteTestFile(fileName);
    }

    @Test
    @DisplayName("Парсинг XML файла с корректными данными")
    void parseXML_ValidFile_ReturnsEmployeeList() {
        // given:
        String fileName = "src/test/resources/test_data.xml";

        createTestXMLFile(fileName);

        // when:
        List<Employee> result = Main.parseXML(fileName);

        // then:
        Assertions.assertNotNull(result, "Список сотрудников не должен быть null");
        Assertions.assertEquals(2, result.size(), "Должно быть 2 сотрудника");

        Employee secondEmployee = result.get(1);
        Assertions.assertEquals(2, secondEmployee.id);
        Assertions.assertEquals("Inav", secondEmployee.firstName);
        Assertions.assertEquals("Petrov", secondEmployee.lastName);
        Assertions.assertEquals("RU", secondEmployee.country);
        Assertions.assertEquals(23, secondEmployee.age);

        // cleanup:
        deleteTestFile(fileName);
    }

    @Test
    @DisplayName("Конвертация списка сотрудников в JSON")
    void listToJson_ValidList_ReturnsValidJson() {
        // given:
        List<Employee> employees = List.of(
                new Employee(1, "John", "Smith", "USA", 25),
                new Employee(2, "Inav", "Petrov", "RU", 23)
        );

        // when:
        String json = Main.listToJson(employees);

        // then:
        Assertions.assertNotNull(json, "JSON не должен быть null");
        Assertions.assertTrue(json.contains("John"), "JSON должен содержать имя John");
        Assertions.assertTrue(json.contains("Smith"), "JSON должен содержать фамилию Smith");
        Assertions.assertTrue(json.contains("USA"), "JSON должен содержать страну USA");
        Assertions.assertTrue(json.contains("\"id\": 1"), "JSON должен содержать ID 1");
        Assertions.assertTrue(json.contains("\"age\": 25"), "JSON должен содержать возраст 25");
    }

    @Test
    @DisplayName("Парсинг несуществующего CSV файла")
    void parseCSV_NonExistentFile_ReturnsNull() {
        // given:
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        String fileName = "non_existent_file.csv";

        // when:
        List<Employee> result = Main.parseCSV(columnMapping, fileName);

        // then:
        Assertions.assertNull(result, "Для несуществующего файла должен возвращаться null");
    }

    @Test
    @DisplayName("Парсинг несуществующего XML файла")
    void parseXML_NonExistentFile_ReturnsNull() {
        // given:
        String fileName = "non_existent_file.xml";

        // when:
        List<Employee> result = Main.parseXML(fileName);

        // then:
        Assertions.assertNull(result, "Для несуществующего файла должен возвращаться null");
    }

    // Вспомогательные методы для создания тестовых файлов
    private void createTestCSVFile(String fileName) {
        File file = new File(fileName);
        file.getParentFile().mkdirs(); // Создаем папки если их нет

        try (FileWriter writer = new FileWriter(file)) {
            writer.write("1,John,Smith,USA,25\n");
            writer.write("2,Inav,Petrov,RU,23\n");
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать тестовый CSV файл", e);
        }
    }

    private void createTestXMLFile(String fileName) {
        File file = new File(fileName);
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<staff>\n");
            writer.write("    <employee>\n");
            writer.write("        <id>1</id>\n");
            writer.write("        <firstName>John</firstName>\n");
            writer.write("        <lastName>Smith</lastName>\n");
            writer.write("        <country>USA</country>\n");
            writer.write("        <age>25</age>\n");
            writer.write("    </employee>\n");
            writer.write("    <employee>\n");
            writer.write("        <id>2</id>\n");
            writer.write("        <firstName>Inav</firstName>\n");
            writer.write("        <lastName>Petrov</lastName>\n");
            writer.write("        <country>RU</country>\n");
            writer.write("        <age>23</age>\n");
            writer.write("    </employee>\n");
            writer.write("</staff>\n");
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать тестовый XML файл", e);
        }
    }

    private void deleteTestFile(String fileName) {
        File file = new File(fileName);
        if (file.exists()) {
            file.delete();
        }
    }
}