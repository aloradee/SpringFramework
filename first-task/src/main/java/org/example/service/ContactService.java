package org.example.service;

import org.example.model.Contact;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Service
public class ContactService {

    private List<Contact> contacts = new ArrayList<>();

    @Value("$app.default-contacts-path")
    private String contactsFile;

    public void loadContactsFromFile(String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))){
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if(parts.length == 3) {
                    Contact contact = new Contact(parts[0].trim(), parts[1].trim(), parts[2].trim());

                    contacts.add(contact);
                }
            }
            System.out.println("Контакты загружены из файла: " + fileName);
        } catch (IOException e) {
            System.out.println("Ошибка при загрузке контактов из файла: " + e.getMessage());
        }
    }

    public void saveContactsToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(contactsFile))){
            for(Contact contact : contacts) {
                writer.println(contact.toFileFormat());
            }
            System.out.println("Контакты сохранены в файл: " + contactsFile);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении контактов: " + e.getMessage());
        }
    }

    public void displayAllContacts() {
        if(contacts.isEmpty()) {
            System.out.println("Список контактов пуст");
            return;
        }

        for(int i = 0; i < contacts.size(); i++) {
            System.out.println((i + 1) + ". " + contacts.get(i));
        }
        System.out.println("==================\n");
    }

    public void addContact(Scanner scanner) {
        System.out.println("\n=== Добавление нового контакта ===");
        System.out.println("Введите данные в формате: ФИО; Номер телефона; адрес электронной почты");
        System.out.println("Ввод: ");

        try {
            String input = scanner.nextLine().trim();
            String[] parts = input.split(";");

            if(parts.length != 3) {
                System.out.println(
                        "Неверный формат ввода. Используйте формат: ФИО; номер телефона; адрес электронной почты");
                return;
            }

            String fullName = parts[0].trim();
            String phoneNumber = parts[1].trim();
            String email = parts[2].trim();

            for(Contact contact : contacts) {
                if(contact.getEmail().equalsIgnoreCase(email)) {
                    System.out.println("Ошибка: Контакт с email " + email + "уже существует");
                    return;
                }
            }

            Contact newContact = new Contact(fullName, phoneNumber, email);
            contacts.add(newContact);
            System.out.println("Контакт успешно добавлен!");
        } catch (Exception e) {
            System.out.println("Ошибка при добавлении контакта: " + e.getMessage());
        }
    }

    public void deleteContactByEmail(Scanner scanner) {
        System.out.println("\n=== УДАЛЕНИЕ КОНТАКТА ===");
        System.out.println("Введите email контакта для удаления: ");

        String email = scanner.nextLine().trim();

        boolean removed = contacts.removeIf(contact -> contact.getEmail().equalsIgnoreCase(email));

        if(removed) {
            System.out.println("Контакт с email " + email + " успешно удален.");
        } else {
            System.out.println("Контакт с email " + email + " не найден");
        }
    }

    public List<Contact> getContacts() {
        return contacts;
    }
}
