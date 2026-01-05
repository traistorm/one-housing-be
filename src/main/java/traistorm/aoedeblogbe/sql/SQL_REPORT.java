package traistorm.aoedeblogbe.sql;

public class SQL_REPORT {
    public static final String GET_REPORT_Data_COUNT = "SELECT \n" +
            "    r.type, \n" +
            "    r.parent_id as parentId, \n" +
            "    COUNT(*) AS reportCount, \n" +
            "    COALESCE(c.content, p.title) AS relatedName \n" +
            "FROM report r \n" +
            "LEFT JOIN comment c ON r.type = 1 AND r.parent_id = c.id \n" +
            "LEFT JOIN post p ON r.type = 0 AND r.parent_id = p.id \n" +
            "GROUP BY r.type, r.parent_id, relatedName;";
}
