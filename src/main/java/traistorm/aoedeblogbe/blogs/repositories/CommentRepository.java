package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.Comment;
import traistorm.aoedeblogbe.core.CustomJpaRepository;
import traistorm.aoedeblogbe.dtos.IComment;
import traistorm.aoedeblogbe.sql.SQLComment;

import java.util.List;

@Repository
public interface CommentRepository extends CustomJpaRepository<Comment, Long> {
    @Query(value = SQLComment.GET_POST_COMMENTS, nativeQuery = true)
    List<IComment> getPostComments(Long postId);
}
