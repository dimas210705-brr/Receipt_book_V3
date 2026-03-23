package com.example.recipebook.di;

import com.example.recipebook.data.local.FavouriteDao;
import com.example.recipebook.data.local.RecipeBookDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideFavouriteDaoFactory implements Factory<FavouriteDao> {
  private final Provider<RecipeBookDatabase> databaseProvider;

  public DatabaseModule_ProvideFavouriteDaoFactory(Provider<RecipeBookDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public FavouriteDao get() {
    return provideFavouriteDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideFavouriteDaoFactory create(
      Provider<RecipeBookDatabase> databaseProvider) {
    return new DatabaseModule_ProvideFavouriteDaoFactory(databaseProvider);
  }

  public static FavouriteDao provideFavouriteDao(RecipeBookDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideFavouriteDao(database));
  }
}
