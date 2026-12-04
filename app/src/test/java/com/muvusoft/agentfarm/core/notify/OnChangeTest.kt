package com.muvusoft.agentfarm.core.notify

import org.junit.Assert.assertEquals
import org.junit.Test

class OnChangeTest {
    @Test
    fun theSameStatusIsPostedOnceAndAChangeAgain() {
        val gate = OnChange<StatusLine.Text>()
        val a = StatusLine.Text("Connected · Farm", "nothing waiting · 1 running")
        val b = StatusLine.Text("Connected · Farm", "nothing waiting · 2 running")
        assertEquals(
            listOf(true, false, false, true, false, true),
            listOf(gate.take(a), gate.take(a.copy()), gate.take(a), gate.take(b), gate.take(b), gate.take(a)),
        )
    }

    @Test
    fun aQuietMinuteTakesTheSameStatusAgainAndItStaysTheLastOne() {
        val gate = OnChange<String>()
        assertEquals(
            listOf(true, false, true, false, true),
            listOf(gate.take("a"), gate.take("a"), gate.take("a", again = true), gate.take("a"), gate.take("b", again = true)),
        )
    }

    @Test
    fun theFirstValueIsAlwaysTakenEvenANullOne() {
        assertEquals(listOf(true, false), OnChange<String?>().let { listOf(it.take(null), it.take(null)) })
    }
}
