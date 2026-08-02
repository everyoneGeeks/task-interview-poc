package com.poc.taskpoc.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

@Configuration
public class JpaConfig {

        private static final Logger log = LoggerFactory.getLogger(JpaConfig.class);

        @Bean
        public static BeanPostProcessor entityManagerFactoryBeanPostProcessor() {

                return new BeanPostProcessor() {

                        @Override
                        public Object postProcessBeforeInitialization(
                                        Object bean,
                                        String beanName) throws BeansException {

                                if (bean instanceof LocalContainerEntityManagerFactoryBean) {

                                        LocalContainerEntityManagerFactoryBean factoryBean = (LocalContainerEntityManagerFactoryBean) bean;

                                        log.info(
                                                        " beanName {}",
                                                        beanName);

                                        factoryBean.setPersistenceUnitPostProcessors(
                                                        persistenceUnitInfo -> {

                                                                log.info(
                                                                                "Persistence : {}",
                                                                                persistenceUnitInfo
                                                                                                .getPersistenceUnitName());

                                                                persistenceUnitInfo.addManagedClassName(
                                                                                "com.poc.taskpoc.entity.Company");

                                                        });
                                }

                                return bean;
                        }
                };
        }
}
