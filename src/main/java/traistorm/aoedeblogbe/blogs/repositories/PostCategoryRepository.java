package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.PostCategory;
import traistorm.aoedeblogbe.core.CustomJpaRepository;

@Repository
public interface PostCategoryRepository extends CustomJpaRepository<PostCategory, Long> {
}
