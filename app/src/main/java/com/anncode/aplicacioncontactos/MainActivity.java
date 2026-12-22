package com.anncode.aplicacioncontactos;

import android.content.Intent;
import android.os.Build;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import android.transition.Explode;
import android.transition.Slide;
import android.util.Log;

import com.anncode.aplicacioncontactos.adapter.PageAdapter;
import com.anncode.aplicacioncontactos.vista.fragment.PerfilFragment;
import com.anncode.aplicacioncontactos.vista.fragment.RecyclerViewFragment;
import com.anncode.recyclerviewfragments.R;


import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.anncode.aplicacioncontactos.restApi.RegistroApi;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.ArrayList;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {


    private static final String KEY_EXTRA_NAME = "name";
    private Toolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        tabLayout = (TabLayout) findViewById(R.id.tabLayout);
        viewPager = (ViewPager) findViewById(R.id.viewPager);
        Log.e("MainActivity", "onCreate");
        setUpViewPager();


        if (toolbar != null){
            setSupportActionBar(toolbar);
        }



    }


    private ArrayList<Fragment> agregarFragments(){
        Log.e("MainActivity", "agregarFragments");
        ArrayList<Fragment> fragments = new ArrayList<>();

        fragments.add(new RecyclerViewFragment());
        fragments.add(new PerfilFragment());

        return fragments;
    }

    private void setUpViewPager(){
        viewPager.setAdapter(new PageAdapter(getSupportFragmentManager(), agregarFragments()));
        tabLayout.setupWithViewPager(viewPager);

        tabLayout.getTabAt(0).setIcon(R.drawable.ic_contacts);
        tabLayout.getTabAt(1).setIcon(R.drawable.ic_action_name);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_notificaciones, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.mRecibirNotificaciones) {
            recibirNotificaciones();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void recibirNotificaciones() {
        // Usa el mismo archivo y clave con que guardaste la cuenta
        final String usuario = getSharedPreferences("cuenta", MODE_PRIVATE)
                .getString("usuario", "").trim();
        if (usuario.isEmpty()) {
            avisar("Primero configura tu cuenta");
            return;
        }
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(this, task -> {
            if (!task.isSuccessful() || task.getResult() == null) {
                Log.e("FCM", "Sin token", task.getException());
                avisar("No se pudo obtener el token. Revisa tu conexión y Google Play Services");
                return;
            }
            Log.d("FCM", "Token: " + task.getResult());
            registrar(task.getResult(), usuario);
        });
    }

    private void registrar(String token, String usuario) {
        RegistroApi.crear().registrarUsuario(token, usuario).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                avisar(response.isSuccessful() ? "Dispositivo registrado"
                        : "Error del servidor: " + response.code());
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("Registro", "Fallo", t);
                avisar("No se pudo conectar con el servidor");
            }
        });
    }

    private void avisar(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }
}
