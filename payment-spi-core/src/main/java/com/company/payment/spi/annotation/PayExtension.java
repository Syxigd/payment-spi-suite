package com.company.payment.spi.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PayExtension {

    String name();

    String channel();

    String scene() default "";

    String bizType() default "";

    int order() default 0;

    boolean defaultExtension() default false;
}
