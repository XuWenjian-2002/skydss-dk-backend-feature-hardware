package com.skydss.dataaccess.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class BeanPrinter implements CommandLineRunner {

    @Autowired
    private ApplicationContext context;

    @Override
    public void run(String... args) throws Exception {
        String[] beanNames = context.getBeanDefinitionNames();
        System.out.println("List of all beans in the application context:");
        for (String beanName : beanNames) {
            Object bean = context.getBean(beanName);
            System.out.println("Bean name: " + beanName + ", Bean type: " + bean.getClass().getName());
        }
    }
}