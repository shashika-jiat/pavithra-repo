package lk.jiat.slsmartfashion.config;

import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.server.ResourceConfig;


public class AppConfig extends ResourceConfig {
    public AppConfig() {
        packages("lk.jiat.slsmartfashion.controller", "lk.jiat.slsmartfashion.middleware");
        register(MultiPartFeature.class);
    }
}
