package com.example.recipebook.ui.viewmodel;

import com.example.recipebook.api.MealRepository;
import com.example.recipebook.data.local.FavouriteRepository;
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
public final class RecipeBookViewModel_Factory implements Factory<RecipeBookViewModel> {
  private final Provider<MealRepository> mealRepositoryProvider;

  private final Provider<FavouriteRepository> favouriteRepositoryProvider;

  public RecipeBookViewModel_Factory(Provider<MealRepository> mealRepositoryProvider,
      Provider<FavouriteRepository> favouriteRepositoryProvider) {
    this.mealRepositoryProvider = mealRepositoryProvider;
    this.favouriteRepositoryProvider = favouriteRepositoryProvider;
  }

  @Override
  public RecipeBookViewModel get() {
    return newInstance(mealRepositoryProvider.get(), favouriteRepositoryProvider.get());
  }

  public static RecipeBookViewModel_Factory create(Provider<MealRepository> mealRepositoryProvider,
      Provider<FavouriteRepository> favouriteRepositoryProvider) {
    return new RecipeBookViewModel_Factory(mealRepositoryProvider, favouriteRepositoryProvider);
  }

  public static RecipeBookViewModel newInstance(MealRepository mealRepository,
      FavouriteRepository favouriteRepository) {
    return new RecipeBookViewModel(mealRepository, favouriteRepository);
  }
}
