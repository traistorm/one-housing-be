package traistorm.aoedeblogbe.blogs.models;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "twitch_chanel")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TwitchChanel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String displayName;

    Integer isLive; // 0: No live, 1: Live

    BigDecimal lastLiveTime;

    String login; // Username to login

    BigDecimal userId;

    String profileImageUrl;

    public String getTwitchUrl() {
        return "https://www.twitch.tv/" + this.login;
    }
}
