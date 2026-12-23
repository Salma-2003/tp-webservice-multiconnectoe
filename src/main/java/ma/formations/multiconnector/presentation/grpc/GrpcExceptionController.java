package ma.formations.multiconnector.presentation.grpc;

import io.grpc.Status;
import ma.formations.multiconnector.service.exception.BusinessException;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

@GrpcAdvice
public class GrpcExceptionController {

    @GrpcExceptionHandler(BusinessException.class)
    public Status handleBusinessException(BusinessException ex) {
        return Status.INVALID_ARGUMENT.withDescription(ex.getMessage()).withCause(ex);
    }
}
