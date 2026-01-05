package traistorm.aoedeblogbe.blogs.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.blogs.models.Post;
import traistorm.aoedeblogbe.blogs.models.PostCategory;
import traistorm.aoedeblogbe.blogs.repositories.PostCategoryRepository;
import traistorm.aoedeblogbe.blogs.repositories.PostRepository;
import traistorm.aoedeblogbe.constants.PostConstant;
import traistorm.aoedeblogbe.core.BadRequestAlertException;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.dtos.ArticleViewCountDTO;
import traistorm.aoedeblogbe.dtos.ICategoryCombobox;
import traistorm.aoedeblogbe.dtos.IPostDTO;
import traistorm.aoedeblogbe.dtos.VisitCountDateDTO;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.masterdata.repositories.UserRepository;
import traistorm.aoedeblogbe.security.SecurityUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostService extends CrudService<Post, Long> {
    private PostRepository postRepository;

    private UserRepository userRepository;

    private PostCategoryRepository postCategoryRepository;

    private NotificationService notificationService;

    @Autowired
    public PostService(PostRepository postRepository, UserRepository userRepository,
                       PostCategoryRepository postCategoryRepository, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.postCategoryRepository = postCategoryRepository;
        this.notificationService = notificationService;
    }

    @Autowired
    public void setPostRepository(PostRepository postRepository) {
        this.repository = this.postRepository = postRepository;
    }

    @Override
    protected void beforeCreate(Post entity) {
        super.beforeCreate(entity);
        // Check post's title
        if (Objects.nonNull(postRepository.findByTitle(entity.getTitle()))) {
            throw new BadRequestAlertException("Post title already exists", "Post", "PostTitleExists");
        }

        // Set info
        entity.setAuthorId(SecurityUtils.getCurrentUserId());
        // Clean title
        entity.setTitle(entity.getTitle().replaceAll("\\s+", " "));
        // Reading time
        entity.setReadingTimeMinute(calculateReadingTime(entity));

        // Url mobile
        if (Objects.isNull(entity.getThumbnailImageUrlMobile())) {
            entity.setThumbnailImageUrlMobile(entity.getThumbnailImageUrl());
        }
        // Short title
        if (Objects.isNull(entity.getShortTitle())) {
            entity.setShortTitle(entity.getTitle());
        }
        // Short description
        if (Objects.isNull(entity.getDescription())) {
            entity.setDescription(entity.getTitle());
        }

        // Priority
        if (Objects.nonNull(entity.getPriority())) {
            entity.setPriority(new BigDecimal("0.5"));
        }
    }

    @Override
    protected void afterCreate(Post entity) {
        super.afterCreate(entity);
        
        // Push notification
        notificationService.pushNotificationAfterCreatePost(entity);
    }

    @Override
    protected void afterUpdate(Post old, Post updated) {
        super.afterUpdate(old, updated);
    }

    public List<IPostDTO> getPost(Pageable pageable, String title, String categoryStringIds) {
        Set<Long> categoryIds = Optional.ofNullable(categoryStringIds)
                .filter(s -> !s.isEmpty())
                .map(s -> Arrays.stream(s.split(","))
                        .map(Long::valueOf)
                        .collect(Collectors.toSet()))
                .orElse(null);

        String searchTitle = Optional.ofNullable(title)
                .map(t -> "%" + t + "%")
                .orElse(null);
        return postRepository.getPost(pageable, searchTitle, categoryIds);
    }

    public IPostDTO getPostByTitle(String title) {
        // Clean title from url (Slug)
        String titleParse = '%' + title.replace("-", " ") + '%';;
        IPostDTO postDTO = postRepository.getPostByTitle(titleParse);
        if (Objects.nonNull(postDTO)) {
            // count view
            Post post = postRepository.getOne(postDTO.getId());
            Integer viewCount = post.getViewCount();
            if (Objects.isNull(viewCount)) {
                viewCount = 0;
            }
            post.setViewCount(viewCount + 1);
        }
        return postDTO;
    }

    public List<ICategoryCombobox> getCategoryCombobox() {
        return postRepository.getCategoryCombobox();
    }

    public static int calculateReadingTime(Post post) {
        String content = post.getContent();
        if (content == null || content.isEmpty()) {
            return 0; // Không có nội dung thì số phút đọc là 0
        }

        // Tính số từ trong content
        String[] words = content.trim().split("\\s+");
        int wordCount = words.length;

        // Tính số phút đọc, làm tròn lên nếu số phút không phải số nguyên
        return (int) Math.ceil((double) wordCount / PostConstant.WORDS_PER_MINUTE);
    }

    public ArticleViewCountDTO getTopArticleViewCount() {
        ArticleViewCountDTO articleViewCountDTO = new ArticleViewCountDTO();
        Pageable pageable = PageRequest.of(0, 10); // Giới hạn 10 bài viết, bắt đầu từ trang đầu tiên
        List<Post> articles = postRepository.findArticleByOrderByViewCountDesc(pageable);
        articleViewCountDTO.setArticles(articles);
        articleViewCountDTO.setTotalPost(postRepository.findAll().size());
        return articleViewCountDTO;
    }

    public List<Post> getPostSuccess(Long postId) {
        Post post = postRepository.findById(postId).orElse(null);
        List<PostCategory> postCategories = postCategoryRepository.findAll();
        Map<Long, PostCategory> categoryMap = postCategories.stream()
                .collect(Collectors.toMap(
                        PostCategory::getId,          // Khóa là id
                        category -> category,
                        (existing, replacement) -> existing // Giữ giá trị cũ nếu bị trùng
                ));
        if (Objects.nonNull(post)) {
            List<Long> categoryIds = Arrays.stream(post.getCategoryIds().split(","))
                    .map(Long::parseLong)  // Chuyển đổi từng phần tử thành Long
                    .collect(Collectors.toList());
            List<Post> posts = postRepository.findAll();
            List<Post> filteredPosts = new ArrayList<>();

            // Lọc các bài viết có chứa ít nhất một categoryId từ categoryIds
            filterPostSuggest(post, posts, filteredPosts, categoryIds, categoryMap);
            mappingAuthors(filteredPosts);

            return filteredPosts.subList(0, Math.min(filteredPosts.size(), 10));
        } else {
            return new ArrayList<>();
        }
    }

    private void filterPostSuggest(Post post, List<Post> posts, List<Post> filteredPosts, List<Long> categoryIds, Map<Long, PostCategory> categoryMap) {
        for (Post postCheck : posts) {
            String[] postCategoryIds = postCheck.getCategoryIds().split(",");
            for (String postCategoryId : postCategoryIds) {
                if (categoryIds.contains(Long.parseLong(postCategoryId)) && !Objects.equals(post.getId(), postCheck.getId())) {
                    String titleUrl = postCheck.getTitle().replaceAll(" ", "-").toLowerCase();
                    postCheck.setTitleUrl(titleUrl);
                    // Set Category
                    List<PostCategory> categoriesAdd = new ArrayList<>();
                    for (String categoryIdAdd : postCategoryIds) {
                        PostCategory postCategory = categoryMap.get(Long.parseLong(categoryIdAdd));
                        if (Objects.nonNull(postCategory)) {
                            categoriesAdd.add(postCategory);
                        }
                    }
                    postCheck.setCategories(categoriesAdd);
                    filteredPosts.add(postCheck);
                    break;  // Nếu tìm thấy một categoryId khớp thì không cần kiểm tra tiếp
                }
            }
        }
    }

    private void mappingAuthors(List<Post> filteredPosts) {
        Set<Long> authorIds = filteredPosts.stream()
                .map(Post::getAuthorId)       // Lấy giá trị authorId từ mỗi đối tượng Post
                .filter(Objects::nonNull)     // Loại bỏ các giá trị null (nếu có)
                .collect(Collectors.toSet()); // Chuyển kết quả thành Set

        List<User> authors = userRepository.findAuthorByIdIn(authorIds);
        Map<Long, User> authorMap = authors.stream()
                .collect(Collectors.toMap(
                        User::getId,          // Khóa là id
                        user -> user,         // Giá trị là User
                        (existing, replacement) -> existing // Giữ giá trị cũ nếu bị trùng
                ));

        for (Post postCheck : filteredPosts) {
            User author = authorMap.get(postCheck.getAuthorId());
            postCheck.setAuthor(author);
        }
    }

    public List<Post> getAllPosts() {
        List<Post> posts = postRepository.findAll();
        for (Post post : posts) {
            post.setTitleUrl(post.getTitle().replaceAll(" ", "-").toLowerCase());
        }
        return postRepository.findAll();
    }
}
