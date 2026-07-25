package com.github.mangila.library.grpc;

import com.github.mangila.library.application.OpenLibraryService;
import com.github.mangila.library.grpc.generated.v1.OpenLibraryRpcDto;
import com.github.mangila.library.shared.DatasetType;
import com.github.mangila.library.shared.validation.OpenLibraryId;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Struct;
import com.google.protobuf.util.JsonFormat;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OpenLibraryGrpcService {

  private final OpenLibraryService openLibraryService;

  public OpenLibraryGrpcService(OpenLibraryService openLibraryService) {
    this.openLibraryService = openLibraryService;
  }

  public OpenLibraryRpcDto findByIdOrThrow(@OpenLibraryId String id) {
    final DatasetType type = DatasetType.fromId(id);
    return openLibraryService
        .findByIdOptional(type, id)
        .map(json -> {
          final Struct.Builder struct = Struct.newBuilder();
          try {
            JsonFormat.parser().ignoringUnknownFields().merge(json, struct);
          } catch (InvalidProtocolBufferException e) {
            Log.error("ERR", e);
            throw GrpcProblemUtil.internal("Error parsing JSON");
          }
          return struct.build();
        })
        .map(struct -> OpenLibraryRpcDto.newBuilder().setJson(struct).build())
        .orElseThrow(() -> GrpcProblemUtil.notFound("Record not found with id: %s".formatted(id)));
  }
}
