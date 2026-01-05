package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.Contact;
import traistorm.aoedeblogbe.core.CustomJpaRepository;

@Repository
public interface ContactRepository extends CustomJpaRepository<Contact, Long> {
}
