package traistorm.aoedeblogbe.blogs.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import traistorm.aoedeblogbe.core.AbstractEntity;
import traistorm.aoedeblogbe.masterdata.models.User;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "post")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Post extends AbstractEntity {
    String title; // Tieu de bai viet

    String shortTitle; // Title rut gon

    String content; // Noi dung bai viet

    String categoryIds; // Id các thuộc tính của bài viết

    String thumbnailImageUrl; // Url ảnh thumbnail

    String thumbnailImageUrlMobile; // Url ảnh thumbnail cho mobile

    String description; // Mo ta cua bai viet

    Integer readingTimeMinute; // Thoi gian doc

    Long authorId; // Id tac gia bai viet

    Integer viewCount; // Luot xem

    Long datePosted; // Ngay tao post

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    String titleUrl;

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    User author;

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    List<PostCategory> categories;

    BigDecimal priority; // Do uu tien
}
