package com.muvusoft.agentfarm.core.notify

/**
 * Says yes only to a value unlike the last one it said yes to. The link's status notification is posted through it:
 * Android drops a package's notification updates past about five a second, and a status posted again on every frame
 * of the farm spent that budget, so a question's reminder or a turn's update could be dropped unseen.
 */
class OnChange<T> {
    private var last: Any? = NONE

    @Synchronized
    fun take(value: T): Boolean {
        if (value == last) return false
        last = value
        return true
    }

    private companion object {
        val NONE = Any()
    }
}
