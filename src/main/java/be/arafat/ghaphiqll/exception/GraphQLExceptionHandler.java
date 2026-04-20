package be.arafat.ghaphiqll.exception;

import graphql.ErrorType;
import graphql.GraphQLError;
import graphql.schema.DataFetchingEnvironment;
import org.jspecify.annotations.Nullable;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;

@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected @Nullable GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        System.out.println("Handling exception: " + ex.getClass().getSimpleName() + " with message: " + ex.getMessage());
        if (ex instanceof UserNotFoundException || ex instanceof InvalidChampException) {
            return GraphQLError.newError()
                    .message(ex.getMessage())
                    .errorType(ErrorType.DataFetchingException)
                    .path(env.getExecutionStepInfo().getPath())
                    .build();
        }

        if (ex instanceof InvalidChampException) {
            return GraphQLError.newError()
                    .message(ex.getMessage())
                    .errorType(ErrorType.ValidationError)
                    .path(env.getExecutionStepInfo().getPath())
                    .build();
        }
        return GraphQLError.newError()
                .message("An unexpected error occurred: " + ex.getMessage())
                .errorType(ErrorType.DataFetchingException)
                .path(env.getExecutionStepInfo().getPath())
                .build();
    }
}
