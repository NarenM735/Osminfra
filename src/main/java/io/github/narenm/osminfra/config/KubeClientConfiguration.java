package io.github.narenm.osminfra.config;


import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class KubeClientConfiguration {



    @Bean
    public KubernetesClient kubernetesClient(){
        return new KubernetesClientBuilder().build();
    }



}

