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
public final class TransactionRepositoryImpl_Factory implements Factory<TransactionRepositoryImpl> {
  private final Provider<StockApi> apiProvider;

  public TransactionRepositoryImpl_Factory(Provider<StockApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public TransactionRepositoryImpl get() {
    return newInstance(apiProvider.get());
  }

  public static TransactionRepositoryImpl_Factory create(Provider<StockApi> apiProvider) {
    return new TransactionRepositoryImpl_Factory(apiProvider);
  }

  public static TransactionRepositoryImpl newInstance(StockApi api) {
    return new TransactionRepositoryImpl(api);
  }
}
