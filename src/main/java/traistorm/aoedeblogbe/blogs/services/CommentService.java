package traistorm.aoedeblogbe.blogs.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.blogs.models.Comment;
import traistorm.aoedeblogbe.blogs.repositories.CommentRepository;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.dtos.IComment;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.masterdata.repositories.UserRepository;

import java.util.List;
import java.util.Objects;

@Service
public class CommentService extends CrudService<Comment, Long> {
    private CommentRepository commentRepository;

    private UserRepository userRepository;

    @Autowired
    public void setPostRepository(CommentRepository commentRepository, UserRepository userRepository) {
        this.repository = this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @Override
    protected void afterCreate(Comment entity) {
        super.afterCreate(entity);
        User user = userRepository.findById(entity.getUserId()).orElse(null);
        if (Objects.nonNull(user)) {
            entity.setFullName(user.getFullName());
            entity.setAvatarUrl(user.getAvatarUrl());
        }
    }

    @Override
    protected void afterUpdate(Comment old, Comment updated) {
        super.afterUpdate(old, updated);
        User user = userRepository.findById(updated.getUserId()).orElse(null);
        if (Objects.nonNull(user)) {
            updated.setFullName(user.getFullName());
            updated.setAvatarUrl(user.getAvatarUrl());
        }
    }

    public List<IComment> getPostComments(Long postId) {
        return commentRepository.getPostComments(postId);
    }
}
