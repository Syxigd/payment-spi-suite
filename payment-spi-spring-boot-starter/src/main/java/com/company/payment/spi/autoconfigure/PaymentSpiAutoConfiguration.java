package com.company.payment.spi.autoconfigure;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.callback.CallbackIdempotencyStore;
import com.company.payment.spi.callback.InMemoryCallbackIdempotencyStore;
import com.company.payment.spi.callback.NoopCallbackIdempotencyStore;
import com.company.payment.spi.capability.CallbackVerifier;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.capability.QueryService;
import com.company.payment.spi.capability.RefundService;
import com.company.payment.spi.factory.DefaultExtensionFactory;
import com.company.payment.spi.factory.ExtensionFactory;
import com.company.payment.spi.loader.ExtensionLoader;
import com.company.payment.spi.model.ExtensionDescriptor;
import com.company.payment.spi.payment.PaymentFacade;
import com.company.payment.spi.payment.PaymentRouter;
import com.company.payment.spi.registry.ExtensionRegistry;
import com.company.payment.spi.spring.SpringBeanExtensionFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@AutoConfiguration
@EnableConfigurationProperties(PaymentSpiProperties.class)
public class PaymentSpiAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ExtensionFactory paymentExtensionFactory(ListableBeanFactory beanFactory) {
        return new SpringBeanExtensionFactory(beanFactory, new DefaultExtensionFactory());
    }

    @Bean
    @ConditionalOnMissingBean
    public ExtensionLoader paymentExtensionLoader(ExtensionFactory extensionFactory) {
        return new ExtensionLoader(extensionFactory);
    }

    @Bean
    @ConditionalOnMissingBean
    public CallbackIdempotencyStore callbackIdempotencyStore(PaymentSpiProperties properties) {
        if (properties.isEnableCallbackIdempotency()) {
            return new InMemoryCallbackIdempotencyStore();
        }
        return new NoopCallbackIdempotencyStore();
    }

    @Bean
    @ConditionalOnMissingBean(name = "payServiceRegistry")
    public ExtensionRegistry<PayService> payServiceRegistry(ExtensionLoader extensionLoader,
                                                            ListableBeanFactory beanFactory,
                                                            PaymentSpiProperties properties) {
        return createRegistry(PayService.class, extensionLoader, beanFactory, properties);
    }

    @Bean
    @ConditionalOnMissingBean(name = "refundServiceRegistry")
    public ExtensionRegistry<RefundService> refundServiceRegistry(ExtensionLoader extensionLoader,
                                                                  ListableBeanFactory beanFactory,
                                                                  PaymentSpiProperties properties) {
        return createRegistry(RefundService.class, extensionLoader, beanFactory, properties);
    }

    @Bean
    @ConditionalOnMissingBean(name = "queryServiceRegistry")
    public ExtensionRegistry<QueryService> queryServiceRegistry(ExtensionLoader extensionLoader,
                                                                ListableBeanFactory beanFactory,
                                                                PaymentSpiProperties properties) {
        return createRegistry(QueryService.class, extensionLoader, beanFactory, properties);
    }

    @Bean
    @ConditionalOnMissingBean(name = "callbackVerifierRegistry")
    public ExtensionRegistry<CallbackVerifier> callbackVerifierRegistry(ExtensionLoader extensionLoader,
                                                                        ListableBeanFactory beanFactory,
                                                                        PaymentSpiProperties properties) {
        return createRegistry(CallbackVerifier.class, extensionLoader, beanFactory, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public PaymentRouter paymentRouter(ExtensionRegistry<PayService> payServiceRegistry,
                                       ExtensionRegistry<RefundService> refundServiceRegistry,
                                       ExtensionRegistry<QueryService> queryServiceRegistry,
                                       ExtensionRegistry<CallbackVerifier> callbackVerifierRegistry) {
        return new PaymentRouter(payServiceRegistry, refundServiceRegistry, queryServiceRegistry, callbackVerifierRegistry);
    }

    @Bean
    @ConditionalOnMissingBean
    public PaymentFacade paymentFacade(PaymentRouter paymentRouter, CallbackIdempotencyStore callbackIdempotencyStore) {
        return new PaymentFacade(paymentRouter, callbackIdempotencyStore);
    }

    private <T> ExtensionRegistry<T> createRegistry(Class<T> contractType,
                                                    ExtensionLoader extensionLoader,
                                                    ListableBeanFactory beanFactory,
                                                    PaymentSpiProperties properties) {
        LinkedHashMap<Class<? extends T>, T> merged = new LinkedHashMap<>();
        Consumer<Map<Class<? extends T>, T>> merge = source -> source.forEach(merged::put);
        Map<Class<? extends T>, T> serviceLoaderMappings = toMappings(extensionLoader.load(contractType));
        Map<Class<? extends T>, T> springMappings = discoverSpringBeans(contractType, beanFactory);
        if (properties.isPreferSpringBeans()) {
            merge.accept(serviceLoaderMappings);
            merge.accept(springMappings);
        } else {
            merge.accept(springMappings);
            merge.accept(serviceLoaderMappings);
        }
        return new ExtensionRegistry<>(contractType, extensionLoader.loadFromMappings(contractType, merged));
    }

    private <T> Map<Class<? extends T>, T> toMappings(List<ExtensionDescriptor<T>> descriptors) {
        LinkedHashMap<Class<? extends T>, T> mappings = new LinkedHashMap<>();
        for (ExtensionDescriptor<T> descriptor : descriptors) {
            mappings.put(descriptor.implementationType(), descriptor.target());
        }
        return mappings;
    }

    private <T> Map<Class<? extends T>, T> discoverSpringBeans(Class<T> contractType, ListableBeanFactory beanFactory) {
        LinkedHashMap<Class<? extends T>, T> mappings = new LinkedHashMap<>();
        for (String beanName : beanFactory.getBeanNamesForType(contractType, false, false)) {
            PayExtension annotation = beanFactory.findAnnotationOnBean(beanName, PayExtension.class);
            if (annotation == null) {
                continue;
            }
            T bean = beanFactory.getBean(beanName, contractType);
            Class<?> beanType = AopUtils.getTargetClass(bean);
            if (!contractType.isAssignableFrom(beanType)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            Class<? extends T> implementationType = (Class<? extends T>) beanType;
            mappings.put(implementationType, bean);
        }
        return mappings;
    }
}
