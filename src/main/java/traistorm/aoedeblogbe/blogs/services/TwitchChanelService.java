package traistorm.aoedeblogbe.blogs.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.blogs.models.TwitchChanel;
import traistorm.aoedeblogbe.blogs.repositories.TwitchChanelRepository;

import java.util.List;

@Service
public class TwitchChanelService {
    private TwitchChanelRepository twitchChanelRepository;

    @Autowired
    public TwitchChanelService(TwitchChanelRepository twitchChanelRepository) {
        this.twitchChanelRepository = twitchChanelRepository;
    }

    public List<TwitchChanel> findAll() {
        return twitchChanelRepository.findAll();
    }
}
