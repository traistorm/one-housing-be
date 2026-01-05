package traistorm.aoedeblogbe.sql;

public class SQLComment {
    public static final String GET_POST_COMMENTS =
            "Select c.id, c.post_id, c.content, c.user_id, u.full_name as fullName, u.avatar_url as avatarUrl, c.created, c.updated \n" +
                    "From comment c \n" +
                    "LEFT JOIN user u ON c.user_id = u.id \n" +
                    "WHERE c.post_id = :postId";
}
