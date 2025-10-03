package com.company;

import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        String csvFileName = "data.csv";

        List<Employee> csvList = parseCSV(columnMapping, csvFileName);
        if (csvList != null && !csvList.isEmpty()) {
            String csvJson = listToJson(csvList);
            writeString(csvJson, "data.json");
            System.out.println("CSV to JSON: data.json создан успешно");
        } else {
            System.out.println("Ошибка: не удалось распарсить CSV файл или файл пуст");
        }

        System.out.println("\n=== Начинаем парсинг XML ===");
        String xmlFileName = "data.xml";
        List<Employee> xmlList = parseXML(xmlFileName);

        if (xmlList != null && !xmlList.isEmpty()) {
            System.out.println("Парсинг XML завершен. Найдено " + xmlList.size() + " сотрудников:");
            for (Employee employee : xmlList) {
                System.out.println("  - " + employee);
            }

            String xmlJson = listToJson(xmlList);
            writeString(xmlJson, "data2.json");
            System.out.println("XML to JSON: data2.json успешно создан!");
        } else {
            System.out.println("Ошибка: не удалось распарсить XML файл или файл пуст");
        }
    }

    public static List<Employee> parseCSV(String[] columnMapping, String fileName) {

        if (fileName == null || columnMapping == null) {
            System.err.println("Ошибка: имя файла или маппинг не могут быть null");
            return null;
        }

        File file = new File(fileName);
        if (!file.exists()) {
            System.err.println("Ошибка: файл " + fileName + " не существует");
            return null;
        }

        if (!file.canRead()) {
            System.err.println("Ошибка: нет прав на чтение файла " + fileName);
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            ColumnPositionMappingStrategy<Employee> strategy = new ColumnPositionMappingStrategy<>();
            strategy.setType(Employee.class);
            strategy.setColumnMapping(columnMapping);

            CsvToBean<Employee> csvToBean = new CsvToBeanBuilder<Employee>(reader)
                    .withMappingStrategy(strategy)
                    .withSkipLines(0)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .build();

            List<Employee> result = csvToBean.parse();

            if (result.isEmpty()) {
                System.out.println("Предупреждение: CSV файл не содержит данных");
            } else {
                System.out.println("Успешно распаршено " + result.size() + " записей из CSV");
            }

            return result;

        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода при чтении CSV файла: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Неожиданная ошибка при парсинге CSV: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static List<Employee> parseXML(String fileName) {
        if (fileName == null) {
            System.err.println("Ошибка: имя файла не может быть null");
            return null;
        }

        File file = new File(fileName);
        if (!file.exists()) {
            System.err.println("Ошибка: файл " + fileName + " не существует");
            return null;
        }

        if (!file.canRead()) {
            System.err.println("Ошибка: нет прав на чтение файла " + fileName);
            return null;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document = builder.parse(file);
            document.getDocumentElement().normalize();

            Node root = document.getDocumentElement();

            if (!"staff".equals(root.getNodeName())) {
                System.err.println("Ошибка: ожидался корневой элемент 'staff', но получен: " + root.getNodeName());
                return null;
            }

            NodeList nodeList = root.getChildNodes();
            List<Employee> employeeList = new ArrayList<>();

            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);

                if (node.getNodeType() == Node.ELEMENT_NODE && "employee".equals(node.getNodeName())) {
                    Element employeeElement = (Element) node;

                    try {
                        long id = Long.parseLong(getTagValue("id", employeeElement));
                        String firstName = getTagValue("firstName", employeeElement);
                        String lastName = getTagValue("lastName", employeeElement);
                        String country = getTagValue("country", employeeElement);
                        int age = Integer.parseInt(getTagValue("age", employeeElement));

                        Employee employee = new Employee(id, firstName, lastName, country, age);
                        employeeList.add(employee);

                    } catch (NumberFormatException e) {
                        System.err.println("Ошибка преобразования числа в XML: " + e.getMessage());
                    } catch (Exception e) {
                        System.err.println("Ошибка извлечения данных из XML элемента: " + e.getMessage());
                    }
                }
            }

            if (employeeList.isEmpty()) {
                System.out.println("Предупреждение: XML файл не содержит данных о сотрудниках");
            } else {
                System.out.println("Успешно распаршено " + employeeList.size() + " записей из XML");
            }

            return employeeList;

        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода при чтении XML файла: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Ошибка при парсинге XML файла: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private static String getTagValue(String tag, Element element) {
        try {
            NodeList nodeList = element.getElementsByTagName(tag);
            if (nodeList.getLength() == 0) {
                System.err.println("Предупреждение: тег '" + tag + "' не найден");
                return "";
            }

            Node node = nodeList.item(0);
            if (node == null || node.getFirstChild() == null) {
                System.err.println("Предупреждение: тег '" + tag + "' пустой");
                return "";
            }

            return node.getFirstChild().getNodeValue().trim();

        } catch (Exception e) {
            System.err.println("Ошибка при получении значения тега '" + tag + "': " + e.getMessage());
            return "";
        }
    }

    public static <T> String listToJson(List<T> list) {
        if (list == null) {
            System.err.println("Ошибка: список для конвертации не может быть null");
            return "[]";
        }

        if (list.isEmpty()) {
            System.out.println("Предупреждение: список для конвертации пуст");
            return "[]";
        }

        try {
            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

            Type listType = new TypeToken<List<T>>() {}.getType();

            return gson.toJson(list, listType);

        } catch (Exception e) {
            System.err.println("Ошибка при конвертации в JSON: " + e.getMessage());
            return "[]";
        }
    }

    public static void writeString(String json, String fileName) {
        if (json == null || fileName == null) {
            System.err.println("Ошибка: JSON данные или имя файла не могут быть null");
            return;
        }

        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
            writer.flush();
            System.out.println("Файл " + fileName + " успешно записан");

        } catch (IOException e) {
            System.err.println("Ошибка при записи файла " + fileName + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Неожиданная ошибка при записи файла: " + e.getMessage());
        }
    }
}