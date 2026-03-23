package com.example.recipebook.api;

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
public final class MealRepository_Factory implements Factory<MealRepository> {
  private final Provider<MealApi> apiProvider;

  public MealRepository_Factory(Provider<MealApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public MealRepository get() {
    return newInstance(apiProvider.get());
  }

  public static MealRepository_Factory create(Provider<MealApi> apiProvider) {
    return new MealRepository_Factory(apiProvider);
  }

  public static MealRepository newInstance(MealApi api) {
    return new MealRepository(api);
  }
}
