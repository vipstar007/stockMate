package com.stockmate.app.viewmodel;

import com.stockmate.app.data.repository.StockRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class StockViewModel_Factory implements Factory<StockViewModel> {
  private final Provider<StockRepository> repositoryProvider;

  public StockViewModel_Factory(Provider<StockRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public StockViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static StockViewModel_Factory create(Provider<StockRepository> repositoryProvider) {
    return new StockViewModel_Factory(repositoryProvider);
  }

  public static StockViewModel newInstance(StockRepository repository) {
    return new StockViewModel(repository);
  }
}
