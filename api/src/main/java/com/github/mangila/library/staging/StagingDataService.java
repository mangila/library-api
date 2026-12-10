package com.github.mangila.library.staging;

import com.github.mangila.library.integration.huggingface.SplitType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import java.io.*;
import java.util.List;
import java.util.stream.Stream;

@ApplicationScoped
public class StagingDataService {

  private final StagingRepository stagingRepository;

  public StagingDataService(StagingRepository stagingRepository) {
    this.stagingRepository = stagingRepository;
  }

  public List<StagingEntity> claimStagedBatch(SplitType split, int limit) {
    return stagingRepository
        .find("processed = ?1 and type = ?2 order by id", false, split.getType())
        .withLock(LockModeType.PESSIMISTIC_WRITE)
        .withHint("jakarta.persistence.lock.timeout", -2)
        .range(0, limit - 1)
        .list();
  }

  public long copyToPostgres(InputStream stream) {
    return stagingRepository.copyToPostgres(stream);
  }

  public long deleteAllByProcessed(boolean processed) {
    return stagingRepository.delete("processed = ?1", processed);
  }

  public void markAsProcessed(List<String> ids) {
    stagingRepository.update("processed = true WHERE id IN (?1)", ids);
  }

  public Stream<StagingEntity> streamProcessedAndType(boolean processed, SplitType split) {
    return stagingRepository
        .find("processed = ?1 and type = ?2", processed, split.getType())
        .stream();
  }
}
