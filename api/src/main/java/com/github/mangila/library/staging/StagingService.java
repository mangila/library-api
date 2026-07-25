package com.github.mangila.library.staging;

import com.github.mangila.library.integration.jobrunr.job.DatasetProcessJobHandler;
import com.github.mangila.library.shared.DatasetType;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
@Valid public class StagingService {

  private final StagingRepository stagingRepository;
  private final StagingRouter stagingRouter;

  public StagingService(StagingRepository stagingRepository, StagingRouter stagingRouter) {
    this.stagingRepository = stagingRepository;
    this.stagingRouter = stagingRouter;
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public List<StagingEntity> claimBatch(int limit) {
    return stagingRepository
        .findAll(Sort.by("key"))
        .withLock(LockModeType.PESSIMISTIC_WRITE)
        .withHint("jakarta.persistence.lock.timeout", -2)
        .range(0, limit - 1)
        .list();
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public void deleteAll(List<StagingEntity> batch) {
    final List<String> ids = batch.stream().map(StagingEntity::getKey).toList();
    stagingRepository.delete("id in ?1", ids);
  }

  public Object routeCreateNew(@NotNull StagingEntity stagingEntity, @NotNull String type) {
    final DatasetType datasetType = DatasetType.fromType(type);
    return stagingRouter.createNew(stagingEntity, datasetType);
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public int routeSaveAll(@NotEmpty List<DatasetProcessJobHandler.DatasetProcessType> records) {
    Map<DatasetType, List<Object>> map = new EnumMap<>(DatasetType.class);
    for (DatasetProcessJobHandler.DatasetProcessType source : records) {
      DatasetType datasetType = DatasetType.fromType(source.type());
      map.computeIfAbsent(datasetType, _ -> new ArrayList<>()).add(source.domain());
    }
    int rows = 0;
    for (Map.Entry<DatasetType, List<Object>> entry : map.entrySet()) {
      rows += stagingRouter.saveAll(entry.getValue(), entry.getKey());
    }
    return rows;
  }

  @Transactional
  public void saveAll(List<StagingEntity> batch) {
    stagingRepository.persist(batch);
  }
}
