package io.hypersistence.utils.spring.repo.slice;

import io.hypersistence.utils.spring.config.AbstractSpringDataJPAConfiguration;
import io.hypersistence.utils.spring.domain.Post;
import io.hypersistence.utils.spring.repository.BaseJpaRepositoryImpl;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.Properties;

@ComponentScan(basePackages = {"io.hypersistence.utils.spring.repo.slice"})
@EnableJpaRepositories(
    value = "io.hypersistence.utils.spring.repo.slice",
    repositoryBaseClass = BaseJpaRepositoryImpl.class
)
public class SpringDataJPASlicingConfiguration extends AbstractSpringDataJPAConfiguration {

    @Override
    protected String packageToScan() {
        return Post.class.getPackage().getName();
    }

    @Override
    protected void additionalProperties(Properties properties) {
        properties.put("hibernate.jdbc.batch_size", "100");
        properties.put("hibernate.order_inserts", "true");
    }
}
