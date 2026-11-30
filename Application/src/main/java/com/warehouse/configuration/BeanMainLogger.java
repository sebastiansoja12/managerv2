package com.warehouse.configuration;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class BeanMainLogger implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BeanMainLogger.class);

    private final ApplicationContext applicationContext;

    public BeanMainLogger(final ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(final String... args) {
        log.info("Application: {} starting", applicationContext.getApplicationName());
        final String[] beanNames = applicationContext.getBeanDefinitionNames();
        Arrays.stream(beanNames).forEach(beanName -> log.info("Bean initialized: {}", beanName));
        log.info("Successfully initialized {} beans", applicationContext.getBeanDefinitionCount());
    }
}

