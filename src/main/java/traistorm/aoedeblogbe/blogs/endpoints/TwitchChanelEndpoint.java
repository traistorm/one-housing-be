package traistorm.aoedeblogbe.blogs.endpoints;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import traistorm.aoedeblogbe.blogs.models.TwitchChanel;
import traistorm.aoedeblogbe.blogs.services.TwitchChanelService;

import java.util.List;

@RestController
@RequestMapping("/api/twitch-chanel")
public class TwitchChanelEndpoint {
    private TwitchChanelService twitchChanelService;

    @Autowired
    public TwitchChanelEndpoint(TwitchChanelService twitchChanelService) {
        this.twitchChanelService = twitchChanelService;
    }

    @GetMapping("/get-all-twitch-chanel")
    public List<TwitchChanel> findAll() {
        return twitchChanelService.findAll();
    }
}
