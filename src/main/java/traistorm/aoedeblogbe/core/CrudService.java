package traistorm.aoedeblogbe.core;

import cz.jirutka.rsql.parser.RSQLParser;
import cz.jirutka.rsql.parser.RSQLParserException;
import cz.jirutka.rsql.parser.ast.Node;
import org.apache.commons.lang3.SerializationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import traistorm.aoedeblogbe.rsql.CustomRsqlVisitor;
import traistorm.aoedeblogbe.security.SecurityUtils;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Transactional
public class CrudService<T extends AbstractEntity, ID extends Serializable> {
    private static Logger logger = LoggerFactory.getLogger(CrudService.class);
    protected CustomJpaRepository<T,ID> repository;

    public T get(ID id) {
        return repository.getOne(id);
    }

    public T simpleGet(ID id) {
        return repository.getOne(id);
    }

    public List<T> findAll() {
        return repository.findAll();
    }

    public Page<T> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
    public T create(T entity) {
//        SecurityUtils.validatePermission(T.getPrivCreate());
        beforeCreate(entity);
        repository.save(entity);
        afterCreate(entity);
        return entity;
    }

    public List<T> create(List<T> entities) {
        if(entities !=null && entities.size() > 0){
            for(T t: entities){
                beforeCreate(t);
            }
            repository.saveAll(entities);
            for(T t: entities){
                afterCreate(t);
            }
        }

        return entities;
    }

    public T update(ID id, T entity) {
        beforeUpdate(entity);
        T old = (T) SerializationUtils.clone(get(id));
        if(entity.getCreated() == null) entity.setCreated(old.getCreated());
        if(entity.getCreatedBy() == null) entity.setCreatedBy(old.getCreatedBy());
        if(old == null) {
            throw new EntityNotFoundException("No entity with id " + id);

        }
        logger.info("Update entity {} {}",this.getClass().getSimpleName(),id);
        repository.save(entity);
        afterUpdate(old,entity);
        return entity;
    }

    public List<T> saveMany(List<T> entities){
        for (T entity : entities){
            beforeCreate(entity);
        }
        repository.saveAll(entities);
        return entities;
    }

    public List<T> updateMany(List<T> entities){
        for (T entity : entities){
            beforeUpdate(entity);
        }
        repository.saveAll(entities);
        return entities;
    }

    public void delete(T entity) throws Exception {
        if(entity.getCreatedBy() !=null && entity.getCreatedBy().equals("system")){
            throw new EntityNotFoundException("Can not remove system object");
        }
        beforeDelete(entity);
        repository.delete(entity);
        afterDelete(entity);
    }

    public void deleteById(ID id) throws Exception {
        T entity = get(id);
        if(Objects.equals(entity.getCreatedBy(), "system")){
            throw new EntityNotFoundException("Can not remove system object");
        }
        delete(entity);
    }

    public Long count() {
        return repository.count();
    }

    public void batchDelete(List<ID> ids) throws Exception {
        for(ID id : ids) {
            deleteById(id);
        }
    }

    public void batchDeleteObjects(List<T> objects) throws Exception {
        Set<ID> ids = (Set<ID>) objects.stream()
                .map(T::getId)
                .collect(Collectors.toSet());
        for(ID id : ids) {
            deleteById(id);
        }
    }

    protected void beforeCreate(T entity) {
//        if(entity.getTenantId() == null){
//            throw new BadRequestAlertException("Non tenant", "userAndPermission", "nonTenant");
//        }
        entity.setCreated(System.currentTimeMillis());
        entity.setUpdated(System.currentTimeMillis());

        if(entity.getCreatedBy() == null) {
            String currentUsername = SecurityUtils.getCurrentUserLogin();
            entity.setCreatedBy(currentUsername);
            entity.setUpdatedBy(currentUsername);
        }
        if(entity.getActive() == null) {
            entity.setActive(1);
        }

    }

    protected void afterCreate(T entity) {

    }

    protected void beforeUpdate(T entity) {
        entity.setUpdated(System.currentTimeMillis());
        //entity.setUpdatedBy(SecurityUtils.getCurrentUserLogin());
        if(entity.getActive() == null) {
            entity.setActive(1);
        }
    }

    protected void afterUpdate(T old, T updated) {

    }

    protected void beforeDelete(T entity) throws Exception {
        if("system".equals(entity.getCreatedBy())) {
            // Can not delete a system object
            throw new Exception("Exception message");
        }
    }

    protected void afterDelete(T entity) throws Exception {

    }

    public void activate(ID id) {
        //SecurityUtils.validatePermission(T.getPrivUpdate());
        T t = repository.getOne(id);
        t.setActive(1);
        update(id, t);
    }

    public void deactivate(ID id) {
        //SecurityUtils.validatePermission(T.getPrivUpdate());
        T t = repository.getOne(id);
        t.setActive(1);
        update(id, t);
    }

    public List<T> search(String query) {
        if(StringUtils.isEmpty(query)){
            return repository.findAll();
        }
        try {
            query = URLDecoder.decode(query, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        Node rootNode = new RSQLParser().parse(query);
        Specification<T> spec = rootNode.accept(new CustomRsqlVisitor<T>());
        return repository.findAll(spec);
    }

    public Page<T> search(String query, Pageable pageable) {
        try {
            query = URLDecoder.decode(query, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return searchByQuery(query, pageable);
    }

    public Page<T> searchByQuery(String query, Pageable pageable){
        logger.info("{} query:{}",this.getClass().getSimpleName(),query);
        if(StringUtils.isEmpty(query)){
            return repository.findAll(pageable);
        }
        try {
            Node rootNode = new RSQLParser().parse(query);
            Specification<T> spec = rootNode.accept(new CustomRsqlVisitor<T>());
            return repository.findAll(spec, pageable);
        } catch(RSQLParserException pe) {
            pe.printStackTrace();
            logger.error("{} SEARCH FAIL: {}",this.getClass().getSimpleName(),query);
            return emptyPage();
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("{} SEARCH FAIL: {}",this.getClass().getSimpleName(),query);
            return emptyPage();
        }
    }

    public Page<T> emptyPage() {
        return new Page<T>() {
            @Override
            public int getTotalPages() {
                return 0;
            }

            @Override
            public long getTotalElements() {
                return 0;
            }

            @Override
            public <U> Page<U> map(Function<? super T, ? extends U> converter) {
                return null;
            }

            @Override
            public int getNumber() {
                return 0;
            }

            @Override
            public int getSize() {
                return 0;
            }

            @Override
            public int getNumberOfElements() {
                return 0;
            }

            @Override
            public List<T> getContent() {
                return null;
            }

            @Override
            public boolean hasContent() {
                return false;
            }

            @Override
            public Sort getSort() {
                return null;
            }

            @Override
            public boolean isFirst() {
                return false;
            }

            @Override
            public boolean isLast() {
                return false;
            }

            @Override
            public boolean hasNext() {
                return false;
            }

            @Override
            public boolean hasPrevious() {
                return false;
            }

            @Override
            public Pageable nextPageable() {
                return null;
            }

            @Override
            public Pageable previousPageable() {
                return null;
            }

            @Override
            public Iterator<T> iterator() {
                return null;
            }
        };
    }

}
