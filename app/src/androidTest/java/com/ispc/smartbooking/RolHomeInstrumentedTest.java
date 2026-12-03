package com.ispc.smartbooking;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

import android.view.View;

import org.hamcrest.Matcher;

import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class RolHomeInstrumentedTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> rule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void usuarioNoVeAdminYAdminSi() throws InterruptedException {
        ingresar("phone.qa@smartbooking.test", "Clave#2026");
        onView(withId(R.id.btnIrPerfil)).check(matches(isDisplayed()));
        onView(withId(R.id.btnIrSala)).check(matches(isDisplayed()));
        onView(withId(R.id.btnIrContacto)).check(matches(isDisplayed()));
        onView(withId(R.id.btnIrUsuarios)).check(matches(withEffectiveVisibility(Visibility.GONE)));

        onView(withId(R.id.btnIrReservas)).perform(click());
        Thread.sleep(3000);
        onView(withId(R.id.btnNuevaReserva)).check(matches(isDisplayed()));
        androidx.test.espresso.Espresso.pressBack();

        onView(withId(R.id.btnIrPerfil)).perform(click());
        onView(withId(R.id.btnCerrarSesion)).perform(click());
        Thread.sleep(2500);
        onView(withId(R.id.btnIngresar)).check(matches(isDisplayed()));

        ingresar("admin@smartbooking.test", "Admin#2026");
        onView(withId(R.id.btnIrUsuarios)).check(matches(isDisplayed()));

        onView(withId(R.id.btnIrReservas)).perform(click());
        Thread.sleep(3000);
        visible(withText("phone.qa@smartbooking.test"));
        visible(withText("Usuario"));
        androidx.test.espresso.Espresso.pressBack();

        onView(withId(R.id.btnIrUsuarios)).perform(click());
        Thread.sleep(3000);
        visible(withText(containsString("Administrador")));
        onView(withText("phone.qa@smartbooking.test")).perform(click());
        onView(withId(R.id.rbAdmin)).perform(click());
        onView(withId(android.R.id.button1)).perform(click());
        Thread.sleep(3000);
        androidx.test.espresso.Espresso.pressBack();
        onView(withId(R.id.btnIrReservas)).perform(click());
        Thread.sleep(3000);
        visible(withText("Administrador"));
        androidx.test.espresso.Espresso.pressBack();
        onView(withId(R.id.btnIrUsuarios)).perform(click());
        Thread.sleep(3000);

        onView(withText("phone.qa@smartbooking.test")).perform(click());
        onView(withId(R.id.rbUsuario)).perform(click());
        onView(withId(android.R.id.button1)).perform(click());
        Thread.sleep(3000);
        visible(withText("Usuario · Activo"));

        onView(withText("phone.qa@smartbooking.test")).perform(click());
        onView(withId(R.id.switchActivo)).perform(click());
        onView(withId(android.R.id.button1)).perform(click());
        Thread.sleep(3000);
        visible(withText(containsString("Inactivo")));

        onView(withText("phone.qa@smartbooking.test")).perform(click());
        onView(withId(R.id.switchActivo)).perform(click());
        onView(withId(android.R.id.button1)).perform(click());
        Thread.sleep(3000);
        onView(withText(containsString("phone.qa@smartbooking.test"))).check(matches(isDisplayed()));
    }

    private void visible(Matcher<View> matcher) {
        onView(isRoot()).check(matches(hasDescendant(matcher)));
    }

    private void ingresar(String email, String password) throws InterruptedException {
        onView(withId(R.id.etEmail)).perform(replaceText(email), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText(password), closeSoftKeyboard());
        onView(withId(R.id.btnIngresar)).perform(click());
        Thread.sleep(5000);
    }
}
