package com.example.data.audio

fun main() {
    val t = SpeechTracker()
    t.begin("leader")
    t.register("g1:leader:0", "leader")
    t.register("g1:leader:1", "leader")
    t.register("g1:response:0", "response")
    t.onDone("g1:leader:0")
    t.onError("g1:leader:1")
    t.onStart("g1:response:0")
    t.onStart("g1:leader:0")
    t.onStart("g1:leader:1")
    check(t.speaking == "response") { "Late onStart restored: ${t.speaking}" }
    check(t.playing)
    t.onDone("g1:response:0")
    check(!t.playing)
    println("Same generation: late callbacks ignored; current part and finish intact.")
}
