package traistorm.aoedeblogbe.sql;

public class SQLVisit {
    public static final String GET_VISIT_BY_COUNTRY =
            "SELECT country, date, COUNT(*) AS visitCount \n" +
                    "from visit \n" +
                    "WHERE (:date is NULL or date = :date) \n" +
                    "group by country, date";

    public static final String GET_VISIT_COUNT_DATE =
            "Select date, count(*) as visitCount \n" +
                    "from visit \n" +
                    "group by date \n" +
                    "order by STR_TO_DATE(date, '%d/%m/%Y') DESC";
}
