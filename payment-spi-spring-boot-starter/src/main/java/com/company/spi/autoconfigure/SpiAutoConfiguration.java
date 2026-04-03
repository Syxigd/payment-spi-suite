package com.company.spi.autoconfigure;

import com.company.spi.annotation.Extension;
import com.company.spi.factory.DefaultExtensionFactory;
import com.company.spi.factory.ExtensionFactory;
import com.company.spi.loader.ExtensionLoader;
import com.company.spi.spring.SpringBeanExtensionFactory;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class SpiAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ExtensionFactory extensionFactory(ListableBeanFactory beanFactory) {
        return new SpringBeanExtensionFactory(beanFactory, new DefaultExtensionFactory());
    }

    @Bean
    @ConditionalOnMissingBean
    public ExtensionLoader extensionLoader(ExtensionFactory extensionFactory) {
        return new ExtensionLoader(extensionFactory);
    }
}
