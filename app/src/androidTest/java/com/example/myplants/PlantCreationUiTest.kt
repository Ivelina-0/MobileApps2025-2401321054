package com.example.myplants

import android.os.SystemClock
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withHint
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlantCreationUiTest {
    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun addPlantAndVerifyInCollection() {
        val plantName = "AAA Test Plant ${System.currentTimeMillis()}"

        onView(withId(R.id.buttonAddPlant))
            .perform(click())

        onView(withHint("Plant name *"))
            .perform(replaceText(plantName), closeSoftKeyboard())

        onView(withId(R.id.buttonSavePlant))
            .perform(scrollTo(), click())

        waitUntilDisplayed(R.id.buttonViewPlants)

        onView(withId(R.id.buttonViewPlants))
            .perform(click())

        val deadline = SystemClock.elapsedRealtime() + 5000

        while (SystemClock.elapsedRealtime() < deadline) {
            try {
                onView(withText(plantName))
                    .check(matches(isDisplayed()))
                return
            } catch (_: NoMatchingViewException) {
                SystemClock.sleep(100)
            } catch (_: AssertionError) {
                SystemClock.sleep(100)
            }
        }

        onView(withText(plantName))
            .check(matches(isDisplayed()))
    }

    private fun waitUntilDisplayed(viewId: Int) {
        val deadline = SystemClock.elapsedRealtime() + 5000

        while (SystemClock.elapsedRealtime() < deadline) {
            try {
                onView(withId(viewId))
                    .check(matches(isDisplayed()))
                return
            } catch (_: NoMatchingViewException) {
                SystemClock.sleep(100)
            } catch (_: AssertionError) {
                SystemClock.sleep(100)
            }
        }

        onView(withId(viewId))
            .check(matches(isDisplayed()))
    }
}
