package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.Post;
import traistorm.aoedeblogbe.core.CustomJpaRepository;
import traistorm.aoedeblogbe.dtos.ArticleViewCountDTO;
import traistorm.aoedeblogbe.dtos.ICategoryCombobox;
import traistorm.aoedeblogbe.dtos.IPostDTO;
import traistorm.aoedeblogbe.dtos.VisitCountDateDTO;
import traistorm.aoedeblogbe.sql.SQLPost;

import java.util.List;
import java.util.Set;

@Repository
public interface PostRepository extends CustomJpaRepository<Post, Long> {
    @Query(value = SQLPost.GET_POST, nativeQuery = true)
    List<IPostDTO> getPost(Pageable pageable, String title, Set<Long> categoryIds);

    @Query(value = SQLPost.GET_POST_BY_TITLE, nativeQuery = true)
    IPostDTO getPostByTitle(String title);

    @Query(value = SQLPost.GET_CATEGORY_COMBOBOX, nativeQuery = true)
    List<ICategoryCombobox> getCategoryCombobox();

    Post findByTitle(String title);

    List<Post> findArticleByOrderByViewCountDesc(Pageable pageable);

    @Query(value = SQLPost.GET_CATEGORY_COMBOBOX, nativeQuery = true)
    List<VisitCountDateDTO> getVisitCountDate(Pageable pageable);

    @Query("SELECT p.content, p.thumbnailImageUrl, p.thumbnailImageUrlMobile FROM Post p")
    List<Object[]> findAllContentAndThumbnails();
}
