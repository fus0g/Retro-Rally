package com.car

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.mongodb.client.model.IndexOptions
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import kotlinx.coroutines.launch
import org.bson.Document
import org.koin.ktor.ext.get
import org.koin.ktor.plugin.Koin

suspend fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.authentication(userDatabaseRepository: UserDatabaseRepository){
     {

    }
}

fun Application.module() {

    install(ContentNegotiation)
    {
        json()
    }

    install(Koin){
        modules(appModule)
    }


    val repository:CarRepository = get()
    val userDatabaseRepository:UserDatabaseRepository = get()
    launch {
        repository.initCollection()
        userDatabaseRepository.initUserCollection()
    }

    val jwtSecret = "HelloThisIsMySecret"
    val jwtIssuer = "http://127.0.0.1:8080"
    val jwtAudience = "http://127.0.0.1:8080/car"
    val jwtRealm = "RallyServer"

    install(Authentication){
        jwt("auth-jwt"){
            realm = jwtRealm
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSecret))
                    .withAudience(jwtAudience)
                    .withIssuer(jwtIssuer)
                    .build()
            )
            validate { jwtCredential ->
                if(jwtCredential.payload.getClaim("username").asString().isNotBlank()){
                    JWTPrincipal(jwtCredential.payload)
                }else null
            }
            challenge{ _,_ ->
                call.respond(UnauthorizedResponse())
            }
        }
    }

    configureSerialization()
    configureRouting()
    configureDatabase(repository)
    configureUserDatabase(userDatabaseRepository,jwtSecret,jwtIssuer,jwtAudience)

}
