package org.example.config;

import org.example.service.ContactService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;

@Component
@Profile("init")
public class ContactInitializer {
    private final ContactService contactService;

    @Value("classpath:default-contacts.txt")
    private Resource defaultContactsResource;

    public ContactInitializer(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostConstruct
    public void init() {
        try {
            String filePath = defaultContactsResource.getFile().getAbsolutePath();
            contactService.loadContactsFromFile(filePath);
        } catch (IOException e) {
            System.out.println("Не удалось загрузить контакты по умолчанию: " + e.getMessage());
        }
    }
}
