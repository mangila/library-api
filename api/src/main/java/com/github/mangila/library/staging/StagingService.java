package com.github.mangila.library.staging;

import com.github.mangila.library.integration.huggingface.SplitType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Stream;

@ApplicationScoped
@Valid public class StagingService {

  private final StagingDataService stagingDataService;
  private final StagingRouter stagingRouter;

  public StagingService(StagingDataService stagingDataService, StagingRouter stagingRouter) {
    this.stagingDataService = stagingDataService;
    this.stagingRouter = stagingRouter;
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public List<StagingEntity> claimStagedBatch(SplitType split, int limit) {
    return stagingDataService.claimStagedBatch(split, limit);
  }

  public long copyToPostgres(@NotNull InputStream stream) {
    return stagingDataService.copyToPostgres(stream);
  }

  @Transactional
  public Object createNew(@NotNull StagingEntity stagingEntity, @NotNull SplitType split) {
    return stagingRouter.createNew(stagingEntity, split);
  }

  @Transactional
  public long deleteAllByProcessed(boolean processed) {
    return stagingDataService.deleteAllByProcessed(processed);
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public void markAsProcessed(@NotEmpty List<String> ids) {
    stagingDataService.markAsProcessed(ids);
  }

  @Transactional
  public int saveAll(@NotEmpty List<?> batch, @NotNull SplitType splitType) {
    return stagingRouter.saveAll(batch, splitType);
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public Stream<StagingEntity> streamProcessedAndType(boolean processed, @NotNull SplitType split) {
    return stagingDataService.streamProcessedAndType(processed, split);
  }
}
