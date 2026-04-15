package be.arafat.ghaphiqll.loaders;

import org.springframework.graphql.execution.BatchLoaderRegistry;

public interface GenericBatchLoader<K, V> {
    String getName();
    Class<K> getKeyType();
    Class<V> getValueType();
    void register(BatchLoaderRegistry registry);
}
