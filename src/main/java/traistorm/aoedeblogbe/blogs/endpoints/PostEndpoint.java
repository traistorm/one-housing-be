package traistorm.aoedeblogbe.blogs.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import traistorm.aoedeblogbe.blogs.models.Post;
import traistorm.aoedeblogbe.blogs.services.PostService;
import traistorm.aoedeblogbe.core.CrudApiEndpoint;
import traistorm.aoedeblogbe.dtos.ICategoryCombobox;
import traistorm.aoedeblogbe.dtos.IPostDTO;

import java.util.List;

@RestController
@RequestMapping("/api/post")
public class PostEndpoint extends CrudApiEndpoint<Post, Long> {
    Logger logger = LoggerFactory.getLogger(PostEndpoint.class);

    private PostService postService;

    public PostEndpoint(PostService service) {
        super(service);
        this.postService = service;
        this.baseUrl = "/api/post";
    }

    @GetMapping("/get-post")
    public ResponseEntity<List<IPostDTO>> getPost(Pageable pageable, String title, String categoryIds) {
        return new ResponseEntity<>(postService.getPost(pageable, title, categoryIds), HttpStatus.OK);
    }

    @GetMapping("/get-post-by-title")
    public ResponseEntity<IPostDTO> getPostByTitle(@RequestParam("title") String title) {
        return new ResponseEntity<>(postService.getPostByTitle(title), HttpStatus.OK);
    }

    @GetMapping("get-category-combobox")
    public ResponseEntity<List<ICategoryCombobox>> getCategoryCombobox() {
        return new ResponseEntity<>(postService.getCategoryCombobox(), HttpStatus.OK);
    }

    /*@PostMapping("/create-post")
    public ResponseEntity<Post> createPost(@RequestBody Post post) {
        postService.create
    }*/

    @GetMapping("/get-post-suggest")
    public ResponseEntity<List<Post>> getPostSuggest(@RequestParam("postId") Long postId) {
        return new ResponseEntity<>(postService.getPostSuccess(postId), HttpStatus.OK);
    }

    @GetMapping("/get-all-posts")   
    public ResponseEntity<List<Post>> getAllPosts() {
        return new ResponseEntity<>(postService.getAllPosts(), HttpStatus.OK);
    }
}
