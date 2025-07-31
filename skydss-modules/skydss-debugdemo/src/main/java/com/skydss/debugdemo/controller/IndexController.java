package com.skydss.debugdemo.controller;


import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/index")
public class IndexController {

    @Autowired
    private MqttPublisher mqttPublisher;

    @GetMapping("/hello")
    public String hello(){

        return "Hello World!";
    }

}
