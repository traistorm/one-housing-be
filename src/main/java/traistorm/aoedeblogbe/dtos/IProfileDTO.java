package traistorm.aoedeblogbe.dtos;

public interface IProfileDTO {
    Long getId();

    String getUsername();

    String getAvatarUrl();

    String getEmail();

    String getFullName();

    String getCreated();

    String getDescription();

    Long getIsFriend(); // -1: User views their own Profile, 0: Not friend, 1: Friend, 2: User sent request to Profile User, 3: Profile User sent request to User

    String getStory();

    String getDateOfBirth();

    Long getActive();

    Integer getNumberFriends();

    Integer getNumberFollowers();

    Integer getNumberPosts();

    Integer getFollowStatus();

    Integer getIsUserLoginProfile();

    Long getUserId();

    String getFrom();

    String getLive();

    String getBio();
}
