package com.example.gamevault.di

import com.example.gamevault.data.remote.RetrofitClient
import com.example.gamevault.data.repository.AuthRepositoryImpl
import com.example.gamevault.data.repository.FavouritesRepositoryImpl
import com.example.gamevault.data.repository.GameRepositoryImpl
import com.example.gamevault.domain.repository.AuthRepository
import com.example.gamevault.domain.repository.FavouritesRepository
import com.example.gamevault.domain.repository.GameRepository
import com.example.gamevault.presentation.FavouritesViewModel
import com.example.gamevault.viewmodel.GameViewModel
import com.example.gamevault.presentation.LoginViewModel
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.messaging
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    single { Firebase.auth }
    single { Firebase.firestore }
    single { Firebase.analytics }
    single { Firebase.messaging }
}

val appModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }   // auth, firestore, messaging
    single<GameRepository> { GameRepositoryImpl(RetrofitClient.apiService) }
    single<FavouritesRepository> { FavouritesRepositoryImpl(get(), get()) }   // firestore, auth
    viewModel { LoginViewModel(get()) }
    viewModel { GameViewModel(get(), get()) }
    viewModel { FavouritesViewModel(get(), get()) }   // repository, analytics
}
