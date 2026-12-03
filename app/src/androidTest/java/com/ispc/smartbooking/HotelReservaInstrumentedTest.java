package com.ispc.smartbooking;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

import android.view.View;
import android.widget.TextView;

import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.hamcrest.Matcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class HotelReservaInstrumentedTest {

    private static final String TITULO = "Hotel Sala 28";
    private static final String DIA = "2026-12-28";

    @Rule
    public ActivityScenarioRule<LoginActivity> rule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void reservarElDiaIndicadoYOtroHuespedSeAnota() throws InterruptedException {
        ingresar("phone.qa@smartbooking.test", "Clave#2026");
        onView(withId(R.id.btnIrReservas)).perform(click());
        Thread.sleep(2500);
        onView(withId(R.id.btnNuevaReserva)).perform(click());

        onView(withId(R.id.etTitulo)).perform(replaceText(TITULO), closeSoftKeyboard());
        onView(withId(R.id.etNombreContacto)).perform(replaceText("Phone QA"), closeSoftKeyboard());
        onView(withId(R.id.etTelefono)).perform(replaceText("3515550199"), closeSoftKeyboard());
        onView(withId(R.id.etFecha)).perform(escribir(DIA));
        onView(withId(R.id.etHoraInicio)).perform(escribir("09:00"));
        onView(withId(R.id.etHoraFin)).perform(escribir("10:00"));
        onView(withId(R.id.etMotivo)).perform(replaceText("Reserva de la sala para una reunión"), closeSoftKeyboard());
        onView(withId(R.id.btnGuardarReserva)).perform(click());
        Thread.sleep(4000);

        onView(withText(TITULO)).check(matches(isDisplayed()));
        onView(withText(containsString("Día " + DIA))).check(matches(isDisplayed()));

        androidx.test.espresso.Espresso.pressBack();
        onView(withId(R.id.btnIrPerfil)).perform(click());
        onView(withId(R.id.btnCerrarSesion)).perform(click());
        Thread.sleep(2500);

        ingresar("ana.qa@smartbooking.test", "Clave#2026");
        onView(withId(R.id.btnIrReservas)).perform(click());
        Thread.sleep(3000);
        onView(withText(containsString("Día " + DIA))).check(matches(isDisplayed()));
        onView(withText(TITULO)).perform(click());
        Thread.sleep(3000);

        onView(withId(R.id.tvDetalleFecha)).check(matches(withText("Día de la reunión: " + DIA)));
        onView(withText(containsString("3515550199"))).check(matches(isDisplayed()));
        onView(withId(R.id.btnInscribirme)).perform(click());
        Thread.sleep(3000);
        onView(withId(R.id.tvDetalleLugares)).check(matches(withText("Lugares: 2/4")));
    }

    private void ingresar(String email, String password) throws InterruptedException {
        onView(withId(R.id.etEmail)).perform(replaceText(email), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText(password), closeSoftKeyboard());
        onView(withId(R.id.btnIngresar)).perform(click());
        Thread.sleep(5000);
    }

    private static ViewAction escribir(String value) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(TextView.class);
            }

            @Override
            public String getDescription() {
                return "escribe " + value;
            }

            @Override
            public void perform(UiController uiController, View view) {
                ((TextView) view).setText(value);
            }
        };
    }
}
