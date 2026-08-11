package io.github.narenm.osminfra.service;

import io.fabric8.kubernetes.api.model.IntOrString;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.ServiceBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class GameServerAllocator {
    private final KubernetesClient client;

    public GameServerAllocator(KubernetesClient kubernetesClient){
        this.client=kubernetesClient;
    }

    public String allocatePrivateServer(){
        String namespace = "default";
        List<Pod> pods = client.pods()
                .inNamespace(namespace)
                .withLabel("status", "available")
                .list()
                .getItems();

        if (pods.isEmpty()) {
            throw new RuntimeException("No available game server pods found!");
        }

        Pod pod = pods.get(0);
        String podName = pod.getMetadata().getName();

        System.out.println(podName);
        // 3. Update its label to mark as allocated
        client.pods()
                .inNamespace(namespace)
                .withName(podName)
                .patch("{\"metadata\":{\"labels\":{\"status\":\"allocated\"}}}");


        String svcName = podName + "-svc";
        io.fabric8.kubernetes.api.model.Service svc = client.services().inNamespace(namespace).withName(svcName).get();

        if (svc == null) {
            System.out.println("creating service");
            svc = new ServiceBuilder()
                    .withNewMetadata()
                    .withName(svcName)
                    .endMetadata()
                    .withNewSpec()
                    .withType("NodePort")
                    .withSelector(Map.of("statefulset.kubernetes.io/pod-name", podName))
                    .addNewPort()
                    .withPort(8080)
                    .withTargetPort(new IntOrString(8080))
                    .withNodePort(null)
                    .endPort()
                    .endSpec()
                    .build();

            svc = client.services().inNamespace(namespace).create(svc);
        }

        Integer nodePort = svc.getSpec().getPorts().get(0).getNodePort();


        return nodePort+"";
    }
}
