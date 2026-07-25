package com.github.mangila.library.grpc;

import com.github.mangila.library.shared.MdcManager;
import com.github.mangila.library.shared.UuidProvider;
import io.grpc.ForwardingServerCall;
import io.grpc.ForwardingServerCallListener;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.quarkus.grpc.GlobalInterceptor;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

@ApplicationScoped
@GlobalInterceptor
public class GrpcInterceptor implements ServerInterceptor {

  private static final Metadata.Key<String> CORRELATION_ID_HEADER =
      Metadata.Key.of(MdcManager.CORRELATION_ID_HEADER_KEY, Metadata.ASCII_STRING_MARSHALLER);

  private final UuidProvider uuidProvider;

  public GrpcInterceptor(UuidProvider uuidProvider) {
    this.uuidProvider = uuidProvider;
  }

  @Override
  public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
      ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
    final UUID correlationId = uuidProvider.generate();
    MdcManager.setCorrelationId(correlationId);
    final var tracedCall =
        new ForwardingServerCall.SimpleForwardingServerCall<>(call) {
          @Override
          public void sendHeaders(Metadata responseHeaders) {
            final String correlationId = MdcManager.getCorrelationId();
            responseHeaders.put(CORRELATION_ID_HEADER, correlationId);
            super.sendHeaders(responseHeaders);
          }
        };
    final var listener = next.startCall(tracedCall, headers);
    return new ForwardingServerCallListener.SimpleForwardingServerCallListener<>(listener) {
      @Override
      public void onCancel() {
        try {
          super.onCancel();
        } finally {
          MdcManager.removeCorrelationId();
        }
      }

      @Override
      public void onComplete() {
        try {
          super.onComplete();
        } finally {
          MdcManager.removeCorrelationId();
        }
      }
    };
  }
}
