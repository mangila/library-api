package com.github.mangila.library.staging;

import com.github.mangila.library.integration.huggingface.SplitType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.InputStream;
import java.util.List;

@ApplicationScoped
@Valid public class StagingService {

  private final StagingRepository stagingRepository;
  private final StagingRouter stagingRouter;

  public StagingService(StagingRepository stagingRepository, StagingRouter stagingRouter) {
    this.stagingRepository = stagingRepository;
    this.stagingRouter = stagingRouter;
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public List<StagingEntity> claimBatch(SplitType split, int limit) {
    return stagingRepository
        .find("type = ?1", split.getType())
        .withLock(LockModeType.PESSIMISTIC_WRITE)
        .withHint("jakarta.persistence.lock.timeout", -2)
        .range(0, limit - 1)
        .list();
  }

  public long copyToPostgres(InputStream stream) {
    return stagingRepository.copyToPostgres(stream);
  }

  @Transactional
  public Object createNew(@NotNull StagingEntity stagingEntity, @NotNull SplitType split) {
    return stagingRouter.createNew(stagingEntity, split);
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public void delete(List<StagingEntity> batch) {
    final List<String> ids = batch.stream().map(StagingEntity::getKey).toList();
    stagingRepository.delete("id in ?1", ids);
  }

  @Transactional
  public int saveAll(@NotEmpty List<?> batch, @NotNull SplitType splitType) {
    return stagingRouter.saveAll(batch, splitType);
  }
}
