package com.ispc.smartbooking;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class LoginApiInstrumentedTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> rule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void loginAgainstBackendOpensHome() throws InterruptedException {
        onView(withId(R.id.etEmail)).perform(replaceText("phone.qa@smartbooking.test"), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText("Clave#2026"), closeSoftKeyboard());
        onView(withId(R.id.btnIngresar)).perform(click());

        Thread.sleep(4000);

        onView(withId(R.id.btnIrPerfil)).check(matches(isDisplayed()));
    }

    @Test
    public void badPasswordStaysOnLogin() throws InterruptedException {
        onView(withId(R.id.etEmail)).perform(replaceText("phone.qa@smartbooking.test"), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText("Wrong#9999"), closeSoftKeyboard());
        onView(withId(R.id.btnIngresar)).perform(click());

        Thread.sleep(3000);

        onView(withId(R.id.btnIngresar)).check(matches(isDisplayed()));
        onView(withText("INGRESAR")).check(matches(isDisplayed()));
    }
}
