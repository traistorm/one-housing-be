package traistorm.aoedeblogbe.sql;

public class SQLPost {
    public static final String GET_POST =
            "Select p.id, p.title, p.content, p.description, p.thumbnail_image_url as thumbnailImageUrl, p.thumbnail_image_url_mobile as thumbnailImageUrlMobile, p.created, p.updated, \n" +
                    "p.created_by as createdBy, p.updated_by as updatedBy, p.date_posted as datePosted, p.view_count as viewCount, LOWER(REPLACE(p.title, ' ', '-')) AS titleUrl, \n" +
                    "JSON_ARRAYAGG( \n" +
                    "    JSON_OBJECT( \n" +
                    "        'id', pc.id, \n" +
                    "        'color', pc.color, \n" +
                    "        'name', pc.name)) \n" +
                    "     AS categories, \n" +
                    "JSON_OBJECT( \n" +
                    "    'id', u.id, \n" +
                    "    'fullName', u.full_name, \n" +
                    "    'username', u.username, \n" +
                    "    'bio', u.bio, \n" +
                    "    'avatarUrl', u.avatar_url, \n" +
                    "    'email', u.email) \n" +
                    "    AS author \n" +
                    "From post p \n" +
                    "    JOIN \n" +
                    "        post_category pc ON FIND_IN_SET(pc.id, p.category_ids) \n" +
                    "JOIN \n" +
                    "    user u ON p.author_id = u.id \n" +
                    "WHERE (:title IS NULL OR p.title LIKE :title) AND (:categoryIds is NULL OR (FIND_IN_SET(:categoryIds, p.category_ids) > 0)) \n" +
                    "Group by p.id";

    public static final String GET_POST_BY_TITLE =
            "Select p.id, p.title, p.content, p.view_count as viewCount, p.description, p.thumbnail_image_url as thumbnailImageUrl, p.thumbnail_image_url_mobile as thumbnailImageUrlMobile, p.created, p.updated, \n" +
                    "p.created_by as createdBy, p.updated_by as updatedBy, p.date_posted as datePosted, p.reading_time_minute as readingTimeMinute, LOWER(REPLACE(p.title, ' ', '-')) AS titleUrl, \n" +
                    "JSON_ARRAYAGG( \n" +
                    "    JSON_OBJECT( \n" +
                    "        'id', pc.id, \n" +
                    "        'value', pc.id, \n" +
                    "        'color', pc.color, \n" +
                    "        'name', pc.name)) \n" +
                    "     AS categories, \n" +
                    "JSON_OBJECT( \n" +
                    "    'id', u.id, \n" +
                    "    'fullName', u.full_name, \n" +
                    "    'username', u.username, \n" +
                    "    'bio', u.bio, \n" +
                    "    'avatarUrl', u.avatar_url, \n" +
                    "    'email', u.email) \n" +
                    "    AS author \n" +
                    "From post p \n" +
                    "JOIN \n" +
                    "    post_category pc ON FIND_IN_SET(pc.id, p.category_ids) \n" +
                    "JOIN \n" +
                    "    user u ON p.author_id = u.id \n" +
                    "Where p.title Like :title \n" +
                    "Group by p.id";

    public static final String GET_CATEGORY_COMBOBOX =
            "Select pc.id, pc.name, pc.id as value, pc.name as label, pc.color \n" +
                    "From post_category pc";
}
