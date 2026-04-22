package com.car

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.bson.Document
import javax.print.Doc

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }

    }
}

fun Application.configureDatabase(repository: CarRepository)
{
    routing {
        authenticate("auth-jwt") {

            post("/car") {
                val car = call.receive<Car>()
                val created = repository.addCar(car)
                if(created)
                {
                    call.respond(car)
                }
                else{
                    call.respond(Document("error","failed"))
                }
            }
            get("/car"){
                call.respond(repository.getAllCars())
            }
        }
    }
}

fun Application.configureUserDatabase(userDatabaseRepository: UserDatabaseRepository,
                                      jwtSecret:String,
                                      jwtIssuer:String,
                                      jwtAudience:String)
{
    routing {
        post("/signup")
        {
            val user = call.receive<User>()

            if(userDatabaseRepository.createUser(user)){
                call.respond(user)
            }else{
                call.respond(Document("Error","Failed"))
            }
        }

        post("/login") {
            val loginUserEmail = call.receive<LoginUserEmail>()

            val message = userDatabaseRepository.login(loginUserEmail)
            if(message == "login Success"){
                val token = JWT.create()
                    .withAudience(jwtAudience)
                    .withIssuer(jwtIssuer)
                    .withClaim("username",loginUserEmail.email)
                    .sign(Algorithm.HMAC256(jwtSecret))
                call.respond(mapOf("token" to token))
            }
            else
            {
                println(message)
                call.respond(Document("error","INVALID CREDENTIAL"))
            }
        }

        post("/checkUserName"){
            val userName = call.receive<UserName>()
            call.respond(Document("exist",userDatabaseRepository.checkUserName(userName)))
        }

        post("/checkEmail"){
            val email = call.receive<Email>()
            call.respond(Document("exist",userDatabaseRepository.checkEmail(email)))
        }

        authenticate("auth-jwt"){
            get("/userProfile") {
                val principal = call.principal<JWTPrincipal>()

                if (principal == null) {
                    call.respond(Document("error", "Unauthorized"))
                    return@get
                }

                val email = principal.payload.getClaim("username").asString()

                if (email.isNullOrEmpty()) {
                    call.respond(Document("error", "Invalid token"))
                    return@get
                }

                val userProfile = userDatabaseRepository.getUserCredentials(email)
                call.respond(userProfile)
            }

            post("/updateHighScore") {
                try {
                    val principal = call.principal<JWTPrincipal>()
                        ?: return@post call.respond(Document("error", "Unauthorized"))

                    val email = principal.payload.getClaim("username").asString()

                    // Get the raw body content
                    val rawScore = call.receive<HighScoreTransfer>()

                    val added = userDatabaseRepository.addOrUpdateHighScore(email,rawScore.score)

                    when(added){
                        1 ->{
                            call.respond(HttpStatusCode.Created)
                        }
                        2 ->{
                            call.respond(HttpStatusCode.Accepted)
                        }
                        3 ->{
                            call.respond(HttpStatusCode.OK)
                        }
                    }

                } catch (e: Exception) {
                    println("Exception in updateHighScore: ${e.message}")
                    e.printStackTrace()
                    call.respond(Document("error", "Server error: ${e.message}"))
                }
            }



            get("/userHighScore") {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@get call.respond(Document("error", "Unauthorized"))

                val username = principal.payload.getClaim("username").asString()
                val highScore = userDatabaseRepository.getUserHighScore(username)

                if (highScore != null) {
                    call.respond(highScore)
                } else {
                   // call.respond(HighScore(id = username, score = Double.MAX_VALUE)
                }
            }
        }

        get("/top10HighScores") {
            val topScores: List<HighScore> = userDatabaseRepository.getTop10HighScores().map {
                HighScore(id = it.id,
                    score = it.score,
                    email = userDatabaseRepository.getUsernameFromEmail(it.email))
            }
            call.respond(topScores)
        }

        get("/hello"){
            call.respond("Hello")
        }
    }
}

