package com.warehouse.organisationstructure.operator.domain.registry;

import com.warehouse.organisationstructure.operator.application.service.OperatorService;
import com.warehouse.organisationstructure.operatorconfiguration.domain.service.OperatorConfigurationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.stereotype.Component;

@Component("organisationstructure.domainContext")
public final class DomainContext implements ApplicationEventPublisherAware, ApplicationContextAware {

    private static final Logger log = LoggerFactory.getLogger(DomainContext.class);

    private static volatile ApplicationEventPublisher eventPublisher;

    private static ApplicationContext context;

    public static synchronized ApplicationEventPublisher eventPublisher() {
        return eventPublisher;
    }

    public static synchronized OperatorService operatorService() {
        return context.getBean(OperatorService.class);
    }

    public static synchronized OperatorConfigurationService operatorConfigurationService() {
        return context.getBean(OperatorConfigurationService.class);
    }

    @Override
    public void setApplicationEventPublisher(final ApplicationEventPublisher applicationEventPublisher) {
        if (DomainContext.eventPublisher == null) {
            synchronized (DomainContext.class) {
                if (DomainContext.eventPublisher == null) {
                    DomainContext.eventPublisher = applicationEventPublisher;
                    log.info("ApplicationEventPublisher initialized in OrganisationStructure DomainContext");
                }
            }
        }
    }

    public static <T> void publish(final T event) {
        final ApplicationEventPublisher publisher = DomainContext.eventPublisher;
        if (publisher == null) {
            throw new IllegalStateException("ApplicationEventPublisher not initialized yet");
        }

        log.info("Publishing event of type: {}", event.getClass().getSimpleName());
        publisher.publishEvent(event);
    }

    @Override
    public void setApplicationContext(final ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }
}
