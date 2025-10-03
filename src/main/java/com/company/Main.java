package com.company;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;
import java.io.File;
import java.util.ArrayList;

import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        String fileName = "data.csv";

        List<Employee> list = parseCSV(columnMapping, fileName);
        if (list != null) {
            System.out.println("Парсинг CSV завершен. Найдено " + list.size() + " сотрудников:");
            for (Employee employee : list) {
                System.out.println(employee);
            }

            String json = listToJson(list);
            writeString(json, "data.json");
            System.out.println("JSON файл успешно создан: data.json");
        } else {
            System.out.println("Ошибка при парсинге CSV файла");
        }
        //Код для xml
        System.out.println("\n=== Начинаем парсинг XML ===");
        String xmlFileName = "data.xml";
        List<Employee> xmlList = parseXML(xmlFileName);

        if (xmlList != null) {
            System.out.println("Парсинг XML завершен. Найдено " + xmlList.size() + " сотрудников:");
            for (Employee employee : xmlList) {
                System.out.println("  - " + employee);
            }

            String xmlJson = listToJson(xmlList);

            writeString(xmlJson, "data2.json");
            System.out.println("XML to JSON: data2.json успешно создан!");
        } else {
            System.out.println("Ошибка: не удалось распарсить XML файл");
        }
    }

    public static List<Employee> parseCSV(String[] columnMapping, String fileName) {
        try (FileReader reader = new FileReader(fileName)) {
            ColumnPositionMappingStrategy<Employee> strategy = new ColumnPositionMappingStrategy<>();
            strategy.setType(Employee.class);
            strategy.setColumnMapping(columnMapping);

            CsvToBean<Employee> csvToBean = new CsvToBeanBuilder<Employee>(reader)
                    .withMappingStrategy(strategy)
                    .withSkipLines(0)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            return csvToBean.parse();

        } catch (IOException e) {
            System.err.println("Ошибка при чтении CSV файла: " + e.getMessage());
            return null;
        }
    }

    public static <T> String listToJson(List<T> list) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Type listType = new TypeToken<List<T>>() {}.getType();
        return gson.toJson(list, listType);
    }

    public static void writeString(String json, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
            writer.flush();
        } catch (IOException e) {
            System.err.println("Ошибка при записи JSON файла: " + e.getMessage());
        }
    }

    public static List<Employee> parseXML(String fileName) {
        try {

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document = builder.parse(new File(fileName));

            Node root = document.getDocumentElement();

            NodeList nodeList = root.getChildNodes();

            List<Employee> employeeList = new ArrayList<>();

            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);

                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element employeeElement = (Element) node;

                    long id = Long.parseLong(getTagValue("id", employeeElement));
                    String firstName = getTagValue("firstName", employeeElement);
                    String lastName = getTagValue("lastName", employeeElement);
                    String country = getTagValue("country", employeeElement);
                    int age = Integer.parseInt(getTagValue("age", employeeElement));

                    Employee employee = new Employee(id, firstName, lastName, country, age);
                    employeeList.add(employee);
                }
            }

            return employeeList;

        } catch (Exception e) {
            System.err.println("Ошибка при парсинге XML файла: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private static String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag).item(0).getChildNodes();
        Node node = nodeList.item(0);
        return node.getNodeValue();
    }
}