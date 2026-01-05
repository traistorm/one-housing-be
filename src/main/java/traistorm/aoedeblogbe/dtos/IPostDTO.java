package traistorm.aoedeblogbe.dtos;

public interface IPostDTO {
    Long getId();

    String getContent();

    String getTitle();

    String getDescription();

    String getCreatedBy();

    String getUpdatedBy();

    Long getCreated();

    Long getUpdated();

    String getThumbnailImageUrl();

    String getThumbnailImageUrlMobile();

    String getCategories();

    String getTitleUrl();

    Integer getReadingTimeMinute();

    String getAuthor();

    Integer getViewCount();

    Long getDatePosted();
}
