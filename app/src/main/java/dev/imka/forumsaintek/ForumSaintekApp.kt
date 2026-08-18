package dev.imka.forumsaintek

import android.app.Application
import dev.imka.forumsaintek.data.api.ForumApiService
import dev.imka.forumsaintek.data.api.NetworkClient
import dev.imka.forumsaintek.data.local.ForumDatabase
import dev.imka.forumsaintek.data.local.datastore.UserSessionManager
import dev.imka.forumsaintek.data.repository.AuthRepository
import dev.imka.forumsaintek.data.repository.CommentRepository
import dev.imka.forumsaintek.data.repository.SubforumRepository
import dev.imka.forumsaintek.data.repository.ThreadRepository
import dev.imka.forumsaintek.data.repository.VoteRepository

class ForumSaintekApp : Application() {

    lateinit var sessionManager: UserSessionManager
        private set

    lateinit var database: ForumDatabase
        private set

    lateinit var networkClient: NetworkClient
        private set

    lateinit var apiService: ForumApiService
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var threadRepository: ThreadRepository
        private set

    lateinit var subforumRepository: SubforumRepository
        private set

    lateinit var commentRepository: CommentRepository
        private set

    lateinit var voteRepository: VoteRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        sessionManager = UserSessionManager(this)
        database = ForumDatabase.getInstance(this)
        networkClient = NetworkClient(sessionManager)
        apiService = networkClient.createApiService()

        authRepository = AuthRepository(apiService, sessionManager)
        threadRepository = ThreadRepository(apiService, database.threadDao())
        subforumRepository = SubforumRepository(apiService, database.subforumDao())
        commentRepository = CommentRepository(apiService)
        voteRepository = VoteRepository(apiService)
    }

    fun updateBaseUrl(newUrl: String) {
        apiService = networkClient.createApiService(newUrl)
        authRepository = AuthRepository(apiService, sessionManager)
        threadRepository = ThreadRepository(apiService, database.threadDao())
        subforumRepository = SubforumRepository(apiService, database.subforumDao())
        commentRepository = CommentRepository(apiService)
        voteRepository = VoteRepository(apiService)
    }

    companion object {
        lateinit var instance: ForumSaintekApp
            private set
    }
}
