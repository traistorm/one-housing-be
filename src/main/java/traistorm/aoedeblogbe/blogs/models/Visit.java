package traistorm.aoedeblogbe.blogs.models;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import traistorm.aoedeblogbe.core.AbstractEntity;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "visit")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Visit extends AbstractEntity {
    String date; // Ngay tinh luong truy cap (dd/MM/yyyy)

    String ip; // Dia chi IP truy cap

    String country; // Quoc gia cua IP

    String userAgent; // Lay tu request
}
