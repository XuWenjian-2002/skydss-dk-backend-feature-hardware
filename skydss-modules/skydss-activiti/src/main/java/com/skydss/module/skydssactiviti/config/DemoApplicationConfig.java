package com.skydss.module.skydssactiviti.config;

import com.skydss.module.skydssactiviti.flightmanage.service.ActivitiUserDetailsManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 设置用户和角色
 */
//@Log(title = "DemoApplicationConfig")
@Configuration
public class DemoApplicationConfig {

    /**
     * 添加Security的用户
     * @return
     */
//    @Bean
//    public UserDetailsService myUserDetailsService(){
////        把用户存储在内存中
//        InMemoryUserDetailsManager inMemoryUserDetailsManager = new InMemoryUserDetailsManager();
////        构造用户的信息
//        String[][] usersGroupAndRoles= {
//                {"jack","password","ROLE_ACTIVITI_USER","GROUP_activitiTeam"},
//                {"rose","password","ROLE_ACTIVITI_USER","GROUP_activitiTeam"},
//                {"tom","password","ROLE_ACTIVITI_USER","GROUP_activitiTeam"},
//                {"jerry","password","ROLE_ACTIVITI_USER","GROUP_activitiTeam"},
//                {"other","password","ROLE_ACTIVITI_USER","GROUP_otherTeam"},
//                {"system","password","ROLE_ACTIVITI_USER"},
//                {"admin","password","ROLE_ACTIVITI_ADMIN"}
//        };
//
//        for (String[] users : usersGroupAndRoles) {
////            用户的角色和组
//            List<String> authStrList = Arrays.asList(Arrays.copyOfRange(users, 2, users.length));
//
//            System.out.println("> Registering new user: {} with the following Authorities[{}]"+users[0]+authStrList);
//
//            inMemoryUserDetailsManager.createUser(new User(users[0],
//                    passwordEncoder().encode(users[1]),
//                    authStrList.stream().map(str -> new SimpleGrantedAuthority(str)).collect(Collectors.toList())));
//        }
//        return inMemoryUserDetailsManager;
//
//    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService activitiUserDetailsService() {
        return new ActivitiUserDetailsManager();
    }
}
