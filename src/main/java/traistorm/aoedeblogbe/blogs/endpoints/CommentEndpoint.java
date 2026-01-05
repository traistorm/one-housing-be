package traistorm.aoedeblogbe.blogs.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import traistorm.aoedeblogbe.blogs.models.Comment;
import traistorm.aoedeblogbe.blogs.services.CommentService;
import traistorm.aoedeblogbe.core.CrudApiEndpoint;
import traistorm.aoedeblogbe.dtos.IComment;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentEndpoint extends CrudApiEndpoint<Comment, Long> {
    Logger logger = LoggerFactory.getLogger(CommentEndpoint.class);
    private CommentService commentService;

    public CommentEndpoint(CommentService service) {
        super(service);
        this.commentService = service;
        this.baseUrl = "/api/comment";
    }

    @GetMapping("/get-post-comments")
    public List<IComment> getPostComments(@RequestParam Long postId) {
        return commentService.getPostComments(postId);
    }
}
