package traistorm.aoedeblogbe.dtos;

public interface IComment {
    Long getId();

    String getContent();

    String getAvatarUrl();

    Long getCreated();

    Long getUpdated();

    String getFullName();


}
