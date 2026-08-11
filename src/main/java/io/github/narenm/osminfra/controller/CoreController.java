package io.github.narenm.osminfra.controller;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CoreController {


    @PostMapping("/private-room")
    public String getPrivateRoom(){
        return "room-url";
    }

}
