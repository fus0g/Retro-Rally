package com.car

import io.ktor.client.HttpClient
import io.ktor.client.statement.HttpResponse
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

fun runCommand(command:String):String{
    val process = ProcessBuilder(*command.split(" ").toTypedArray())
        .redirectErrorStream(true)
        .start()

    return process.inputStream.bufferedReader().use { it.readText() }
}


fun getPublicIp(): String {
    val uri = URI("https://api64.ipify.org")
    val connection = uri.toURL().openConnection() as HttpURLConnection
    connection.requestMethod = "GET"
    connection.inputStream.bufferedReader().use {
        return it.readText().trim()
    }
}

fun main() {
    println("Public IP: ${getPublicIp()}")
}
