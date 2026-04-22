package com.car

import com.mongodb.kotlin.client.coroutine.MongoClient
import org.koin.dsl.module
import kotlin.math.sin

val appModule = module {

    single { MongoClient.create("mongodb://localhost:27017/") }
    single { get<MongoClient>().getDatabase("Cars") }
    single { CarRepository(get()) }
    single { UserDatabaseRepository(get()) }

}