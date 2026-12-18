package com.example.todolist

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import java.io.File

class PharmacyUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private fun text(label: String) = ui.onNodeWithText(label)
    private fun click(label: String) = text(label).performScrollTo().performClick()
    private fun capture(name: String) {
        ui.waitForIdle()
        Thread.sleep(450)
        val inst = InstrumentationRegistry.getInstrumentation()
        val frame = requireNotNull(inst.uiAutomation.takeScreenshot())
        File(inst.targetContext.filesDir, "$name.png").outputStream().use {
            frame.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        frame.recycle()
    }

    @Test fun listFromAssets() {
        text("Сверить накладную").assertIsDisplayed()
        text("Осмотреть упаковки").assertIsDisplayed()
        text("Пересчитать товар").assertIsDisplayed()
        capture("01-home")
    }

    @Test fun markInspection() {
        ui.onNodeWithTag("check-22").assertIsOff().performClick().assertIsOn()
        text("Выполнено 2 из 3").assertIsDisplayed()
        capture("03-marked")
    }

    @Test fun openAndReturn() {
        click("Осмотреть упаковки")
        text("Ожидает проверки").assertIsDisplayed()
        capture("02-detail")
        text("‹  Назад").performClick()
        text("Приёмка поставки").assertIsDisplayed()
    }

    @Test fun scrollCatalog() {
        click("Каталог")
        text("Бинт стерильный").assertIsDisplayed()
        capture("04-first")
        ui.onNodeWithTag("goods").performScrollToIndex(8)
        text("Контейнер").assertIsDisplayed()
        capture("05-last")
    }

    @Test fun helpAndCount() {
        click("Счётчик")
        capture("06-zero")
        repeat(3) { click("+  Добавить упаковку") }
        text("3").assertIsDisplayed()
        capture("07-three")
        click("Как считать упаковки?")
        text("Справка").assertIsDisplayed()
        capture("08-help")
        text("‹  Назад").performClick()
        ui.activityRule.scenario.recreate()
        text("3").assertIsDisplayed()
    }

    @Test fun wideLayout() {
        val scenario = ui.activityRule.scenario
        try {
            scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
            ui.waitUntil(10000) {
                ui.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            }
            ui.waitForIdle()
            text("Ожидает проверки").assertExists()
            capture("09-wide")
        } finally {
            scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
            ui.waitUntil(10000) {
                ui.activity.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
            }
        }
    }
}
