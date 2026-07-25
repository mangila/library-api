package com.github.mangila.library.staging;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StagingRepository implements PanacheRepositoryBase<StagingEntity, String> {}
