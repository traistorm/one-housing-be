package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.TwitchChanel;
import traistorm.aoedeblogbe.core.CustomJpaRepository;

@Repository
public interface TwitchChanelRepository extends CustomJpaRepository<TwitchChanel, Long> {

}
