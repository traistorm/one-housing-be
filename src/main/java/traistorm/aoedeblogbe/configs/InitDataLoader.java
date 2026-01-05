package traistorm.aoedeblogbe.configs;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import traistorm.aoedeblogbe.core.Common;

import javax.transaction.Transactional;

@Component
public class InitDataLoader implements ApplicationListener<ContextRefreshedEvent> {
    @Override
    @Transactional
    public void onApplicationEvent(ContextRefreshedEvent event) {
        createDirectory();
    }

    private void createDirectory(){
        String resource = System.getProperty("user.dir");
        Common.createDirectory(resource + "/file");
        Common.createDirectory(resource + "/upload");
        Common.createDirectory(resource + "/upload/thumbnail-image");
        Common.createDirectory(resource + "/upload/blogs-images");
        Common.createDirectory(resource + "/mods");
        Common.createDirectory(resource + "/musics");
    }

}
