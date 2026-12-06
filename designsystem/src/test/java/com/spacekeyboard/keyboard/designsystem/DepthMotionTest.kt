package com.spacekeyboard.keyboard.designsystem

import com.spacekeyboard.keyboard.designsystem.motion.DepthCounter
import com.spacekeyboard.keyboard.designsystem.motion.DepthMotion
import org.junit.Assert.assertEquals
import org.junit.Test

class DepthMotionTest {
    @Test
    fun firstItemWaitsForTheScreenToStartComing() {
        assertEquals(40, DepthMotion.itemDelayMs(0))
    }

    @Test
    fun eachItemWaitsTwentyEightMillisecondsMore() {
        assertEquals(68, DepthMotion.itemDelayMs(1))
        assertEquals(124, DepthMotion.itemDelayMs(3))
    }

    @Test
    fun lateItemsAreCappedSoNothingWaitsMoreThanAboutTwoTenthsOfASecond() {
        assertEquals(DepthMotion.itemDelayMs(6), DepthMotion.itemDelayMs(40))
        assertEquals(208, DepthMotion.itemDelayMs(40))
    }

    @Test
    fun counterNumbersCardsTopToBottom() {
        val counter = DepthCounter()
        assertEquals(listOf(0, 1, 2), List(3) { counter.next() })
    }

    @Test
    fun cardsThatAppearAfterTheFirstPassDoNotAnimate() {
        val counter = DepthCounter()
        counter.next()
        counter.close()
        assertEquals(-1, counter.next())
    }
}
