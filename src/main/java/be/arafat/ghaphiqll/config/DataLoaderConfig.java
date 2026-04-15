package be.arafat.ghaphiqll.config;

import be.arafat.ghaphiqll.loaders.GenericBatchLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.BatchLoaderRegistry;
import org.springframework.graphql.execution.DefaultBatchLoaderRegistry;

import java.util.List;

@Configuration
public class DataLoaderConfig {

    @Autowired
    public void registerLoaders(BatchLoaderRegistry registry, List<GenericBatchLoader<?, ?>> loaders) {
        loaders.forEach(loader -> loader.register(registry));
    }
}
