package com.car

import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

@Serializable
data class Car(
    val id:String = ObjectId().toString(),
    val name:String,
    val model:String
)

