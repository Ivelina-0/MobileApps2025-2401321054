package com.example.myplants

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlantUiTest {
    @get:Rule
    val activityRule =
        ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun navigationToCollectionAndBack() {
        onView(withId(R.id.buttonViewPlants))
            .perform(scrollTo(), click())

        onView(withId(R.id.buttonAddNewPlant))
            .check(matches(isDisplayed()))

        onView(withId(R.id.buttonPlantsBack))
            .perform(click())

        onView(withId(R.id.buttonViewPlants))
            .check(matches(isDisplayed()))
    }

    @Test
    fun addPlantFormOpensCorrectly() {
        onView(withId(R.id.buttonAddPlant))
            .perform(scrollTo(), click())

        onView(withId(R.id.textFormTitle))
            .check(matches(withText(R.string.add_plant_title)))

        onView(withId(R.id.editPlantName))
            .check(matches(isDisplayed()))

        onView(withId(R.id.buttonCancel))
            .perform(scrollTo(), click())

        onView(withId(R.id.buttonAddPlant))
            .check(matches(isDisplayed()))
    }

    @Test
    fun emptyPlantNameShowsValidationError() {
        onView(withId(R.id.buttonAddPlant))
            .perform(scrollTo(), click())

        onView(withId(R.id.buttonSavePlant))
            .perform(scrollTo(), click())

        onView(withId(R.id.layoutPlantName))
            .check(
                matches(
                    hasDescendant(
                        withText(R.string.error_plant_name),
                    ),
                ),
            )
    }
}
