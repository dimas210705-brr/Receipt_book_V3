package com.example.recipebook.data.local;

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
public final class FavouriteRepository_Factory implements Factory<FavouriteRepository> {
  private final Provider<FavouriteDao> favouriteDaoProvider;

  public FavouriteRepository_Factory(Provider<FavouriteDao> favouriteDaoProvider) {
    this.favouriteDaoProvider = favouriteDaoProvider;
  }

  @Override
  public FavouriteRepository get() {
    return newInstance(favouriteDaoProvider.get());
  }

  public static FavouriteRepository_Factory create(Provider<FavouriteDao> favouriteDaoProvider) {
    return new FavouriteRepository_Factory(favouriteDaoProvider);
  }

  public static FavouriteRepository newInstance(FavouriteDao favouriteDao) {
    return new FavouriteRepository(favouriteDao);
  }
}
