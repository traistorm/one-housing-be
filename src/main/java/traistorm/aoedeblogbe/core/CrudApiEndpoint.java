package traistorm.aoedeblogbe.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import traistorm.aoedeblogbe.security.SecurityUtils;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class CrudApiEndpoint<T extends AbstractEntity, ID extends Serializable> {

    private static Logger logger = LoggerFactory.getLogger(CrudApiEndpoint.class);

    protected CrudService<T,ID> service;

    protected String baseUrl;

    public CrudApiEndpoint(CrudService service) {
        this.service = service;
    }

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<T>> list(Pageable pageable) {
        Page<T> page = service.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(page,baseUrl);
        return new ResponseEntity<>(page.getContent(),headers, HttpStatus.OK);
    }

    @RequestMapping(method = RequestMethod.POST)
    public T create(@RequestBody T entity) {
        logger.info("Call Create API by {}", SecurityUtils.getCurrentUserLogin());
        return service.create(entity);
    }

    @RequestMapping(value = "{id}", method = RequestMethod.PUT)
    public T update(@PathVariable(value = "id") ID id, @RequestBody T entity) {
        logger.info("Call Update API by {}", SecurityUtils.getCurrentUserLogin());
        return service.update(id,entity);
    }

    @RequestMapping(value = "{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable(value = "id") ID id) throws Exception {
        logger.info("Call delete API by {}", SecurityUtils.getCurrentUserLogin());
        service.deleteById(id);
        logger.info("Finish delete API by {}", SecurityUtils.getCurrentUserLogin());
    }

    @RequestMapping(value = "{id}", method = RequestMethod.GET)
    public T get(@PathVariable(value = "id") ID id) {
        return service.get(id);
    }

    @RequestMapping(path="/batch-delete", method = RequestMethod.POST)
    public Set<ID> batch_delete(@RequestBody Set<ID> listIDs) {
        logger.info("Call batch delete API by {}", SecurityUtils.getCurrentUserLogin());
        Set<ID> fail = new HashSet<>();
        for(ID id : listIDs) {
            try {
                service.deleteById(id);
            } catch (Exception e) {
                logger.debug("Cannot delete object with id #{}, baseUrl: {}",id,this.baseUrl);
                fail.add(id);
                e.printStackTrace();
            }
        }
        return fail;
    }

    @RequestMapping(path="/activate", method = RequestMethod.GET)
    public void activate(@RequestParam("id") ID id) {
        service.activate(id);
    }

    @RequestMapping(path="/deactivate", method = RequestMethod.GET)
    public void deactivate(@RequestParam("id") ID id) {
        service.deactivate(id);
    }
}
