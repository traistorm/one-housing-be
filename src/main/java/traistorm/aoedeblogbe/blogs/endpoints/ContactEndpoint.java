package traistorm.aoedeblogbe.blogs.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import traistorm.aoedeblogbe.blogs.models.Contact;
import traistorm.aoedeblogbe.blogs.services.ContactService;
import traistorm.aoedeblogbe.core.CrudApiEndpoint;

@RestController
@RequestMapping("/api/contact")
public class ContactEndpoint extends CrudApiEndpoint<Contact, Long> {
    Logger logger = LoggerFactory.getLogger(ContactEndpoint.class);
    private ContactService contactService;

    public ContactEndpoint(ContactService service) {
        super(service);
        this.contactService = service;
        this.baseUrl = "/api/contact";
    }
}
