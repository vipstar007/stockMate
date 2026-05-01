package com.stockmate.app.data.repository;

import com.stockmate.app.data.api.StockApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class StockRepositoryImpl_Factory implements Factory<StockRepositoryImpl> {
  private final Provider<StockApi> apiProvider;

  public StockRepositoryImpl_Factory(Provider<StockApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public StockRepositoryImpl get() {
    return newInstance(apiProvider.get());
  }

  public static StockRepositoryImpl_Factory create(Provider<StockApi> apiProvider) {
    return new StockRepositoryImpl_Factory(apiProvider);
  }

  public static StockRepositoryImpl newInstance(StockApi api) {
    return new StockRepositoryImpl(api);
  }
}
