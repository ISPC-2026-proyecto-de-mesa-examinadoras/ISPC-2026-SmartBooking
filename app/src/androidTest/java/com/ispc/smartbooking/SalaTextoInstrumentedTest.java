package com.ispc.smartbooking;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class SalaTextoInstrumentedTest {

    private static final String TITULO = "Hotel Sala 28";
    private static final String MENSAJE = "hola desde la sala";

    @Rule
    public ActivityScenarioRule<LoginActivity> rule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void inscriptoEscribeYQuienNoEstaNoVeLaSala() throws InterruptedException {
        ingresar("ana.qa@smartbooking.test", "Clave#2026");
        onView(withId(R.id.btnIrReservas)).perform(click());
        Thread.sleep(3000);
        onView(withText(TITULO)).perform(click());
        Thread.sleep(3000);
        onView(withId(R.id.btnSalaTexto)).perform(click());
        Thread.sleep(2500);

        onView(withId(R.id.tvTituloSala)).check(matches(withText(TITULO)));
        onView(withId(R.id.tvPresentes)).check(matches(withText(containsString("Presentes:"))));
        onView(withId(R.id.etMensaje)).perform(replaceText(MENSAJE), closeSoftKeyboard());
        onView(withId(R.id.btnEnviarMensaje)).perform(click());
        Thread.sleep(3000);
        onView(withText(MENSAJE)).check(matches(isDisplayed()));

        androidx.test.espresso.Espresso.pressBack();
        androidx.test.espresso.Espresso.pressBack();
        androidx.test.espresso.Espresso.pressBack();
        onView(withId(R.id.btnIrPerfil)).perform(click());
        onView(withId(R.id.btnCerrarSesion)).perform(click());
        Thread.sleep(2500);

        ingresar("bob.qa@smartbooking.test", "Clave#2026");
        onView(withId(R.id.btnIrReservas)).perform(click());
        Thread.sleep(3000);
        onView(withText(TITULO)).perform(click());
        Thread.sleep(3000);
        onView(withId(R.id.btnSalaTexto)).check(matches(withEffectiveVisibility(Visibility.GONE)));
    }

    private void ingresar(String email, String password) throws InterruptedException {
        onView(withId(R.id.etEmail)).perform(replaceText(email), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText(password), closeSoftKeyboard());
        onView(withId(R.id.btnIngresar)).perform(click());
        Thread.sleep(5000);
    }
}
