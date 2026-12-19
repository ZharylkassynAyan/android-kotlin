package com.example.gamevault.di

import androidx.room.Room
import com.example.gamevault.data.local.AppDatabase
import com.example.gamevault.data.remote.RetrofitClient
import com.example.gamevault.data.repository.AuthRepositoryImpl
import com.example.gamevault.data.repository.FavouritesRepositoryImpl
import com.example.gamevault.data.repository.GameRepositoryImpl
import com.example.gamevault.data.repository.SettingsRepositoryImpl
import com.example.gamevault.domain.repository.AuthRepository
import com.example.gamevault.domain.repository.FavouritesRepository
import com.example.gamevault.domain.repository.GameRepository
import com.example.gamevault.domain.repository.SettingsRepository
import com.example.gamevault.domain.usecase.FilterGamesUseCase
import com.example.gamevault.domain.usecase.ToggleFavouriteUseCase
import com.example.gamevault.domain.usecase.ValidateCredentialsUseCase
import com.example.gamevault.presentation.FavouritesViewModel
import com.example.gamevault.presentation.GameViewModel
import com.example.gamevault.presentation.LocationViewModel
import com.example.gamevault.presentation.LoginViewModel
import com.example.gamevault.presentation.SettingsViewModel
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.messaging
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    single { Firebase.auth }
    single { Firebase.firestore }
    single { Firebase.analytics }
    single { Firebase.messaging }
}

val appModule = module {
    // Local storage
    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "gamevault.db").build() }
    single { get<AppDatabase>().gameDao() }

    // Repositories (interfaces from domain, implementations from data)
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }   // auth, firestore, messaging
    single<GameRepository> { GameRepositoryImpl(RetrofitClient.apiService, get()) }   // api, dao
    single<FavouritesRepository> { FavouritesRepositoryImpl(get(), get()) }   // firestore, auth
    single<SettingsRepository> { SettingsRepositoryImpl(androidContext()) }
    single<com.example.gamevault.domain.repository.UserPreferencesRepository> { com.example.gamevault.data.repository.UserPreferencesRepositoryImpl(androidContext()) }

    // Use cases
    factory { com.example.gamevault.domain.usecase.GetGamesUseCase(get()) }
    factory { FilterGamesUseCase() }
    factory { ToggleFavouriteUseCase(get()) }
    factory { ValidateCredentialsUseCase() }

    // ViewModels
    viewModel { LoginViewModel(get(), get()) }   // auth, validation
    viewModel { GameViewModel(get(), get(), get()) }   // games, auth, filter
    viewModel { FavouritesViewModel(get(), get(), get()) }   // repository, toggle, analytics
    viewModel { LocationViewModel() }
    viewModel { SettingsViewModel(get()) }
}
