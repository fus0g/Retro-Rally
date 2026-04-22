package com.car

import com.mongodb.client.model.FindOneAndUpdateOptions
import com.mongodb.client.model.IndexOptions
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import kotlinx.coroutines.flow.singleOrNull
import kotlinx.coroutines.flow.toList
import org.bson.Document
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

class UserDatabaseRepository(private val database: MongoDatabase) {

    val userCollection = database.getCollection<User>("Users")
    val scoreCollection = database.getCollection<HighScore>("HighScore")

    suspend fun initUserCollection(){
        userCollection.createIndex(Document("userName", 1), IndexOptions().unique(true))
        userCollection.createIndex(Document("email", 1), IndexOptions().unique(true))
        scoreCollection.createIndex(Document("id", 1), IndexOptions().unique(true))
        scoreCollection.createIndex(Document("email", 1), IndexOptions().unique(true))
        scoreCollection.createIndex(Document("score", 1))
    }

    suspend fun createUser(user: User):Boolean{

        if(userCollection.find(Document("email",user.email)).singleOrNull() != null ||
            userCollection.find(Document("userName",user.userName)).singleOrNull() != null){
            println("Here")
            return false
        }

        return try {
            val encoder = BCryptPasswordEncoder()
            val hash = encoder.encode(user.password)

            userCollection.insertOne(User(
                userName = user.userName,
                name = user.name,
                email = user.email,
                password = hash
            )).wasAcknowledged()
        }catch (e:Exception){
            false
        }
    }

    suspend fun login(loginUserEmail: LoginUserEmail):String
    {
        val user = userCollection.find<User>(Document("email",loginUserEmail.email)).singleOrNull()
        if(user == null)
        {
            return "Email not found"
        }
        else if(BCryptPasswordEncoder().matches(loginUserEmail.password,user.password))
        {
            return "login Success"
        }
        else{
            return "Wrong Password"
        }
    }

    suspend fun checkEmail(email: Email) : Boolean{
        return userCollection.find(Document("email",email.email)).singleOrNull() != null
    }

    suspend fun checkUserName(userName: UserName) : Boolean{
        return userCollection.find(Document("userName",userName.userName)).singleOrNull() != null
    }

    suspend fun getUserCredentials(email:String):Document{
        val user = userCollection.find<User>(Document("email",email)).singleOrNull()

        return if(user == null){
            Document("error","User Not Found")
        }
        else{
            Document("name",user.name)
                .append("userName",user.userName)
                .append("email",user.email)
        }
    }

    suspend fun updateHighScore(username: String, newScore: Double): Boolean {
        return try {
            // Always save the score in the history collection first
            val scoreHistoryCollection = database.getCollection<Document>("UserScoreHistory")
            val historySaved = scoreHistoryCollection.insertOne(Document("userId", username)
                .append("score", newScore)
                .append("timestamp", System.currentTimeMillis())
            ).wasAcknowledged()

            // Check if this is a new high score
            val currentScore = getUserHighScore(username)

            // If this is a new score or it's better than the current score (lower time is better), update it in the main collection
            if (currentScore == null || newScore < currentScore.score) {
                val filter = Document("id", username)
                val update = Document("\$set", Document("score", newScore).append("timestamp", System.currentTimeMillis()))
                val options = FindOneAndUpdateOptions().upsert(true)
                scoreCollection.findOneAndUpdate(filter, update, options)
            }

            // Return true as long as history was saved
            historySaved
        } catch (e: Exception) {
            println("Error saving score: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    suspend fun getUserHighScore(username: String): HighScore? {
        return scoreCollection.find<HighScore>(Document("email", username)).singleOrNull()
    }

    suspend fun getTop10HighScores(): List<HighScore> {
        return scoreCollection.find<HighScore>()
            .sort(Document("score", 1))
            .limit(10)
            .toList()
    }

    // 1 for new added
    // 2 for updated and new high
    // 3 for not updated as not high
    suspend fun addOrUpdateHighScore(email:String,score:Double):Int
    {
        val prevScore = scoreCollection.find<HighScore>(Document("email",email)).singleOrNull()
        if(prevScore == null)
        {
            scoreCollection.insertOne(HighScore(email = email, score = score))
            return 1
        }
        if( prevScore.score > score){
            scoreCollection.findOneAndUpdate(Document("email",email),Document("\$set",Document("score",score)))
            return 2
        }

        return 3
    }

    suspend fun getUsernameFromEmail(email: String):String{
        val user = userCollection.find<User>(Document("email",email)).singleOrNull()
        return user?.userName ?: "Unknown"

    }
}