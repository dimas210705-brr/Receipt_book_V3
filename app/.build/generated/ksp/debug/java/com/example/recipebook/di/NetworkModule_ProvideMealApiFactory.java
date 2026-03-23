package com.example.recipebook.di;

import com.example.recipebook.api.MealApi;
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
public final class NetworkModule_ProvideMealApiFactory implements Factory<MealApi> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideMealApiFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public MealApi get() {
    return provideMealApi(retrofitProvider.get());
  }

  public static NetworkModule_ProvideMealApiFactory create(Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideMealApiFactory(retrofitProvider);
  }

  public static MealApi provideMealApi(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideMealApi(retrofit));
  }
}
