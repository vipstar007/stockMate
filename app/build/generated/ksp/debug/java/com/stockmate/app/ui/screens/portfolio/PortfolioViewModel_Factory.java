package com.stockmate.app.ui.screens.portfolio;

import com.stockmate.app.data.repository.PortfolioRepository;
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
public final class PortfolioViewModel_Factory implements Factory<PortfolioViewModel> {
  private final Provider<PortfolioRepository> repositoryProvider;

  public PortfolioViewModel_Factory(Provider<PortfolioRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public PortfolioViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static PortfolioViewModel_Factory create(
      Provider<PortfolioRepository> repositoryProvider) {
    return new PortfolioViewModel_Factory(repositoryProvider);
  }

  public static PortfolioViewModel newInstance(PortfolioRepository repository) {
    return new PortfolioViewModel(repository);
  }
}
