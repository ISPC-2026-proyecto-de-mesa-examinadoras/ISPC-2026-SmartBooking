package com.ispc.smartbooking;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;

import org.hamcrest.Matcher;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.platform.app.InstrumentationRegistry;

import com.ispc.smartbooking.data.api.RetrofitClient;
import com.ispc.smartbooking.data.model.RegisterRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class AdminEliminaUsuarioInstrumentedTest {

    private String email;

    @Rule
    public ActivityScenarioRule<LoginActivity> rule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void crearUsuarioParaBorrar() throws Exception {
        email = "borrar." + System.currentTimeMillis() + "@smartbooking.test";
        RetrofitClient.init(InstrumentationRegistry.getInstrumentation().getTargetContext());
        retrofit2.Response<Void> response = RetrofitClient.getApi()
                .register(new RegisterRequest("Borrar QA", email, "Clave#2026", "Clave#2026"))
                .execute();
        if (response.code() != 201) {
            throw new AssertionError("No se pudo crear el usuario de prueba: " + response.code());
        }
    }

    private static ViewAction irAlFinal() {
        return irAPosicion(true);
    }

    private static ViewAction irAlInicio() {
        return irAPosicion(false);
    }

    private static ViewAction irAPosicion(boolean alFinal) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(RecyclerView.class);
            }

            @Override
            public String getDescription() {
                return alFinal ? "muestra el final de la lista" : "muestra el inicio de la lista";
            }

            @Override
            public void perform(UiController uiController, View view) {
                RecyclerView lista = (RecyclerView) view;
                RecyclerView.Adapter<?> adapter = lista.getAdapter();
                int destino = 0;
                if (alFinal && adapter != null && adapter.getItemCount() > 0) {
                    destino = adapter.getItemCount() - 1;
                }
                lista.scrollToPosition(destino);
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    @Test
    public void adminEliminaOtroUsuarioYNoSeBorraASiMismo() throws InterruptedException {
        onView(withId(R.id.etEmail)).perform(replaceText("admin@smartbooking.test"), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText("Admin#2026"), closeSoftKeyboard());
        onView(withId(R.id.btnIngresar)).perform(click());
        Thread.sleep(5000);

        onView(withId(R.id.btnIrUsuarios)).perform(click());
        Thread.sleep(3000);
        onView(withId(R.id.rvUsuarios)).perform(irAlFinal());
        onView(withText(email)).perform(click());
        onView(withId(R.id.btnEliminarUsuario)).perform(scrollTo(), click());
        onView(withId(android.R.id.button1)).perform(click());
        Thread.sleep(3000);
        onView(withText(email)).check(doesNotExist());

        onView(withId(R.id.rvUsuarios)).perform(irAlInicio());
        onView(withText("admin@smartbooking.test")).perform(click());
        onView(withId(R.id.btnEliminarUsuario)).check(matches(withEffectiveVisibility(Visibility.GONE)));
    }
}
