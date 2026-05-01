package com.stockmate.app.di;

import com.stockmate.app.data.api.StockApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import retrofit2.Retrofit;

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
public final class NetworkModule_ProvideStockApiFactory implements Factory<StockApi> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideStockApiFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public StockApi get() {
    return provideStockApi(retrofitProvider.get());
  }

  public static NetworkModule_ProvideStockApiFactory create(Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideStockApiFactory(retrofitProvider);
  }

  public static StockApi provideStockApi(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideStockApi(retrofit));
  }
}
