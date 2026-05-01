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
public final class PortfolioRepositoryImpl_Factory implements Factory<PortfolioRepositoryImpl> {
  private final Provider<StockApi> apiProvider;

  public PortfolioRepositoryImpl_Factory(Provider<StockApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public PortfolioRepositoryImpl get() {
    return newInstance(apiProvider.get());
  }

  public static PortfolioRepositoryImpl_Factory create(Provider<StockApi> apiProvider) {
    return new PortfolioRepositoryImpl_Factory(apiProvider);
  }

  public static PortfolioRepositoryImpl newInstance(StockApi api) {
    return new PortfolioRepositoryImpl(api);
  }
}
