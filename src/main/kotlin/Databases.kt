package com.car

import com.mongodb.client.model.IndexOptions
import com.mongodb.kotlin.client.coroutine.MongoClient
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import kotlinx.coroutines.flow.toList
import org.bson.Document
import org.bson.conversions.Bson

class CarRepository(
    private val database : MongoDatabase
){

    private val carCollection = database.getCollection<Car>("car")

    suspend fun initCollection()
    {
        carCollection.createIndex(Document("model",1), IndexOptions().unique(true))
    }

    suspend fun addCar(car:Car):Boolean{
        return try {
            carCollection.insertOne(car).wasAcknowledged()
        } catch (e:Exception){
            false
        }

    }
    suspend fun getAllCars():List<Car> = carCollection.find().toList()

}
