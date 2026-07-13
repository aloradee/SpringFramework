package org.example;

import org.example.service.ContactService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class ApplicationInterface {
    private final ContactService contactService;
    private final Scanner scanner;

    public ApplicationInterface(ContactService contactService) {
        this.contactService = contactService;
        scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== ПРИЛОЖЕНИЕ КОНТАКТЫ ===");
        System.out.println("Добро пожаловать в приложение для управления контактами");

        boolean running = true;

        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    contactService.displayAllContacts();
                    break;
                case "2":
                    contactService.addContact(scanner);
                    break;
                case "3":
                    contactService.deleteContactByEmail(scanner);
                    break;
                case "4":
                    contactService.saveContactsToFile();
                    break;
                case "5":
                    running = false;
                    System.out.println("До свидания!");
                    break;
                default:
                    System.out.println("Неверный выбор. Пожалуйста выберите действие от 1 до 5.");
            }
        }
        scanner.close();
    }

    private void displayMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("1. Показать все контакты");
        System.out.println("2. Добавить новый контакт");
        System.out.println("3. Удалить контакт по электронной почте");
        System.out.println("4. Сохранить контакты в файл");
        System.out.println("5. Выйти");
        System.out.println("Выберите действие (1-5): ");
    }

}
