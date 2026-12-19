package com.example.gamevault.data.repository

import com.example.gamevault.data.remote.FavouriteDto
import com.example.gamevault.data.remote.toDto
import com.example.gamevault.data.remote.toFavourite
import com.example.gamevault.domain.model.Favourite
import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.FavouritesRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FavouritesRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : FavouritesRepository {

    // Everything hangs off the uid: users/{uid}/favourites
    private fun favourites() = db.collection("users")
        .document(checkNotNull(auth.currentUser).uid)
        .collection("favourites")

    // flow { } so that errors (like "no user") are thrown inside the Flow and get caught.
    override fun observeFavourites(): Flow<List<Favourite>> = flow {
        emitAll(
            favourites()
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FavouriteDto::class.java).map { it.toFavourite() }
                }
        )
    }

    override suspend fun add(game: Game) {
        favourites().document(game.id.toString()).set(game.toDto()).await()
    }

    override suspend fun remove(gameId: Int) {
        favourites().document(gameId.toString()).delete().await()
    }

    override suspend fun setPlayed(gameId: Int, played: Boolean) {
        favourites().document(gameId.toString()).update("played", played).await()
    }
}
