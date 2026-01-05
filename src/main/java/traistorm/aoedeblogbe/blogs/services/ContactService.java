package traistorm.aoedeblogbe.blogs.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.blogs.models.Contact;
import traistorm.aoedeblogbe.blogs.repositories.ContactRepository;
import traistorm.aoedeblogbe.core.CrudService;

@Service
public class ContactService extends CrudService<Contact, Long> {
    private ContactRepository contactRepository;

    @Autowired
    public void setPostRepository(ContactRepository contactRepository) {
        this.repository = this.contactRepository = contactRepository;
    }
}
