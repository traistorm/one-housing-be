package traistorm.aoedeblogbe.sql;

public class SQL_USER {
    public static final String GET_PROFILE =
            "Select u.id, u1.id as userId, u.username, u.avatar_url as avatarUrl, u.full_name as fullName, u.created, \n" +
                    "    u.description, u.story, u.date_of_birth as dateOfBirth, u.email, u.from, u.live, u.bio, \n" +
                    "    CASE WHEN :userId = :profileId \n " +
                    "        THEN 1 " +
                    "        ELSE 0 " +
                    "        END AS isUserLoginProfile, " +
                    "    CASE \n" +
                    "        WHEN u.last_active >= :currentTime \n" +
                    "        THEN true \n" +
                    "        ELSE false \n" +
                    "    END AS active \n" +
                    "    From user u \n " +
                    "        Left join user u1 ON u1.id = :userId \n " +
                    "    where u.id = :profileId";

    public static final String GET_PROFILE_BY_USERNAME =
            "Select u.id, u1.id as userId, u.username, u.avatar_url as avatarUrl, u.full_name as fullName, u.created, \n" +
                    "    u.description, u.story, u.date_of_birth as dateOfBirth, u.email, u.from, u.live, u.bio, \n" +
                    "    CASE WHEN :userId = u.id \n " +
                    "        THEN 1 " +
                    "        ELSE 0 " +
                    "        END AS isUserLoginProfile, " +
                    "    CASE \n" +
                    "        WHEN u.last_active >= :currentTime \n" +
                    "        THEN true \n" +
                    "        ELSE false \n" +
                    "    END AS active \n" +
                    "    From user u \n " +
                    "        Left join user u1 ON u1.id = :userId \n " +
                    "    where u.username = :username";

    public static final String GET_PROFILE_FROM_GUESS =
            "Select u.id, u.username, u.avatar_url as avatarUrl, u.full_name as fullName, u.created, \n" +
                    "    u.description, u.story, u.date_of_birth as dateOfBirth, u.email, u.from, u.live, u.bio \n" +
                    "    From user u \n " +
                    "    where u.id = :profileId";

    public static final String GET_PROFILE_BY_USERNAME_FROM_GUESS =
            "Select u.id, u.username, u.avatar_url as avatarUrl, u.full_name as fullName, u.created, \n" +
                    "    u.description, u.story, u.date_of_birth as dateOfBirth, u.email, u.from, u.live, u.bio \n" +
                    "    From user u \n " +
                    "    where u.username = :username";
}
