package com.github.mangila.library.grpc;

import com.github.mangila.library.grpc.generated.v1.FindByIdRequest;
import com.github.mangila.library.grpc.generated.v1.OpenLibraryGrpc;
import com.github.mangila.library.grpc.generated.v1.OpenLibraryRpcDto;
import io.quarkus.grpc.GrpcService;
import io.smallrye.common.annotation.RunOnVirtualThread;
import io.smallrye.mutiny.Uni;

@GrpcService
public class OpenLibraryGrpcResource implements OpenLibraryGrpc {

  private final OpenLibraryGrpcService grpcService;

  public OpenLibraryGrpcResource(OpenLibraryGrpcService grpcService) {
    this.grpcService = grpcService;
  }

  @Override
  @RunOnVirtualThread
  public Uni<OpenLibraryRpcDto> findById(FindByIdRequest request) {
    return Uni.createFrom()
        .item(() -> grpcService.findByIdOrThrow(request.getId()))
        .onFailure()
        .transform(GrpcProblemUtil::transformOnFailure);
  }
}
